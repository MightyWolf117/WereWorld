package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.menu.FoodProcessingMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FoodProcessingScreen extends UnlimitedContainerScreen<FoodProcessingMenu> {

    public FoodProcessingScreen(FoodProcessingMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "food_processing"), menu, playerInventory, title, 176, 166);
        this.titleLabelX = 10;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFF38BDF8));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "food_processing_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFF38BDF8, 7.0F));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        // Bahía interior de procesado alimentario
        UiShapes.fillChamferedPanel(g, x + 7.0F, y + 17.0F, 162.0F, 52.0F, 4.0F, 0xFF141D2E, 0xFF0A0F1A, 0xFF334155);

        // Etiquetas alineadas sobre Entrada y Salida
        g.centeredText(this.font, Component.literal("Entrada"), x + 64, y + 22, 0xFF93C5FD);
        g.centeredText(this.font, Component.literal("Salida"), x + 124, y + 22, 0xFFFDE047);

        // Barra inclinada de progreso entre (56,35) y (116,35)
        int max = Math.max(1, this.menu.getMaxProgress());
        float ratio = this.menu.getMaxProgress() > 0
                ? Math.clamp(this.menu.getProgress() / (float) max, 0.0F, 1.0F)
                : 0.0F;
        GothicUiHelper.drawSlantedMeter(g, x + 78.0F, y + 39.0F, 33.0F, 8.0F, 2.5F, ratio, 0.0F,
                0xFF38BDF8, 0xFF090D16, 0xFF475569);

        if (ratio > 0.0F) {
            int pct = Math.min(100, Math.round(ratio * 100.0F));
            g.centeredText(this.font, Component.literal("§b" + pct + "%"), x + 94, y + 51, 0xFFFFFFFF);
        }

        // Ranuras alineadas exactamente a FoodProcessingMenu.slots
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFF38BDF8, i -> i == FoodProcessingMenu.SLOT_OUTPUT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 20,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }
}
