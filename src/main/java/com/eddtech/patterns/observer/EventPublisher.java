package com.eddtech.patterns.observer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class EventPublisher {
    private final Map<EventType, List<EventSubscriber>> subs = new ConcurrentHashMap<>();

    public void subscribe(EventType type, EventSubscriber subscriber) {
        subs.computeIfAbsent(type, t -> Collections.synchronizedList(new ArrayList<>())).add(subscriber);
    }

    public void publish(EventType type, Map<String, String> payload) {
        List<EventSubscriber> s = subs.getOrDefault(type, List.of());
        for (EventSubscriber sub : List.copyOf(s)) {
            sub.onEvent(type, payload);
        }
    }
}
