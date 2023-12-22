package com.jjeanjacques.digibank.domain.port.output;

import com.jjeanjacques.digibank.adapter.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
}
