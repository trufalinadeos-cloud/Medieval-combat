package com.medievalcombat.client;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.combat.AttackDirection;
import com.medievalcombat.network.CombatNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientCombatControls {
    private static final String CATEGORY = "key.categories.medievalcombat";

    private static final KeyMapping ATTACK_LEFT = key("attack_left", GLFW.GLFW_KEY_Z);
    private static final KeyMapping ATTACK_RIGHT = key("attack_right", GLFW.GLFW_KEY_X);
    private static final KeyMapping ATTACK_OVERHEAD = key("attack_overhead", GLFW.GLFW_KEY_C);
    private static final KeyMapping THRUST = key("thrust", GLFW.GLFW_KEY_V);

    private static final KeyMapping GUARD_LEFT = key("guard_left", GLFW.GLFW_KEY_J);
    private static final KeyMapping GUARD_RIGHT = key("guard_right", GLFW.GLFW_KEY_K);
    private static final KeyMapping GUARD_OVERHEAD = key("guard_overhead", GLFW.GLFW_KEY_L);
    private static final KeyMapping GUARD_FRONT = key("guard_front", GLFW.GLFW_KEY_I);

    private static AttackDirection activeGuard;

    private ClientCombatControls() {
    }

    private static KeyMapping key(String name, int keyCode) {
        return new KeyMapping("key.medievalcombat." + name,
                InputConstants.Type.KEYSYM, keyCode, CATEGORY);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ATTACK_LEFT);
        event.register(ATTACK_RIGHT);
        event.register(ATTACK_OVERHEAD);
        event.register(THRUST);
        event.register(GUARD_LEFT);
        event.register(GUARD_RIGHT);
        event.register(GUARD_OVERHEAD);
        event.register(GUARD_FRONT);
    }

    @Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() {
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().player == null) return;

            if (ATTACK_LEFT.consumeClick()) CombatNetwork.sendInput(AttackDirection.LEFT, activeGuard);
            if (ATTACK_RIGHT.consumeClick()) CombatNetwork.sendInput(AttackDirection.RIGHT, activeGuard);
            if (ATTACK_OVERHEAD.consumeClick()) CombatNetwork.sendInput(AttackDirection.OVERHEAD, activeGuard);
            if (THRUST.consumeClick()) CombatNetwork.sendInput(AttackDirection.THRUST, activeGuard);

            AttackDirection requestedGuard = null;
            if (GUARD_LEFT.consumeClick()) requestedGuard = AttackDirection.LEFT;
            else if (GUARD_RIGHT.consumeClick()) requestedGuard = AttackDirection.RIGHT;
            else if (GUARD_OVERHEAD.consumeClick()) requestedGuard = AttackDirection.OVERHEAD;
            else if (GUARD_FRONT.consumeClick()) requestedGuard = AttackDirection.FRONT;

            if (requestedGuard != null) {
                activeGuard = activeGuard == requestedGuard ? null : requestedGuard;
                CombatNetwork.sendInput(null, activeGuard);
            }
        }
    }
}
