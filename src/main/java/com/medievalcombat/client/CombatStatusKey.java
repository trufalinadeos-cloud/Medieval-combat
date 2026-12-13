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
            "key.medievalcombat.status", GLFW.GLFW_KEY_J, "key.categories.misc");
    public static final KeyMapping ATTACK_LEFT = new KeyMapping(
            "key.medievalcombat.attack_left", GLFW.GLFW_KEY_Z, "key.categories.misc");
    public static final KeyMapping ATTACK_RIGHT = new KeyMapping(
            "key.medievalcombat.attack_right", GLFW.GLFW_KEY_X, "key.categories.misc");
    public static final KeyMapping ATTACK_OVERHEAD = new KeyMapping(
            "key.medievalcombat.attack_overhead", GLFW.GLFW_KEY_C, "key.categories.misc");
    public static final KeyMapping ATTACK_THRUST = new KeyMapping(
            "key.medievalcombat.attack_thrust", GLFW.GLFW_KEY_V, "key.categories.misc");

    public static final KeyMapping GUARD_LEFT = new KeyMapping(
            "key.medievalcombat.guard_left", GLFW.GLFW_KEY_G, "key.categories.misc");
    public static final KeyMapping GUARD_RIGHT = new KeyMapping(
            "key.medievalcombat.guard_right", GLFW.GLFW_KEY_H, "key.categories.misc");
    public static final KeyMapping GUARD_OVERHEAD = new KeyMapping(
            "key.medievalcombat.guard_overhead", GLFW.GLFW_KEY_B, "key.categories.misc");
    public static final KeyMapping GUARD_FRONT = new KeyMapping(
            "key.medievalcombat.guard_front", GLFW.GLFW_KEY_N, "key.categories.misc");
    public static final KeyMapping GUARD_CLEAR = new KeyMapping(
            "key.medievalcombat.guard_clear", GLFW.GLFW_KEY_M, "key.categories.misc");

    private CombatStatusKey() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_STATUS);
        event.register(ATTACK_LEFT);
        event.register(ATTACK_RIGHT);
        event.register(ATTACK_OVERHEAD);
        event.register(ATTACK_THRUST);
        event.register(GUARD_LEFT);
        event.register(GUARD_RIGHT);
        event.register(GUARD_OVERHEAD);
        event.register(GUARD_FRONT);
        event.register(GUARD_CLEAR);
    }
}
