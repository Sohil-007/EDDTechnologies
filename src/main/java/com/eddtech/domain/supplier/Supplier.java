package com.eddtech.domain.supplier;

import java.util.Objects;
import java.util.UUID;

public final class Supplier {
    private final String id;
    private final String name;
    private final String location;

    public Supplier(String name, String location) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");
        if (location == null || location.isBlank()) throw new IllegalArgumentException("location is required");
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.location = location;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }

    @Override public String toString() { return name + " (" + location + ")"; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Supplier)) return false;
        Supplier supplier = (Supplier) o;
        return Objects.equals(id, supplier.id);
    }

    @Override public int hashCode() { return Objects.hash(id); }
}
