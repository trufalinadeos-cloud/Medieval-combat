package com.medievalcombat.combat;

/** Simplified physical and protective properties for a shield. */
public record ShieldProfile(double massKg, double coverage, double bluntTransmission) {
    public static final ShieldProfile NONE = new ShieldProfile(0.0D, 0.0D, 1.0D);
    public static final ShieldProfile VANILLA_WOODEN = new ShieldProfile(3.5D, 0.68D, 0.58D);

    public ShieldProfile {
        if (!Double.isFinite(massKg) || massKg < 0.0D
                || !Double.isFinite(coverage) || coverage < 0.0D || coverage > 1.0D
                || !Double.isFinite(bluntTransmission) || bluntTransmission < 0.0D
                || bluntTransmission > 1.0D) {
            throw new IllegalArgumentException("Invalid shield profile values");
        }
    }

    public boolean present() { return massKg > 0.0D; }
}
