package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoldRate {
    private Double rate24K;
    private Double rate22K;
    private Double rate18K;
    private String currency;
    private String lastUpdated;
    private String source;
}
