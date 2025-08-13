package com.eddtech.patterns;

import com.eddtech.domain.notification.NotificationChannel;
import com.eddtech.domain.user.*;
import com.eddtech.patterns.adapter.ExternalSmsGateway;
import com.eddtech.patterns.factory.NotificationFactory;
import com.eddtech.patterns.factory.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FactoryTests {

    @Test
    void user_factory_creates_correct_subtypes() {
        Admin a = UserFactory.createAdmin("A");
        Technician t = UserFactory.createTechnician("T", "Mobiles");
        Customer c = UserFactory.createCustomer("C", true, "c@example.com", "+9100000000");

        assertEquals(Role.ADMIN, a.getRole());
        assertEquals(Role.TECHNICIAN, t.getRole());
        assertEquals(Role.CUSTOMER, c.getRole());
        assertTrue(c.isRegistered());
    }

    @Test
    void notification_factory_provides_email_and_sms() {
        ExternalSmsGateway gw = (to, msg) -> {};
        List<NotificationChannel> channels = NotificationFactory.defaultChannels(gw);
        assertEquals(2, channels.size());
    }
}
