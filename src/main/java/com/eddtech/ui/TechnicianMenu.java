package com.eddtech.ui;

import com.eddtech.app.AppConfig;
import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobId;
import com.eddtech.domain.job.RepairTask;
import com.eddtech.domain.supplier.Supplier;
import com.eddtech.domain.user.Customer;
import com.eddtech.domain.user.Technician;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public final class TechnicianMenu {
    private final AppConfig cfg;
    private final Scanner sc;
    private final Technician tech;

    public TechnicianMenu(AppConfig cfg, Scanner sc, Technician tech) {
        this.cfg = cfg;
        this.sc = sc;
        this.tech = tech;
    }

    public void loop() {
        while (true) {
            System.out.println("\n=== Technician Menu (" + tech.getName() + ") ===");
            System.out.println("1) View my jobs");
            System.out.println("2) Add repair task to my job");
            System.out.println("3) Assess job");
            System.out.println("4) Suppliers: list/add/remove");
            System.out.println("5) Flag/Unflag non-paying customer");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1" -> listMyJobs();
                case "2" -> addTaskToMyJob();
                case "3" -> assessJob();
                case "4" -> suppliersMenu();
                case "5" -> flagCustomer();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private List<Job> myJobs() {
        return cfg.jobs().findAll().stream()
                .filter(j -> tech.getId().equals(j.getAssignedTechnicianId()))
                .collect(Collectors.toList());
    }

    private void listMyJobs() {
        List<Job> jobs = myJobs();
        if (jobs.isEmpty()) { System.out.println("No jobs assigned."); return; }
        jobs.forEach(j -> System.out.println(j.getId().value() + " :: " + j.getEquipmentDescription() + " :: " + j.getStatus().label()));
    }

    private void addTaskToMyJob() {
        System.out.print("Enter Job ID: ");
        String id = sc.nextLine().trim();
        Job job = cfg.jobs().findAll().stream()
                .filter(j -> j.getId().value().equals(id))
                .findFirst().orElse(null);
        if (job == null || !tech.getId().equals(job.getAssignedTechnicianId())) {
            System.out.println("Job not found or not assigned to you.");
            return;
        }
        System.out.print("Task description: ");
        String desc = sc.nextLine().trim();
        System.out.print("Labor hours (e.g., 1.5): ");
        double hours = 0.0;
        try { hours = Double.parseDouble(sc.nextLine().trim()); } catch (Exception ignored) {}
        System.out.print("Parts cost (e.g., 25.00): ");
        BigDecimal parts;
        try { parts = new BigDecimal(sc.nextLine().trim()); } catch (Exception e) { parts = new BigDecimal("0.00"); }
        cfg.jobService().addTask(job.getId(), new RepairTask(desc, hours, parts));
        System.out.println("Task added.");
    }

    private void assessJob() {
        System.out.print("Enter Job ID: ");
        String id = sc.nextLine().trim();
        Job job = cfg.jobs().findAll().stream()
                .filter(j -> j.getId().value().equals(id))
                .findFirst().orElse(null);
        if (job == null || !tech.getId().equals(job.getAssignedTechnicianId())) {
            System.out.println("Job not found or not assigned to you.");
            return;
        }
        try {
            cfg.jobService().assess(JobId.from(id));
            System.out.println("Job assessed.");
        } catch (RuntimeException ex) {
            // Validation exceptions (e.g., no tasks yet) get handled here
            System.out.println(ex.getMessage());
        }
    }

    /* ---- Supplier submenu ---- */

    private void suppliersMenu() {
        while (true) {
            System.out.println("\n-- Suppliers --");
            System.out.println("1) List suppliers");
            System.out.println("2) Add supplier");
            System.out.println("3) Remove supplier");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1" -> listSuppliers();
                case "2" -> addSupplier();
                case "3" -> removeSupplier();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void listSuppliers() {
        List<Supplier> list = cfg.supplierService().listSuppliers();
        if (list.isEmpty()) { System.out.println("No suppliers."); return; }
        for (int i = 0; i < list.size(); i++) {
            Supplier s = list.get(i);
            System.out.println((i + 1) + ") " + s.getId() + " :: " + s.getName() + " :: " + s.getLocation());
        }
    }

    private void addSupplier() {
        System.out.print("Supplier name: ");
        String name = sc.nextLine().trim();
        System.out.print("Location: ");
        String loc = sc.nextLine().trim();
        Supplier s = cfg.supplierService().addSupplier(name, loc);
        System.out.println("Supplier added: " + s.getId());
    }

    private void removeSupplier() {
        List<Supplier> list = cfg.supplierService().listSuppliers();
        if (list.isEmpty()) { System.out.println("No suppliers to remove."); return; }
        listSuppliers();
        System.out.print("Choose supplier # to remove: ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx < 0 || idx >= list.size()) { System.out.println("Invalid selection."); return; }
            cfg.supplierService().removeSupplier(list.get(idx).getId());
            System.out.println("Supplier removed.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    /* ---- Customer flagging ---- */
    private void flagCustomer() {
        List<Customer> customers = cfg.customerService().allCustomers();
        if (customers.isEmpty()) { System.out.println("No customers found."); return; }
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            System.out.println((i + 1) + ") " + c.getName() + " [" + c.getId() + "] delinquent=" + c.isDelinquent());
        }
        System.out.print("Choose customer #: ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx < 0 || idx >= customers.size()) return;
            Customer c = customers.get(idx);
            System.out.print("Set delinquent? (y/n): ");
            String yn = sc.nextLine().trim().toLowerCase();
            boolean flag = yn.startsWith("y");
            cfg.customerService().setDelinquent(c.getId(), flag);
            System.out.println("Customer updated: delinquent=" + flag);
        } catch (NumberFormatException e) { System.out.println("Invalid input."); }
    }
}
