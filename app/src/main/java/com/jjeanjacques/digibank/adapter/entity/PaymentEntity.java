package com.jjeanjacques.digibank.adapter.entity;

import com.jjeanjacques.digibank.domain.enums.Frequency;
import com.jjeanjacques.digibank.domain.enums.PixType;
import com.jjeanjacques.digibank.domain.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "payment")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEntity {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", columnDefinition = "VARCHAR(255)")
    private String id;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    private BigDecimal value;

    private String description;

    @Column(name = "recurrence_final_date")
    private LocalDateTime finalDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_frequency")
    private Frequency frequency;

    @Column(name = "destination_pix_key")
    private String pixKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "destination_type_pix_key")
    private PixType typePixKey;

    @Enumerated(EnumType.STRING)
    private Status status;
}
