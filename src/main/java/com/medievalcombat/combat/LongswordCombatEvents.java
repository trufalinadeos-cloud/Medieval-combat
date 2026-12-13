package com.medievalcombat.combat;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.registry.ModItems;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class LongswordCombatEvents {
    private LongswordCombatEvents() {
    }

    @SubscribeEvent
    public static void onVanillaAttack(AttackEntityEvent event) {
        // Cancel vanilla attack on both logical sides. The custom mouse-flick
        // packet is the only path that applies longsword damage.
        if (event.getEntity().getMainHandItem().is(ModItems.LONGSWORD.get())) {
            event.setCanceled(true);
        }
    }
}
