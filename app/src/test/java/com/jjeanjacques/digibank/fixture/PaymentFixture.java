package com.jjeanjacques.digibank.fixture;

import com.jjeanjacques.digibank.domain.enums.Frequency;
import com.jjeanjacques.digibank.domain.enums.PixType;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.model.PaymentDestination;
import com.jjeanjacques.digibank.domain.model.PaymentRecurrence;

import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentFixture {
    public static Payment createPayment() {
        return Payment.builder()
                .id(UUID.randomUUID().toString())
                .paymentDestination(new PaymentDestination("jean@email.com", PixType.EMAIL))
                .paymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(5), Frequency.WEEKLY))
                .build();
    }

    public static Payment createInvalidPayment() {
        return Payment.builder()
                .id(UUID.randomUUID().toString())
                .paymentDestination(new PaymentDestination("invalid_uuid", PixType.EVP))
                .paymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(5), Frequency.WEEKLY))
                .build();
    }
}
