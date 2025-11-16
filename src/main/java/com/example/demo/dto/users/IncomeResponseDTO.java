package com.example.demo.dto.users;

import lombok.Data;

import java.util.UUID;

@Data
public class IncomeResponseDTO {
    private UUID id;
    private double monthlySalary;
    private UUID userId;
}
