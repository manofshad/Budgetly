package com.example.demo.service;

import com.example.demo.entity.UserEntity;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserContextService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public UserContextService(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    /**
     * Get the current authenticated user's ID from the JWT token
     * @param authentication The Spring Security authentication object
     * @return The user's UUID
     * @throws IllegalArgumentException if user is not found or token is invalid
     */
    public UUID getCurrentUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException("User not authenticated");
        }

        // Extract user ID from JWT token
        // The authentication name is the email, but we need to get the user ID from the token
        // We'll need to extract it from the JWT claims
        String email = authentication.getName();
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return user.getId();
    }

    /**
     * Get the current authenticated user entity
     * @param authentication The Spring Security authentication object
     * @return The UserEntity for the current user
     * @throws IllegalArgumentException if user is not found
     */
    public UserEntity getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException("User not authenticated");
        }

        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    /**
     * Get the current authenticated user's email
     * @param authentication The Spring Security authentication object
     * @return The user's email
     * @throws IllegalArgumentException if user is not authenticated
     */
    public String getCurrentUserEmail(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException("User not authenticated");
        }

        return authentication.getName();
    }
}
