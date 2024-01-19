package com.jjeanjacques.digibank.domain.model;

import com.jjeanjacques.digibank.domain.enums.PixType;

public record PaymentDestination(
        String pixKey,
        PixType typePixKey
) {
}
