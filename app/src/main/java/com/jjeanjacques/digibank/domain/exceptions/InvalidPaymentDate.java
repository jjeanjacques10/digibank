package com.jjeanjacques.digibank.domain.exceptions;

public class InvalidPaymentDate extends RuntimeException {
    public InvalidPaymentDate(String s) {
        super(s);
    }
}
