package com.eddtech.services;

import com.eddtech.domain.supplier.Supplier;
import com.eddtech.exceptions.NotFoundException;
import com.eddtech.exceptions.ValidationException;
import com.eddtech.repository.InMemorySupplierRepository;

import java.util.List;
import java.util.Objects;

public final class SupplierService {
    private final InMemorySupplierRepository repo;

    public SupplierService(InMemorySupplierRepository repo) {
        this.repo = Objects.requireNonNull(repo);
    }

    public Supplier addSupplier(String name, String location) {
        if (name == null || name.isBlank()) throw new ValidationException("Supplier name required");
        if (location == null || location.isBlank()) throw new ValidationException("Supplier location required");
        Supplier s = new Supplier(name, location);
        repo.save(s);
        return s;
    }

    public void removeSupplier(String id) {
        if (repo.findById(id).isEmpty()) throw new NotFoundException("Supplier not found: " + id);
        repo.deleteById(id);
    }

    public List<Supplier> listSuppliers() {
        return repo.findAll();
    }
}
