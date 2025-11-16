package com.example.demo.dto.transaction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionSummaryDTO {
    private LocalDate txn_date;
    private String name;
    private double amount;
    private String merchant;
    private String category;
}
