package com.jjeanjacques.digibank.domain.model;

import com.jjeanjacques.digibank.domain.enums.Status;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    private String id;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;
    private BigDecimal value;
    private String description;
    private PaymentRecurrence paymentRecurrence;
    private PaymentDestination paymentDestination;
    private Status status;
}
