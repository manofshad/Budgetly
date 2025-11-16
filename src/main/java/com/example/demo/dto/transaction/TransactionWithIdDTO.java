package com.example.demo.dto.transaction;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonPropertyOrder({ "id", "txn_date", "name", "amount", "merchant", "category", "ai_category"})
public class TransactionWithIdDTO extends TransactionSummaryDTO {
    private UUID id;
    private String ai_category;

    public TransactionWithIdDTO(LocalDate txn_date, String name, double amount, String merchant, String category, UUID id, String ai_category) {
        super(txn_date, name, amount, merchant, category);
        this.id = id;
        this.ai_category = ai_category;
    }
}
