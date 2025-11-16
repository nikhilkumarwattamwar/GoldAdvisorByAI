package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// ============= REQUEST MODELS =============

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoldPriceRequest {
    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    private Double weightInGrams;

    private String purity; // 24K, 22K, 18K, etc.
}


// ============= RESPONSE MODELS =============

// ============= GOLD RATE MODEL =============

