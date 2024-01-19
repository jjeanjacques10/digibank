package com.jjeanjacques.digibank.adapter.repository;

import com.jjeanjacques.digibank.adapter.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, String> {
}
