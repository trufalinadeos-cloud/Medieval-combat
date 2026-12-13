package com.medievalcombat.client;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.combat.AttackDirection;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class CombatHud {
    private static final int PANEL = 0xB8171512;
    private static final int GOLD = 0xFFFFD078;
    private static final int INACTIVE = 0xFFD0C7B8;

    private CombatHud() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (!ClientCombatControls.isHoldingCombatWeapon()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;

        var gui = event.getGuiGraphics();
        int centerX = event.getWindow().getGuiScaledWidth() / 2;
        int baseY = event.getWindow().getGuiScaledHeight() - 80;

        boolean attackMode = ClientCombatControls.isSelectingAttack();
        AttackDirection active = attackMode
                ? ClientCombatControls.getAttackPreview()
                : ClientCombatControls.getPreviewDirection() != null
                    ? ClientCombatControls.getPreviewDirection()
                    : ClientCombatControls.getSelectedGuard();

        String statusLabel = ClientStaminaState.getBleedingSeverity() > 0
                ? "RESISTENCIA  •  HEMORRAGIA"
                : ClientStaminaState.getInjuryCount() > 0 ? "RESISTENCIA  •  LESIONES" : "RESISTENCIA";
        int statusColor = ClientStaminaState.getBleedingSeverity() > 0 ? 0xFFE16A5B : GOLD;
        gui.drawCenteredString(minecraft.font, statusLabel, centerX, baseY - 55, statusColor);
        gui.fill(centerX - 46, baseY - 42, centerX + 46, baseY - 35, PANEL);
        int staminaFill = Math.round(92.0F * com.medievalcombat.client.ClientStaminaState.get() / 100.0F);
        int staminaColor = com.medievalcombat.client.ClientStaminaState.get() < 20.0F
                ? 0xFFB84B42 : 0xFFD4A64E;
        if (staminaFill > 0) gui.fill(centerX - 45, baseY - 41, centerX - 45 + staminaFill, baseY - 36, staminaColor);
        gui.fill(centerX - 62, baseY - 30, centerX + 62, baseY + 43, PANEL);
        gui.fill(centerX - 62, baseY - 30, centerX + 62, baseY - 28, GOLD);
        gui.drawCenteredString(minecraft.font, Component.literal(attackMode ? "ATAQUE" : "GUARDIA"), centerX, baseY - 24, GOLD);

        drawDirection(gui, minecraft, centerX - 32, baseY + 1, "←", AttackDirection.LEFT, active);
        drawDirection(gui, minecraft, centerX, baseY - 13, "↑", AttackDirection.OVERHEAD, active);
        drawDirection(gui, minecraft, centerX + 32, baseY + 1, "→", AttackDirection.RIGHT, active);
        drawDirection(gui, minecraft, centerX, baseY + 16, "↓", attackMode ? AttackDirection.THRUST : AttackDirection.FRONT, active);

        if (attackMode) {
            gui.drawCenteredString(minecraft.font, "MOVÉ Y SOLTÁ PARA ATACAR", centerX, baseY + 47, 0xFFFFFFFF);
        } else if (ClientCombatControls.isSelectingGuard()) {
            gui.drawCenteredString(minecraft.font, "MOVÉ PARA ELEGIR", centerX, baseY + 47, 0xFFFFFFFF);
        } else {
            gui.drawCenteredString(minecraft.font, "J  ESTADO", centerX, baseY + 47, 0xFFBDB5A7);
        }
        gui.drawCenteredString(minecraft.font, "ATAQUE: Z ←  X →  C ↑  V ↓", centerX, baseY + 59, 0xFFE8D8B8);
        gui.drawCenteredString(minecraft.font, "GUARDIA: G ←  H →  B ↑  N ↓  M LIBERAR", centerX, baseY + 70, 0xFFBDB5A7);
    }

    private static void drawDirection(net.minecraft.client.gui.GuiGraphics gui, Minecraft minecraft,
                                      int x, int y, String symbol, AttackDirection direction,
                                      AttackDirection active) {
        boolean selected = direction == active;
        int color = selected ? GOLD : INACTIVE;
        if (selected) {
            gui.fill(x - 11, y - 2, x + 11, y + 14, 0xCC76501F);
            gui.fill(x - 11, y - 2, x + 11, y, GOLD);
        }
        gui.drawCenteredString(minecraft.font, symbol, x, y, color);
    }
}
