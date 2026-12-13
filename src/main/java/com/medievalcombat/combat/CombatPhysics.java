package com.medievalcombat.combat;

/**
 * First-pass impact model. Values are gameplay approximations, not a claim of
 * laboratory-grade biomechanics. The result is deterministic and server-side.
 */
public final class CombatPhysics {
    private static final double MIN_DAMAGE_SCALE = 0.70D;
    private static final double MAX_DAMAGE_SCALE = 1.45D;

    private CombatPhysics() {}

    public static Impact calculate(double weaponMassKg, double swingSpeedMetersPerSecond,
            double targetMassKg, double contactOffsetMeters) {
        requirePositive(weaponMassKg, "weaponMassKg");
        requirePositive(swingSpeedMetersPerSecond, "swingSpeedMetersPerSecond");
        requirePositive(targetMassKg, "targetMassKg");
        if (!Double.isFinite(contactOffsetMeters) || contactOffsetMeters < 0.0D) {
            throw new IllegalArgumentException("contactOffsetMeters must be finite and non-negative");
        }
        double effectiveMass = weaponMassKg * targetMassKg / (weaponMassKg + targetMassKg);
        double energy = 0.5D * effectiveMass * swingSpeedMetersPerSecond * swingSpeedMetersPerSecond;
        double impulse = effectiveMass * swingSpeedMetersPerSecond;
        double torque = impulse * contactOffsetMeters;
        double damageScale = clamp(0.70D + energy / 55.0D, MIN_DAMAGE_SCALE, MAX_DAMAGE_SCALE);
        double knockback = clamp(impulse / 28.0D, 0.0D, 0.55D);
        return new Impact(effectiveMass, energy, impulse, torque, damageScale, knockback);
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0D) {
            throw new IllegalArgumentException(name + " must be finite and positive");
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public record Impact(double effectiveMassKg, double energyJoules, double impulseNewtonSeconds,
            double torqueNewtonMeters, double damageMultiplier, double knockbackStrength) {}
}
