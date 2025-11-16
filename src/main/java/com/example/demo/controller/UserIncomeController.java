package com.example.demo.controller;

import com.example.demo.dto.users.IncomeResponseDTO;
import com.example.demo.dto.users.SetIncomeRequestDTO;
import com.example.demo.entity.UserIncomeEntity;
import com.example.demo.repository.UserIncomeRepository;
import com.example.demo.service.UserContextService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/user-income")
public class UserIncomeController {

    private final UserIncomeRepository userIncomeRepository;
    private final UserContextService userContextService;

    public UserIncomeController(UserIncomeRepository userIncomeRepository, UserContextService userContextService) {
        this.userIncomeRepository = userIncomeRepository;
        this.userContextService = userContextService;
    }

    /**
     * Set or update the user's monthly salary
     * @param authentication The Spring Security authentication object
     * @param income The income request containing monthly salary
     * @return ResponseEntity with the created/updated income information
     */
    @PostMapping("/set-income")
    public ResponseEntity<IncomeResponseDTO> setIncome(
            Authentication authentication,
            @RequestBody double income) {
        
        UUID userId = userContextService.getCurrentUserId(authentication);
        
        // Get the current user entity to set the relationship
        var currentUser = userContextService.getCurrentUser(authentication);
        
        // Check if user already has income record
        Optional<UserIncomeEntity> existingIncome = userIncomeRepository.findByUserId(userId);
        
        UserIncomeEntity incomeEntity;
        if (existingIncome.isPresent()) {
            // Update existing income
            incomeEntity = existingIncome.get();
            incomeEntity.setMonthlySalary(income);
        } else {
            // Create new income record
            incomeEntity = new UserIncomeEntity();
            incomeEntity.setId(UUID.randomUUID());
            incomeEntity.setMonthlySalary(income);
            incomeEntity.setUser(currentUser); // Set the user relationship
        }
        
        UserIncomeEntity savedEntity = userIncomeRepository.save(incomeEntity);
        
        // Create response DTO
        IncomeResponseDTO response = new IncomeResponseDTO();
        response.setId(savedEntity.getId());
        response.setMonthlySalary(savedEntity.getMonthlySalary());
        response.setUserId(userId);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get the user's current income information
     * @param authentication The Spring Security authentication object
     * @return ResponseEntity with the user's income information or 404 if not found
     */
    @GetMapping("/get-income")
    public ResponseEntity<IncomeResponseDTO> getIncome(Authentication authentication) {
        UUID userId = userContextService.getCurrentUserId(authentication);
        
        Optional<UserIncomeEntity> incomeEntity = userIncomeRepository.findByUserId(userId);
        
        if (incomeEntity.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        UserIncomeEntity entity = incomeEntity.get();
        IncomeResponseDTO response = new IncomeResponseDTO();
        response.setId(entity.getId());
        response.setMonthlySalary(entity.getMonthlySalary());
        response.setUserId(userId);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Delete the user's income information
     * @param authentication The Spring Security authentication object
     * @return ResponseEntity with success status
     */
    @DeleteMapping("/delete-income")
    public ResponseEntity<Void> deleteIncome(Authentication authentication) {
        UUID userId = userContextService.getCurrentUserId(authentication);
        
        Optional<UserIncomeEntity> incomeEntity = userIncomeRepository.findByUserId(userId);
        
        if (incomeEntity.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        userIncomeRepository.delete(incomeEntity.get());
        return ResponseEntity.noContent().build();
    }
}
