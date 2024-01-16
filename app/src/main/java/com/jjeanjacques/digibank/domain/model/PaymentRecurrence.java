package com.jjeanjacques.digibank.domain.model;

import com.jjeanjacques.digibank.domain.enums.Frequency;

import java.time.LocalDateTime;

public record PaymentRecurrence(
        LocalDateTime finalDate,
        Frequency frequency
) {
}
