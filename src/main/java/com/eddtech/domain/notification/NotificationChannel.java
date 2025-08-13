package com.eddtech.domain.notification;

public interface NotificationChannel {
    void send(String to, String message);
}
