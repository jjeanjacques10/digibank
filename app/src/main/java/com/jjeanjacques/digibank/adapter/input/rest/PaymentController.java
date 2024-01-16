package com.jjeanjacques.digibank.adapter.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jjeanjacques.digibank.adapter.input.rest.dto.PaymentDto;
import com.jjeanjacques.digibank.adapter.input.rest.dto.SuccessResponse;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.service.ListPaymentService;
import com.jjeanjacques.digibank.domain.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final ListPaymentService listPaymentService;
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
    public ResponseEntity<PaymentDto[]> getPayments() {
        var payment = objectMapper.convertValue(listPaymentService.listPayments(), PaymentDto[].class);
        return ResponseEntity.ok(payment);
    }
}
