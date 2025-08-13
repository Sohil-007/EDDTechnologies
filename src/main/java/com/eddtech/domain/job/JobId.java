package com.eddtech.domain.job;

import java.util.Objects;
import java.util.UUID;

public final class JobId {
    private final String value;

    private JobId(String value) {
        this.value = value;
    }

    /** A new random JobId will be generated. */
    public static JobId newId() {
        return new JobId(UUID.randomUUID().toString());
    }

    /** A JobId will be created from an existing String value. */
    public static JobId from(String value) {
        return new JobId(Objects.requireNonNull(value, "value"));
    }

    public String value() { return value; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JobId)) return false;
        JobId jobId = (JobId) o;
        return Objects.equals(value, jobId.value);
    }

    @Override public int hashCode() { return Objects.hash(value); }

    @Override public String toString() { return value; }
}
