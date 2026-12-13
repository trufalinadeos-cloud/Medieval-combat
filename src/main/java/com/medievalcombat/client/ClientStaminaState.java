package com.medievalcombat.client;

/** Client-side combat status values received from the authoritative server. */
public final class ClientStaminaState {
    private static float stamina = 100.0F;
    private static int bleedingSeverity;
    private static int highestInjurySeverity;
    private static int injuryCount;

    private ClientStaminaState() {}

    public static void set(float value, int bleeding, int injurySeverity, int injuries) {
        stamina = Float.isFinite(value) ? Math.max(0.0F, Math.min(100.0F, value)) : 0.0F;
        bleedingSeverity = Math.max(0, Math.min(3, bleeding));
        highestInjurySeverity = Math.max(0, Math.min(3, injurySeverity));
        injuryCount = Math.max(0, Math.min(BodyRegionCount.MAX, injuries));
    }

    public static float get() { return stamina; }
    public static int getBleedingSeverity() { return bleedingSeverity; }
    public static int getHighestInjurySeverity() { return highestInjurySeverity; }
    public static int getInjuryCount() { return injuryCount; }

    private static final class BodyRegionCount {
        private static final int MAX = 9;
    }
}
