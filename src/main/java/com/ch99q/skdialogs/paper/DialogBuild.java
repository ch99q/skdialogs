package com.ch99q.skdialogs.paper;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** Evaluates each dialog once per rendered tree and rejects back-edges in nested lists. */
final class DialogBuild<T> {
    private final Map<String, T> built = new HashMap<>();
    private final Set<String> path = new LinkedHashSet<>();

    T resolve(String id, Supplier<T> build) {
        T existing = built.get(id);
        if (existing != null) {
            return existing;
        }
        if (!path.add(id)) {
            throw new IllegalArgumentException("circular dialog list: " + String.join(" -> ", path) + " -> " + id);
        }
        try {
            T result = build.get();
            built.put(id, result);
            return result;
        } finally {
            path.remove(id);
        }
    }
}
