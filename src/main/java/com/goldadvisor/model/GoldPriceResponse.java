package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoldPriceResponse {
    private Double currentRatePerGram;
    private String purity;
    private Double weightInGrams;
    private Double totalPrice;
    private String currency;
    private String lastUpdated;
    private String aiAnalysis;
}
