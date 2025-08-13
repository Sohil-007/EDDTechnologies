package com.eddtech.patterns.observer;

import java.util.Map;

public interface EventSubscriber {
    void onEvent(EventType type, Map<String, String> payload);
}
