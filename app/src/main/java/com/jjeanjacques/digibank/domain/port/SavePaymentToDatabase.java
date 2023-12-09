package com.jjeanjacques.digibank.domain.port;

import com.jjeanjacques.digibank.domain.model.Payment;

import java.util.List;

public interface SavePaymentToDatabase {
    void saveTransaction(Payment payment);

    List<Payment> listTransactions();
}
