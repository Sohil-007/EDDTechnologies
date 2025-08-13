package com.eddtech.repository;

import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobId;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryJobRepository implements Repository<Job, JobId> {
    private final Map<String, Job> store = new ConcurrentHashMap<>();

    @Override public Job save(Job entity) {
        store.put(entity.getId().value(), entity);
        return entity;
    }

    @Override public Optional<Job> findById(JobId id) {
        return Optional.ofNullable(store.get(id.value()));
    }

    @Override public List<Job> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override public void deleteById(JobId id) {
        store.remove(id.value());
    }
}
