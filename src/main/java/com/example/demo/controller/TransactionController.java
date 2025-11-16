package com.example.demo.controller;

import com.example.demo.dto.transaction.TransactionSummaryDTO;
import com.example.demo.dto.transaction.TransactionWithIdDTO;
import com.example.demo.entity.TransactionEntity;
import com.example.demo.entity.UserEntity;
import com.example.demo.model.AiCategory;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserContextService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/transaction")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserContextService userContextService;

    @PostMapping("/with-id")
    public List<TransactionWithIdDTO> addUuidToTransactions(@RequestBody List<TransactionSummaryDTO> transactions) {
        return transactions.stream()
                .map(txn -> new TransactionWithIdDTO(
                        txn.getTxn_date(),
                        txn.getName(),
                        txn.getAmount(),
                        txn.getMerchant(),
                        txn.getCategory(),
                        UUID.randomUUID(),
                        null
                ))
                .collect(Collectors.toList());
    }

    @PostMapping("/save")
    public String saveTransactions(@RequestBody List<TransactionWithIdDTO> transactions, Authentication authentication) {
        UserEntity user = userContextService.getCurrentUser(authentication);

        List<TransactionEntity> entities = transactions.stream().map(txn -> {
            TransactionEntity entity = new TransactionEntity();
            entity.setId(txn.getId());
            entity.setTxnDate(txn.getTxn_date());
            entity.setName(txn.getName());
            entity.setAmount(txn.getAmount());
            entity.setMerchant(txn.getMerchant());
            entity.setCategory(txn.getCategory());
            entity.setAi_category(txn.getAi_category());
            entity.setUser(user);
            return entity;
        }).toList();

        transactionRepository.saveAll(entities);
        return "Saved " + entities.size() + " transactions";
    }

    @PostMapping("/income")
    public Map<String, Object> getIncome(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "30") int days) {
        UUID userId = userContextService.getCurrentUserId(authentication);
        LocalDate fromDate = LocalDate.now().minusDays(days);

        BigDecimal income = transactionRepository.sumIncomeSince(userId, fromDate);
        if (income == null) {
            income = BigDecimal.ZERO;
        }

        return Map.of(
                "userId", userId,
                "fromDate", fromDate.toString(),
                "toDate", LocalDate.now().toString(),
                "income", income
        );
    }

    @PostMapping("/category-spending")
    public Map<String, BigDecimal> getCategorySpending(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "180") int days){
        UUID userId = userContextService.getCurrentUserId(authentication);
        LocalDate fromDate = LocalDate.now().minusDays(days);

        Map<String, BigDecimal> result = AiCategory.zeroedMap();

        List<Object[]> rows = transactionRepository.sumSpendingByCategorySince(userId, fromDate);
        for (Object[] row : rows) {
            String cat = (String) row[0];
            Number n = (Number) row[1];
            BigDecimal sum = (n instanceof BigDecimal)
                    ? (BigDecimal) n
                    : BigDecimal.valueOf(n.doubleValue());
            result.put(cat, sum);
        }

        return result;
    }

}
