package com.medievalcombat.combat;

/** Deterministic first-pass combat calculations. */
public final class CombatResolver {
    private static final double MATCHING_GUARD_MULTIPLIER = 0.25D;
    private static final double ADJACENT_GUARD_MULTIPLIER = 0.65D;

    private CombatResolver() {}

    public static DamageResult resolve(double incomingDamage, DamageType damageType,
            AttackDirection attackDirection, AttackDirection guardDirection, ArmorProfile armor) {
        return resolve(incomingDamage, damageType, attackDirection, guardDirection, armor, BodyRegion.UNKNOWN);
    }

    public static DamageResult resolve(double incomingDamage, DamageType damageType,
            AttackDirection attackDirection, AttackDirection guardDirection, ArmorProfile armor,
            BodyRegion bodyRegion) {
        if (!Double.isFinite(incomingDamage) || incomingDamage < 0.0D)
            throw new IllegalArgumentException("incomingDamage must be finite and non-negative");
        if (damageType == null || attackDirection == null || armor == null || bodyRegion == null)
            throw new IllegalArgumentException("damageType, attackDirection, armor and bodyRegion are required");

        double resistance = armor.resistanceFor(damageType);
        double afterArmor = damageType == DamageType.BLUNT
                ? incomingDamage * ((1.0D - resistance) + resistance * armor.bluntTransmission())
                : incomingDamage * (1.0D - resistance);
        boolean blocked = guardDirection != null && guardDirection == attackDirection;
        double finalDamage = afterArmor * guardMultiplier(attackDirection, guardDirection)
                * bodyRegion.damageMultiplier();

        return new DamageResult(incomingDamage, afterArmor, finalDamage, damageType,
                attackDirection, bodyRegion, blocked);
    }

    private static double guardMultiplier(AttackDirection attack, AttackDirection guard) {
        if (guard == null) return 1.0D;
        if (attack == guard) return MATCHING_GUARD_MULTIPLIER;
        return isAdjacent(attack, guard) ? ADJACENT_GUARD_MULTIPLIER : 1.0D;
    }

    private static boolean isAdjacent(AttackDirection attack, AttackDirection guard) {
        return (attack == AttackDirection.FRONT && (guard == AttackDirection.LEFT || guard == AttackDirection.RIGHT))
                || (attack == AttackDirection.LEFT && (guard == AttackDirection.FRONT || guard == AttackDirection.OVERHEAD))
                || (attack == AttackDirection.RIGHT && (guard == AttackDirection.FRONT || guard == AttackDirection.OVERHEAD))
                || (attack == AttackDirection.OVERHEAD && (guard == AttackDirection.LEFT || guard == AttackDirection.RIGHT))
                || (attack == AttackDirection.THRUST && guard == AttackDirection.FRONT);
    }
}
