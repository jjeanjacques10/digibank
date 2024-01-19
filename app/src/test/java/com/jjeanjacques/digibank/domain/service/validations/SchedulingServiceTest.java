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

    private SchedulingService schedulingService = new SchedulingService();
    private Payment payment = new Payment();

    @Test
    void shouldExecuteWithValidValuesWeekly() {
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(5), Frequency.WEEKLY));
        payment.setValue(BigDecimal.valueOf(45.0));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithValidValuesMonthly() {
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(361), Frequency.MONTHLY));
        payment.setValue(BigDecimal.valueOf(80.0));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithValidValuesQuarterly() {
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(1090), Frequency.QUARTERLY));
        payment.setValue(BigDecimal.valueOf(129));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithValidValuesSemiannual() {
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(1277), Frequency.SEMIANNUAL));
        payment.setValue(BigDecimal.valueOf(129));

        assertDoesNotThrow(() -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithInvalidValues() {
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(50), Frequency.SEMIANNUAL));
        payment.setValue(BigDecimal.valueOf(200.0));

        assertThrows(InvalidScheduling.class, () -> schedulingService.execute(payment));
    }

    @Test
    void shouldExecuteWithInValidDate() {
        payment.setPaymentRecurrence(new PaymentRecurrence(LocalDateTime.now().plusDays(400), Frequency.WEEKLY));
        payment.setValue(BigDecimal.valueOf(45.0));

        assertThrows(InvalidScheduling.class, () -> schedulingService.execute(payment));
    }
}
