package edu.retech.service.impl;

import edu.retech.enums.RepairStatus;
import edu.retech.mapper.InvoiceMapper;
import edu.retech.model.Invoice;
import edu.retech.model.Payment;
import edu.retech.model.Repair;
import edu.retech.model.dto.InvoiceDTO;
import edu.retech.repository.InvoiceRepository;
import edu.retech.repository.PaymentRepository;
import edu.retech.repository.RepairRepository;
import edu.retech.repository.impl.InvoiceRepositoryImpl;
import edu.retech.repository.impl.PaymentRepositoryImpl;
import edu.retech.repository.impl.RepairRepositoryImpl;
import edu.retech.service.InvoiceService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InvoiceServiceImpl implements InvoiceService {

    private final RepairRepository repairRepository = new RepairRepositoryImpl();

    private final InvoiceRepository invoiceRepository = new InvoiceRepositoryImpl();

    private final PaymentRepository paymentRepository = new PaymentRepositoryImpl();

    @Override
    public InvoiceDTO generateInvoice(int repairId, BigDecimal labourCharge, BigDecimal additionalCharge) throws SQLException {

        validateInvoiceRequest(repairId, labourCharge, additionalCharge);

        Repair repair = repairRepository.findById(repairId);

        if (repair == null) {
            throw new IllegalArgumentException(
                    "Repair not found."
            );
        }

        if (repair.getRepairStatus() != RepairStatus.READY_FOR_COLLECTION) {
            throw new IllegalStateException(
                    "Invoice can only be generated for ready repairs."
            );
        }

        Invoice existInvoice = invoiceRepository.findByRepairId(repairId);

        if (existInvoice != null) {
            throw new IllegalStateException(
                    "An invoice already exists for this repair."
            );
        }

        BigDecimal partsSubtotal = invoiceRepository.calculatePartsSubtotal(repairId);

        BigDecimal totalAmount = partsSubtotal.add(labourCharge).add(additionalCharge);

        Invoice invoice = new Invoice(
                repairId,
                labourCharge,
                additionalCharge,
                totalAmount
        );

        int invoiceId = invoiceRepository.save(invoice);

        Invoice savedInvoice = invoiceRepository.findById(invoiceId);

        if (savedInvoice == null) {
            throw new SQLException(
                    "Failed to retrieve the generated invoice."
            );
        }

        return InvoiceMapper.toDTO(savedInvoice, partsSubtotal, repair.getCustomerName(), repair.getDeviceType(),
                repair.getBrand(), repair.getModel(), false);
    }

    @Override
    public List<InvoiceDTO> findAllInvoices() throws SQLException {

        List<Invoice> invoices = invoiceRepository.findAll();

        List<InvoiceDTO> invoiceDTOs = new ArrayList<>();

        for (Invoice invoice : invoices) {

            invoiceDTOs.add(buildInvoiceDTO(invoice));
        }

        return invoiceDTOs;
    }

    @Override
    public InvoiceDTO findInvoiceById(int invoiceId) throws SQLException {

        if (invoiceId <= 0) {
            throw new IllegalArgumentException("Invalid invoice ID.");
        }

        Invoice invoice = invoiceRepository.findById(invoiceId);

        if (invoice == null) {
            return null;
        }

        return buildInvoiceDTO(invoice);
    }

    @Override
    public InvoiceDTO findInvoiceByRepairId(int repairId) throws SQLException {

        if (repairId <= 0) {
            throw new IllegalArgumentException("Invalid repair ID.");
        }

        Invoice invoice = invoiceRepository.findByRepairId(repairId);

        if (invoice == null) {
            return null;
        }

        return buildInvoiceDTO(invoice);
    }

    private void validateInvoiceRequest(int repairId, BigDecimal labourCharge, BigDecimal additionalCharge) {

        if (repairId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid repair ID."
            );
        }

        if (labourCharge == null || additionalCharge == null) {
            throw new IllegalArgumentException("All charges are required.");
        }

        if (labourCharge.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Labour charge cannot be negative."
            );
        }

        if (additionalCharge.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Additional charge cannot be negative."
            );
        }
    }

    private InvoiceDTO buildInvoiceDTO(Invoice invoice) throws SQLException {

        Repair repair = repairRepository.findById(invoice.getRepairId());

        if (repair == null) {
            throw new SQLException(
                    "Associated repair not found for invoice ID: " + invoice.getInvoiceId()
            );
        }

        BigDecimal partsSubtotal = invoiceRepository.calculatePartsSubtotal(invoice.getRepairId());

        Payment payment = paymentRepository.findByInvoiceId(invoice.getInvoiceId());

        boolean isPaid = payment != null;

        return InvoiceMapper.toDTO(
                invoice,
                partsSubtotal,
                repair.getCustomerName(),
                repair.getDeviceType(),
                repair.getBrand(),
                repair.getModel(),
                isPaid
        );
    }
}
