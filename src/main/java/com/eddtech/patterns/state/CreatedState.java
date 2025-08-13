package com.eddtech.patterns.state;

import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobStatus;
import com.eddtech.exceptions.DomainRuleException;

public final class CreatedState implements JobState {

    @Override
    public String name() { return "Created"; }

    @Override
    public void assess(Job job) {
        if (!job.hasAssignedTechnician()) {
            throw new DomainRuleException("A technician must be assigned before assessment.");
        }
        if (!job.hasAtLeastOneTask()) {
            throw new DomainRuleException("At least one repair task must be recorded before assessment.");
        }
        job.transitionTo(new AssessedState(), JobStatus.JOB_ASSESSED);
    }

    @Override
    public void markReady(Job job) {
        throw new DomainRuleException("Job cannot be marked ready from Created state.");
    }

    @Override
    public void close(Job job) {
        throw new DomainRuleException("Job cannot be closed from Created state.");
    }
}
