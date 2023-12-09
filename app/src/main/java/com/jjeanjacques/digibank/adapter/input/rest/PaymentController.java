package com.jjeanjacques.digibank.adapter.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jjeanjacques.digibank.adapter.input.rest.dto.PaymentDto;
import com.jjeanjacques.digibank.adapter.input.rest.dto.SuccessResponse;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.beans.ConstructorProperties;


@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;


    private PaymentController(PaymentService paymentService, ObjectMapper objectMapper) {
        this.paymentService = paymentService;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    public ResponseEntity<SuccessResponse> create(@RequestBody @Valid PaymentDto request) {
        var payment = objectMapper.convertValue(request, Payment.class);

        paymentService.processPayment(payment);

        return ResponseEntity.created(null).body(new SuccessResponse(new SuccessResponse.PaymentResponse(
                "Item processed"
        )));
    }

    @GetMapping
    public ResponseEntity getPayments() {
        var payment = objectMapper.convertValue(paymentService.listPayments(), PaymentDto[].class);
        return ResponseEntity.ok(payment);
    }
}
