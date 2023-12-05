package com.jjeanjacques.digibank.rest.dto;

import java.time.LocalDateTime;

public record PaymentRecurrenceDto(
        LocalDateTime finalDate,
        Integer frequency
) {
}
