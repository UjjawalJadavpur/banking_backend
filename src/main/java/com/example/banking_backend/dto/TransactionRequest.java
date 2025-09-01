package com.example.banking_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransactionRequest {

    @NotNull
    private Long accountId;

    @NotNull @Min(1)
    private BigDecimal amount;

    private String description;
}
