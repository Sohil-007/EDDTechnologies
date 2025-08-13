package com.eddtech.repository;

import com.eddtech.domain.supplier.Supplier;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemorySupplierRepository implements Repository<Supplier, String> {
    private final Map<String, Supplier> store = new ConcurrentHashMap<>();

    @Override public Supplier save(Supplier entity) {
        store.put(entity.getId(), entity);
        return entity;
    }

    @Override public Optional<Supplier> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override public List<Supplier> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override public void deleteById(String id) {
        store.remove(id);
    }
}
