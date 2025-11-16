package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetBasedRecommendation {
    private Double availableBudget;
    private Double currentGoldRate;
    private Double maxGoldWeight;
    private java.util.List<JewelryOption> recommendedOptions;
    private String aiAdvice;
}
