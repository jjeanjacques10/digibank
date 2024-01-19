package com.jjeanjacques.digibank.adapter.input.rest.dto;

import com.jjeanjacques.digibank.domain.enums.Frequency;

import java.time.LocalDateTime;

public record PaymentRecurrenceDto(
        LocalDateTime finalDate,
        Frequency frequency
) {
}
