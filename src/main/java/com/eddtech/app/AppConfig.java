package com.eddtech.app;

import com.eddtech.domain.notification.NotificationChannel;
import com.eddtech.patterns.adapter.ExternalSmsGateway;
import com.eddtech.patterns.factory.NotificationFactory;
import com.eddtech.patterns.facade.WorkflowFacade;
import com.eddtech.patterns.observer.EventPublisher;
import com.eddtech.repository.InMemoryJobRepository;
import com.eddtech.repository.InMemorySupplierRepository;
import com.eddtech.repository.InMemoryUserRepository;
import com.eddtech.services.*;

import java.util.List;

public final class AppConfig {
    private final InMemoryUserRepository userRepository;
    private final InMemoryJobRepository jobRepository;
    private final InMemorySupplierRepository supplierRepository;
    private final EventPublisher publisher;

    private final JobService jobService;
    private final BillingService billingService;
    private final CustomerService customerService;
    private final SupplierService supplierService;
    private final NotificationService notificationService;
    private final WorkflowFacade workflowFacade;

    public AppConfig() {
        this.userRepository = new InMemoryUserRepository();
        this.jobRepository = new InMemoryJobRepository();
        this.supplierRepository = new InMemorySupplierRepository();
        this.publisher = new EventPublisher();

        // seed
        DataSeeder.seedUsers().forEach(userRepository::save);
        DataSeeder.seedSuppliers().forEach(supplierRepository::save);

        this.jobService = new JobService(jobRepository, publisher);
        this.billingService = new BillingService(jobRepository);
        this.customerService = new CustomerService(userRepository);
        this.supplierService = new SupplierService(supplierRepository);

        ExternalSmsGateway gateway = (phone, text) ->
                System.out.println("[SMS] to=" + phone + " msg=" + text);
        List<NotificationChannel> channels = NotificationFactory.defaultChannels(gateway);
        this.notificationService = new NotificationService(userRepository, channels, publisher);

        this.workflowFacade = new WorkflowFacade(jobService, billingService);
    }

    public InMemoryUserRepository users() { return userRepository; }
    public InMemoryJobRepository jobs() { return jobRepository; }
    public InMemorySupplierRepository suppliersRepo() { return supplierRepository; }
    public EventPublisher publisher() { return publisher; }

    public JobService jobService() { return jobService; }
    public BillingService billingService() { return billingService; }
    public CustomerService customerService() { return customerService; }
    public SupplierService supplierService() { return supplierService; }
    public NotificationService notificationService() { return notificationService; }
    public WorkflowFacade workflowFacade() { return workflowFacade; }
}
