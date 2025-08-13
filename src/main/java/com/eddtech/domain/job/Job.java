package com.eddtech.domain.job;

import com.eddtech.exceptions.ValidationException;
import com.eddtech.patterns.state.CreatedState;
import com.eddtech.patterns.state.JobState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Job {
    private final JobId id;
    private final String customerId;
    private final String equipmentDescription;

    private String assignedTechnicianId; // nullable until allocated
    private final List<RepairTask> tasks = new ArrayList<>();

    private JobState state;
    private JobStatus status;

    private Job(JobId id, String customerId, String equipmentDescription) {
        this.id = Objects.requireNonNull(id, "id");
        if (customerId == null || customerId.isBlank()) throw new ValidationException("customerId is required.");
        if (equipmentDescription == null || equipmentDescription.isBlank()) throw new ValidationException("equipmentDescription is required.");
        this.customerId = customerId;
        this.equipmentDescription = equipmentDescription;
        this.state = new CreatedState();
        this.status = JobStatus.JOB_CREATED;
    }

    public static Job create(String customerId, String equipmentDescription) {
        return new Job(JobId.newId(), customerId, equipmentDescription);
    }

    // Commands
    public void assignTechnician(String technicianId) {
        if (technicianId == null || technicianId.isBlank())
            throw new ValidationException("technicianId is required.");
        this.assignedTechnicianId = technicianId;
    }

    public void addTask(RepairTask task) {
        tasks.add(Objects.requireNonNull(task, "task"));
    }

    public void assess() { state.assess(this); }
    public void markReady() { state.markReady(this); }
    public void close() { state.close(this); }

    // State helpers for pattern classes
    public void transitionTo(JobState newState, JobStatus newStatus) {
        this.state = Objects.requireNonNull(newState, "newState");
        this.status = Objects.requireNonNull(newStatus, "newStatus");
    }

    // Queries
    public JobId getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getEquipmentDescription() { return equipmentDescription; }
    public String getAssignedTechnicianId() { return assignedTechnicianId; }
    public boolean hasAssignedTechnician() { return assignedTechnicianId != null && !assignedTechnicianId.isBlank(); }
    public boolean hasAtLeastOneTask() { return !tasks.isEmpty(); }
    public List<RepairTask> getTasks() { return Collections.unmodifiableList(tasks); }
    public JobStatus getStatus() { return status; }
    public String getStateName() { return state.name(); }
}
