package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.wereworld.WereWorld;
import com.wereworld.achievements.AchievementsManager;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Menú de Logros Retroactivos de WereWorld 2.0 sobre UnlimitedScreen.
 */
public class AchievementsScreen extends WereWorldScreen {

    public AchievementsScreen(Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "achievements"),
                Component.translatable("gui.wereworld.achievements.title"), parent);
    }

    @Override
    public void onWindowInit() {
        int px = (this.width - 320) / 2;
        int py = (this.height / 2) - 116;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "achievements_main"),
                UiRect.of(px, py, 320, 232), null, 0xFFF59E0B, 7.0F));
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
