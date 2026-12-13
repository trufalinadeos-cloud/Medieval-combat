package com.medievalcombat.client;

/** Client-side combat status values received from the authoritative server. */
public final class ClientStaminaState {
    private static float stamina = 100.0F;
    private static int bleedingSeverity;

    private ClientStaminaState() {}

    public static void set(float value, int bleeding) {
        stamina = Float.isFinite(value) ? Math.max(0.0F, Math.min(100.0F, value)) : 0.0F;
        bleedingSeverity = Math.max(0, Math.min(3, bleeding));
    }

    public static float get() {
        return stamina;
    }

    public static int getBleedingSeverity() {
        return bleedingSeverity;
    }
}
