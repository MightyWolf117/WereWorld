package com.wereworld.client.gui;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.wereworld.WereWorld;
import com.wereworld.menu.FoundryMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FoundryScreen extends AbstractContainerScreen<FoundryMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/container/foundry.png");

    public FoundryScreen(FoundryMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 214, 184);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 26;
        this.inventoryLabelY = 85;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Fondo principal de la Fundidora + marco Gótico Plateado
        extractor.blit(pipeline, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        GothicUiHelper.drawGothicContainerFrame(extractor, x, y, this.imageWidth, this.imageHeight, 0xFFF97316);

        // 2. Indicador de llama encendida (Combustión activa)
        if (this.menu.isLit()) {
            int burnHeight = this.menu.getBurnProgress();
            extractor.blit(pipeline, TEXTURE, x + 60, y + 29 + (14 - burnHeight), 216.0F, 14.0F - burnHeight, 14, burnHeight, 256, 256);
        }

        // 3. Indicador de progreso de fabricación (Flecha incandescente)
        int cookWidth = this.menu.getCookProgress();
        if (cookWidth > 0) {
            extractor.blit(pipeline, TEXTURE, x + 114, y + 38, 216.0F, 16.0F, cookWidth, 17, 256, 256);
        }

        // 4. Barra de nivel de combustible líquido (Tanque de cristal)
        int fluidHeight = this.menu.getFluidProgress();
        if (fluidHeight > 0) {
            extractor.blit(pipeline, TEXTURE, x + 16, y + 20 + (54 - fluidHeight), 216.0F, 36.0F + (54.0F - fluidHeight), 14, fluidHeight, 256, 256);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractTooltip(extractor, mouseX, mouseY);

        // Tooltip del tanque de combustible líquido al pasar el cursor
        if (this.isHovering(14, 18, 18, 58, mouseX, mouseY)) {
            Component fluidTooltip = Component.literal("Combustible Líquido: " + this.menu.getFluidAmount() + " / " + this.menu.getFluidCapacity() + " mB");
            extractor.setTooltipForNextFrame(fluidTooltip, mouseX, mouseY);
        }
    }
}
