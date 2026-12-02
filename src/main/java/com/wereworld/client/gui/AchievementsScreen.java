package com.wereworld.client.gui;

import com.wereworld.achievements.AchievementsManager;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Menú de Logros Retroactivos de WereWorld 2.0.
 */
public class AchievementsScreen extends Screen {

    private final Screen parent;

    public AchievementsScreen(Screen parent) {
        super(Component.translatable("gui.wereworld.achievements.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int cy = this.height / 2;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.close"), b -> {
                    if (this.minecraft != null && this.minecraft.gui != null) {
                        this.minecraft.gui.setScreen(this.parent);
                    }
                })
                .bounds(cx - 50, cy + 94, 100, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 320;
        int panelH = 232;
        int px = cx - panelW / 2;
        int py = cy - 116;

        g.fill(px, py, px + panelW, py + panelH, 0xE810131A);
        g.fill(px - 1, py - 1, px + panelW + 1, py, 0xFFFFD54F);
        g.fill(px - 1, py + panelH, px + panelW + 1, py + panelH + 1, 0xFFFFD54F);
        g.fill(px - 1, py, px, py + panelH, 0xFFFFD54F);
        g.fill(px + panelW, py, px + panelW + 1, py + panelH, 0xFFFFD54F);

        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(this.font, this.title, cx, py + 8, 0xFFFFD54F);

        int mask = AchievementsManager.clientUnlockedMask;
        int unlockedCount = Integer.bitCount(mask & ((1 << AchievementsManager.ACHIEVEMENT_IDS.length) - 1));
        g.centeredText(this.font,
                Component.translatable("gui.wereworld.achievements.progress", unlockedCount, AchievementsManager.ACHIEVEMENT_IDS.length),
                cx, py + 20, 0xFFA5D6A7);

        int y = py + 34;
        for (int i = 0; i < AchievementsManager.ACHIEVEMENT_IDS.length; i++) {
            String id = AchievementsManager.ACHIEVEMENT_IDS[i];
            boolean unlocked = (mask & (1 << i)) != 0;
            int bg = unlocked ? 0x442E7D32 : 0x33263238;
            g.fill(px + 12, y, px + panelW - 12, y + 18, bg);
            Component name = Component.translatable("ach.wereworld." + id + ".name");
            Component status = Component.literal(unlocked ? "✔" : "✖");
            g.text(this.font, name, px + 18, y + 5, unlocked ? 0xFFFFD54F : 0xFF90A4AE, unlocked);
            int sw = this.font.width(status);
            g.text(this.font, status, px + panelW - 18 - sw, y + 5, unlocked ? 0xFF66FF99 : 0xFFEF5350, true);
            y += 20;
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
