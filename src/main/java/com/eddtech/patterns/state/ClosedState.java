package com.eddtech.patterns.state;

import com.eddtech.domain.job.Job;
import com.eddtech.exceptions.DomainRuleException;

public final class ClosedState implements JobState {

    @Override
    public String name() { return "Closed"; }

    @Override
    public void assess(Job job) {
        throw new DomainRuleException("Closed job cannot be assessed.");
    }

    @Override
    public void markReady(Job job) {
        throw new DomainRuleException("Closed job cannot be marked ready.");
    }

    @Override
    public void close(Job job) {
        // idempotent
        throw new DomainRuleException("Job is already closed.");
    }
}
