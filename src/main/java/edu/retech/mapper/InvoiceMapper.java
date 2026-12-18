package edu.retech.mapper;

import edu.retech.model.Invoice;
import edu.retech.model.dto.InvoiceDTO;

import java.math.BigDecimal;

public class InvoiceMapper {

    public static Invoice toModel(InvoiceDTO invoiceDTO) {

        return new Invoice(
                invoiceDTO.getRepairId(),
                invoiceDTO.getLabourCharge(),
                invoiceDTO.getAdditionalCharge(),
                invoiceDTO.getTotalAmount()
        );
    }

    public static InvoiceDTO toDTO(Invoice invoice, BigDecimal partsSubtotal, String customerName,
            String deviceType, String brand, String model, boolean paid) {

        return new InvoiceDTO(
                invoice.getInvoiceId(),
                invoice.getRepairId(),
                customerName,
                deviceType,
                brand,
                model,
                partsSubtotal,
                invoice.getLabourCharge(),
                invoice.getAdditionalCharge(),
                invoice.getTotalAmount(),
                invoice.getInvoiceDate(),
                paid
        );
    }
}
