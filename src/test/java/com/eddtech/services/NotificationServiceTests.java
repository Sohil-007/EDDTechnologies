package com.eddtech.services;

import com.eddtech.domain.notification.EmailChannel;
import com.eddtech.domain.notification.NotificationChannel;
import com.eddtech.domain.notification.SmsChannel;
import com.eddtech.domain.user.Customer;
import com.eddtech.patterns.adapter.ExternalSmsGateway;
import com.eddtech.patterns.observer.EventPublisher;
import com.eddtech.repository.InMemoryJobRepository;
import com.eddtech.repository.InMemoryUserRepository;
import com.eddtech.domain.job.Job;
import com.eddtech.domain.job.RepairTask;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTests {

    @Test
    void notification_sent_when_job_marked_ready() {
        // capture console output from real channels
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            InMemoryUserRepository users = new InMemoryUserRepository();
            Customer c = new Customer("Test Customer", true, "test@example.com", "+911234567800");
            users.save(c);

            InMemoryJobRepository jobs = new InMemoryJobRepository();
            Job job = Job.create(c.getId(), "Console");
            job.assignTechnician("tech-1");
            job.addTask(new RepairTask("Diag", 0.5, new BigDecimal("0.00")));
            job.assess();
            jobs.save(job);

            EventPublisher publisher = new EventPublisher();

            ExternalSmsGateway gw = (phone, text) -> System.out.println("[SMS] to=" + phone + " msg=" + text);
            List<NotificationChannel> channels = List.of(new EmailChannel(), new SmsChannel(gw));

            new NotificationService(users, channels, publisher);
            JobService jobService = new JobService(jobs, publisher);

            jobService.markReady(job.getId());

            String out = baos.toString();
            assertTrue(out.contains("[EMAIL] to=test@example.com"), "Email should be sent to the customer's email");
            assertTrue(out.contains("[SMS] to=+911234567800"), "SMS should be sent to the customer's phone");
            assertTrue(out.toLowerCase().contains("ready for collection"), "Message text should indicate readiness");
        } finally {
            System.setOut(original);
        }
    }
}
