package com.eddtech.domain;

import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobStatus;
import com.eddtech.domain.job.RepairTask;
import com.eddtech.exceptions.DomainRuleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class JobStateTests {

    @Test
    void created_to_assessed_happy_path() {
        Job job = Job.create("cust-1", "iPhone 13");
        job.assignTechnician("tech-1");
        job.addTask(new RepairTask("Screen diagnosis", 0.5, new BigDecimal("0.00")));

        job.assess();

        assertEquals(JobStatus.JOB_ASSESSED, job.getStatus());
        assertEquals("Assessed", job.getStateName());
    }

    @Test
    void created_cannot_mark_ready_directly() {
        Job job = Job.create("cust-1", "Laptop");
        job.assignTechnician("tech-9");
        job.addTask(new RepairTask("Thermal cleaning", 1.0, new BigDecimal("10.00")));

        DomainRuleException ex = assertThrows(DomainRuleException.class, job::markReady);
        assertTrue(ex.getMessage().toLowerCase().contains("cannot be marked ready"));
        assertEquals(JobStatus.JOB_CREATED, job.getStatus()); // unchanged
        assertEquals("Created", job.getStateName());
    }
}
