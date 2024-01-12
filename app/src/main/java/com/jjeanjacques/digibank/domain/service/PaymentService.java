package com.jjeanjacques.digibank.domain.service;

import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.input.ListPaymentsToDatabase;
import com.jjeanjacques.digibank.domain.port.output.SavePaymentToDatabase;
import com.jjeanjacques.digibank.domain.service.validations.SchedulingService;
import com.jjeanjacques.digibank.domain.service.validations.StatusService;
import com.jjeanjacques.digibank.domain.service.validations.Validation;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
public class PaymentService {

    private SavePaymentToDatabase savePaymentToDatabase;
    private ListPaymentsToDatabase listPaymentsToDatabase;
    private List<Validation> validations = List.of(
            new StatusService(),
            new SchedulingService()
    );

    public PaymentService(SavePaymentToDatabase savePaymentToDatabase, ListPaymentsToDatabase listPaymentsToDatabase) {
        this.savePaymentToDatabase = savePaymentToDatabase;
        this.listPaymentsToDatabase = listPaymentsToDatabase;
    }


    public void processPayment(Payment payment) {
        validations.forEach(validation -> validation.execute(payment));
        savePaymentToDatabase.saveTransaction(payment);
    }

    public List<Payment> listPayments() {
        return listPaymentsToDatabase.listAll();
    }


}
