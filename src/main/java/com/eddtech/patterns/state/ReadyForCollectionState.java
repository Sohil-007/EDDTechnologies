package com.eddtech.patterns.state;

import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobStatus;

public final class ReadyForCollectionState implements JobState {

    @Override
    public String name() { return "ReadyForCollection"; }

    @Override
    public void assess(Job job) {
        // no-op with a rule; assessment has already happened, so this is not allowed
        throw new com.eddtech.exceptions.DomainRuleException("Job cannot be reassessed once ready for collection.");
    }

    @Override
    public void markReady(Job job) {
        // idempotent rule could be enforced; for simplicity, reject
        throw new com.eddtech.exceptions.DomainRuleException("Job is already ready for collection.");
    }

    @Override
    public void close(Job job) {
        job.transitionTo(new ClosedState(), JobStatus.CLOSED);
    }
}
