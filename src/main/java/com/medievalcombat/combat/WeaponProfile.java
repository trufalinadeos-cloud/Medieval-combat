package com.medievalcombat.combat;

import net.minecraft.world.item.ItemStack;

import com.medievalcombat.registry.ModItems;

/** Provisional weapon physics and damage profiles. */
public record WeaponProfile(double massKg, double baseDamage, double reach,
        double swingSpeed, double balancePointMeters, double knockbackScale, DamageType defaultDamageType) {
    public static final WeaponProfile LONGSWORD =
            new WeaponProfile(1.45D, 6.0D, 3.75D, 5.2D, 0.42D, 1.0D, DamageType.CUTTING);
    public static final WeaponProfile WARHAMMER =
            new WeaponProfile(2.30D, 7.2D, 3.25D, 4.1D, 0.68D, 1.25D, DamageType.BLUNT);
    public static final WeaponProfile BATTLEAXE =
            new WeaponProfile(2.10D, 8.0D, 3.35D, 4.3D, 0.62D, 1.20D, DamageType.CUTTING);
    public static final WeaponProfile MACE =
            new WeaponProfile(1.75D, 6.8D, 3.10D, 4.8D, 0.55D, 1.15D, DamageType.BLUNT);
    public static final WeaponProfile SPEAR =
            new WeaponProfile(1.65D, 5.4D, 4.35D, 4.6D, 0.48D, 0.85D, DamageType.PIERCING);
    public static final WeaponProfile DAGGER =
            new WeaponProfile(0.48D, 3.2D, 2.45D, 7.2D, 0.16D, 0.55D, DamageType.CUTTING);

    public WeaponProfile {
        if (!positive(massKg) || !positive(baseDamage) || !positive(reach)
                || !positive(swingSpeed) || !Double.isFinite(balancePointMeters)
                || balancePointMeters < 0.0D || !positive(knockbackScale)
                || defaultDamageType == null) {
            throw new IllegalArgumentException("Invalid weapon profile");
        }
    }

    public static WeaponProfile resolve(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        if (stack.is(ModItems.LONGSWORD.get())) return LONGSWORD;
        if (stack.is(ModItems.WARHAMMER.get())) return WARHAMMER;
        if (stack.is(ModItems.BATTLEAXE.get())) return BATTLEAXE;
        if (stack.is(ModItems.MACE.get())) return MACE;
        if (stack.is(ModItems.SPEAR.get())) return SPEAR;
        if (stack.is(ModItems.DAGGER.get())) return DAGGER;
        return null;
    }

    private static boolean positive(double value) {
        return Double.isFinite(value) && value > 0.0D;
    }
}
