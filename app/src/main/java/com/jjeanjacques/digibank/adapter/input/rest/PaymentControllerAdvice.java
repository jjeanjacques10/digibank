package com.jjeanjacques.digibank.adapter.input.rest;

import com.jjeanjacques.digibank.domain.exceptions.InvalidPaymentDate;
import com.jjeanjacques.digibank.domain.exceptions.InvalidPixTypeEvp;
import com.jjeanjacques.digibank.domain.exceptions.InvalidScheduling;
import com.jjeanjacques.digibank.domain.exceptions.PaymentNotFound;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class PaymentControllerAdvice {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, List<String>>> invalidFields(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> errors = new ArrayList<>();

        ex.getAllErrors().forEach(err -> errors.add(err.getDefaultMessage()));

        Map<String, List<String>> result = new HashMap<>();
        result.put("errors", errors);

        log.error(errors.toString());

        return new ResponseEntity<>(result, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler({InvalidPaymentDate.class, InvalidScheduling.class, InvalidPixTypeEvp.class})
    public ResponseEntity<Map<String, List<String>>> invalidRequest(RuntimeException ex, HttpServletRequest request) {
        List<String> errors = List.of(ex.getMessage());

        Map<String, List<String>> result = new HashMap<>();
        result.put("errors", errors);

        log.error(ex.getMessage());

        return new ResponseEntity<>(result, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler({PaymentNotFound.class})
    public ResponseEntity<Map<String, List<String>>> notFoundPayment(RuntimeException ex, HttpServletRequest request) {
        List<String> errors = List.of(ex.getMessage());

        Map<String, List<String>> result = new HashMap<>();
        result.put("errors", errors);

        log.error(ex.getMessage());

        return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, List<String>>> handleDefaultException(Exception ex, HttpServletRequest request) {
        List<String> errors = List.of("An unexpected error occurred");

        Map<String, List<String>> result = new HashMap<>();
        result.put("errors", errors);

        log.error("Unexpected error occurred", ex);

        return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
