package com.wereworld.client.gui;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.wereworld.WereWorld;
import com.wereworld.menu.ExtractionTableMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ExtractionTableScreen extends AbstractContainerScreen<ExtractionTableMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/container/extraction_table.png");

    public ExtractionTableScreen(ExtractionTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.titleLabelX = 28;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Fondo temático "Magia de la Noche" + marco Gótico Plateado
        extractor.blit(pipeline, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        GothicUiHelper.drawGothicContainerFrame(extractor, x, y, this.imageWidth, this.imageHeight, 0xFFA855F7);

        // 2. Indicador de combustible de azufre (Barra luminosa mística)
        int fuel = this.menu.getFuel();
        if (fuel > 0) {
            int fuelWidth = (int) ((fuel / 3.0F) * 18);
            extractor.blit(pipeline, TEXTURE, x + 60, y + 44, 176.0F, 0.0F, fuelWidth, 4, 256, 256);
        }

        // 3. Indicador de progreso de destilación y extracción mágica
        int progress = this.menu.getProgress();
        int total = this.menu.getTotalProgress();
        if (progress > 0 && total > 0) {
            int progressHeight = (int) (((float) progress / total) * 28);
            extractor.blit(pipeline, TEXTURE, x + 97, y + 16, 176.0F, 5.0F, 9, progressHeight, 256, 256);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractTooltip(extractor, mouseX, mouseY);

        // Tooltip del combustible de azufre al pasar el cursor sobre el slot o la barra
        if (this.isHovering(16, 16, 18, 18, mouseX, mouseY) || this.isHovering(58, 42, 22, 8, mouseX, mouseY)) {
            Component fuelTooltip = Component.literal("Combustible de Azufre: " + this.menu.getFuel() + " / " + this.menu.getMaxFuel()
                    + " (Capacidad Completa: 3 Polvo de Azufre)");
            extractor.setTooltipForNextFrame(fuelTooltip, mouseX, mouseY);
        }
    }
}
