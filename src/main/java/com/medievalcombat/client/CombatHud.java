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
    private CombatHud() {}

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (!ClientCombatControls.isHoldingLongsword()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;

        var gui = event.getGuiGraphics();
        int centerX = event.getWindow().getGuiScaledWidth() / 2;
        int baseY = event.getWindow().getGuiScaledHeight() - 48;

        AttackDirection active = ClientCombatControls.getPreviewDirection() != null
                ? ClientCombatControls.getPreviewDirection()
                : ClientCombatControls.getSelectedGuard();

        gui.drawCenteredString(minecraft.font,
                Component.literal("GUARDIA"), centerX, baseY - 19, 0xFFE2C27A);

        drawDirection(gui, minecraft, centerX - 30, baseY, "←", AttackDirection.LEFT, active);
        drawDirection(gui, minecraft, centerX, baseY - 17, "↑", AttackDirection.OVERHEAD, active);
        drawDirection(gui, minecraft, centerX + 30, baseY, "→", AttackDirection.RIGHT, active);

        if (active == AttackDirection.FRONT || active == AttackDirection.THRUST) {
            gui.fill(centerX - 9, baseY + 12, centerX + 9, baseY + 30, 0xAA9B713B);
        }
        gui.drawCenteredString(minecraft.font, "↓", centerX, baseY + 15,
                active == AttackDirection.FRONT || active == AttackDirection.THRUST ? 0xFFFFE5A0 : 0xFFB8B8B8);

        if (ClientCombatControls.isSelectingGuard()) {
            gui.drawCenteredString(minecraft.font, Component.literal("MANTENÉ Y MOVÉ PARA ELEGIR"),
                    centerX, baseY + 34, 0xFFFFFFFF);
        }
    }

    private static void drawDirection(net.minecraft.client.gui.GuiGraphics gui, Minecraft minecraft,
                                      int x, int y, String symbol, AttackDirection direction,
                                      AttackDirection active) {
        boolean selected = direction == active;
        int color = selected ? 0xFFFFD36A : 0xFFB8B8B8;
        if (selected) gui.fill(x - 10, y - 3, x + 10, y + 15, 0xAA6F4C20);
        gui.drawCenteredString(minecraft.font, symbol, x, y, color);
    }
}
