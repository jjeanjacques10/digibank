package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.enums.PixType;
import com.jjeanjacques.digibank.domain.exceptions.InvalidPixTypeEvp;
import com.jjeanjacques.digibank.domain.model.Payment;

import java.util.UUID;

public class PixService implements Validation {
    @Override
    public void execute(Payment payment) {
        var destination = payment.getPaymentDestination();

        if (destination.typePixKey() == PixType.EVP) {
            try {
                UUID.fromString(destination.pixKey());
            } catch (IllegalArgumentException ex) {
                throw new InvalidPixTypeEvp("Invalid EVP format");
            }
        }
    }
}
