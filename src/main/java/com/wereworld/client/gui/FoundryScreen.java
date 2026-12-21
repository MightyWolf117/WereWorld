package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.menu.FoundryMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FoundryScreen extends UnlimitedContainerScreen<FoundryMenu> {

    public FoundryScreen(FoundryMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "foundry"), menu, playerInventory, title, 216, 184);
        this.titleLabelX = 10;
        this.titleLabelY = 6;
        this.inventoryLabelX = 27;
        this.inventoryLabelY = 85;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFFF97316));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "foundry_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFFF97316, 7.0F));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        // Bahía industrial de forja y crisol
        UiShapes.fillChamferedPanel(g, x + 8.0F, y + 18.0F, 200.0F, 62.0F, 4.0F, 0xFF171B24, 0xFF0A0D13, 0xFF475569);

        // Tanque de lava líquido a la izquierda (14x52)
        int tankX = x + 15;
        int tankY = y + 21;
        int tankW = 14;
        int tankH = 52;
        UiShapes.fillChamferedPanel(g, tankX - 1.0F, tankY - 1.0F, tankW + 2.0F, tankH + 2.0F, 2.0F, 0xFF090D16, 0xFF05070B, 0xFFB45309);
        int fluidHeight = Math.clamp(this.menu.getFluidProgress(), 0, tankH);
        if (fluidHeight > 0) {
            int fillTop = tankY + (tankH - fluidHeight);
            g.fill(tankX, fillTop, tankX + tankW, tankY + tankH, 0xFFEA580C);
            g.fill(tankX + 1, fillTop, tankX + tankW - 2, fillTop + Math.min(4, fluidHeight), 0xFFFACC15);
        }
        for (int tick = 10; tick < tankH; tick += 10) {
            g.fill(tankX, tankY + tick, tankX + 4, tankY + tick + 1, 0xFFCBD5E1);
        }

        // Indicador de flujo entre FLUID_IN (37,22) y FLUID_OUT (37,56)
        g.centeredText(this.font, Component.literal("§6↓"), x + 45, y + 43, 0xFFFDBA74);

        // Indicador de combustión activa arriba de SOLID_FUEL_SLOT (59,48)
        int flameX = x + 61;
        int flameY = y + 28;
        g.fill(flameX, flameY, flameX + 12, flameY + 14, 0xFF090D16);
        if (this.menu.isLit()) {
            int burnHeight = Math.clamp(this.menu.getBurnProgress(), 2, 13);
            int flameTop = flameY + (14 - burnHeight);
            g.fill(flameX + 1, flameTop, flameX + 11, flameY + 13, 0xFFF97316);
            if (burnHeight > 4) {
                g.fill(flameX + 3, flameTop + 2, flameX + 9, flameY + 13, 0xFFFDE047);
            }
        }

        // Barra inclinada de progreso entre INPUTS (87,40) y OUTPUT_1 (151,39)
        int cookWidth = this.menu.getCookProgress();
        float cookRatio = Math.clamp(cookWidth / 24.0F, 0.0F, 1.0F);
        GothicUiHelper.drawSlantedMeter(g, x + 109.0F, y + 43.0F, 36.0F, 8.0F, 2.5F, cookRatio, 0.0F,
                0xFFF97316, 0xFF090D16, 0xFF7C2D12);

        // Ranuras alineadas exactamente a FoundryMenu.slots (salida resaltada en naranja)
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFFF97316,
                i -> i == FoundryMenu.OUTPUT_1_SLOT || i == FoundryMenu.OUTPUT_2_SLOT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 20,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractTooltip(extractor, mouseX, mouseY);

        // Tooltip del tanque de combustible líquido al pasar el cursor
        if (this.isHovering(13, 19, 18, 56, mouseX, mouseY)) {
            Component fluidTooltip = Component.literal("Combustible Líquido: " + this.menu.getFluidAmount() + " / " + this.menu.getFluidCapacity() + " mB");
            extractor.setTooltipForNextFrame(fluidTooltip, mouseX, mouseY);
        }
    }
}
