package com.example.demo.repository;

import com.example.demo.entity.UserIncomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserIncomeRepository extends JpaRepository<UserIncomeEntity, UUID> {
    Optional<UserIncomeEntity> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
}
