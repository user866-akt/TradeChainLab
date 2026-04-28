package com.tradechainlab.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderDto {

    @NotBlank(message = "Sell currency is required")
    private String sellCurrencyCode;

    @NotBlank(message = "Buy currency is required")
    private String buyCurrencyCode;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.000001", message = "Amount must be positive")
    private BigDecimal sellAmount;

    private BigDecimal rate;

    private String comment;
}