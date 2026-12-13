package com.medievalcombat.combat;

import com.medievalcombat.MedievalCombat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Persistent, save-backed injury timers. These are coarse gameplay injuries,
 * not permanent anatomical damage or a medical simulation.
 */
@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class PersistentInjuryManager {
    private static final String ROOT = "medievalcombat_injuries";
    private static final int MAX_SEVERITY = 3;
    private static final int MAX_DURATION = 12000;

    private PersistentInjuryManager() {}

    public static void addInjury(LivingEntity entity, BodyRegion region, double damage) {
        if (entity == null || region == null || region == BodyRegion.UNKNOWN
                || !Double.isFinite(damage) || damage < 1.5D || entity.level().isClientSide) return;

        CompoundTag root = entity.getPersistentData().getCompound(ROOT);
        CompoundTag injury = root.getCompound(region.name());
        int addedSeverity = damage >= 7.0D ? 2 : 1;
        int severity = Math.min(MAX_SEVERITY, injury.getInt("severity") + addedSeverity);
        int duration = Math.min(MAX_DURATION,
                injury.getInt("remaining") + 1200 + (int) Math.ceil(damage * 180.0D));
        injury.putInt("severity", severity);
        injury.putInt("remaining", duration);
        root.put(region.name(), injury);
        entity.getPersistentData().put(ROOT, root);
    }

    public static int highestSeverity(LivingEntity entity) {
        if (entity == null) return 0;
        CompoundTag root = entity.getPersistentData().getCompound(ROOT);
        int highest = 0;
        for (BodyRegion region : BodyRegion.values()) {
            if (region == BodyRegion.UNKNOWN || !root.contains(region.name(), Tag.TAG_COMPOUND)) continue;
            highest = Math.max(highest, root.getCompound(region.name()).getInt("severity"));
        }
        return highest;
    }

    public static int injuryCount(LivingEntity entity) {
        if (entity == null) return 0;
        CompoundTag root = entity.getPersistentData().getCompound(ROOT);
        int count = 0;
        for (BodyRegion region : BodyRegion.values()) {
            if (region != BodyRegion.UNKNOWN && root.contains(region.name(), Tag.TAG_COMPOUND)) count++;
        }
        return count;
    }

    public static boolean treatMostSevere(LivingEntity entity, boolean legsOnly) {
        if (entity == null || entity.level().isClientSide) return false;
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(ROOT, Tag.TAG_COMPOUND)) return false;
        CompoundTag root = data.getCompound(ROOT);

        BodyRegion selected = null;
        int highestSeverity = 0;
        for (BodyRegion region : BodyRegion.values()) {
            if (region == BodyRegion.UNKNOWN) continue;
            if (legsOnly && region != BodyRegion.LEFT_LEG && region != BodyRegion.RIGHT_LEG) continue;
            if (!root.contains(region.name(), Tag.TAG_COMPOUND)) continue;
            int severity = root.getCompound(region.name()).getInt("severity");
            if (severity > highestSeverity) {
                highestSeverity = severity;
                selected = region;
            }
        }
        if (selected == null) return false;

        CompoundTag injury = root.getCompound(selected.name());
        int severity = injury.getInt("severity") - 1;
        int recovery = injury.getInt("remaining") - (legsOnly ? 3600 : 2400);
        if (severity <= 0 || recovery <= 0) root.remove(selected.name());
        else {
            injury.putInt("severity", severity);
            injury.putInt("remaining", recovery);
            root.put(selected.name(), injury);
        }
        if (root.isEmpty()) data.remove(ROOT);
        else data.put(ROOT, root);
        return true;
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !entity.isAlive()) return;
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(ROOT, Tag.TAG_COMPOUND)) return;

        CompoundTag root = data.getCompound(ROOT);
        for (BodyRegion region : BodyRegion.values()) {
            if (region == BodyRegion.UNKNOWN || !root.contains(region.name(), CompoundTag.TAG_COMPOUND)) continue;
            CompoundTag injury = root.getCompound(region.name());
            int remaining = injury.getInt("remaining") - 1;
            int severity = injury.getInt("severity");
            if (remaining <= 0 || severity <= 0) {
                root.remove(region.name());
                continue;
            }
            injury.putInt("remaining", remaining);
            root.put(region.name(), injury);
            applyFunctionalPenalty(entity, region, severity);
        }
        if (root.isEmpty()) data.remove(ROOT);
        else data.put(ROOT, root);
    }

    private static void applyFunctionalPenalty(LivingEntity entity, BodyRegion region, int severity) {
        int amplifier = Math.min(2, Math.max(0, severity - 1));
        switch (region) {
            case LEFT_LEG, RIGHT_LEG ->
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                            12, amplifier, false, true, true));
            case LEFT_ARM, RIGHT_ARM, LEFT_HAND, RIGHT_HAND ->
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
                            12, amplifier, false, true, true));
            case HEAD, NECK -> {
                if (severity >= 2) {
                    entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION,
                            30, amplifier, false, true, true));
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
                            30, amplifier, false, true, true));
                }
            }
            case TORSO -> {
                if (severity >= 2) {
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
                            30, amplifier, false, true, true));
                }
            }
            default -> {
                // Head, neck and torso retain an injury record without a crude status-effect penalty.
            }
        }
    }
}
