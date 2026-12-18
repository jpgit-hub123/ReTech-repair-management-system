package edu.retech.repository.impl;

import edu.retech.db.DBConnection;
import edu.retech.model.Invoice;
import edu.retech.repository.InvoiceRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceRepositoryImpl implements InvoiceRepository {

    @Override
    public BigDecimal calculatePartsSubtotal(int repairId) throws SQLException {

        String sql = "SELECT COALESCE(SUM(quantity * unit_price), 0.00) AS parts_subtotal " +
                "FROM repair_parts WHERE repair_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getBigDecimal("parts_subtotal");
                }
            }
        }

        return BigDecimal.ZERO;
    }

    @Override
    public int save(Invoice invoice) throws SQLException {

        String repairSql = "SELECT repair_status FROM repairs WHERE repair_id = ? FOR UPDATE";

        String partsSubtotalSql = "SELECT COALESCE(SUM(quantity * unit_price), 0.00) AS parts_subtotal " +
                "FROM repair_parts WHERE repair_id = ?";

        String insertSql = "INSERT INTO invoices (repair_id, total_amount, labor_charge, " +
                "additional_charge) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {

                try (PreparedStatement repairStatement = connection.prepareStatement(repairSql)) {

                    repairStatement.setInt(1, invoice.getRepairId());

                    try (ResultSet resultSet = repairStatement.executeQuery()) {

                        if(!resultSet.next()) {
                            throw new SQLException("Repair not found.");
                        }

                        String currentStatus = resultSet.getString("repair_status");

                        if (!"READY_FOR_COLLECTION".equals(currentStatus)) {
                            throw new SQLException(
                                    "Invoice can only be generated for repairs ready for collection."
                            );
                        }
                    }
                }

                BigDecimal actualPartsSubtotal;

                try (PreparedStatement partsStatement = connection.prepareStatement(partsSubtotalSql)) {

                    partsStatement.setInt(1, invoice.getRepairId());

                    try (ResultSet resultSet = partsStatement.executeQuery()) {

                        resultSet.next();

                        actualPartsSubtotal = resultSet.getBigDecimal("parts_subtotal");
                    }
                }

                BigDecimal expectedTotal = actualPartsSubtotal
                        .add(invoice.getLabourCharge())
                        .add(invoice.getAdditionalCharge());

                if (invoice.getTotalAmount() == null || expectedTotal.compareTo(invoice.getTotalAmount()) != 0) {
                    throw new SQLException(
                            "Invoice total does not match the current allocated parts cost and charges."
                    );
                }

                int invoiceId;

                try (PreparedStatement insertStatement = connection
                        .prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    insertStatement.setInt(1, invoice.getRepairId());
                    insertStatement.setBigDecimal(2, invoice.getTotalAmount());
                    insertStatement.setBigDecimal(3, invoice.getLabourCharge());
                    insertStatement.setBigDecimal(4, invoice.getAdditionalCharge());

                    insertStatement.executeUpdate();

                    try (ResultSet generatedKeys = insertStatement.getGeneratedKeys()) {

                        if (!generatedKeys.next()) {
                            throw new SQLException(
                                    "Failed to retrieve generated invoice ID."
                            );
                        }

                        invoiceId = generatedKeys.getInt(1);
                    }
                }

                connection.commit();

                invoice.setInvoiceId(invoiceId);
                return invoiceId;

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackException) {

                    e.addSuppressed(rollbackException);
                }

                throw e;

            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    @Override
    public Invoice findById(int invoiceId) throws SQLException {

        String sql = "SELECT invoice_id, repair_id, labor_charge, additional_charge, total_amount, " +
                "invoice_date FROM invoices WHERE invoice_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, invoiceId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapInvoice(resultSet);
                }
            }
        }

        return null;
    }

    @Override
    public Invoice findByRepairId(int repairId) throws SQLException {

        String sql = "SELECT invoice_id, repair_id, labor_charge, additional_charge, total_amount, " +
                "invoice_date FROM invoices WHERE repair_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapInvoice(resultSet);
                }
            }
        }
        return null;
    }

    @Override
    public List<Invoice> findAll() throws SQLException {

        String sql = "SELECT invoice_id, repair_id, labor_charge, additional_charge, total_amount, " +
                "invoice_date FROM invoices ORDER BY invoice_date DESC";

        List<Invoice> invoices = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                invoices.add(mapInvoice(resultSet));
            }
        }
        return invoices;
    }


    private Invoice mapInvoice(ResultSet resultSet) throws SQLException {

        Timestamp timestamp = resultSet.getTimestamp("invoice_date");

        return new Invoice(
                resultSet.getInt("invoice_id"),
                resultSet.getInt("repair_id"),
                resultSet.getBigDecimal("labor_charge"),
                resultSet.getBigDecimal("additional_charge"),
                resultSet.getBigDecimal("total_amount"),
                timestamp == null ? null : timestamp.toLocalDateTime()
        );
    }
}
