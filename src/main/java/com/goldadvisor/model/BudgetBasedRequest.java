package com.goldadvisor.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetBasedRequest {
    @NotNull(message = "Budget is required")
    @Positive(message = "Budget must be positive")
    private Double budgetAmount;
    private String currency; // INR, USD, etc.
    private String preferredJewelryType; // Optional
    private String purity; // 24K, 22K, 18K
}