package com.eddtech.patterns.factory;

import com.eddtech.domain.user.*;

public final class UserFactory {
    private UserFactory() {}

    public static Admin createAdmin(String name) {
        return new Admin(name);
    }

    public static Technician createTechnician(String name, String expertise) {
        return new Technician(name, expertise);
    }

    public static Customer createCustomer(String name, boolean registered, String email, String phone) {
        return new Customer(name, registered, email, phone);
    }
}
