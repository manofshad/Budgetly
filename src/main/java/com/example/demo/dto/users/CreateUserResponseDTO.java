package com.example.demo.dto.users;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class CreateUserResponseDTO {
    private UUID id;
    private String name;
    private String email;
}
