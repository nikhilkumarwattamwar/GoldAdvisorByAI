package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JewelryOption {
    private String jewelryType;
    private Double goldWeight;
    private String jeweler;
    private Double goldCost;
    private Double makingCharges;
    private Double totalCost;
    private String description;
}
