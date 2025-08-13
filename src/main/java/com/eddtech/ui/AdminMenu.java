package com.eddtech.ui;

import com.eddtech.app.AppConfig;
import com.eddtech.domain.billing.CostStrategy;
import com.eddtech.domain.billing.Invoice;
import com.eddtech.domain.billing.StandardCostStrategy;
import com.eddtech.domain.billing.VoucherDiscountStrategy;
import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobId;
import com.eddtech.domain.job.JobStatus;
import com.eddtech.domain.supplier.Supplier;
import com.eddtech.domain.user.Admin;
import com.eddtech.domain.user.Customer;
import com.eddtech.domain.user.Technician;
import com.eddtech.domain.user.User;
import com.eddtech.patterns.observer.EventType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public final class AdminMenu {
    private final AppConfig cfg;
    private final Scanner sc;
    private final Admin admin;

    public AdminMenu(AppConfig cfg, Scanner sc, Admin admin) {
        this.cfg = cfg;
        this.sc = sc;
        this.admin = admin;
    }

    public void loop() {
        while (true) {
            System.out.println("\n=== Admin Menu (" + admin.getName() + ") ===");
            System.out.println("1) Book repair for customer");
            System.out.println("2) Allocate job to technician");
            System.out.println("3) Cost assessed jobs (generate invoice)");
            System.out.println("4) Mark job ready (auto-notify)");
            System.out.println("5) Broadcast promotion");
            System.out.println("6) Suppliers: list/add/remove");
            System.out.println("7) Flag/Unflag non-paying customer");
            System.out.println("8) Create walk-in customer & book job");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1" -> bookRepairForCustomer();
                case "2" -> allocateJob();
                case "3" -> costAssessedJobs();
                case "4" -> markReady();
                case "5" -> broadcastPromotion();
                case "6" -> suppliersMenu();
                case "7" -> flagCustomer();
                case "8" -> createWalkInAndBook();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void bookRepairForCustomer() {
        List<Customer> customers = cfg.customerService().allCustomers();
        if (customers.isEmpty()) { System.out.println("No customers found."); return; }
        Customer c = pickCustomer(customers);
        if (c == null) return;
        System.out.print("Equipment description: ");
        String eq = sc.nextLine().trim();
        String techId = pickTechnicianId();
        if (techId == null) { System.out.println("No technician selected."); return; }
        JobId id = cfg.workflowFacade().createAndAllocate(c.getId(), eq, techId);
        System.out.println("Job created and allocated: " + id.value());
    }

    private void allocateJob() {
        List<Job> unassigned = cfg.jobs().findAll().stream()
                .filter(j -> !j.hasAssignedTechnician())
                .collect(Collectors.toList());
        if (unassigned.isEmpty()) { System.out.println("No unassigned jobs."); return; }
        Job j = pickJob(unassigned);
        if (j == null) return;
        String techId = pickTechnicianId();
        if (techId == null) { System.out.println("No technician selected."); return; }
        cfg.jobService().allocate(j.getId(), techId);
        System.out.println("Allocated job " + j.getId().value() + " to technician " + techId);
    }

    private void costAssessedJobs() {
        List<Job> assessed = cfg.jobs().findAll().stream()
                .filter(j -> j.getStatus() == JobStatus.JOB_ASSESSED)
                .collect(Collectors.toList());
        if (assessed.isEmpty()) { System.out.println("No assessed jobs."); return; }
        Job j = pickJob(assessed);
        if (j == null) return;

        BigDecimal laborRate = readMoney("Labor rate per hour (e.g., 60.00): ");
        BigDecimal taxRate = readPercentFlexible("Tax rate (e.g., 18, 18%, or 0.18): ");
        BigDecimal disc = readPercentFlexible("Voucher discount (e.g., 5, 5%, or 0.05 for 5%): ");

        CostStrategy strategy;
        try {
            strategy = disc.signum() > 0 ? new VoucherDiscountStrategy(disc) : new StandardCostStrategy();
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid discount; standard pricing will be applied.");
            strategy = new StandardCostStrategy();
        }

        Invoice inv = cfg.workflowFacade().costAndOptionallyMarkReady(j.getId(), laborRate, taxRate, strategy, false);
        System.out.println("Invoice for job " + inv.getJobId().value()
                + " => Labor: " + inv.getLaborSubtotal()
                + ", Parts: " + inv.getPartsSubtotal()
                + ", Discount: " + inv.getDiscount()
                + ", Tax: " + inv.getTax()
                + ", Total: " + inv.getTotal());
    }

    private void markReady() {
        List<Job> assessed = cfg.jobs().findAll().stream()
                .filter(j -> j.getStatus() == JobStatus.JOB_ASSESSED)
                .collect(Collectors.toList());
        if (assessed.isEmpty()) { System.out.println("No assessed jobs."); return; }
        Job j = pickJob(assessed);
        if (j == null) return;
        cfg.jobService().markReady(j.getId());
        System.out.println("Job marked ready: " + j.getId().value());
    }

    private void broadcastPromotion() {
        System.out.print("Promotion message: ");
        String msg = sc.nextLine().trim();
        cfg.publisher().publish(EventType.PROMOTION, Map.of("message", msg));
        System.out.println("Promotion broadcast sent.");
    }

    /* -------- Suppliers submenu -------- */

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

    /* -------- Flag customer -------- */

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

    /* -------- Create walk-in & book -------- */

    private void createWalkInAndBook() {
        System.out.print("Customer name: ");
        String name = sc.nextLine().trim();
        System.out.print("Customer email (optional): ");
        String email = sc.nextLine().trim();
        if (email.isBlank()) email = null;
        System.out.print("Customer phone (optional): ");
        String phone = sc.nextLine().trim();
        if (phone.isBlank()) phone = null;

        Customer c = cfg.customerService().createWalkIn(name, email, phone);
        System.out.println("Walk-in created: " + c.getName() + " [" + c.getId() + "]");

        System.out.print("Equipment description: ");
        String eq = sc.nextLine().trim();
        String techId = pickTechnicianId();
        if (techId == null) { System.out.println("No technician selected."); return; }
        JobId id = cfg.workflowFacade().createAndAllocate(c.getId(), eq, techId);
        System.out.println("Job created and allocated: " + id.value());
    }

    /* -------- Helpers -------- */

    private Customer pickCustomer(List<Customer> customers) {
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            System.out.println((i + 1) + ") " + c.getName() + " [" + c.getId() + "] reg=" + c.isRegistered());
        }
        System.out.print("Choose customer #: ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx < 0 || idx >= customers.size()) return null;
            return customers.get(idx);
        } catch (NumberFormatException e) { System.out.println("Invalid input."); return null; }
    }

    private Job pickJob(List<Job> jobs) {
        for (int i = 0; i < jobs.size(); i++) {
            Job j = jobs.get(i);
            System.out.println((i + 1) + ") " + j.getId().value() + " :: " + j.getEquipmentDescription() + " :: " + j.getStatus().label());
        }
        System.out.print("Choose job #: ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx < 0 || idx >= jobs.size()) return null;
            return jobs.get(idx);
        } catch (NumberFormatException e) { System.out.println("Invalid input."); return null; }
    }

    private String pickTechnicianId() {
        List<User> techs = cfg.users().findAll().stream()
                .filter(u -> u instanceof Technician)
                .collect(Collectors.toList());
        if (techs.isEmpty()) { System.out.println("No technicians available."); return null; }
        for (int i = 0; i < techs.size(); i++) {
            User t = techs.get(i);
            System.out.println((i + 1) + ") " + t.getName() + " [" + t.getId() + "]");
        }
        System.out.print("Choose technician #: ");
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx < 0 || idx >= techs.size()) return null;
            return techs.get(idx).getId();
        } catch (NumberFormatException e) { System.out.println("Invalid input."); return null; }
    }

    private BigDecimal readMoney(String prompt) {
        System.out.print(prompt);
        try { return new BigDecimal(sc.nextLine().trim()); }
        catch (Exception e) { System.out.println("Invalid amount. Using 0.00"); return new BigDecimal("0.00"); }
    }

    private BigDecimal readPercentFlexible(String prompt) {
        System.out.print(prompt);
        String raw = sc.nextLine().trim();
        if (raw.endsWith("%")) raw = raw.substring(0, raw.length() - 1).trim();
        try {
            BigDecimal v = new BigDecimal(raw);
            if (v.compareTo(BigDecimal.ONE) > 0) v = v.movePointLeft(2);
            if (v.signum() < 0) return new BigDecimal("0.00");
            if (v.compareTo(new BigDecimal("1.00")) > 0) return new BigDecimal("1.00");
            return v;
        } catch (Exception e) { System.out.println("Invalid percent. Using 0.00"); return new BigDecimal("0.00"); }
    }
}
