package com.jjeanjacques.digibank.infrastructure.config;

import com.jjeanjacques.digibank.domain.port.SavePaymentToDatabase;
import com.jjeanjacques.digibank.domain.service.PaymentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public PaymentService paymentService(SavePaymentToDatabase savePaymentToDatabase) {
        return new PaymentService(savePaymentToDatabase);
    }
}
