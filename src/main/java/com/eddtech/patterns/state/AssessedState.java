package com.eddtech.patterns.state;

import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobStatus;
import com.eddtech.exceptions.DomainRuleException;

public final class AssessedState implements JobState {

    @Override
    public String name() { return "Assessed"; }

    @Override
    public void assess(Job job) {
        throw new DomainRuleException("Job is already assessed.");
    }

    @Override
    public void markReady(Job job) {
        job.transitionTo(new ReadyForCollectionState(), JobStatus.READY_FOR_COLLECTION);
    }

    @Override
    public void close(Job job) {
        throw new DomainRuleException("Job must be marked ready before closing.");
    }
}
