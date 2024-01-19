package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.enums.Status;
import com.jjeanjacques.digibank.domain.exceptions.InvalidPaymentDate;
import com.jjeanjacques.digibank.domain.model.Payment;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatusServiceTest {

    private StatusService statusService = new StatusService();
    private Payment payment = new Payment();

    @Test
    void shouldExecuteWithFutureDate() {
        payment.setCreatedAt(LocalDateTime.now().plusDays(1));

        statusService.execute(payment);

        assertEquals(Status.AGENDADO, payment.getStatus());
    }

    @Test
    void shouldExecuteWithPastDate() {
        payment.setCreatedAt(LocalDateTime.now().minusDays(1));

        assertThrows(InvalidPaymentDate.class, () -> statusService.execute(payment));
    }
}
