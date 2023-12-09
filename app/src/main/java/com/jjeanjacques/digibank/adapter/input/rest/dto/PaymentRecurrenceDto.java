package com.jjeanjacques.digibank.adapter.input.rest.dto;

import java.time.LocalDateTime;

public record PaymentRecurrenceDto(
        LocalDateTime finalDate,
        Integer frequency
) {
}
