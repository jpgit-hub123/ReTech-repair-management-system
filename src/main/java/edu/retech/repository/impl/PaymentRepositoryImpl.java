package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.enums.PaymentMethod;
import edu.retech.model.Payment;
import edu.retech.repository.PaymentRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentRepositoryImpl implements PaymentRepository {

    @Override
    public int save(Payment payment) throws SQLException {

        String invoiceSql = "SELECT total_amount FROM invoices WHERE invoice_id = ? FOR UPDATE";

        String existingPaymentSql = "SELECT payment_id FROM payments WHERE invoice_id = ?";

        String insertSql = "INSERT INTO payments (invoice_id, payment_method, amount_paid, received_by) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                BigDecimal invoiceTotal;

                try (PreparedStatement invoiceStatement = connection.prepareStatement(invoiceSql)) {

                    invoiceStatement.setInt(1, payment.getInvoiceId());

                    try (ResultSet resultSet = invoiceStatement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new SQLException("Invoice not found.");
                        }

                        invoiceTotal = resultSet.getBigDecimal("total_amount");
                    }
                }

                if (payment.getAmountPaid() == null || payment.getAmountPaid().compareTo(invoiceTotal) != 0) {
                    throw new SQLException(
                            "Payment amount must equal the invoice total."
                    );
                }

                try (PreparedStatement statement = connection.prepareStatement(existingPaymentSql)) {

                    statement.setInt(1, payment.getInvoiceId());

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (resultSet.next()) {
                            throw new SQLException(
                                    "Payment already exists for this invoice."
                            );
                        }
                    }
                }

                int paymentId;

                try (PreparedStatement statement = connection.prepareStatement(
                                     insertSql,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    statement.setInt(1, payment.getInvoiceId());
                    statement.setString(2, payment.getPaymentMethod().name());
                    statement.setBigDecimal(3, payment.getAmountPaid());
                    statement.setInt(4, payment.getReceivedBy());

                    statement.executeUpdate();

                    try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                        if (!generatedKeys.next()) {
                            throw new SQLException(
                                    "Failed to retrieve payment ID."
                            );
                        }
                        paymentId = generatedKeys.getInt(1);
                    }
                }
                connection.commit();

                payment.setPaymentId(paymentId);

                return paymentId;

            } catch (SQLException | RuntimeException e) {

                try {

                    connection.rollback();

                } catch (SQLException rollbackException) {

                    e.addSuppressed(rollbackException);
                }
                throw e;
            }
        }
    }

    @Override
    public Payment findById(int paymentId) throws SQLException {

        String sql = "SELECT payment_id, invoice_id, payment_method, amount_paid, payment_date, received_by" +
                " FROM payments WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, paymentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapPayment(resultSet);
                }
            }
        }
        return null;
    }

    @Override
    public Payment findByInvoiceId(int invoiceId) throws SQLException {

        String sql = "SELECT payment_id, invoice_id, payment_method, amount_paid, payment_date, received_by" +
                " FROM payments WHERE invoice_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, invoiceId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapPayment(resultSet);
                }
            }
        }
        return null;
    }

    @Override
    public List<Payment> findAll() throws SQLException {

        String sql = "SELECT payment_id, invoice_id, payment_method, amount_paid, payment_date, received_by" +
                " FROM payments ORDER BY payment_date DESC";

        List<Payment> payments = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                payments.add(mapPayment(resultSet));
            }
        }
        return payments;
    }

    private Payment mapPayment(ResultSet resultSet) throws SQLException {

        int paymentId = resultSet.getInt("payment_id");
        int invoiceId = resultSet.getInt("invoice_id");
        PaymentMethod paymentMethod = PaymentMethod.valueOf(resultSet.getString("payment_method"));
        BigDecimal amountPaid = resultSet.getBigDecimal("amount_paid");
        Timestamp timestamp = resultSet.getTimestamp("payment_date");
        LocalDateTime paymentDate = timestamp != null
                ? timestamp.toLocalDateTime()
                : null;
        int receivedBy = resultSet.getInt("received_by");

        return new Payment(
                paymentId,
                invoiceId,
                paymentMethod,
                amountPaid,
                paymentDate,
                receivedBy
        );
    }
}
