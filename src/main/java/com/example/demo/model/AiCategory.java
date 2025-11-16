// src/main/java/com/example/demo/model/AiCategory.java
package com.example.demo.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

public enum AiCategory {
    Income,
    Housing,
    Transportation,
    Food_And_Groceries,
    Health_And_Wellness,
    Shopping_And_Personal_Care,
    Entertainment_And_Leisure,
    Travel,
    Debt_And_Loans,
    Education,
    Savings_And_Investments,
    Donations_And_Gifts,
    Miscellaneous,
    Transfer_And_Reimbursement;

    public static List<String> asStrings() {
        return List.of(
                "Income",
                "Housing",
                "Transportation",
                "Food & Groceries",
                "Health & Wellness",
                "Shopping & Personal Care",
                "Entertainment & Leisure",
                "Travel",
                "Debt & Loans",
                "Education",
                "Savings & Investments",
                "Donations & Gifts",
                "Miscellaneous",
                "Transfer & Reimbursement"
        );
    }

    public static Map<String, BigDecimal> zeroedMap() {
        Map<String, BigDecimal> m = new LinkedHashMap<>();
        for (String c : asStrings()) m.put(c, BigDecimal.ZERO);
        return m;
    }
}
