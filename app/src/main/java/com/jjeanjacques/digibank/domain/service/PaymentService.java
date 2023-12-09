package com.jjeanjacques.digibank.domain.service;

import com.jjeanjacques.digibank.domain.enums.Status;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.SavePaymentToDatabase;

import java.time.LocalDateTime;
import java.util.List;

public class PaymentService {

    private final SavePaymentToDatabase savePaymentToDatabase;

    public PaymentService(SavePaymentToDatabase savePaymentToDatabase) {
        this.savePaymentToDatabase = savePaymentToDatabase;
    }

    public void processPayment(Payment payment) {
        this.setPaymentsStatus(payment);
        savePaymentToDatabase.saveTransaction(payment);
    }

    public List<Payment> listPayments() {
        return savePaymentToDatabase.listTransactions();
    }

    public void setPaymentsStatus(Payment payment) {
        if (LocalDateTime.now().equals(payment.getCreatedAt())) {
            payment.setStatus(Status.EFETUADO);
        } else if (LocalDateTime.now().isAfter(payment.getCreatedAt())) {
            payment.setStatus(Status.AGENDADO);
        }
    }
}
