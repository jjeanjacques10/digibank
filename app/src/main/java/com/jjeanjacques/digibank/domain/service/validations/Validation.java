package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.model.Payment;

public interface Validation {
    void execute(Payment payment);
}
