package com.medievalcombat.combat;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Resolves layered material protection over coarse anatomical coverage zones. */
public final class ArmorResolver {
    private static final ArmorProfile UNKNOWN_ARMOR =
            new ArmorProfile(0.25D, 0.15D, 0.20D, 0.85D);

    private ArmorResolver() {}

    public static ArmorProfile resolve(LivingEntity entity, BodyRegion region) {
        if (entity == null || region == null || region == BodyRegion.UNKNOWN) return ArmorProfile.NONE;
        Set<EquipmentSlot> coveredSlots = coveredSlots(region);
        double remainingCut = 1.0D;
        double remainingPierce = 1.0D;
        double remainingBlunt = 1.0D;

        for (EquipmentSlot slot : coveredSlots) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armorItem)) continue;
            ArmorProfile profile = profileFor(armorItem);
            remainingCut *= 1.0D - profile.cuttingResistance();
            remainingPierce *= 1.0D - profile.piercingResistance();
            remainingBlunt *= (1.0D - profile.bluntResistance()) + profile.bluntResistance() * profile.bluntTransmission();
        }
        return new ArmorProfile(1.0D - remainingCut, 1.0D,
                1.0D - remainingPierce, clamp(remainingBlunt));
    }

    /**
     * Applies wear to armor that actually covers the struck region. Cutting
     * attacks wear mail/padding less than heavy impacts; blunt trauma stresses
     * rigid plates more strongly. Values are gameplay durability points.
     */
    public static void damageArmorForHit(LivingEntity entity, BodyRegion region,
            DamageType type, double impactDamage) {
        if (entity == null || region == null || type == null || entity.level().isClientSide
                || !Double.isFinite(impactDamage) || impactDamage < 2.0D) return;
        for (EquipmentSlot slot : coveredSlots(region)) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem)) continue;
            double wearScale = switch (type) {
                case CUTTING -> 0.30D;
                case PIERCING -> 0.55D;
                case BLUNT -> 0.85D;
            };
            int durabilityDamage = Math.max(1, Math.min(4, (int) Math.ceil(impactDamage * wearScale / 5.0D)));
            stack.hurtAndBreak(durabilityDamage, entity, broken -> broken.broadcastBreakEvent(slot));
        }
    }

    private static Set<EquipmentSlot> coveredSlots(BodyRegion region) {
        return switch (region) {
            case HEAD -> EnumSet.of(EquipmentSlot.HEAD);
            case NECK -> EnumSet.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST);
            case TORSO, LEFT_ARM, RIGHT_ARM -> EnumSet.of(EquipmentSlot.CHEST);
            case LEFT_LEG, RIGHT_LEG -> EnumSet.of(EquipmentSlot.LEGS, EquipmentSlot.FEET);
            case LEFT_HAND, RIGHT_HAND, UNKNOWN -> EnumSet.noneOf(EquipmentSlot.class);
        };
    }

    private static ArmorProfile profileFor(ArmorItem armorItem) {
        String material = armorItem.getMaterial().getName().toLowerCase(Locale.ROOT);
        List<ArmorLayer> layers = switch (material) {
            case "leather" -> List.of(ArmorLayer.PADDED);
            case "gold" -> List.of(ArmorLayer.PADDED, ArmorLayer.LIGHT_PLATE);
            case "chainmail" -> List.of(ArmorLayer.PADDED, ArmorLayer.MAIL);
            case "iron" -> List.of(ArmorLayer.PADDED, ArmorLayer.MAIL, ArmorLayer.IRON_PLATE);
            case "diamond" -> List.of(ArmorLayer.PADDED, ArmorLayer.MAIL, ArmorLayer.HARD_PLATE);
            case "netherite" -> List.of(ArmorLayer.PADDED, ArmorLayer.MAIL, ArmorLayer.HARD_PLATE);
            case "turtle" -> List.of(ArmorLayer.PADDED, ArmorLayer.SHELL);
            default -> null;
        };
        if (layers == null) return UNKNOWN_ARMOR;

        double remainingCut = 1.0D;
        double remainingPierce = 1.0D;
        double remainingBlunt = 1.0D;
        for (ArmorLayer layer : layers) {
            remainingCut *= 1.0D - layer.cutting();
            remainingPierce *= 1.0D - layer.piercing();
            remainingBlunt *= (1.0D - layer.blunt()) + layer.blunt() * layer.bluntTransmission();
        }
        // A composite layer profile stores its final blunt transmission directly.
        return new ArmorProfile(1.0D - remainingCut, 1.0D,
                1.0D - remainingPierce, clamp(remainingBlunt));
    }

    private static double clamp(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }
}
