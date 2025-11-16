package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentAdviceResponse {
    private Double investmentAmount;
    private String currentMarketAnalysis;
    private java.util.List<InvestmentOption> investmentOptions;
    private String recommendation;
    private String riskAnalysis;
    private String aiAdvice;
}
