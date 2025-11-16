package com.example.demo.controller;

import com.example.demo.dto.users.LoginRequestDTO;
import com.example.demo.dto.users.LoginResponseDTO;
import com.example.demo.entity.UserEntity;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO req) {
        UserEntity user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid credentials"));

        boolean credentialsValid = passwordEncoder.matches(req.getPassword(), user.getPasswordHash());
        if (!credentialsValid) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid credentials");
        }

        String access = jwtService.generateAccessToken(user.getId(), user.getEmail(), java.util.Map.of("username", user.getUsername()));
        String refresh = jwtService.generateRefreshToken(user.getId(), user.getEmail());
        return new LoginResponseDTO(user.getId(), user.getUsername(), user.getEmail(), access, refresh);
    }
}
