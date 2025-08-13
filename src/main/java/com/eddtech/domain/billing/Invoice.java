package com.eddtech.domain.billing;

import com.eddtech.domain.job.JobId;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Invoice {
    private final JobId jobId;
    private final BigDecimal laborSubtotal;
    private final BigDecimal partsSubtotal;
    private final BigDecimal discount;
    private final BigDecimal tax;   // tax over (labor+parts-discount)
    private final BigDecimal total; // grand total

    public Invoice(JobId jobId,
                   BigDecimal laborSubtotal,
                   BigDecimal partsSubtotal,
                   BigDecimal discount,
                   BigDecimal tax,
                   BigDecimal total) {
        this.jobId = Objects.requireNonNull(jobId, "jobId");
        this.laborSubtotal = laborSubtotal.setScale(2, RoundingMode.HALF_UP);
        this.partsSubtotal = partsSubtotal.setScale(2, RoundingMode.HALF_UP);
        this.discount = discount.setScale(2, RoundingMode.HALF_UP);
        this.tax = tax.setScale(2, RoundingMode.HALF_UP);
        this.total = total.setScale(2, RoundingMode.HALF_UP);
    }

    public JobId getJobId() { return jobId; }
    public BigDecimal getLaborSubtotal() { return laborSubtotal; }
    public BigDecimal getPartsSubtotal() { return partsSubtotal; }
    public BigDecimal getDiscount() { return discount; }
    public BigDecimal getTax() { return tax; }
    public BigDecimal getTotal() { return total; }
}
