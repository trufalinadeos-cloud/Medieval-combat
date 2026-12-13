package com.medievalcombat.combat;

/**
 * Simplified armor response for one protected body region.
 * All values are fractions from 0.0 to 1.0.
 */
public record ArmorProfile(
        double cuttingResistance,
        double bluntResistance,
        double piercingResistance,
        double bluntTransmission
) {
    public static final ArmorProfile NONE = new ArmorProfile(0.0, 0.0, 0.0, 0.0);

    public ArmorProfile {
        validate(cuttingResistance, "cuttingResistance");
        validate(bluntResistance, "bluntResistance");
        validate(piercingResistance, "piercingResistance");
        validate(bluntTransmission, "bluntTransmission");
    }

    private static void validate(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(name + " must be between 0.0 and 1.0");
        }
    }

    public double resistanceFor(DamageType type) {
        return switch (type) {
            case CUTTING -> cuttingResistance;
            case BLUNT -> bluntResistance;
            case PIERCING -> piercingResistance;
        };
    }
}
