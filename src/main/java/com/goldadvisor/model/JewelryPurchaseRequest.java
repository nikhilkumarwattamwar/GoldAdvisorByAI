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
public class JewelryPurchaseRequest {
    @NotNull(message = "Jewelry type is required")
    private String jewelryType; // Ring, Necklace, Bracelet, Earrings, etc.

    @Positive(message = "Weight must be positive")
    private Double estimatedWeightGrams;

    private String purity; // 24K, 22K, 18K
    private String designComplexity; // Simple, Medium, Complex
}
