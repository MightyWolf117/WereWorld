package com.wereworld.client;

public class ClientRedMoonData {
    public static boolean isRedMoonActive = false;
    public static int remainingTicks = 0;

    public static void update(boolean active, int remaining) {
        isRedMoonActive = active;
        remainingTicks = remaining;
    }

    public static void reset() {
        isRedMoonActive = false;
        remainingTicks = 0;
    }
}
