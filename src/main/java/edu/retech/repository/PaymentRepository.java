package edu.retech.repository;

import edu.retech.model.Payment;

import java.sql.SQLException;
import java.util.List;

public interface PaymentRepository {

    int save(Payment payment) throws SQLException;

    Payment findById(int paymentId) throws SQLException;

    Payment findByInvoiceId(int invoiceId) throws SQLException;

    List<Payment> findAll() throws SQLException;
}
