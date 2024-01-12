package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.enums.Status;
import com.jjeanjacques.digibank.domain.exceptions.InvalidPaymentDate;
import com.jjeanjacques.digibank.domain.model.Payment;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatusServiceTest {

    @Test
    void testExecuteWithCurrentDate() {
        StatusService statusService = new StatusService();
        Payment payment = new Payment();
        payment.setCreatedAt(LocalDateTime.now());

        statusService.execute(payment);

        assertEquals(Status.EFETUADO, payment.getStatus());
    }

    @Test
    void testExecuteWithFutureDate() {
        StatusService statusService = new StatusService();
        Payment payment = new Payment();
        payment.setCreatedAt(LocalDateTime.now().plusDays(1));

        statusService.execute(payment);

        assertEquals(Status.AGENDADO, payment.getStatus());
    }

    @Test
    void testExecuteWithPastDate() {
        StatusService statusService = new StatusService();
        Payment payment = new Payment();
        payment.setCreatedAt(LocalDateTime.now().minusDays(1));

        assertThrows(InvalidPaymentDate.class, () -> statusService.execute(payment));
    }
}
