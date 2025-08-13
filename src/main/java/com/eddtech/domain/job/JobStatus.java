package com.eddtech.domain.job;

public enum JobStatus {
    JOB_CREATED("Job Created"),
    JOB_ASSESSED("Job Assessed"),
    READY_FOR_COLLECTION("Ready For Collection"),
    CLOSED("Closed");

    private final String label;

    JobStatus(String label) { this.label = label; }

    public String label() { return label; }
}
