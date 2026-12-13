package com.medievalcombat.client;

import com.medievalcombat.MedievalCombat;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD,
        value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class CombatStatusKey {
    public static final KeyMapping OPEN_STATUS = new KeyMapping(
            "key.medievalcombat.status", GLFW.GLFW_KEY_K, "key.categories.misc");

    private CombatStatusKey() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_STATUS);
    }
}
