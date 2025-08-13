package com.eddtech.domain.job;

import java.math.BigDecimal;
import com.eddtech.exceptions.ValidationException;

public final class RepairTask {
    private final String description;
    private final double laborHours;
    private final BigDecimal partsCost;

    public RepairTask(String description, double laborHours, BigDecimal partsCost) {
        if (description == null || description.isBlank()) throw new ValidationException("Task description is required.");
        if (laborHours < 0) throw new ValidationException("Labor hours cannot be negative.");
        if (partsCost == null || partsCost.signum() < 0) throw new ValidationException("Parts cost cannot be negative.");
        this.description = description;
        this.laborHours = laborHours;
        this.partsCost = partsCost;
    }

    public String getDescription() { return description; }
    public double getLaborHours() { return laborHours; }
    public BigDecimal getPartsCost() { return partsCost; }
}
