package com.jjeanjacques.digibank.domain.port.output;

import com.jjeanjacques.digibank.domain.model.Payment;

import java.util.List;

public interface SavePaymentToDatabase {
    void saveTransaction(Payment payment);
}
