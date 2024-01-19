package com.jjeanjacques.digibank.infrastructure.utils;

import com.jjeanjacques.digibank.adapter.entity.PaymentEntity;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.model.PaymentDestination;
import com.jjeanjacques.digibank.domain.model.PaymentRecurrence;

public class ConvertPayment {
    public static PaymentEntity convertToPaymentEntity(Payment payment) {
        String id = null;
        if (payment.getId() != null) id = payment.getId();
        return PaymentEntity.builder()
                .id(id)
                .createdAt(payment.getCreatedAt())
                .processedAt(payment.getProcessedAt())
                .value(payment.getValue())
                .description(payment.getDescription())
                .finalDate(payment.getPaymentRecurrence().finalDate())
                .frequency(payment.getPaymentRecurrence().frequency())
                .pixKey(payment.getPaymentDestination().pixKey())
                .typePixKey(payment.getPaymentDestination().typePixKey())
                .status(payment.getStatus())
                .build();
    }

    public static Payment convertToPayment(PaymentEntity paymentEntity) {
        return Payment.builder()
                .id(paymentEntity.getId())
                .createdAt(paymentEntity.getCreatedAt())
                .processedAt(paymentEntity.getProcessedAt())
                .value(paymentEntity.getValue())
                .description(paymentEntity.getDescription())
                .paymentRecurrence(
                        new PaymentRecurrence(paymentEntity.getFinalDate(), paymentEntity.getFrequency())
                )
                .paymentDestination(
                        new PaymentDestination(paymentEntity.getPixKey(), paymentEntity.getTypePixKey())
                )
                .status(paymentEntity.getStatus())
                .build();
    }
}
