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
public class InvestmentAdviceRequest {
    @NotNull(message = "Investment amount is required")
    @Positive(message = "Amount must be positive")
    private Double investmentAmount;

    private String investmentHorizon; // Short-term, Medium-term, Long-term
    private String riskTolerance; // Low, Medium, High
    private String purpose; // Wealth preservation, Growth, Emergency fund
}
