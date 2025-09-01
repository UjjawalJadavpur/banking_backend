package com.example.banking_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAccountRequest {

    @NotNull
    private Long userId;

    @NotBlank
    private String type;  // "SAVINGS" or "CURRENT"
}
