package com.medievalcombat.combat;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * Resolves a conservative first-pass armor profile from equipped vanilla armor.
 * Coverage is deliberately coarse until dedicated armor hitboxes are implemented.
 */
public final class ArmorResolver {
    private static final ArmorProfile UNKNOWN_ARMOR =
            new ArmorProfile(0.25D, 0.15D, 0.20D, 0.85D);

    private ArmorResolver() {}

    public static ArmorProfile resolve(LivingEntity entity, BodyRegion region) {
        if (entity == null || region == null || region == BodyRegion.UNKNOWN) {
            return ArmorProfile.NONE;
        }

        Set<EquipmentSlot> coveredSlots = coveredSlots(region);
        double remainingCut = 1.0D;
        double remainingPierce = 1.0D;
        double remainingBlunt = 1.0D;

        for (EquipmentSlot slot : coveredSlots) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armorItem)) {
                continue;
            }

            ArmorProfile profile = profileFor(armorItem);
            remainingCut *= 1.0D - profile.cuttingResistance();
            remainingPierce *= 1.0D - profile.piercingResistance();
            double bluntMultiplier = (1.0D - profile.bluntResistance())
                    + profile.bluntResistance() * profile.bluntTransmission();
            remainingBlunt *= bluntMultiplier;
        }

        return new ArmorProfile(
                1.0D - remainingCut,
                1.0D,
                1.0D - remainingPierce,
                clamp(remainingBlunt)
        );
    }

    private static Set<EquipmentSlot> coveredSlots(BodyRegion region) {
        return switch (region) {
            case HEAD -> EnumSet.of(EquipmentSlot.HEAD);
            case NECK -> EnumSet.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST);
            case TORSO -> EnumSet.of(EquipmentSlot.CHEST);
            case LEFT_ARM, RIGHT_ARM -> EnumSet.of(EquipmentSlot.CHEST);
            case LEFT_LEG, RIGHT_LEG -> EnumSet.of(EquipmentSlot.LEGS, EquipmentSlot.FEET);
            case LEFT_HAND, RIGHT_HAND, UNKNOWN -> EnumSet.noneOf(EquipmentSlot.class);
        };
    }

    private static ArmorProfile profileFor(ArmorItem armorItem) {
        String material = armorItem.getMaterial().getName().toLowerCase(Locale.ROOT);
        return switch (material) {
            case "leather" -> new ArmorProfile(0.25D, 0.20D, 0.15D, 0.90D);
            case "gold" -> new ArmorProfile(0.45D, 0.12D, 0.25D, 0.85D);
            case "chainmail" -> new ArmorProfile(0.72D, 0.08D, 0.35D, 0.80D);
            case "iron" -> new ArmorProfile(0.78D, 0.45D, 0.65D, 0.55D);
            case "diamond" -> new ArmorProfile(0.88D, 0.55D, 0.72D, 0.45D);
            case "netherite" -> new ArmorProfile(0.90D, 0.60D, 0.75D, 0.40D);
            case "turtle" -> new ArmorProfile(0.50D, 0.25D, 0.20D, 0.85D);
            default -> UNKNOWN_ARMOR;
        };
    }

    private static double clamp(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }
}
