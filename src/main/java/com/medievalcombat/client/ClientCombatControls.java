package com.medievalcombat.client;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.combat.AttackDirection;
import com.medievalcombat.network.CombatNetwork;
import com.medievalcombat.registry.ModItems;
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
    private static AttackDirection selectedGuard;
    private static AttackDirection previewDirection;

    private ClientCombatControls() {}

    public static AttackDirection getSelectedGuard() { return selectedGuard; }
    public static AttackDirection getPreviewDirection() { return previewDirection; }
    public static boolean isSelectingGuard() { return wasRightDown; }

    public static boolean isHoldingLongsword() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null
                && minecraft.player.getMainHandItem().is(ModItems.LONGSWORD.get());
    }

    @SubscribeEvent
    public static void onAttackInput(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.isAttack() || minecraft.player == null || minecraft.screen != null
                || !isHoldingLongsword()) return;

        event.setCanceled(true);
        event.setSwingHand(true);
        CombatNetwork.sendInput(AttackDirection.FRONT, null);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null && CombatStatusKey.OPEN_STATUS.consumeClick()) {
            minecraft.setScreen(new CombatStatusScreen());
            return;
        }
        if (minecraft.player == null || minecraft.screen != null || !isHoldingLongsword()) {
            wasRightDown = false;
            previewDirection = null;
            return;
        }

        long window = minecraft.getWindow().getWindow();
        boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        double[] mouseX = new double[1], mouseY = new double[1];
        GLFW.glfwGetCursorPos(window, mouseX, mouseY);
        if (rightDown && !wasRightDown) {
            rightDeltaX = 0.0D;
            rightDeltaY = 0.0D;
        }
        double dx = mouseX[0] - lastMouseX, dy = mouseY[0] - lastMouseY;
        if (rightDown && wasRightDown) {
            rightDeltaX += dx;
            rightDeltaY += dy;
            previewDirection = directionFromFlick(rightDeltaX, rightDeltaY);
        }

        if (!rightDown && wasRightDown) {
            AttackDirection guard = directionFromFlick(rightDeltaX, rightDeltaY);
            if (guard != null) {
                selectedGuard = guard;
                CombatNetwork.sendInput(null, guard);
            }
            previewDirection = null;
        }
        lastMouseX = mouseX[0];
        lastMouseY = mouseY[0];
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
