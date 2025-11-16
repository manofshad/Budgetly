package com.example.demo.repository;


import com.example.demo.entity.TransactionEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID> {

    @Query("SELECT t FROM TransactionEntity t " +
            "WHERE t.user.id = :userId AND t.ai_category IS NULL " +
            "ORDER BY t.txnDate ASC")
    List<TransactionEntity> findUntaggedByUserId(UUID userId, Pageable pageable);

    @Query("SELECT t FROM TransactionEntity t " +
            "WHERE t.user.id = :userId AND t.ai_category IS NOT NULL " +
            "ORDER BY t.txnDate ASC")
    List<TransactionEntity> findTaggedByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(t.amount), 0) " +
            "FROM TransactionEntity t " +
            "WHERE t.user.id = :userId AND t.ai_category = 'Income'")
    BigDecimal sumIncomeByUserId(@Param("userId") UUID userId);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM TransactionEntity t
            WHERE t.user.id = :userId
              AND t.ai_category = 'Income'
              AND t.txnDate >= :fromDate
            """)
    BigDecimal sumIncomeSince(@Param("userId") UUID userId,
                                   @Param("fromDate") LocalDate fromDate);

    @Query("""
       SELECT t.ai_category,
              COALESCE(SUM(CASE
                    WHEN t.amount < 0 THEN -t.amount
                    ELSE t.amount
              END), 0)
       FROM TransactionEntity t
       WHERE t.user.id = :userId
         AND t.txnDate >= :fromDate
         AND t.ai_category IS NOT NULL
         AND t.ai_category <> 'Income'
         AND t.ai_category <> 'Transfer & Reimbursement'
       GROUP BY t.ai_category
       """)
    List<Object[]> sumSpendingByCategorySince(@Param("userId") UUID userId,
                                              @Param("fromDate") java.time.LocalDate fromDate);

    @Modifying
    @Query("UPDATE TransactionEntity t SET t.ai_category = :aiCategory WHERE t.id = :transactionId")
    void updateAiCategory(@Param("transactionId") UUID transactionId,
                          @Param("aiCategory") String aiCategory);
}