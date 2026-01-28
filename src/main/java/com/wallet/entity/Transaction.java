package com.wallet.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = "idempotencyKey")
})
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long fromWallet;
    private Long toWallet;

    private Double amount;

    private String type;
    private String status;

    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    private LocalDateTime createdAt = LocalDateTime.now();
}
