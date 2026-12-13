package com.medievalcombat.combat;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Basic self-treatment using bandages and splints. */
@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class MedicalTreatmentEvents {
    private MedicalTreatmentEvents() {}

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity().level().isClientSide) return;
        var stack = event.getItemStack();
        boolean treated;
        String message;
        if (stack.is(ModItems.BANDAGE.get())) {
            treated = BleedingManager.treat(event.getEntity())
                    || PersistentInjuryManager.treatMostSevere(event.getEntity(), false);
            message = "Aplicaste una venda.";
        } else if (stack.is(ModItems.SPLINT.get())) {
            treated = PersistentInjuryManager.treatMostSevere(event.getEntity(), true);
            message = "Ajustaste una férula.";
        } else {
            return;
        }

        if (!treated) {
            event.getEntity().displayClientMessage(
                    Component.literal("No tenés una hemorragia ni una lesión adecuada para tratar."), true);
            return;
        }
        stack.shrink(1);
        event.getEntity().displayClientMessage(Component.literal(message), true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
