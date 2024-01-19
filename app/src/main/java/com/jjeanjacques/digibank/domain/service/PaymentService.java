package com.jjeanjacques.digibank.domain.service;

import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.input.ListPaymentsToDatabase;
import com.jjeanjacques.digibank.domain.port.output.DeletePaymentToDatabase;
import com.jjeanjacques.digibank.domain.port.output.SavePaymentToDatabase;
import com.jjeanjacques.digibank.domain.service.validations.PixService;
import com.jjeanjacques.digibank.domain.service.validations.SchedulingService;
import com.jjeanjacques.digibank.domain.service.validations.StatusService;
import com.jjeanjacques.digibank.domain.service.validations.Validation;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
public class PaymentService {

    private SavePaymentToDatabase savePaymentToDatabase;
    private DeletePaymentToDatabase deletePaymentToDatabase;
    private ListPaymentsToDatabase listPaymentsToDatabase;


    private List<Validation> validations = List.of(
            new PixService(),
            new StatusService(),
            new SchedulingService()
    );

    public PaymentService(SavePaymentToDatabase savePaymentToDatabase, DeletePaymentToDatabase deletePaymentToDatabase, ListPaymentsToDatabase listPaymentsToDatabase) {
        this.savePaymentToDatabase = savePaymentToDatabase;
        this.deletePaymentToDatabase = deletePaymentToDatabase;
        this.listPaymentsToDatabase = listPaymentsToDatabase;
    }

    public Payment processPayment(Payment payment) {
        validations.forEach(validation -> validation.execute(payment));
        return savePaymentToDatabase.saveTransaction(payment);
    }

    public void deletePayment(String paymentId) {
        var payment = listPaymentsToDatabase.findById(paymentId);
        deletePaymentToDatabase.deleteTransaction(payment);
    }

}
