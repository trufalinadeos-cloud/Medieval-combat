package com.medievalcombat.combat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Reads the vanilla shield and applies a directional first-pass block. */
public final class ShieldResolver {
    private ShieldResolver() {}

    public static ShieldProfile resolve(Player player) {
        if (player == null) return ShieldProfile.NONE;
        // Merely carrying a shield must not grant passive damage reduction.
        // The shield only protects while Minecraft reports an active block use.
        if (!player.isBlocking()) return ShieldProfile.NONE;
        ItemStack activeUse = player.getUseItem();
        return activeUse.is(Items.SHIELD) ? ShieldProfile.VANILLA_WOODEN : ShieldProfile.NONE;
    }

    public static void damageShield(Player player, double impactDamage) {
        if (player == null || player.level().isClientSide || !player.isBlocking()
                || !Double.isFinite(impactDamage) || impactDamage < 1.0D) return;
        ItemStack activeUse = player.getUseItem();
        if (!activeUse.is(Items.SHIELD)) return;
        int wear = Math.max(1, Math.min(3, (int) Math.ceil(impactDamage / 7.0D)));
        activeUse.hurtAndBreak(wear, player,
                broken -> player.broadcastBreakEvent(player.getUsedItemHand()));
    }

    public static double damageMultiplier(ShieldProfile shield, AttackDirection attack,
            AttackDirection guard, DamageType damageType) {
        if (shield == null || !shield.present() || guard == null) return 1.0D;
        double directionalCoverage = switch (attack) {
            case OVERHEAD -> shield.coverage() * 0.55D;
            case THRUST -> shield.coverage() * 0.80D;
            default -> shield.coverage();
        };
        if (guard != attack) {
            boolean adjacent = (attack == AttackDirection.LEFT || attack == AttackDirection.RIGHT)
                    && (guard == AttackDirection.FRONT || guard == AttackDirection.LEFT
                    || guard == AttackDirection.RIGHT);
            if (!adjacent) return 1.0D;
            directionalCoverage *= 0.25D;
        }
        double residual = damageType == DamageType.BLUNT
                ? shield.bluntTransmission() : 0.12D;
        return 1.0D - directionalCoverage * (1.0D - residual);
    }
}
