package com.jjeanjacques.digibank.adapter.input.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.jjeanjacques.digibank.domain.model.Payment;

public record SuccessResponse(PaymentResponse data) {
    public record PaymentResponse(String message, @JsonProperty("payment") Payment paymentDto) {
    }
}
