package com.wereworld.client.gui;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.wereworld.WereWorld;
import com.wereworld.menu.FoodProcessingMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FoodProcessingScreen extends AbstractContainerScreen<FoodProcessingMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/container/food_processing_table.png");

    public FoodProcessingScreen(FoodProcessingMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.titleLabelX = 24;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Fondo de la estación de cocina industrial + marco Gótico Plateado
        extractor.blit(pipeline, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        GothicUiHelper.drawGothicContainerFrame(extractor, x, y, this.imageWidth, this.imageHeight, 0xFF38BDF8);

        // 2. Indicador de progreso de procesado / corte (Flecha / cuchillo activo)
        int progressWidth = this.menu.getProcessPercent();
        if (progressWidth > 0) {
            extractor.blit(pipeline, TEXTURE, x + 82, y + 36, 176.0F, 0.0F, progressWidth, 17, 256, 256);
        }
    }
}
