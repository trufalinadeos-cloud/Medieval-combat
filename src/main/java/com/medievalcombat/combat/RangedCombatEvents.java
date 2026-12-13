package com.medievalcombat.combat;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Applies the longbow's draw-force profile to arrows after vanilla bow release.
 * Vanilla bow charging, ammunition and enchantments remain in control.
 */
@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class RangedCombatEvents {
    private static final String PENDING_DRAW = "medievalcombat_pending_longbow_draw";

    private RangedCombatEvents() {}

    @SubscribeEvent
    public static void onArrowLoose(ArrowLooseEvent event) {
        if (!event.getBow().is(ModItems.LONGBOW.get()) || event.getEntity().level().isClientSide) return;
        float draw = Math.max(0.0F, Math.min(1.0F, event.getCharge() / 20.0F));
        event.getEntity().getPersistentData().putFloat(PENDING_DRAW, draw);
    }

    @SubscribeEvent
    public static void onArrowJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow) || arrow.level().isClientSide
                || !(arrow.getOwner() instanceof Player player)
                || (!player.getMainHandItem().is(ModItems.LONGBOW.get())
                && !player.getMainHandItem().is(ModItems.CROSSBOW.get()))) return;

        boolean crossbow = player.getMainHandItem().is(ModItems.CROSSBOW.get());
        var data = player.getPersistentData();
        float draw = crossbow ? 1.0F : data.contains(PENDING_DRAW) ? data.getFloat(PENDING_DRAW) : 1.0F;
        data.remove(PENDING_DRAW);
        RangedWeaponProfile profile = crossbow ? RangedWeaponProfile.CROSSBOW : RangedWeaponProfile.LONGBOW;
        float velocityScale = crossbow ? (float) profile.projectileVelocityMultiplier()
                : (float) (0.88D + 0.34D * draw * profile.projectileVelocityMultiplier());
        double damageScale = crossbow ? profile.damageMultiplier()
                : 0.82D + 0.30D * draw * profile.damageMultiplier();
        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(velocityScale));
        arrow.setBaseDamage(arrow.getBaseDamage() * damageScale);
    }
}
