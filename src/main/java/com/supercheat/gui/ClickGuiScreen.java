package com.supercheat.gui;

import com.supercheat.SuperCheatClient;
import com.supercheat.config.SuperCheatConfig;
import com.supercheat.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/**
 * The fake "cheat client" menu. Dark panel, "SuperCheat v3.2" branding, a green
 * UNDETECTED badge, a toggle row per module, and an intensity dial. Looks the part on
 * camera; every toggle just flips a flag in the config.
 */
public class ClickGuiScreen extends Screen {

    private static final int PANEL_W = 224;
    private static final int HEADER_H = 60;
    private static final int ROW_H = 22;
    private static final int FOOTER_H = 46;

    // Palette
    private static final int PANEL_BG = 0xF016161A;
    private static final int HEADER_BG = 0xFF23232B;
    private static final int ROW_BG = 0xFF1E1E24;
    private static final int ROW_BG_ALT = 0xFF202028;
    private static final int BORDER = 0xFF2E2E38;
    private static final int GREEN = 0xFF2ECC71;
    private static final int RED = 0xFFE74C3C;
    private static final int TEXT = 0xFFECECEC;
    private static final int TEXT_DIM = 0xFF8A8A92;
    private static final int BADGE_BG = 0xFF14351F;
    private static final int BTN_BG = 0xFF2A2A33;

    private int panelX;
    private int panelY;
    private int panelH;

    public ClickGuiScreen() {
        super(Text.literal("SuperCheat"));
    }

    private List<Module> modules() {
        return SuperCheatClient.MANAGER.getModules();
    }

    @Override
    protected void init() {
        int count = modules().size();
        panelH = HEADER_H + count * ROW_H + FOOTER_H;
        panelX = (this.width - PANEL_W) / 2;
        panelY = (this.height - panelH) / 2;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Dim the world behind the panel.
        context.fill(0, 0, this.width, this.height, 0xA0000000);

        SuperCheatConfig config = SuperCheatClient.CONFIG;
        List<Module> modules = modules();

        // Panel + border
        context.fill(panelX - 1, panelY - 1, panelX + PANEL_W + 1, panelY + panelH + 1, BORDER);
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + panelH, PANEL_BG);

        // Header
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + HEADER_H, HEADER_BG);
        context.drawTextWithShadow(this.textRenderer, Text.literal("SuperCheat"),
                panelX + 12, panelY + 12, TEXT);
        context.drawTextWithShadow(this.textRenderer, Text.literal("v3.2"),
                panelX + 12 + this.textRenderer.getWidth("SuperCheat ") + 2, panelY + 12, TEXT_DIM);

        // UNDETECTED badge
        String badge = "UNDETECTED ✓";
        int badgeW = this.textRenderer.getWidth(badge) + 12;
        int badgeX = panelX + PANEL_W - badgeW - 10;
        int badgeY = panelY + 9;
        context.fill(badgeX, badgeY, badgeX + badgeW, badgeY + 14, BADGE_BG);
        context.drawTextWithShadow(this.textRenderer, Text.literal(badge),
                badgeX + 6, badgeY + 3, GREEN);

        context.drawTextWithShadow(this.textRenderer, Text.literal("Modules"),
                panelX + 12, panelY + 34, TEXT_DIM);

        // Module rows
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int[] r = rowRect(i);
            boolean hovered = contains(r, mouseX, mouseY);
            boolean on = config.isEnabled(module.getName());
            context.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], (i % 2 == 0) ? ROW_BG : ROW_BG_ALT);
            if (hovered) {
                context.fill(r[0], r[1], r[0] + 2, r[1] + r[3], GREEN);
            }
            int textY = r[1] + (r[3] - this.textRenderer.fontHeight) / 2;
            context.drawTextWithShadow(this.textRenderer, Text.literal(module.getName()),
                    r[0] + 12, textY, TEXT);
            String state = on ? "ON" : "OFF";
            int stateColor = on ? GREEN : TEXT_DIM;
            int stateX = r[0] + r[2] - this.textRenderer.getWidth(state) - 12;
            context.drawTextWithShadow(this.textRenderer, Text.literal(state), stateX, textY, stateColor);
        }

        // Footer: intensity dial
        int footerY = panelY + HEADER_H + modules.size() * ROW_H;
        context.fill(panelX, footerY, panelX + PANEL_W, panelY + panelH, HEADER_BG);
        int labelY = footerY + (FOOTER_H - this.textRenderer.fontHeight) / 2;
        context.drawTextWithShadow(this.textRenderer, Text.literal("Intensity"),
                panelX + 12, labelY, TEXT_DIM);

        int[] minus = intensityButton(false);
        int[] plus = intensityButton(true);
        drawButton(context, minus, "-", mouseX, mouseY);
        drawButton(context, plus, "+", mouseX, mouseY);
        String value = Integer.toString(config.intensity);
        int valueX = (minus[0] + minus[2] + plus[0]) / 2 - this.textRenderer.getWidth(value) / 2;
        context.drawTextWithShadow(this.textRenderer, Text.literal(value), valueX, labelY, TEXT);

        // Footer hint
        context.drawTextWithShadow(this.textRenderer,
                Text.literal("Panic key resets everything"),
                panelX + 12, panelY + panelH + 4, TEXT_DIM);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            List<Module> modules = modules();
            for (int i = 0; i < modules.size(); i++) {
                if (contains(rowRect(i), (int) mouseX, (int) mouseY)) {
                    SuperCheatClient.CONFIG.toggle(modules.get(i).getName());
                    SuperCheatClient.CONFIG.save();
                    return true;
                }
            }
            SuperCheatConfig config = SuperCheatClient.CONFIG;
            if (contains(intensityButton(false), (int) mouseX, (int) mouseY)) {
                config.intensity = config.clampIntensity(config.intensity - 1);
                config.save();
                return true;
            }
            if (contains(intensityButton(true), (int) mouseX, (int) mouseY)) {
                config.intensity = config.clampIntensity(config.intensity + 1);
                config.save();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int[] rowRect(int index) {
        int y = panelY + HEADER_H + index * ROW_H;
        return new int[]{panelX + 6, y, PANEL_W - 12, ROW_H - 2};
    }

    private int[] intensityButton(boolean plus) {
        int footerY = panelY + HEADER_H + modules().size() * ROW_H;
        int size = 16;
        int y = footerY + (FOOTER_H - size) / 2;
        int rightX = panelX + PANEL_W - 12 - size;
        int leftX = rightX - 26 - size;
        int x = plus ? rightX : leftX;
        return new int[]{x, y, size, size};
    }

    private void drawButton(DrawContext context, int[] rect, String label, int mouseX, int mouseY) {
        boolean hovered = contains(rect, mouseX, mouseY);
        context.fill(rect[0], rect[1], rect[0] + rect[2], rect[1] + rect[3], hovered ? BORDER : BTN_BG);
        int tx = rect[0] + (rect[2] - this.textRenderer.getWidth(label)) / 2;
        int ty = rect[1] + (rect[3] - this.textRenderer.fontHeight) / 2;
        context.drawTextWithShadow(this.textRenderer, Text.literal(label), tx, ty, TEXT);
    }

    private static boolean contains(int[] rect, int x, int y) {
        return x >= rect[0] && x < rect[0] + rect[2] && y >= rect[1] && y < rect[1] + rect[3];
    }
}
