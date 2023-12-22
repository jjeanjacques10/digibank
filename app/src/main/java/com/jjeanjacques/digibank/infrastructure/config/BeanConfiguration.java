package com.jjeanjacques.digibank.infrastructure.config;

import com.jjeanjacques.digibank.domain.port.input.ListPaymentsToDatabase;
import com.jjeanjacques.digibank.domain.port.output.SavePaymentToDatabase;
import com.jjeanjacques.digibank.domain.service.PaymentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public PaymentService paymentService(SavePaymentToDatabase savePaymentToDatabase, ListPaymentsToDatabase listPaymentsToDatabase) {
        return new PaymentService(savePaymentToDatabase, listPaymentsToDatabase);
    }
}
