package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JewelryRecommendation {
    private String jewelryType;
    private Double goldWeight;
    private Double goldCost;
    private MakingCharges makingCharges;
    private Double totalCost;
    private String recommendation;
    private String aiSuggestion;
}
