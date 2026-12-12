package com.killerkill.coffeeteas;

public final class ModPresence {
    private static volatile boolean present;

    private ModPresence() {}

    public static boolean present() {
        return present;
    }

    public static void set(boolean value) {
        present = value;
        Constants.LOG.info("Server tea content: {}", value ? "present" : "absent");
    }

    public static void reset() {
        set(false);
    }
}
