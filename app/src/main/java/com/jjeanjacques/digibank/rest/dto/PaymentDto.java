package com.jjeanjacques.digibank.rest.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto(
        LocalDateTime createdAt,
        LocalDateTime processedAt,
        @NotNull(message = "Value cannot be null")
        BigDecimal value,
        @NotNull(message = "Description cannot be null")
        String description,
        PaymentRecurrenceDto paymentRecurrence,
        PaymentDestinationDto paymentDestination
) {
}
