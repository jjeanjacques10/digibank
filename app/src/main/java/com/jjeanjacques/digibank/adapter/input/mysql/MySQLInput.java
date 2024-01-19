package com.jjeanjacques.digibank.adapter.input.mysql;

import com.jjeanjacques.digibank.domain.exceptions.PaymentNotFound;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.input.ListPaymentsToDatabase;
import com.jjeanjacques.digibank.adapter.repository.PaymentRepository;
import com.jjeanjacques.digibank.infrastructure.utils.ConvertPayment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MySQLInput implements ListPaymentsToDatabase {

    private final PaymentRepository paymentRepository;

    @Override
    public List<Payment> listAll() {
        var payments = paymentRepository.findAll();
        return payments.stream().map(ConvertPayment::convertToPayment).toList();
    }

    @Override
    public Payment findById(String id) {
        var paymentEntity = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFound("payment not found using id " + id));
        return ConvertPayment.convertToPayment(paymentEntity);
    }

}
