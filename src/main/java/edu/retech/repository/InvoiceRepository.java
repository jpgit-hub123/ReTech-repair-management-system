package edu.retech.repository;

import edu.retech.model.Invoice;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface InvoiceRepository {

    BigDecimal calculatePartsSubtotal(int repairId) throws SQLException;

    int save(Invoice invoice) throws SQLException;

    Invoice findById(int invoiceId) throws SQLException;

    Invoice findByRepairId(int repairId) throws SQLException;

    List<Invoice> findAll() throws SQLException;
}
