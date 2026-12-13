package com.medievalcombat.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CombatStatusScreen extends Screen {
    public CombatStatusScreen() {
        super(Component.translatable("screen.medievalcombat.status.title"));
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gui);
        Player player = this.minecraft == null ? null : this.minecraft.player;
        int center = this.width / 2;
        int top = Math.max(24, this.height / 2 - 92);
        int left = center - 118;

        gui.fill(left, top, left + 236, top + 184, 0xE8201B17);
        gui.fill(left, top, left + 236, top + 2, 0xFFD0A45C);
        gui.drawCenteredString(this.font, this.title, center, top + 12, 0xFFFFD98A);

        if (player != null) {
            drawLine(gui, left + 14, top + 36, "Salud", format(player.getHealth(), player.getMaxHealth()));
            drawLine(gui, left + 14, top + 51, "Armadura", Integer.toString(player.getArmorValue()));
            drawLine(gui, left + 14, top + 66, "Absorción", format(player.getAbsorptionAmount(), 20.0F));
            drawLine(gui, left + 14, top + 81, "Resistencia", player.isAlive() ? "Activo" : "Incapacitado");

            ItemStack weapon = player.getMainHandItem();
            String weaponName = weapon.isEmpty() ? "Ninguna" : weapon.getHoverName().getString();
            drawLine(gui, left + 14, top + 101, "Mano principal", weaponName);

            gui.drawString(this.font, "Efectos y lesiones activas", left + 14, top + 122, 0xFFE2C27A);
            int y = top + 137;
            if (player.getActiveEffects().isEmpty()) {
                gui.drawString(this.font, "Sin efectos activos", left + 18, y, 0xFFB8B8B8);
            } else {
                for (MobEffectInstance effect : player.getActiveEffects()) {
                    if (y > top + 169) break;
                    String line = effect.getEffect().getDisplayName().getString()
                            + "  " + formatDuration(effect.getDuration());
                    gui.drawString(this.font, line, left + 18, y, 0xFFE8E0D0);
                    y += 12;
                }
            }
        } else {
            gui.drawCenteredString(this.font, "Estado no disponible", center, top + 80, 0xFFFFFFFF);
        }

        gui.drawCenteredString(this.font, "ESC: cerrar", center, top + 173, 0xFFAAAAAA);
        super.render(gui, mouseX, mouseY, partialTick);
    }

    private void drawLine(GuiGraphics gui, int x, int y, String label, String value) {
        gui.drawString(this.font, label, x, y, 0xFFBDB5A7);
        gui.drawString(this.font, value, x + 126, y, 0xFFFFFFFF);
    }

    private static String format(float value, float max) {
        return String.format(java.util.Locale.ROOT, "%.1f / %.1f", value, max);
    }

    private static String formatDuration(int ticks) {
        int seconds = Math.max(0, ticks) / 20;
        return seconds / 60 + ":" + String.format(java.util.Locale.ROOT, "%02d", seconds % 60);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
