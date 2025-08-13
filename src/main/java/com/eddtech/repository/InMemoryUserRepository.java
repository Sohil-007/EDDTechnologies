package com.eddtech.repository;

import com.eddtech.domain.user.User;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryUserRepository implements Repository<User, String> {
    private final Map<String, User> store = new ConcurrentHashMap<>();

    @Override public User save(User entity) {
        store.put(entity.getId(), entity);
        return entity;
    }

    @Override public Optional<User> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override public List<User> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override public void deleteById(String id) {
        store.remove(id);
    }

    public void saveAll(Collection<User> users) {
        users.forEach(this::save);
    }
}
