package com.jjeanjacques.digibank.domain.service;

import com.jjeanjacques.digibank.domain.enums.Status;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.input.ListPaymentsToDatabase;
import com.jjeanjacques.digibank.domain.port.output.SavePaymentToDatabase;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
public class PaymentService {

    private SavePaymentToDatabase savePaymentToDatabase;
    private ListPaymentsToDatabase listPaymentsToDatabase;


    public void processPayment(Payment payment) {
        this.setPaymentsStatus(payment);
        savePaymentToDatabase.saveTransaction(payment);
    }

    public List<Payment> listPayments() {
        return listPaymentsToDatabase.listAll();
    }

    public void setPaymentsStatus(Payment payment) {
        if (LocalDateTime.now().equals(payment.getCreatedAt())) {
            payment.setStatus(Status.EFETUADO);
        } else if (LocalDateTime.now().isAfter(payment.getCreatedAt())) {
            payment.setStatus(Status.AGENDADO);
        }
    }
}
