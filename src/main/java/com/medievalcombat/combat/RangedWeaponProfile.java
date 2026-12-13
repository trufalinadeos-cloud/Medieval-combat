package com.medievalcombat.combat;

/** Basic ranged weapon parameters for draw and projectile energy. */
public record RangedWeaponProfile(double drawForcePounds, double projectileVelocityMultiplier,
        double damageMultiplier, double weaponMassKg) {
    public static final RangedWeaponProfile LONGBOW =
            new RangedWeaponProfile(95.0D, 1.24D, 1.18D, 1.10D);
    public static final RangedWeaponProfile CROSSBOW =
            new RangedWeaponProfile(150.0D, 1.34D, 1.42D, 3.20D);

    public RangedWeaponProfile {
        if (!positive(drawForcePounds) || !positive(projectileVelocityMultiplier)
                || !positive(damageMultiplier) || !positive(weaponMassKg)) {
            throw new IllegalArgumentException("Invalid ranged weapon profile");
        }
    }

    private static boolean positive(double value) {
        return Double.isFinite(value) && value > 0.0D;
    }
}
