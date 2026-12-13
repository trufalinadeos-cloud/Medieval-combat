package com.medievalcombat.combat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Server-authoritative combat stamina stored with the player.
 * Values are gameplay units, not a physiological measurement.
 */
public final class CombatStaminaManager {
    private static final String ROOT = "medievalcombat_stamina";
    private static final String VALUE = "value";
    public static final double MAX_STAMINA = 100.0D;
    private static final double IDLE_REGEN = 0.48D;
    private static final double MOVING_REGEN = 0.24D;
    private static final double GUARD_REGEN = 0.12D;

    private CombatStaminaManager() {}

    public static double get(Player player) {
        if (player == null) return 0.0D;
        CompoundTag data = player.getPersistentData();
        if (!data.contains(ROOT)) return MAX_STAMINA;
        return clamp(data.getCompound(ROOT).getDouble(VALUE));
    }

    public static boolean tryConsume(Player player, WeaponProfile weapon, AttackDirection direction) {
        if (player == null || weapon == null || direction == null || player.level().isClientSide) return false;
        double cost = 9.0D + weapon.massKg() * 3.2D;
        if (direction == AttackDirection.OVERHEAD) cost += 2.0D;
        if (direction == AttackDirection.THRUST) cost += 1.0D;
        double current = get(player);
        if (current + 1.0E-6D < cost) return false;
        set(player, current - cost);
        return true;
    }

    public static void regenerate(Player player, boolean guarding) {
        if (player == null || player.level().isClientSide || !player.isAlive()) return;
        double speed = player.getDeltaMovement().horizontalDistance();
        double regen = guarding ? GUARD_REGEN : speed > 0.08D ? MOVING_REGEN : IDLE_REGEN;
        set(player, Math.min(MAX_STAMINA, get(player) + regen));
    }

    private static void set(Player player, double value) {
        CompoundTag root = player.getPersistentData().getCompound(ROOT);
        root.putDouble(VALUE, clamp(value));
        player.getPersistentData().put(ROOT, root);
    }

    private static double clamp(double value) {
        return Double.isFinite(value) ? Math.max(0.0D, Math.min(MAX_STAMINA, value)) : 0.0D;
    }
}
