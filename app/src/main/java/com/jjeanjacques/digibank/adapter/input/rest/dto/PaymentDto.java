package com.jjeanjacques.digibank.adapter.input.rest.dto;

import com.jjeanjacques.digibank.domain.enums.Status;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto(
        String id,
        @NotNull(message = "createdAt cannot be null")
        LocalDateTime createdAt,
        LocalDateTime processedAt,
        @NotNull(message = "Value cannot be null")
        BigDecimal value,
        @NotNull(message = "Description cannot be null")
        String description,
        Status status,
        PaymentRecurrenceDto paymentRecurrence,
        PaymentDestinationDto paymentDestination
) {
}
