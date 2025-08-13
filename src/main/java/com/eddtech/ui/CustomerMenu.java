package com.eddtech.ui;

import com.eddtech.app.AppConfig;
import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.JobId;
import com.eddtech.domain.user.Customer;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public final class CustomerMenu {
    private final AppConfig cfg;
    private final Scanner sc;
    private final Customer customer;

    public CustomerMenu(AppConfig cfg, Scanner sc, Customer customer) {
        this.cfg = cfg;
        this.sc = sc;
        this.customer = customer;
    }

    public void loop() {
        while (true) {
            System.out.println("\n=== Customer Menu (" + customer.getName() + ") ===");
            System.out.println("1) Book repair");
            System.out.println("2) Upgrade to registered");
            System.out.println("3) View my jobs");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1" -> bookRepair();
                case "2" -> upgrade();
                case "3" -> viewMyJobs();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void bookRepair() {
        System.out.print("Equipment description: ");
        String eq = sc.nextLine().trim();
        JobId id = cfg.jobService().createJob(customer.getId(), eq);
        System.out.println("Job booked: " + id.value() + " (Admin will allocate a technician.)");
    }

    private void upgrade() {
        cfg.customerService().upgradeToRegistered(customer.getId());
        System.out.println("Customer upgraded to registered.");
    }

    private void viewMyJobs() {
        List<Job> jobs = cfg.jobs().findAll().stream()
                .filter(j -> j.getCustomerId().equals(customer.getId()))
                .collect(Collectors.toList());
        if (jobs.isEmpty()) { System.out.println("No jobs found."); return; }
        jobs.forEach(j -> System.out.println(j.getId().value() + " :: " + j.getEquipmentDescription() + " :: " + j.getStatus().label()));
    }
}
