package com.jjeanjacques.digibank.adapter.output.mysql;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jjeanjacques.digibank.adapter.entity.PaymentEntity;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.output.PaymentRepository;
import com.jjeanjacques.digibank.domain.port.output.SavePaymentToDatabase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MySQLOutput implements SavePaymentToDatabase {

    private final PaymentRepository paymentRepository;

    @Override
    public void saveTransaction(Payment payment) {
        log.info("Save Transaction {}", payment);
        var paymentEntity = convert(payment);
        paymentRepository.save(paymentEntity);
    }

    private PaymentEntity convert(Payment payment) {
        return PaymentEntity.builder()
                .createdAt(payment.getCreatedAt())
                .processedAt(payment.getProcessedAt())
                .value(payment.getValue())
                .description(payment.getDescription())
                .finalDate(payment.getPaymentRecurrence().finalDate())
                .frequency(payment.getPaymentRecurrence().frequency())
                .pixKey(payment.getPaymentDestination().pixKey())
                .status(payment.getStatus())
                .build();
    }

}
