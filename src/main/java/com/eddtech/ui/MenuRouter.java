package com.eddtech.ui;

import com.eddtech.app.AppConfig;
import com.eddtech.domain.user.*;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public final class MenuRouter {
    private final AppConfig cfg;
    private final Scanner sc;

    public MenuRouter(AppConfig cfg, Scanner sc) {
        this.cfg = cfg;
        this.sc = sc;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== Login ===");
            System.out.println("1) Admin");
            System.out.println("2) Technician");
            System.out.println("3) Customer");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1" -> routeAs(Role.ADMIN);
                case "2" -> routeAs(Role.TECHNICIAN);
                case "3" -> routeAs(Role.CUSTOMER);
                case "0" -> { System.out.println("Goodbye."); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void routeAs(Role role) {
        List<User> candidates = cfg.users().findAll().stream()
                .filter(u -> u.getRole() == role)
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            System.out.println("No users for role: " + role);
            return;
        }
        System.out.println("\nSelect user:");
        for (int i = 0; i < candidates.size(); i++) {
            System.out.println((i + 1) + ") " + candidates.get(i).getName() + " [" + candidates.get(i).getId() + "]");
        }
        System.out.print("Enter number: ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx < 0 || idx >= candidates.size()) {
                System.out.println("Invalid user selection.");
                return;
            }
            User u = candidates.get(idx);
            switch (role) {
                case ADMIN -> new AdminMenu(cfg, sc, (Admin) u).loop();
                case TECHNICIAN -> new TechnicianMenu(cfg, sc, (Technician) u).loop();
                case CUSTOMER -> new CustomerMenu(cfg, sc, (Customer) u).loop();
            }
        } catch (NumberFormatException ex) {
            System.out.println("Invalid input.");
        }
    }
}
