package com.eddtech.patterns.factory;

import com.eddtech.domain.notification.EmailChannel;
import com.eddtech.domain.notification.NotificationChannel;
import com.eddtech.domain.notification.SmsChannel;
import com.eddtech.patterns.adapter.ExternalSmsGateway;

import java.util.List;

public final class NotificationFactory {
    private NotificationFactory() {}

    /** Default channels (Email + SMS via provided gateway). */
    public static List<NotificationChannel> defaultChannels(ExternalSmsGateway gateway) {
        return List.of(new EmailChannel(), new SmsChannel(gateway));
    }
}
