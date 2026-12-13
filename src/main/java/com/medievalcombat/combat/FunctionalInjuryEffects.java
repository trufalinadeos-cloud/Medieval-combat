package com.medievalcombat.combat;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Applies short-lived gameplay consequences for sufficiently strong limb hits.
 * These are provisional effects, not persistent injuries or anatomical simulation.
 */
public final class FunctionalInjuryEffects {
    private static final double MINIMUM_EFFECTIVE_DAMAGE = 1.5D;
    private static final int BASE_DURATION_TICKS = 20;
    private static final int TICKS_PER_DAMAGE = 10;
    private static final int MAX_DURATION_TICKS = 100;

    private FunctionalInjuryEffects() {}

    public static void apply(LivingEntity target, BodyRegion region, double damage) {
        if (target == null || region == null || !Double.isFinite(damage)
                || damage < MINIMUM_EFFECTIVE_DAMAGE || !target.isAlive()) {
            return;
        }

        int duration = Math.min(MAX_DURATION_TICKS,
                BASE_DURATION_TICKS + (int) Math.ceil(damage * TICKS_PER_DAMAGE));

        switch (region) {
            case LEFT_LEG, RIGHT_LEG ->
                    target.addEffect(new MobEffectInstance(
                            MobEffects.MOVEMENT_SLOWDOWN, duration, 0, false, true, true));
            case LEFT_ARM, RIGHT_ARM, LEFT_HAND, RIGHT_HAND ->
                    target.addEffect(new MobEffectInstance(
                            MobEffects.WEAKNESS, duration, 0, false, true, true));
            default -> {
                // Head, neck and torso damage do not yet have functional effects.
            }
        }
    }
}
