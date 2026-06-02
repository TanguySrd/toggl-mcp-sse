package com.lunatech.toggl.mcp;

public final class TogglTokenContext {

    private static final ThreadLocal<String> TOKEN = new ThreadLocal<>();

    private TogglTokenContext() {}

    public static void set(String token) {
        TOKEN.set(token);
    }

    public static String get() {
        return TOKEN.get();
    }

    public static void clear() {
        TOKEN.remove();
    }
}
