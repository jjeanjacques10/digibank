package com.jjeanjacques.digibank.adapter.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jjeanjacques.digibank.adapter.input.rest.dto.PaymentDto;
import com.jjeanjacques.digibank.adapter.input.rest.dto.SuccessResponse;
import com.jjeanjacques.digibank.domain.model.Payment;
import com.jjeanjacques.digibank.domain.service.ListPaymentService;
import com.jjeanjacques.digibank.domain.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;


@Slf4j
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

        var paymentProcessed = paymentService.processPayment(payment);

        String newResourceUri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(paymentProcessed.getId())
                .toUriString();

        return ResponseEntity.created(URI.create(newResourceUri)).body(new SuccessResponse(new SuccessResponse.PaymentResponse(
                "Item processed", paymentProcessed
        )));
    }

    @GetMapping
    public ResponseEntity<PaymentDto[]> getPayments() {
        log.info("list all payments");
        var payment = objectMapper.convertValue(listPaymentService.listPayments(), PaymentDto[].class);
        return ResponseEntity.ok(payment);
    }

    @GetMapping(value = "/{paymentId}")
    public ResponseEntity<PaymentDto> getPaymentById(@PathVariable String paymentId) {
        log.info("find payment by id " + paymentId);
        var payment = objectMapper.convertValue(listPaymentService.findById(paymentId), PaymentDto.class);
        return ResponseEntity.ok(payment);
    }

    @DeleteMapping(value = "/{paymentId}")
    public ResponseEntity<Void> deletePayment(@PathVariable String paymentId) {
        log.info("deleting id " + paymentId);
        paymentService.deletePayment(paymentId);
        return ResponseEntity.noContent().build();
    }
}
