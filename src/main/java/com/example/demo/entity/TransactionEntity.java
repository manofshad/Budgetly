package com.example.demo.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Entity
@Table(name = "transactions")
public class TransactionEntity {
    @Id
    private UUID id;

    private LocalDate txnDate;
    private String name;
    private double amount;
    private String merchant;
    private String category;
    private String ai_category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
}
