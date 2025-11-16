package com.goldadvisor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MakingCharges {
    private String jeweler; // PNG, Kalyan, Malabar
    private Double chargesPerGram;
    private Double totalMakingCharges;
    private String chargeType; // Per gram, Percentage, Fixed
}
