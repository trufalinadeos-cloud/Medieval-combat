package com.medievalcombat.combat;

/** Immutable breakdown of one resolved hit. */
public record DamageResult(
        double incomingDamage,
        double afterArmor,
        double finalDamage,
        DamageType damageType,
        AttackDirection attackDirection,
        BodyRegion bodyRegion,
        boolean directionallyBlocked
) {
}
