package com.eddtech.patterns.adapter;

import com.eddtech.domain.notification.NotificationChannel;

public final class ExternalSmsGatewayAdapter implements NotificationChannel {
    private final ExternalSmsGateway gateway;

    public ExternalSmsGatewayAdapter(ExternalSmsGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void send(String to, String message) {
        gateway.sendSms(to, message);
    }
}
