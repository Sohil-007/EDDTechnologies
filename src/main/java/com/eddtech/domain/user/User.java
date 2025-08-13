package com.eddtech.domain.user;

import java.util.UUID;

public abstract class User {
    private final String id;
    private final String name;
    private final Role role;

    protected User(String name, Role role) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.role = role;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Role getRole() { return role; }
}
