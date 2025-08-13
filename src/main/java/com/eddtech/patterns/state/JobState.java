package com.eddtech.patterns.state;

import com.eddtech.domain.job.Job;

public interface JobState {
    String name();
    void assess(Job job);
    void markReady(Job job);
    void close(Job job);
}
