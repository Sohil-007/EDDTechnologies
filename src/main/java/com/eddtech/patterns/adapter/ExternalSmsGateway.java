package com.eddtech.patterns.adapter;

public interface ExternalSmsGateway {
    void sendSms(String phoneNumber, String text);
}
