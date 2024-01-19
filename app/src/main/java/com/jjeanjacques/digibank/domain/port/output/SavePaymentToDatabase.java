package com.jjeanjacques.digibank.domain.port.output;

import com.jjeanjacques.digibank.domain.model.Payment;

public interface SavePaymentToDatabase {
    Payment saveTransaction(Payment payment);
}
