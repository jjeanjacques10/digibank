package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.enums.Frequency;
import com.jjeanjacques.digibank.domain.exceptions.InvalidScheduling;
import com.jjeanjacques.digibank.domain.model.Payment;

import java.time.Duration;
import java.time.LocalDateTime;

public class SchedulingService implements Validation {

    @Override
    public void execute(Payment payment) {
        var finalDate = payment.getPaymentRecurrence().finalDate();
        var frequency = payment.getPaymentRecurrence().frequency();

        if (!isValidDate(finalDate, frequency) || !valueIsValidToTransfer(payment, frequency)) {
            throw new InvalidScheduling("value must be lower than R$" + frequency.valueLimit + " and date up to " + frequency.days + "days");
        }
    }

    private static boolean isValidDate(LocalDateTime finalDate, Frequency value) {
        var difference = Duration.between(LocalDateTime.now(), finalDate);
        return difference.toDays() <= value.days;
    }

    private static boolean valueIsValidToTransfer(Payment payment, Frequency value) {
        return payment.getValue().compareTo(value.valueLimit) < 0;
    }
}
