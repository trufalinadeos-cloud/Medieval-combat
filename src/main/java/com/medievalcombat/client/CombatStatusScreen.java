package com.medievalcombat.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CombatStatusScreen extends Screen {
    private static final int PANEL = 0xEE171513;
    private static final int PANEL_INNER = 0xCC29231D;
    private static final int GOLD = 0xFFE0B66B;
    private static final int MUTED = 0xFFB7AA98;

    public CombatStatusScreen() {
        super(Component.translatable("screen.medievalcombat.status.title"));
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gui);
        Player player = this.minecraft == null ? null : this.minecraft.player;
        int center = this.width / 2;
        int panelWidth = Math.min(300, this.width - 20);
        int left = center - panelWidth / 2;
        int top = Math.max(12, this.height / 2 - 112);
        int right = left + panelWidth;
        int bottom = Math.min(this.height - 8, top + 224);

        gui.fill(left, top, right, bottom, PANEL);
        gui.fill(left, top, right, top + 3, GOLD);
        gui.fill(left + 8, top + 8, right - 8, top + 31, PANEL_INNER);
        gui.drawCenteredString(this.font, this.title, center, top + 15, 0xFFFFDFA0);

        if (player != null) {
            int x = left + 14;
            int contentWidth = panelWidth - 28;
            int y = top + 42;

            gui.drawString(this.font, "CONDICIÓN FÍSICA", x, y, GOLD);
            y += 15;
            drawBar(gui, x, y, contentWidth, 8,
                    player.getHealth() / Math.max(1.0F, player.getMaxHealth()), 0xFFB84B42);
            gui.drawString(this.font, "Salud", x, y + 11, MUTED);
            String health = format(player.getHealth(), player.getMaxHealth());
            gui.drawString(this.font, health, right - 14 - this.font.width(health), y + 11, 0xFFFFFFFF);

            y += 30;
            drawStatCard(gui, x, y, (contentWidth - 8) / 2, "ARMADURA",
                    Integer.toString(player.getArmorValue()));
            drawStatCard(gui, x + (contentWidth - 8) / 2 + 8, y,
                    (contentWidth - 8) / 2, "ABSORCIÓN",
                    String.format(java.util.Locale.ROOT, "%.1f", player.getAbsorptionAmount()));

            y += 43;
            if (ClientStaminaState.getInjuryCount() > 0) {
                String injury = "Lesiones: " + ClientStaminaState.getInjuryCount()
                        + "  •  gravedad " + ClientStaminaState.getHighestInjurySeverity() + "/3";
                gui.fill(x, y, right - 14, y + 22, 0xCC493B24);
                gui.drawString(this.font, injury, x + 8, y + 7, 0xFFFFD58A);
                y += 27;
            }
            if (ClientStaminaState.getBleedingSeverity() > 0) {
                String bleeding = switch (ClientStaminaState.getBleedingSeverity()) {
                    case 1 -> "Hemorragia leve";
                    case 2 -> "Hemorragia moderada";
                    default -> "Hemorragia grave";
                };
                gui.fill(x, y, right - 14, y + 22, 0xCC57251F);
                gui.drawString(this.font, bleeding, x + 8, y + 7, 0xFFFFB1A8);
                y += 29;
            }
            gui.drawString(this.font, "EQUIPO", x, y, GOLD);
            y += 15;
            ItemStack weapon = player.getMainHandItem();
            String weaponName = weapon.isEmpty() ? "Sin arma" : weapon.getHoverName().getString();
            gui.fill(x, y - 3, right - 14, y + 17, PANEL_INNER);
            gui.drawString(this.font, weaponName, x + 8, y + 3, 0xFFE8E0D0);

            y += 30;
            gui.drawString(this.font, "EFECTOS ACTIVOS", x, y, GOLD);
            y += 15;
            int listBottom = bottom - 27;
            if (player.getActiveEffects().isEmpty()) {
                gui.fill(x, y - 3, right - 14, y + 19, PANEL_INNER);
                gui.drawString(this.font, "No hay efectos activos", x + 8, y + 4, MUTED);
            } else {
                for (MobEffectInstance effect : player.getActiveEffects()) {
                    if (y + 17 > listBottom) break;
                    gui.fill(x, y - 3, right - 14, y + 17, PANEL_INNER);
                    String name = effect.getEffect().getDisplayName().getString();
                    String duration = formatDuration(effect.getDuration());
                    gui.drawString(this.font, name, x + 8, y + 3, 0xFFE8E0D0);
                    gui.drawString(this.font, duration,
                            right - 22 - this.font.width(duration), y + 3, GOLD);
                    y += 23;
                }
            }
        } else {
            gui.drawCenteredString(this.font, "Estado no disponible", center, top + 90, 0xFFFFFFFF);
        }

        gui.drawCenteredString(this.font, "ESC: cerrar", center, bottom - 15, MUTED);
        super.render(gui, mouseX, mouseY, partialTick);
    }

    private void drawStatCard(GuiGraphics gui, int x, int y, int width, String label, String value) {
        gui.fill(x, y, x + width, y + 35, PANEL_INNER);
        gui.drawString(this.font, label, x + 7, y + 6, MUTED);
        gui.drawString(this.font, value, x + 7, y + 19, 0xFFFFFFFF);
    }

    private static void drawBar(GuiGraphics gui, int x, int y, int width, int height,
                                float ratio, int color) {
        gui.fill(x, y, x + width, y + height, 0xFF4A4037);
        int filled = Math.max(0, Math.min(width, Math.round(width * ratio)));
        if (filled > 0) gui.fill(x, y, x + filled, y + height, color);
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
