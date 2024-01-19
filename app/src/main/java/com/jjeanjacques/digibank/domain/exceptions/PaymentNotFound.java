package com.jjeanjacques.digibank.domain.exceptions;

public class PaymentNotFound extends RuntimeException {
    public PaymentNotFound(String s) {
        super(s);
    }
}
