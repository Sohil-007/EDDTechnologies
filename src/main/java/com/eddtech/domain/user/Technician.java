package com.eddtech.domain.user;

public class Technician extends User {
    private final String expertise;

    public Technician(String name, String expertise) {
        super(name, Role.TECHNICIAN);
        this.expertise = expertise;
    }

    public String getExpertise() { return expertise; }
}
