package com.jjeanjacques.digibank.rest;

import com.jjeanjacques.digibank.rest.dto.PaymentDto;
import com.jjeanjacques.digibank.rest.dto.SuccessResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/payment")
public class PaymentController {

    @PostMapping
    public ResponseEntity<SuccessResponse> create(@RequestBody @Valid PaymentDto request) {
        var payments = "list of payments ".concat(request.description());
        return ResponseEntity.created(null).body(new SuccessResponse(new SuccessResponse.PaymentResponse(payments)));
    }
}
