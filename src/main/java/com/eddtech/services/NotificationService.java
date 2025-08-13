package com.eddtech.services;

import com.eddtech.domain.notification.NotificationChannel;
import com.eddtech.domain.notification.EmailChannel;
import com.eddtech.domain.notification.SmsChannel;
import com.eddtech.domain.user.Customer;
import com.eddtech.domain.user.User;
import com.eddtech.exceptions.NotFoundException;
import com.eddtech.patterns.observer.EventPublisher;
import com.eddtech.patterns.observer.EventSubscriber;
import com.eddtech.patterns.observer.EventType;
import com.eddtech.repository.InMemoryUserRepository;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class NotificationService implements EventSubscriber {
    private final InMemoryUserRepository users;
    private final List<NotificationChannel> channels;

    public NotificationService(InMemoryUserRepository users, List<NotificationChannel> channels, EventPublisher publisher) {
        this.users = Objects.requireNonNull(users, "users");
        this.channels = Objects.requireNonNull(channels, "channels");
        publisher.subscribe(EventType.JOB_READY, this);
        publisher.subscribe(EventType.PROMOTION, this);
    }

    @Override
    public void onEvent(EventType type, Map<String, String> payload) {
        switch (type) {
            case JOB_READY -> handleJobReady(payload);
            case PROMOTION -> handlePromotion(payload);
        }
    }

    private void handleJobReady(Map<String, String> payload) {
        String customerId = payload.get("customerId");
        String jobId = payload.get("jobId");
        User u = users.findById(customerId).orElseThrow(() -> new NotFoundException("Customer not found: " + customerId));
        if (u instanceof Customer c) {
            String message = "Your job " + jobId + " is ready for collection.";
            notifyAllChannels(c, message);
        }
    }

    private void handlePromotion(Map<String, String> payload) {
        String message = payload.getOrDefault("message", "Exclusive offer from EDD Technologies.");
        for (User u : users.findAll()) {
            if (u instanceof Customer c && c.isRegistered()) {
                notifyAllChannels(c, message);
            }
        }
    }

    private void notifyAllChannels(Customer c, String message) {
        for (NotificationChannel ch : channels) {
            if (ch instanceof EmailChannel) {
                if (c.getEmail() != null) ch.send(c.getEmail(), message);
            } else if (ch instanceof SmsChannel) {
                if (c.getPhone() != null) ch.send(c.getPhone(), message);
            }
        }
    }
}
