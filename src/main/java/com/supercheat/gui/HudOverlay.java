package com.supercheat.gui;

import com.supercheat.SuperCheatClient;
import com.supercheat.config.SuperCheatConfig;
import com.supercheat.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/**
 * Always-on corner HUD listing the "active" modules plus the SuperCheat banner and
 * UNDETECTED badge, so a recording or screenshot looks like a real running client.
 * Hidden entirely while panic mode is engaged or when the HUD is toggled off.
 */
public final class HudOverlay {

    private static final int GREEN = 0xFF2ECC71;
    private static final int WHITE = 0xFFECECEC;
    private static final int DIM = 0xFF8A8A92;
    private static final int PANEL = 0x88000000;

    private HudOverlay() {
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        SuperCheatConfig config = SuperCheatClient.CONFIG;
        if (config == null || !config.hudEnabled || SuperCheatClient.MANAGER == null) {
            return;
        }
        if (SuperCheatClient.MANAGER.isPanic()) {
            return;
        }
        // Respect the "hide HUD" toggle (F1).
        if (client.options != null && client.options.hudHidden) {
            return;
        }

        int x = 4;
        int y = 4;
        var tr = client.textRenderer;

        // Banner
        String title = "SuperCheat";
        String version = " v3.2";
        context.fill(x, y, x + 120, y + 14, PANEL);
        context.drawTextWithShadow(tr, Text.literal(title), x + 4, y + 3, WHITE);
        context.drawTextWithShadow(tr, Text.literal(version), x + 4 + tr.getWidth(title), y + 3, DIM);
        context.drawTextWithShadow(tr, Text.literal("✓"), x + 112, y + 3, GREEN);

        y += 18;
        for (Module module : SuperCheatClient.MANAGER.getModules()) {
            if (!config.isEnabled(module.getName())) {
                continue;
            }
            String name = module.getName();
            int w = tr.getWidth(name) + 8;
            context.fill(x, y, x + w, y + 11, PANEL);
            context.drawTextWithShadow(tr, Text.literal(name), x + 4, y + 2, GREEN);
            y += 12;
        }
    }
}
