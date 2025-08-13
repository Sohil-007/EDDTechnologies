package com.eddtech.services;

import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobId;
import com.eddtech.domain.job.JobStatus;
import com.eddtech.domain.job.RepairTask;
import com.eddtech.patterns.observer.EventPublisher;
import com.eddtech.repository.InMemoryJobRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class JobServiceTests {

    @Test
    void end_to_end_job_flow() {
        EventPublisher publisher = new EventPublisher();
        JobService svc = new JobService(new InMemoryJobRepository(), publisher);
        JobId id = svc.createJob("cust-1", "iPad 9th Gen");
        svc.allocate(id, "tech-7");
        svc.addTask(id, new RepairTask("Battery diagnosis", 0.5, new BigDecimal("0.00")));
        svc.assess(id);
        svc.markReady(id);
        svc.close(id);

        Job job = svc.get(id);
        assertEquals(JobStatus.CLOSED, job.getStatus());
        assertEquals("Closed", job.getStateName());
        assertEquals("tech-7", job.getAssignedTechnicianId());
    }
}
