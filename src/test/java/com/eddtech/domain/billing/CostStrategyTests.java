package com.eddtech.domain.billing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CostStrategyTests {

    @Test
    void standard_has_zero_discount() {
        CostStrategy s = new StandardCostStrategy();
        BigDecimal d = s.discount(new BigDecimal("100.00"), new BigDecimal("50.00"));
        assertEquals(new BigDecimal("0.00"), d);
    }

    @Test
    void voucher_applies_percentage() {
        CostStrategy s = new VoucherDiscountStrategy(new BigDecimal("0.10")); // 10%
        BigDecimal d = s.discount(new BigDecimal("100.00"), new BigDecimal("50.00"));
        assertEquals(new BigDecimal("15.00"), d);
    }
}
