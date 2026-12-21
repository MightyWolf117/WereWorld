package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.menu.ExtractionTableMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ExtractionTableScreen extends UnlimitedContainerScreen<ExtractionTableMenu> {

    public ExtractionTableScreen(ExtractionTableMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "extraction_table"), menu, playerInventory, title, 176, 166);
        this.titleLabelX = 8;
        this.titleLabelY = 5;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 73;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFFA855F7));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "extraction_table_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFFA855F7, 7.0F));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        // Bahía alquímica "Magia de la Noche"
        UiShapes.fillChamferedPanel(g, x + 7.0F, y + 14.0F, 162.0F, 64.0F, 4.0F, 0xFF1A1328, 0xFF0B0812, 0xFF4C1D95);

        // Conductos de destilación desde ingrediente (79,17) hacia los 3 frascos (56,51 | 79,58 | 102,51)
        UiShapes.drawLine(g, x + 87.0F, y + 34.0F, x + 87.0F, y + 57.0F, 2.0F, 0xFFA855F7, 0xFF38BDF8);
        UiShapes.drawLine(g, x + 64.0F, y + 46.0F, x + 110.0F, y + 46.0F, 1.5F, 0xFF6B21A8, 0xFF6B21A8);
        UiShapes.drawLine(g, x + 64.0F, y + 46.0F, x + 64.0F, y + 50.0F, 1.5F, 0xFF7E22CE, 0xFF38BDF8);
        UiShapes.drawLine(g, x + 110.0F, y + 46.0F, x + 110.0F, y + 50.0F, 1.5F, 0xFF7E22CE, 0xFF38BDF8);

        // Medidor de combustible de azufre bajo slot FUEL (17,17)
        float fuelRatio = Math.clamp(this.menu.getFuel() / (float) Math.max(1, this.menu.getMaxFuel()), 0.0F, 1.0F);
        GothicUiHelper.drawSlantedMeter(g, x + 16.0F, y + 39.0F, 18.0F, 6.0F, 1.5F, fuelRatio, 0.0F,
                0xFFFACC15, 0xFF090D16, 0xFF854D0E);
        g.text(this.font, Component.literal("Azufre"), x + 14, y + 48, 0xFFFDE047, false);

        // Progreso vertical de extracción junto al conducto
        int progress = this.menu.getProgress();
        int total = Math.max(1, this.menu.getTotalProgress());
        float procRatio = progress > 0 ? Math.clamp(progress / (float) total, 0.0F, 1.0F) : 0.0F;
        int meterX = x + 104;
        int meterY = y + 18;
        int meterH = 26;
        g.fill(meterX, meterY, meterX + 6, meterY + meterH, 0xFF090D16);
        if (procRatio > 0.0F) {
            int fillH = Math.max(2, Math.round(meterH * procRatio));
            g.fill(meterX + 1, meterY, meterX + 5, meterY + fillH, 0xFFC084FC);
        }

        // Ranuras exactamente alineadas a ExtractionTableMenu.slots
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFFA855F7, i -> i >= 2 && i <= 4);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 16,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractTooltip(extractor, mouseX, mouseY);

        if (this.isHovering(16, 16, 18, 18, mouseX, mouseY) || this.isHovering(15, 38, 20, 8, mouseX, mouseY)) {
            Component fuelTooltip = Component.literal("Combustible de Azufre: " + this.menu.getFuel() + " / " + this.menu.getMaxFuel()
                    + " (Capacidad Completa: 3 Polvo de Azufre)");
            extractor.setTooltipForNextFrame(fuelTooltip, mouseX, mouseY);
        }
    }
}
