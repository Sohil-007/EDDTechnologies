package com.eddtech.services;

import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobId;
import com.eddtech.domain.job.RepairTask;
import com.eddtech.exceptions.NotFoundException;
import com.eddtech.patterns.observer.EventPublisher;
import com.eddtech.patterns.observer.EventType;
import com.eddtech.repository.InMemoryJobRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class JobService {
    private final InMemoryJobRepository jobs;
    private final EventPublisher publisher;

    public JobService(InMemoryJobRepository jobs, EventPublisher publisher) {
        this.jobs = Objects.requireNonNull(jobs, "jobs");
        this.publisher = Objects.requireNonNull(publisher, "publisher");
    }

    public JobId createJob(String customerId, String equipmentDescription) {
        Job job = Job.create(customerId, equipmentDescription);
        jobs.save(job);
        return job.getId();
    }

    public void allocate(JobId jobId, String technicianId) {
        Job job = get(jobId);
        job.assignTechnician(technicianId);
        jobs.save(job);
    }

    public void addTask(JobId jobId, RepairTask task) {
        Job job = get(jobId);
        job.addTask(task);
        jobs.save(job);
    }

    public void assess(JobId jobId) {
        Job job = get(jobId);
        job.assess();
        jobs.save(job);
    }

    public void markReady(JobId jobId) {
        Job job = get(jobId);
        job.markReady();
        jobs.save(job);
        Map<String, String> payload = new HashMap<>();
        payload.put("jobId", job.getId().value());
        payload.put("customerId", job.getCustomerId());
        publisher.publish(EventType.JOB_READY, payload);
    }

    public void close(JobId jobId) {
        Job job = get(jobId);
        job.close();
        jobs.save(job);
    }

    public Job get(JobId jobId) {
        return jobs.findById(jobId).orElseThrow(() ->
                new NotFoundException("Job not found: " + jobId.value()));
    }
}
