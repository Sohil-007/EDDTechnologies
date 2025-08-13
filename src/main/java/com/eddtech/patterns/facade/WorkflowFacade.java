package com.eddtech.patterns.facade;

import com.eddtech.domain.billing.CostStrategy;
import com.eddtech.domain.billing.Invoice;
import com.eddtech.domain.job.JobId;
import com.eddtech.services.BillingService;
import com.eddtech.services.JobService;

import java.math.BigDecimal;
import java.util.Objects;

/** Simple facade that coordinates common multi-step repair workflows. */
public final class WorkflowFacade {
    private final JobService jobService;
    private final BillingService billingService;

    public WorkflowFacade(JobService jobService, BillingService billingService) {
        this.jobService = Objects.requireNonNull(jobService);
        this.billingService = Objects.requireNonNull(billingService);
    }

    /** Admin books a job for a customer and allocates it to a technician. */
    public JobId createAndAllocate(String customerId, String equipment, String technicianId) {
        JobId id = jobService.createJob(customerId, equipment);
        jobService.allocate(id, technicianId);
        return id;
    }

    /** After technician assessment, admin costs and (optionally) marks ready. */
    public Invoice costAndOptionallyMarkReady(JobId id,
                                              BigDecimal laborRate,
                                              BigDecimal taxRate,
                                              CostStrategy strategy,
                                              boolean markReady) {
        Invoice invoice = billingService.generateInvoice(id, laborRate, taxRate, strategy);
        if (markReady) {
            jobService.markReady(id); // Observer will notify the customer
        }
        return invoice;
    }
}
