package edu.retech.mapper;

import edu.retech.model.Payment;
import edu.retech.model.dto.PaymentDTO;

public class PaymentMapper {

    public static Payment toModel(PaymentDTO paymentDTO) {

        return new Payment(
                paymentDTO.getInvoiceId(),
                paymentDTO.getPaymentMethod(),
                paymentDTO.getAmountPaid(),
                paymentDTO.getReceivedBy()
        );
    }

    public static PaymentDTO toDTO(Payment payment, String customerName, String receivedByName) {

        return new PaymentDTO(
                payment.getPaymentId(),
                payment.getInvoiceId(),
                customerName,
                payment.getPaymentMethod(),
                payment.getAmountPaid(),
                payment.getPaymentDate(),
                payment.getReceivedBy(),
                receivedByName
        );
    }
}
