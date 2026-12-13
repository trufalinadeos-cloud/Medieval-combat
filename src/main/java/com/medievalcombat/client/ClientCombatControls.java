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
    private static boolean wasLeftDown;
    private static boolean pendingMouseAttack;
    private static double lastMouseX, lastMouseY;
    private static double rightDeltaX, rightDeltaY;
    private static double attackDeltaX, attackDeltaY;
    private static AttackDirection selectedGuard;
    private static AttackDirection previewDirection;
    private static AttackDirection attackPreview;

    private ClientCombatControls() {}

    public static AttackDirection getSelectedGuard() { return selectedGuard; }
    public static AttackDirection getPreviewDirection() { return previewDirection; }
    public static AttackDirection getAttackPreview() { return attackPreview; }
    public static boolean isSelectingGuard() { return wasRightDown; }
    public static boolean isSelectingAttack() { return pendingMouseAttack; }

    public static boolean isHoldingCombatWeapon() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null
                && com.medievalcombat.combat.WeaponProfile.resolve(minecraft.player.getMainHandItem()) != null;
    }

    @SubscribeEvent
    public static void onAttackInput(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.isAttack() || minecraft.player == null || minecraft.screen != null
                || !isHoldingCombatWeapon()) return;

        event.setCanceled(true);
        event.setSwingHand(true);

        long window = minecraft.getWindow().getWindow();
        boolean mouseDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (mouseDown) {
            pendingMouseAttack = true;
            attackDeltaX = 0.0D;
            attackDeltaY = 0.0D;
            double[] x = new double[1], y = new double[1];
            GLFW.glfwGetCursorPos(window, x, y);
            lastMouseX = x[0];
            lastMouseY = y[0];
        } else {
            // Touch controls and non-mouse input use a reliable frontal attack.
            DirectionalCombatAnimation.start(AttackDirection.FRONT);
            CombatNetwork.sendInput(AttackDirection.FRONT, null);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null && CombatStatusKey.OPEN_STATUS.consumeClick()) {
            minecraft.setScreen(new CombatStatusScreen());
            return;
        }
        if (minecraft.screen == null && minecraft.player != null && isHoldingCombatWeapon()) {
            AttackDirection touchAttack = consumeDirectionalAttack();
            if (touchAttack != null) {
                minecraft.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                DirectionalCombatAnimation.start(touchAttack);
                CombatNetwork.sendInput(touchAttack, null);
            }
        }
        if (minecraft.screen == null && minecraft.player != null && isHoldingCombatWeapon()) {
            if (CombatStatusKey.GUARD_CLEAR.consumeClick()) {
                selectedGuard = null;
                CombatNetwork.sendInput(null, null);
            } else {
                AttackDirection touchGuard = consumeDirectionalGuard();
                if (touchGuard != null) {
                    selectedGuard = touchGuard;
                    CombatNetwork.sendInput(null, touchGuard);
                }
            }
        }
        if (minecraft.player == null || minecraft.screen != null || !isHoldingCombatWeapon()) {
            wasRightDown = false;
            wasLeftDown = false;
            pendingMouseAttack = false;
            previewDirection = null;
            attackPreview = null;
            return;
        }

        long window = minecraft.getWindow().getWindow();
        boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        double[] mouseX = new double[1], mouseY = new double[1];
        GLFW.glfwGetCursorPos(window, mouseX, mouseY);
        double dx = mouseX[0] - lastMouseX;
        double dy = mouseY[0] - lastMouseY;

        if (pendingMouseAttack) {
            if (leftDown) {
                attackDeltaX += dx;
                attackDeltaY += dy;
                attackPreview = directionFromAttackFlick(attackDeltaX, attackDeltaY);
            } else {
                AttackDirection attack = directionFromAttackFlick(attackDeltaX, attackDeltaY);
                AttackDirection committedAttack = attack == null ? AttackDirection.FRONT : attack;
                DirectionalCombatAnimation.start(committedAttack);
                CombatNetwork.sendInput(committedAttack, null);
                pendingMouseAttack = false;
                attackPreview = null;
            }
        }

        if (rightDown && !wasRightDown) {
            rightDeltaX = 0.0D;
            rightDeltaY = 0.0D;
        }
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
            } else {
                selectedGuard = null;
                CombatNetwork.sendInput(null, null);
            }
            previewDirection = null;
        }

        lastMouseX = mouseX[0];
        lastMouseY = mouseY[0];
        wasLeftDown = leftDown;
        wasRightDown = rightDown;
    }

    private static AttackDirection consumeDirectionalGuard() {
        if (CombatStatusKey.GUARD_LEFT.consumeClick()) return AttackDirection.LEFT;
        if (CombatStatusKey.GUARD_RIGHT.consumeClick()) return AttackDirection.RIGHT;
        if (CombatStatusKey.GUARD_OVERHEAD.consumeClick()) return AttackDirection.OVERHEAD;
        if (CombatStatusKey.GUARD_FRONT.consumeClick()) return AttackDirection.FRONT;
        return null;
    }

    private static AttackDirection consumeDirectionalAttack() {
        if (CombatStatusKey.ATTACK_LEFT.consumeClick()) return AttackDirection.LEFT;
        if (CombatStatusKey.ATTACK_RIGHT.consumeClick()) return AttackDirection.RIGHT;
        if (CombatStatusKey.ATTACK_OVERHEAD.consumeClick()) return AttackDirection.OVERHEAD;
        if (CombatStatusKey.ATTACK_THRUST.consumeClick()) return AttackDirection.THRUST;
        return null;
    }

    private static AttackDirection directionFromAttackFlick(double dx, double dy) {
        final double threshold = 12.0D;
        if (Math.abs(dx) < threshold && Math.abs(dy) < threshold) return null;
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx < 0.0D ? AttackDirection.LEFT : AttackDirection.RIGHT;
        }
        return dy < 0.0D ? AttackDirection.OVERHEAD : AttackDirection.THRUST;
    }

    private static AttackDirection directionFromFlick(double dx, double dy) {
        final double threshold = 8.0D;
        if (Math.abs(dx) < threshold && Math.abs(dy) < threshold) return null;
        if (Math.abs(dx) > Math.abs(dy)) return dx < 0.0D ? AttackDirection.LEFT : AttackDirection.RIGHT;
        if (dy < 0.0D) return AttackDirection.OVERHEAD;
        return AttackDirection.FRONT;
    }
}
