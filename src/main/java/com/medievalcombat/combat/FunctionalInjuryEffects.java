package com.medievalcombat.combat;

import net.minecraft.world.entity.LivingEntity;

/** Adds a persistent injury record when a regional hit is sufficiently severe. */
public final class FunctionalInjuryEffects {
    private static final double MINIMUM_EFFECTIVE_DAMAGE = 1.5D;

    private FunctionalInjuryEffects() {}

    public static void apply(LivingEntity target, BodyRegion region, double damage) {
        if (target == null || region == null || !Double.isFinite(damage)
                || damage < MINIMUM_EFFECTIVE_DAMAGE || !target.isAlive()) return;
        PersistentInjuryManager.addInjury(target, region, damage);
    }
}
