package com.ayushbhagat.airbnb.entity;

import com.ayushbhagat.airbnb.entity.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Getter
@Setter
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String transactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Set<PaymentStatus> paymentStatuses;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

}
