package com.jjeanjacques.digibank.domain.service;

import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.input.ListPaymentsToDatabase;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
public class ListPaymentService {

    private ListPaymentsToDatabase listPaymentsToDatabase;

    public List<Payment> listPayments() {
        return listPaymentsToDatabase.listAll();
    }

    public Payment findById(String paymentId) {
        return listPaymentsToDatabase.findById(paymentId);
    }
}
