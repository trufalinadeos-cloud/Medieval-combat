package com.medievalcombat.combat;

import com.medievalcombat.MedievalCombat;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class LongswordCombatEvents {
    private LongswordCombatEvents() {}

    @SubscribeEvent
    public static void onVanillaAttack(AttackEntityEvent event) {
        // Every registered melee weapon uses the directional server-authoritative
        // combat pipeline. Cancel vanilla damage to prevent duplicate hits.
        if (WeaponProfile.resolve(event.getEntity().getMainHandItem()) != null) {
            event.setCanceled(true);
        }
    }
}
