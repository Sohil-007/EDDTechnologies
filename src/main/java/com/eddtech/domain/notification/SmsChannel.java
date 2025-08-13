package com.eddtech.domain.notification;

import com.eddtech.patterns.adapter.ExternalSmsGateway;
import com.eddtech.patterns.adapter.ExternalSmsGatewayAdapter;

public final class SmsChannel implements NotificationChannel {
    private final ExternalSmsGatewayAdapter adapter;

    public SmsChannel(ExternalSmsGateway gateway) {
        this.adapter = new ExternalSmsGatewayAdapter(gateway);
    }

    @Override
    public void send(String to, String message) {
        adapter.send(to, message);
    }
}
