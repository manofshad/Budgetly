package com.example.demo.dto.users;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class LoginResponseDTO {
    private UUID id;
    private String username;
    private String email;
    private String accessToken;
    private String refreshToken;
}
