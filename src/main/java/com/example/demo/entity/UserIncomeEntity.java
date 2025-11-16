package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Data
@Entity
@Table(
        name = "user_income",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "user_id")
        }
)
public class UserIncomeEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private double monthlySalary;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserEntity user;
}
