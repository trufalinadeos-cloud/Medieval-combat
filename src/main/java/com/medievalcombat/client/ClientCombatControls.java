package com.medievalcombat.client;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.combat.AttackDirection;
import com.medievalcombat.network.CombatNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class ClientCombatControls {
    private static boolean wasRightDown;
    private static double lastMouseX, lastMouseY;
    private static double rightDeltaX, rightDeltaY;

    private ClientCombatControls() {}

    /**
     * Use Forge's interaction-key event instead of polling GLFW for attacks.
     * This follows Minecraft's attack action and is more compatible with
     * launchers that translate touch controls into game key mappings.
     */
    @SubscribeEvent
    public static void onAttackInput(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.isAttack() || minecraft.player == null || minecraft.screen != null
                || !minecraft.player.getMainHandItem().is(com.medievalcombat.registry.ModItems.LONGSWORD.get())) {
            return;
        }

        event.setCanceled(true);
        event.setSwingHand(true);
        CombatNetwork.sendInput(AttackDirection.FRONT, null);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            wasRightDown = false;
            return;
        }

        long window = minecraft.getWindow().getWindow();
        boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        double[] mouseX = new double[1], mouseY = new double[1];
        GLFW.glfwGetCursorPos(window, mouseX, mouseY);
        if (rightDown && !wasRightDown) { rightDeltaX = 0.0D; rightDeltaY = 0.0D; }
        double dx = mouseX[0] - lastMouseX, dy = mouseY[0] - lastMouseY;
        if (rightDown && wasRightDown) { rightDeltaX += dx; rightDeltaY += dy; }

        if (!rightDown && wasRightDown) {
            AttackDirection guard = directionFromFlick(rightDeltaX, rightDeltaY);
            CombatNetwork.sendInput(null, guard);
        }
        lastMouseX = mouseX[0]; lastMouseY = mouseY[0];
        wasRightDown = rightDown;
    }

    private static AttackDirection directionFromFlick(double dx, double dy) {
        final double threshold = 8.0D;
        if (Math.abs(dx) < threshold && Math.abs(dy) < threshold) return null;
        if (Math.abs(dx) > Math.abs(dy)) return dx < 0.0D ? AttackDirection.LEFT : AttackDirection.RIGHT;
        if (dy < 0.0D) return AttackDirection.OVERHEAD;
        return AttackDirection.FRONT;
    }
}
