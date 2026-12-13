package com.medievalcombat.combat;

/**
 * Deterministic first-pass combat calculations.
 *
 * This is a domain model only: it is not yet connected to Minecraft hit events,
 * registered weapons, player input, or network synchronization.
 */
public final class CombatResolver {
    private static final double MATCHING_GUARD_MULTIPLIER = 0.25;
    private static final double ADJACENT_GUARD_MULTIPLIER = 0.65;

    private CombatResolver() {
    }

    public static DamageResult resolve(
            double incomingDamage,
            DamageType damageType,
            AttackDirection attackDirection,
            AttackDirection guardDirection,
            ArmorProfile armor
    ) {
        if (!Double.isFinite(incomingDamage) || incomingDamage < 0.0) {
            throw new IllegalArgumentException("incomingDamage must be finite and non-negative");
        }
        if (damageType == null || attackDirection == null || armor == null) {
            throw new IllegalArgumentException("damageType, attackDirection and armor are required");
        }

        double resistance = armor.resistanceFor(damageType);
        double afterArmor;

        if (damageType == DamageType.BLUNT) {
            // Armor reduces the direct blow but transmits part of its energy.
            afterArmor = incomingDamage * (
                    (1.0 - resistance) + resistance * armor.bluntTransmission()
            );
        } else {
            afterArmor = incomingDamage * (1.0 - resistance);
        }

        boolean blocked = guardDirection != null && guardDirection == attackDirection;
        double guardMultiplier = guardMultiplier(attackDirection, guardDirection);
        double finalDamage = afterArmor * guardMultiplier;

        return new DamageResult(
                incomingDamage,
                afterArmor,
                finalDamage,
                damageType,
                attackDirection,
                blocked
        );
    }

    private static double guardMultiplier(AttackDirection attack, AttackDirection guard) {
        if (guard == null) {
            return 1.0;
        }
        if (attack == guard) {
            return MATCHING_GUARD_MULTIPLIER;
        }
        if (isAdjacent(attack, guard)) {
            return ADJACENT_GUARD_MULTIPLIER;
        }
        return 1.0;
    }

    private static boolean isAdjacent(AttackDirection attack, AttackDirection guard) {
        return (attack == AttackDirection.FRONT && (guard == AttackDirection.LEFT || guard == AttackDirection.RIGHT))
                || (attack == AttackDirection.LEFT && (guard == AttackDirection.FRONT || guard == AttackDirection.OVERHEAD))
                || (attack == AttackDirection.RIGHT && (guard == AttackDirection.FRONT || guard == AttackDirection.OVERHEAD))
                || (attack == AttackDirection.OVERHEAD && (guard == AttackDirection.LEFT || guard == AttackDirection.RIGHT))
                || (attack == AttackDirection.THRUST && guard == AttackDirection.FRONT);
    }
}
