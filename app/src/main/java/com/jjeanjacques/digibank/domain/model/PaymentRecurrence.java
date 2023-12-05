package com.jjeanjacques.digibank.domain.model;

import java.time.LocalDateTime;

public record PaymentRecurrence(
        LocalDateTime finalDate,
        Integer frequency
) {
}
