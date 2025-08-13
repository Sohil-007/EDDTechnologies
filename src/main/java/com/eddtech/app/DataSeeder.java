package com.eddtech.app;

import com.eddtech.domain.user.*;
import com.eddtech.domain.supplier.Supplier;

import java.util.List;

public final class DataSeeder {
    public static List<User> seedUsers() {
        return List.of(
                new Admin("Alice Admin"),
                new Technician("Tom Tech", "Mobiles"),
                new Technician("Tina Tech", "Laptops"),
                new Customer("Carl Customer", true, "carl@example.com", "+911234567890"),
                new Customer("Wendy Walkin", false, "wendy@example.com", "+911234567891")
        );
    }

    public static List<Supplier> seedSuppliers() {
        return List.of(
                new Supplier("ElectroParts Co.", "Mumbai"),
                new Supplier("SmartGadgets Spares", "Pune"),
                new Supplier("CoreTech Components", "Delhi")
        );
    }
}
