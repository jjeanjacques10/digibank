package com.jjeanjacques.digibank.adapter.input.rest.dto;

public record SuccessResponse(PaymentResponse data) {
    public record PaymentResponse(String message) {
    }
}
