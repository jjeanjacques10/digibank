package com.jjeanjacques.digibank.domain.port.input;

import com.jjeanjacques.digibank.domain.model.Payment;

import java.util.List;

public interface ListPaymentsToDatabase {
    List<Payment> listAll();

    Payment findById(String id);
}
