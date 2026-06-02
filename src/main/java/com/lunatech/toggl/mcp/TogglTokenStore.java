package com.lunatech.toggl.mcp;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class TogglTokenStore {

    private final ConcurrentHashMap<String, String> tokens = new ConcurrentHashMap<>();

    public void store(String connectionId, String token) {
        tokens.put(connectionId, token);
    }

    public String get(String connectionId) {
        return tokens.get(connectionId);
    }

    public void remove(String connectionId) {
        tokens.remove(connectionId);
    }
}
