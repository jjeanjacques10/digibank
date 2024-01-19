package com.jjeanjacques.digibank.domain.port.output;

import com.jjeanjacques.digibank.domain.model.Payment;

public interface DeletePaymentToDatabase {
    void deleteTransaction(Payment payment);
}
