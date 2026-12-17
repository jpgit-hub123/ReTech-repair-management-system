package edu.retech.service.impl;

import edu.retech.mapper.PaymentMapper;
import edu.retech.model.Invoice;
import edu.retech.model.Payment;
import edu.retech.model.Repair;
import edu.retech.model.User;
import edu.retech.model.dto.PaymentDTO;
import edu.retech.repository.InvoiceRepository;
import edu.retech.repository.PaymentRepository;
import edu.retech.repository.RepairRepository;
import edu.retech.repository.UserRepository;
import edu.retech.repository.impl.InvoiceRepositoryImpl;
import edu.retech.repository.impl.PaymentRepositoryImpl;
import edu.retech.repository.impl.RepairRepositoryImpl;
import edu.retech.repository.impl.UserRepositoryImpl;
import edu.retech.service.PaymentService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentServiceImpl implements PaymentService {

    private final InvoiceRepository invoiceRepository = new InvoiceRepositoryImpl();
    private final PaymentRepository paymentRepository = new PaymentRepositoryImpl();
    private final UserRepository userRepository = new UserRepositoryImpl();
    private final RepairRepository repairRepository = new RepairRepositoryImpl();

    @Override
    public int processPayment(PaymentDTO paymentDTO, int receivedBy) throws SQLException {

        validatePayment(paymentDTO, receivedBy);

        Invoice invoice = invoiceRepository.findById(paymentDTO.getInvoiceId());

        if (invoice == null) {
            throw new IllegalArgumentException(
                    "Invoice not found."
            );
        }

        Payment existPayment = paymentRepository.findByInvoiceId(paymentDTO.getInvoiceId());

        if (existPayment != null) {
            throw new IllegalStateException(
                    "This invoice has already been paid."
            );
        }

        if (paymentDTO.getAmountPaid().compareTo(invoice.getTotalAmount()) != 0) {
            throw new IllegalArgumentException(
                    "Payment amount must equal the invoice total."
            );
        }

        Payment payment = PaymentMapper.toModel(paymentDTO);

        payment.setReceivedBy(receivedBy);

        return paymentRepository.save(payment);
    }

    @Override
    public PaymentDTO findPaymentById(int paymentId) throws SQLException {

        if (paymentId <= 0) {
            throw new IllegalArgumentException("Invalid payment ID.");
        }

        Payment payment = paymentRepository.findById(paymentId);

        if (payment == null) {
            return null;
        }

        return buildPaymentDTO(payment);
    }

    @Override
    public PaymentDTO findPaymentByInvoiceId(int invoiceId) throws SQLException {

        if (invoiceId <= 0) {
            throw new IllegalArgumentException("Invalid invoice ID.");
        }

        Payment payment = paymentRepository.findByInvoiceId(invoiceId);

        if (payment == null) {
            return null;
        }

        return buildPaymentDTO(payment);
    }

    @Override
    public List<PaymentDTO> findAllPayments() throws SQLException {

        List<Payment> payments = paymentRepository.findAll();

        List<PaymentDTO> paymentDTOs = new ArrayList<>();

        for (Payment payment : payments) {

            paymentDTOs.add(buildPaymentDTO(payment));
        }

        return paymentDTOs;
    }

    private void validatePayment(PaymentDTO paymentDTO, int receivedBy) {

        if (paymentDTO == null) {
            throw new IllegalArgumentException(
                    "Payment information cannot be null."
            );
        }

        if (paymentDTO.getInvoiceId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid invoice ID."
            );
        }

        if (paymentDTO.getPaymentMethod() == null) {
            throw new IllegalArgumentException(
                    "Payment method is required."
            );
        }

        if (paymentDTO.getAmountPaid() == null || paymentDTO.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        if (receivedBy <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }
    }

    private PaymentDTO buildPaymentDTO(Payment payment) throws SQLException{

        Invoice invoice = invoiceRepository.findById(payment.getInvoiceId());

        if (invoice == null) {
            throw new SQLException(
                    "Invoice not found for payment ID: " + payment.getPaymentId()
            );
        }

        Repair repair = repairRepository.findById(invoice.getRepairId());

        if (repair == null) {
            throw new SQLException(
                    "Repair not found for invoice ID: " + payment.getInvoiceId()
            );
        }

        User user = userRepository.findById(payment.getReceivedBy()).orElse(null);

        if (user == null) {
            throw new SQLException(
                    "User not found for payment ID: " + payment.getPaymentId()
            );
        }

        return PaymentMapper.toDTO(
                payment,
                repair.getCustomerName(),
                user.getFullName()
        );
    }
}
