package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentOption {
    private String optionType; // Physical Gold, Gold ETF, Sovereign Gold Bonds, Digital Gold
    private String description;
    private java.util.List<String> pros;
    private java.util.List<String> cons;
    private Double expectedReturns;
    private String liquidity;
}
