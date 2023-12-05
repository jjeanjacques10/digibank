package com.jjeanjacques.digibank.rest.dto;

public record SuccessResponse(PaymentResponse data) {
    public record PaymentResponse(String message) {
    }
}
