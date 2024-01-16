package com.jjeanjacques.digibank.domain.service;

import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.output.SavePaymentToDatabase;
import com.jjeanjacques.digibank.domain.service.validations.SchedulingService;
import com.jjeanjacques.digibank.domain.service.validations.StatusService;
import com.jjeanjacques.digibank.domain.service.validations.Validation;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
public class PaymentService {

    private SavePaymentToDatabase savePaymentToDatabase;
    private List<Validation> validations = List.of(
            new StatusService(),
            new SchedulingService()
    );

    public PaymentService(SavePaymentToDatabase savePaymentToDatabase) {
        this.savePaymentToDatabase = savePaymentToDatabase;
    }


    public void processPayment(Payment payment) {
        validations.forEach(validation -> validation.execute(payment));
        savePaymentToDatabase.saveTransaction(payment);
    }

}
