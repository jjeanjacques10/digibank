package com.jjeanjacques.digibank.adapter.output.mysql;

import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.SavePaymentToDatabase;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
public class MySQLOutput implements SavePaymentToDatabase {

    final List<Payment> itemsTmp = new LinkedList<>();

    @Override
    public void saveTransaction(Payment payment) {
        System.out.println("Save");
        itemsTmp.add(payment);
    }

    @Override
    public List<Payment> listTransactions() {
        return itemsTmp;
    }
}
