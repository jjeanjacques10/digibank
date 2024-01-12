package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.enums.Scheduly;
import com.jjeanjacques.digibank.domain.exceptions.InvalidScheduling;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.model.PaymentRecurrence;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SchedulingServiceTest {

    @Test
    void testExecuteWithValidValues() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(null, Scheduly.WEEKLY.days));
        payment.setValue(BigDecimal.valueOf(45.0));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void testExecuteWithValueBelowLimit() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(null, Scheduly.MONTHLY.days));
        payment.setValue(BigDecimal.valueOf(80.0));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void testExecuteWithInvalidValues() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(null, Scheduly.SEMIANNUAL.days));
        payment.setValue(BigDecimal.valueOf(200.0));

        assertThrows(InvalidScheduling.class, () -> schedulingService.execute(payment));
    }
}
