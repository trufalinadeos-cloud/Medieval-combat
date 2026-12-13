package com.medievalcombat.combat;

/** Coarse anatomical zones used by the first regional-damage pass. */
public enum BodyRegion {
    HEAD(1.8D, 0.0D, 0.0D),
    NECK(1.5D, 0.0D, 0.0D),
    TORSO(1.0D, 0.0D, 0.0D),
    LEFT_ARM(0.75D, 0.0D, 0.05D),
    RIGHT_ARM(0.75D, 0.0D, 0.05D),
    LEFT_HAND(0.55D, 0.0D, 0.10D),
    RIGHT_HAND(0.55D, 0.0D, 0.10D),
    LEFT_LEG(0.85D, 0.10D, 0.0D),
    RIGHT_LEG(0.85D, 0.10D, 0.0D),
    UNKNOWN(1.0D, 0.0D, 0.0D);

    private final double damageMultiplier;
    private final double mobilityPenalty;
    private final double gripPenalty;

    BodyRegion(double damageMultiplier, double mobilityPenalty, double gripPenalty) {
        this.damageMultiplier = damageMultiplier;
        this.mobilityPenalty = mobilityPenalty;
        this.gripPenalty = gripPenalty;
    }

    public double damageMultiplier() { return damageMultiplier; }
    public double mobilityPenalty() { return mobilityPenalty; }
    public double gripPenalty() { return gripPenalty; }
}
