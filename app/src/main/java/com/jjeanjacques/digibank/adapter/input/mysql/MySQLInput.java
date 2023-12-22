package com.jjeanjacques.digibank.adapter.input.mysql;

import com.jjeanjacques.digibank.adapter.entity.PaymentEntity;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.model.PaymentDestination;
import com.jjeanjacques.digibank.domain.model.PaymentRecurrence;
import com.jjeanjacques.digibank.domain.port.input.ListPaymentsToDatabase;
import com.jjeanjacques.digibank.domain.port.output.PaymentRepository;
import com.jjeanjacques.digibank.domain.port.output.SavePaymentToDatabase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MySQLInput implements ListPaymentsToDatabase {

    private final PaymentRepository paymentRepository;

    @Override
    public List<Payment> listAll() {
        var payments = paymentRepository.findAll();
        return payments.stream().map(this::convertAll).toList();
    }

    private Payment convertAll(PaymentEntity entity) {
        return new Payment(
                entity.getId().toString(),
                entity.getCreatedAt(),
                entity.getProcessedAt(),
                entity.getValue(),
                entity.getDescription(),
                new PaymentRecurrence(
                        entity.getFinalDate(),
                        entity.getFrequency()
                ),
                new PaymentDestination(
                        entity.getPixKey(),
                        entity.getTypePixKey()
                ),
                entity.getStatus()
        );
    }
}
