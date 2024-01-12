package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.enums.Scheduly;
import com.jjeanjacques.digibank.domain.exceptions.InvalidScheduling;
import com.jjeanjacques.digibank.domain.model.Payment;

public class SchedulingService implements Validation {

    @Override
    public void execute(Payment payment) {
        var recurrence = payment.getPaymentRecurrence();
        for (Scheduly value : Scheduly.values()) {
            if ((recurrence.frequency() >= value.days) && (recurrence.frequency() <= value.days) && valueIsValidToTransfer(payment, value)) {
                throw new InvalidScheduling("value must be lower than R$" + value.valueLimit);
            }
        }
    }

    private static boolean valueIsValidToTransfer(Payment payment, Scheduly value) {
        return payment.getValue().compareTo(value.valueLimit) > 0;
    }
}
