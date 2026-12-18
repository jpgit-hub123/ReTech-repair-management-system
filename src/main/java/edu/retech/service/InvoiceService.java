package edu.retech.service;

import edu.retech.model.dto.InvoiceDTO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface InvoiceService {

    InvoiceDTO generateInvoice(int repairId, BigDecimal labourCharge, BigDecimal additionalCharge) throws SQLException;

    List<InvoiceDTO> findAllInvoices() throws SQLException;

    InvoiceDTO findInvoiceById(int invoiceId) throws SQLException;

    InvoiceDTO findInvoiceByRepairId(int repairId) throws SQLException;
}

