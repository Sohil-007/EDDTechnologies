package com.eddtech.domain.user;

public class Admin extends User {
    public Admin(String name) { super(name, Role.ADMIN); }
}
