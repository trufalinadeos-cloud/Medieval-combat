package com.medievalcombat.combat;

/**
 * Approximate physical layer used by the first layered-armor model.
 * Values are gameplay coefficients, not real-world test measurements.
 */
public enum ArmorLayer {
    PADDED(0.18D, 0.08D, 0.28D, 0.88D),
    MAIL(0.68D, 0.10D, 0.30D, 0.82D),
    LIGHT_PLATE(0.52D, 0.28D, 0.42D, 0.68D),
    IRON_PLATE(0.78D, 0.46D, 0.62D, 0.58D),
    HARD_PLATE(0.88D, 0.58D, 0.72D, 0.46D),
    SHELL(0.48D, 0.24D, 0.18D, 0.86D);

    private final double cutting;
    private final double piercing;
    private final double blunt;
    private final double bluntTransmission;

    ArmorLayer(double cutting, double piercing, double blunt, double bluntTransmission) {
        this.cutting = cutting;
        this.piercing = piercing;
        this.blunt = blunt;
        this.bluntTransmission = bluntTransmission;
    }

    public double cutting() { return cutting; }
    public double piercing() { return piercing; }
    public double blunt() { return blunt; }
    public double bluntTransmission() { return bluntTransmission; }
}
