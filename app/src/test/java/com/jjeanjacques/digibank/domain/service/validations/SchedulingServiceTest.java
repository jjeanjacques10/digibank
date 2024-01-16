package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.enums.Frequency;
import com.jjeanjacques.digibank.domain.exceptions.InvalidScheduling;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.model.PaymentRecurrence;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SchedulingServiceTest {

    @Test
    void shouldExecuteWithValidValuesWeekly() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(5), Frequency.WEEKLY));
        payment.setValue(BigDecimal.valueOf(45.0));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithValidValuesMonthly() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(361), Frequency.MONTHLY));
        payment.setValue(BigDecimal.valueOf(80.0));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithValidValuesQuarterly() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(1090), Frequency.QUARTERLY));
        payment.setValue(BigDecimal.valueOf(129));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithValidValuesSemiannual() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(1277), Frequency.SEMIANNUAL));
        payment.setValue(BigDecimal.valueOf(129));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithInvalidValues() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(50), Frequency.SEMIANNUAL));
        payment.setValue(BigDecimal.valueOf(200.0));

        assertThrows(InvalidScheduling.class, () -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithInValidDate() {
        SchedulingService schedulingService = new SchedulingService();
        Payment payment = new Payment();
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(400), Frequency.WEEKLY));
        payment.setValue(BigDecimal.valueOf(45.0));

        assertThrows(InvalidScheduling.class, () -> schedulingService.execute(payment));
    }
}
