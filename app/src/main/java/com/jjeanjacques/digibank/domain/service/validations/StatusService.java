package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.enums.Status;
import com.jjeanjacques.digibank.domain.exceptions.InvalidPaymentDate;
import com.jjeanjacques.digibank.domain.model.Payment;

import java.time.LocalDateTime;

public class StatusService implements Validation {
    @Override
    public void execute(Payment payment) {
        if (LocalDateTime.now().equals(payment.getCreatedAt())) {
            payment.setStatus(Status.EFETUADO);
        } else if (LocalDateTime.now().isBefore(payment.getCreatedAt())) {
            payment.setStatus(Status.AGENDADO);
        } else {
            throw new InvalidPaymentDate("payment should be in present or in the future");
        }
    }
}
