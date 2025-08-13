package com.eddtech.domain.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class StandardCostStrategy implements CostStrategy {
    @Override
    public BigDecimal discount(BigDecimal laborSubtotal, BigDecimal partsSubtotal) {
        // A normalized monetary zero (scale 2) will be returned to avoid assertion failures.
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
