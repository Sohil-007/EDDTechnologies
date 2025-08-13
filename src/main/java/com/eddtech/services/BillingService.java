package com.eddtech.services;

import com.eddtech.domain.billing.CostStrategy;
import com.eddtech.domain.billing.Invoice;
import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobId;
import com.eddtech.domain.job.RepairTask;
import com.eddtech.exceptions.NotFoundException;
import com.eddtech.repository.InMemoryJobRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public final class BillingService {
    private final InMemoryJobRepository jobs;

    public BillingService(InMemoryJobRepository jobs) {
        this.jobs = Objects.requireNonNull(jobs, "jobs");
    }

    public Invoice generateInvoice(JobId jobId, BigDecimal laborRatePerHour, BigDecimal taxRate, CostStrategy strategy) {
        Job job = jobs.findById(jobId)
                .orElseThrow(() -> new NotFoundException("Job not found: " + jobId.value()));

        List<RepairTask> tasks = job.getTasks();

        BigDecimal laborSubtotal = tasks.stream()
                .map(t -> BigDecimal.valueOf(t.getLaborHours()).multiply(laborRatePerHour))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal partsSubtotal = tasks.stream()
                .map(RepairTask::getPartsCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        laborSubtotal = laborSubtotal.setScale(2, RoundingMode.HALF_UP);
        partsSubtotal = partsSubtotal.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = strategy.discount(laborSubtotal, partsSubtotal);
        BigDecimal taxableBase = laborSubtotal.add(partsSubtotal).subtract(discount);
        if (taxableBase.signum() < 0) taxableBase = BigDecimal.ZERO;

        BigDecimal tax = taxableBase.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = taxableBase.add(tax).setScale(2, RoundingMode.HALF_UP);

        return new Invoice(jobId, laborSubtotal, partsSubtotal, discount, tax, total);
    }
}
