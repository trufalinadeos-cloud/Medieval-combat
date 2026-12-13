package com.medievalcombat.client;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.combat.AttackDirection;
import com.medievalcombat.network.CombatNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Mouse-flick controls. A click starts sampling relative mouse movement;
 * releasing the button submits the chosen direction to the server.
 */
@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class ClientCombatControls {
    private static boolean wasLeftDown;
    private static boolean wasRightDown;
    private static double lastMouseX;
    private static double lastMouseY;
    private static double leftDeltaX;
    private static double leftDeltaY;
    private static double rightDeltaX;
    private static double rightDeltaY;

    private ClientCombatControls() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            wasLeftDown = false;
            wasRightDown = false;
            return;
        }

        long window = minecraft.getWindow().getWindow();
        boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

        double[] mouseX = new double[1];
        double[] mouseY = new double[1];
        GLFW.glfwGetCursorPos(window, mouseX, mouseY);

        if (leftDown && !wasLeftDown) {
            leftDeltaX = 0.0D;
            leftDeltaY = 0.0D;
        }
        if (rightDown && !wasRightDown) {
            rightDeltaX = 0.0D;
            rightDeltaY = 0.0D;
        }

        double dx = mouseX[0] - lastMouseX;
        double dy = mouseY[0] - lastMouseY;
        if (leftDown && wasLeftDown) {
            leftDeltaX += dx;
            leftDeltaY += dy;
        }
        if (rightDown && wasRightDown) {
            rightDeltaX += dx;
            rightDeltaY += dy;
        }

        if (!leftDown && wasLeftDown) {
            AttackDirection direction = directionFromFlick(leftDeltaX, leftDeltaY);
            if (direction != null) CombatNetwork.sendInput(direction, null);
        }

        if (!rightDown && wasRightDown) {
            // A short right-click without a directional flick clears the guard.
            AttackDirection guard = directionFromFlick(rightDeltaX, rightDeltaY);
            CombatNetwork.sendInput(null, guard);
        }

        lastMouseX = mouseX[0];
        lastMouseY = mouseY[0];
        wasLeftDown = leftDown;
        wasRightDown = rightDown;
    }

    private static AttackDirection directionFromFlick(double dx, double dy) {
        final double threshold = 8.0D;
        if (Math.abs(dx) < threshold && Math.abs(dy) < threshold) return null;

        if (Math.abs(dx) > Math.abs(dy)) {
            return dx < 0.0D ? AttackDirection.LEFT : AttackDirection.RIGHT;
        }
        // Moving the mouse upward performs an overhead strike/guard;
        // moving it downward performs a thrust/front-line action.
        return dy < 0.0D ? AttackDirection.OVERHEAD : AttackDirection.THRUST;
    }
}
