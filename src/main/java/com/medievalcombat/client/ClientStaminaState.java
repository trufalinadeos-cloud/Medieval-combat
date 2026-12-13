package com.medievalcombat.client;

/** Client-side display value received from the authoritative server. */
public final class ClientStaminaState {
    private static float stamina = 100.0F;

    private ClientStaminaState() {}

    public static void set(float value) {
        stamina = Float.isFinite(value) ? Math.max(0.0F, Math.min(100.0F, value)) : 0.0F;
    }

    public static float get() {
        return stamina;
    }
}
