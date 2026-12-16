package com.ch99q.skdialogs.paper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Keeps an opaque routing key stable when the same action is rendered again. */
final class ClickRoutes<T> {
    private final Map<T, String> keys = new HashMap<>();
    private final Map<String, T> routes = new HashMap<>();

    synchronized String register(T route) {
        return keys.computeIfAbsent(route, r -> {
            String key;
            do {
                key = UUID.randomUUID().toString();
            } while (routes.containsKey(key));
            routes.put(key, r);
            return key;
        });
    }

    synchronized T resolve(String key) {
        return routes.get(key);
    }
}
