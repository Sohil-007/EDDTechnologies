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
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationAddressingTests {

    @Test
    void email_and_sms_are_not_duplicated_or_crossed() {
        // Capture console output
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Arrange repositories and data
            InMemoryUserRepository users = new InMemoryUserRepository();
            Customer c = new Customer("Test C", true, "x@example.com", "+9100000000");
            users.save(c);

            InMemoryJobRepository jobs = new InMemoryJobRepository();
            Job job = Job.create(c.getId(), "Phone");
            job.assignTechnician("tech-1");
            job.addTask(new RepairTask("Diag", 1.0, BigDecimal.ZERO));
            job.assess();
            jobs.save(job);

            // Publisher and channels
            EventPublisher publisher = new EventPublisher();
            ExternalSmsGateway gw = (phone, text) -> System.out.println("[SMS] to=" + phone + " msg=" + text);
            List<NotificationChannel> channels = List.of(new EmailChannel(), new SmsChannel(gw));

            // Subscribe service and trigger
            new NotificationService(users, channels, publisher);
            new JobService(jobs, publisher).markReady(job.getId());

            // Assert output
            String out = baos.toString();
            long emailLines = Arrays.stream(out.split("\\R")).filter(s -> s.startsWith("[EMAIL]")).count();
            long smsLines = Arrays.stream(out.split("\\R")).filter(s -> s.startsWith("[SMS]")).count();

            assertEquals(1, emailLines, "Email should be sent exactly once");
            assertEquals(1, smsLines, "SMS should be sent exactly once");
            assertTrue(out.contains("[EMAIL] to=x@example.com"), "Email should go to email address only");
            assertTrue(out.contains("[SMS] to=+9100000000"), "SMS should go to phone number only");
        } finally {
            System.setOut(original);
        }
    }
}
