package com.tradechainlab.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositRequestDto {

    @NotBlank(message = "Currency is required")
    private String currencyCode;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.000001", message = "Amount must be at least 0.000001")
    private BigDecimal amount;
}