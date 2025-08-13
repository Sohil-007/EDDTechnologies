package com.eddtech.domain.notification;

public final class EmailChannel implements NotificationChannel {
    @Override
    public void send(String to, String message) {
        System.out.println("[EMAIL] to=" + to + " msg=" + message);
    }
}
