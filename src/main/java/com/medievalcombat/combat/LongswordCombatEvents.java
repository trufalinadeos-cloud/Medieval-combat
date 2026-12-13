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
        if (event.getEntity().level().isClientSide) return;
        if (event.getEntity().getMainHandItem().is(ModItems.LONGSWORD.get())) {
            // Longsword hits are driven by the mod's directional input packet instead.
            event.setCanceled(true);
        }
    }
}
