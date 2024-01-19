package com.jjeanjacques.digibank.domain.service.validations;

import com.jjeanjacques.digibank.domain.exceptions.InvalidPixTypeEvp;
import com.jjeanjacques.digibank.domain.model.Payment;
import org.junit.jupiter.api.Test;

import static com.jjeanjacques.digibank.fixture.PaymentFixture.createInvalidPayment;
import static com.jjeanjacques.digibank.fixture.PaymentFixture.createPayment;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PixServiceTest {

    private PixService pixService = new PixService();

    @Test
    void shouldNotThrowExceptionWithValidEvpFormat() {
        Payment validPayment = createPayment();

        assertDoesNotThrow(() -> pixService.execute(validPayment));
    }

    @Test
    void shouldThrowInvalidPixTypeEvpException() {
        Payment invalidPayment = createInvalidPayment();

        assertThrows(InvalidPixTypeEvp.class, () -> pixService.execute(invalidPayment));
    }

}
