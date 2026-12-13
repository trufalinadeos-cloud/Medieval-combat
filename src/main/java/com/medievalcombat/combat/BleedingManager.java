package com.medievalcombat.combat;

import com.medievalcombat.MedievalCombat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Save-backed external bleeding caused by sufficiently severe cutting or piercing hits. */
@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class BleedingManager {
    private static final String ROOT = "medievalcombat_bleeding";
    private static final int MAX_SEVERITY = 3;
    private static final int MAX_DURATION = 6000;

    private BleedingManager() {}

    public static void addBleeding(LivingEntity entity, DamageType type, double damage) {
        if (entity == null || type == DamageType.BLUNT || !Double.isFinite(damage)
                || damage < 2.5D || entity.level().isClientSide || !entity.isAlive()) return;
        CompoundTag root = entity.getPersistentData().getCompound(ROOT);
        int severity = Math.min(MAX_SEVERITY, root.getInt("severity") + (damage >= 7.0D ? 2 : 1));
        int remaining = Math.min(MAX_DURATION,
                root.getInt("remaining") + 600 + (int) Math.ceil(damage * 90.0D));
        root.putInt("severity", severity);
        root.putInt("remaining", remaining);
        entity.getPersistentData().put(ROOT, root);
    }

    /** A bandage reduces bleeding by one level and shortens its duration. */
    public static boolean treat(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide) return false;
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(ROOT, Tag.TAG_COMPOUND)) return false;
        CompoundTag root = data.getCompound(ROOT);
        int severity = root.getInt("severity") - 1;
        int remaining = root.getInt("remaining") - 1800;
        if (severity <= 0 || remaining <= 0) data.remove(ROOT);
        else {
            root.putInt("severity", severity);
            root.putInt("remaining", remaining);
            data.put(ROOT, root);
        }
        return true;
    }

    public static int severity(LivingEntity entity) {
        if (entity == null) return 0;
        return entity.getPersistentData().getCompound(ROOT).getInt("severity");
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !entity.isAlive()) return;
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(ROOT, Tag.TAG_COMPOUND)) return;
        CompoundTag root = data.getCompound(ROOT);
        int severity = root.getInt("severity");
        int remaining = root.getInt("remaining") - 1;
        if (severity <= 0 || remaining <= 0) {
            data.remove(ROOT);
            return;
        }
        root.putInt("remaining", remaining);
        data.put(ROOT, root);
        if (entity.tickCount % 40 == 0) {
            entity.hurt(entity.damageSources().magic(), 0.35F * severity);
        }
    }
}
