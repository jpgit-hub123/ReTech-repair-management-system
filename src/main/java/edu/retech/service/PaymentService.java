package edu.retech.service;

import edu.retech.model.dto.PaymentDTO;

import java.sql.SQLException;
import java.util.List;

public interface PaymentService {

    int processPayment(PaymentDTO paymentDTO, int receivedBy) throws SQLException;

    PaymentDTO findPaymentById(int paymentId) throws SQLException;

    PaymentDTO findPaymentByInvoiceId(int invoiceId) throws SQLException;

    List<PaymentDTO> findAllPayments() throws SQLException;
}
