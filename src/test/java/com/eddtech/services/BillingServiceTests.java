package com.eddtech.services;

import com.eddtech.domain.billing.Invoice;
import com.eddtech.domain.billing.StandardCostStrategy;
import com.eddtech.domain.billing.VoucherDiscountStrategy;
import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobId;
import com.eddtech.domain.job.RepairTask;
import com.eddtech.repository.InMemoryJobRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BillingServiceTests {

    @Test
    void generates_invoice_with_tax_and_no_discount() {
        InMemoryJobRepository repo = new InMemoryJobRepository();
        Job job = Job.create("cust-1", "iPhone 12");
        job.assignTechnician("tech-1");
        job.addTask(new RepairTask("Diag", 1.0, new BigDecimal("0.00")));
        job.addTask(new RepairTask("Battery", 0.5, new BigDecimal("40.00")));
        repo.save(job);

        BillingService svc = new BillingService(repo);
        Invoice inv = svc.generateInvoice(job.getId(), new BigDecimal("50.00"), new BigDecimal("0.10"), new StandardCostStrategy());

        assertEquals(job.getId(), inv.getJobId());
        // labor = 1.5 * 50 = 75.00; parts = 40.00; subtotal = 115.00
        // discount = 0; tax = 11.50; total = 126.50
        assertEquals(new BigDecimal("75.00"), inv.getLaborSubtotal());
        assertEquals(new BigDecimal("40.00"), inv.getPartsSubtotal());
        assertEquals(new BigDecimal("0.00"), inv.getDiscount());
        assertEquals(new BigDecimal("11.50"), inv.getTax());
        assertEquals(new BigDecimal("126.50"), inv.getTotal());
    }

    @Test
    void generates_invoice_with_voucher_discount() {
        InMemoryJobRepository repo = new InMemoryJobRepository();
        Job job = Job.create("cust-2", "Laptop");
        job.assignTechnician("tech-9");
        job.addTask(new RepairTask("Fan replace", 1.0, new BigDecimal("20.00")));
        repo.save(job);

        BillingService svc = new BillingService(repo);
        // labor = 1 * 60 = 60; parts = 20; subtotal = 80; discount 10% = 8; tax 5% on 72 = 3.60; total 75.60
        Invoice inv = svc.generateInvoice(job.getId(),
                new BigDecimal("60.00"),
                new BigDecimal("0.05"),
                new VoucherDiscountStrategy(new BigDecimal("0.10")));

        assertEquals(new BigDecimal("60.00"), inv.getLaborSubtotal());
        assertEquals(new BigDecimal("20.00"), inv.getPartsSubtotal());
        assertEquals(new BigDecimal("8.00"), inv.getDiscount());
        assertEquals(new BigDecimal("3.60"), inv.getTax());
        assertEquals(new BigDecimal("75.60"), inv.getTotal());
    }
}
