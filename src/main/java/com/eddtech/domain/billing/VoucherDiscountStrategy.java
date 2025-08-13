package com.eddtech.domain.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class VoucherDiscountStrategy implements CostStrategy {
    private final BigDecimal percent; // e.g., 0.10 = 10%

    public VoucherDiscountStrategy(BigDecimal percent) {
        if (percent == null || percent.compareTo(BigDecimal.ZERO) < 0 || percent.compareTo(new BigDecimal("1.00")) > 0) {
            throw new IllegalArgumentException("percent must be between 0 and 1");
        }
        this.percent = percent;
    }

    @Override
    public BigDecimal discount(BigDecimal laborSubtotal, BigDecimal partsSubtotal) {
        BigDecimal base = laborSubtotal.add(partsSubtotal);
        return base.multiply(percent).setScale(2, RoundingMode.HALF_UP);
    }
}
