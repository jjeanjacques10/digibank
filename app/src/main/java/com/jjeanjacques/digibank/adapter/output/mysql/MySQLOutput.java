package com.jjeanjacques.digibank.adapter.output.mysql;

import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.port.output.DeletePaymentToDatabase;
import com.jjeanjacques.digibank.adapter.repository.PaymentRepository;
import com.jjeanjacques.digibank.domain.port.output.SavePaymentToDatabase;
import com.jjeanjacques.digibank.infrastructure.utils.ConvertPayment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MySQLOutput implements SavePaymentToDatabase, DeletePaymentToDatabase {

    private final PaymentRepository paymentRepository;

    @Override
    public Payment saveTransaction(Payment payment) {
        log.info("Save Transaction {}", payment);
        var paymentEntity = ConvertPayment.convertToPaymentEntity(payment);
        var paymentProcessed = paymentRepository.save(paymentEntity);
        return ConvertPayment.convertToPayment(paymentProcessed);
    }

    @Override
    public void deleteTransaction(Payment payment) {
        paymentRepository.deleteById(payment.getId());
    }

}
