package com.example.demo.dto.transaction;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class TransactionPromptDTO {
    private String id;
    private LocalDate txn_date;
    private String name;
    private double amount;
    private String merchant;
    private String category;
}
