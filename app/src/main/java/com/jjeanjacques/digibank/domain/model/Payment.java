package com.jjeanjacques.digibank.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Payment(
        String paymentId,
        String status,
        LocalDateTime createdAt,
        LocalDateTime processedAt,
        BigDecimal value,
        String description,
        PaymentRecurrence paymentRecurrence,
        PaymentDestination paymentDestination
) {
}
