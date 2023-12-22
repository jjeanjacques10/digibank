package com.jjeanjacques.digibank.adapter.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jjeanjacques.digibank.adapter.input.rest.dto.PaymentDto;
import com.jjeanjacques.digibank.adapter.input.rest.dto.SuccessResponse;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.service.PaymentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.beans.ConstructorProperties;


@RestController
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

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
