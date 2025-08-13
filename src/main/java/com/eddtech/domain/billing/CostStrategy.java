package com.eddtech.domain.billing;

import java.math.BigDecimal;

/** Strategy that computes a discount over the subtotal (labor + parts). */
public interface CostStrategy {
    /**
     * @param laborSubtotal pre-tax labor subtotal
     * @param partsSubtotal pre-tax parts subtotal
     * @return discount amount (non-negative)
     */
    BigDecimal discount(BigDecimal laborSubtotal, BigDecimal partsSubtotal);
}
