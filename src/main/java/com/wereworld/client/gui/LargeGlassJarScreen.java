package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.block.entity.LargeGlassJarBlockEntity;
import com.wereworld.menu.LargeGlassJarMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class LargeGlassJarScreen extends UnlimitedContainerScreen<LargeGlassJarMenu> {

    public LargeGlassJarScreen(LargeGlassJarMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "large_glass_jar"), menu, playerInventory, title, 220, 176);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 30;
        this.inventoryLabelY = 82;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFF38BDF8));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "large_glass_jar_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFF38BDF8, 7.0F));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        // Panel superior de laboratorio / cristal
        g.fill(x + 7, y + 17, x + 213, y + 79, 0xFF1F2A2E);
        CookingPotScreen.drawBorder(g, x + 7, y + 17, 206, 62, 0xFF10171A, 0xFF4A636C);

        // 3 slots: Agua, Alimento, Levadura Salvaje
        CookingPotScreen.drawSlotBox(g, x + 37, y + 43);
        CookingPotScreen.drawSlotBox(g, x + 97, y + 43);
        CookingPotScreen.drawSlotBox(g, x + 161, y + 43);

        g.text(this.font, Component.translatable("gui.wereworld.slot.water"), x + 34, y + 33, 0xFF7FD4FF, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.food"), x + 92, y + 33, 0xFFFFE58A, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.yeast"), x + 154, y + 33, 0xFFA5F59A, false);

        // Etapa actual y probabilidad ambiental
        int stage = this.menu.getStage();
        Component stageComp = switch (stage) {
            case 1 -> Component.translatable("gui.wereworld.jar.stage_water");
            case 2 -> Component.translatable("gui.wereworld.jar.stage_culture");
            case 3 -> Component.translatable("gui.wereworld.jar.stage_ready");
            default -> Component.translatable("gui.wereworld.jar.stage_empty");
        };
        int stageColor = switch (stage) {
            case 1 -> 0xFF55CCFF;
            case 2 -> 0xFFFFCC44;
            case 3 -> 0xFF55FF55;
            default -> 0xFFBBBBBB;
        };
        g.text(this.font, stageComp, x + 14, y + 21, stageColor, true);

        Component bonusComp = Component.translatable("gui.wereworld.jar.chance", this.menu.getChancePercent());
        g.text(this.font, bonusComp, x + 140, y + 21, 0xFF98F59A, true);

        // Barra de progreso del ciclo de 60s
        int barX = x + 14;
        int barY = y + 66;
        int barW = 192;
        float ratio = stage == 3 ? 1.0F
                : (stage == 2 ? Math.clamp(this.menu.getTimer() / (float) LargeGlassJarBlockEntity.CHECK_INTERVAL, 0.0F, 1.0F) : 0.0F);
        GothicUiHelper.drawSlantedMeter(g, barX, barY, barW, 8, 2.5F, ratio, 0.0F,
                stage == 3 ? 0xFF4CAF50 : 0xFF29B6F6, 0xFF12181A, 0xFF4A636C);

        int pct = stage == 3 ? 100 : (this.menu.getTimer() * 100) / LargeGlassJarBlockEntity.CHECK_INTERVAL;
        Component barText = Component.translatable("gui.wereworld.jar.cycle", pct);
        int tw = this.font.width(barText);
        g.text(this.font, barText, barX + (barW - tw) / 2, barY, 0xFFFFFFFF, true);

        // Ranuras exactamente alineadas
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFF38BDF8, i -> i == 2);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 16,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }
}
