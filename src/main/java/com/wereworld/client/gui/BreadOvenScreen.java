package com.wereworld.client.gui;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.wereworld.WereWorld;
import com.wereworld.menu.BreadOvenMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class BreadOvenScreen extends AbstractContainerScreen<BreadOvenMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/container/bread_oven.png");

    public BreadOvenScreen(BreadOvenMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 240, 220);
        this.titleLabelX = 35;
        this.titleLabelY = 25;
        this.inventoryLabelX = 35;
        this.inventoryLabelY = 114;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Fondo del Horno de Pan + marco Gótico Plateado
        extractor.blit(pipeline, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        GothicUiHelper.drawGothicContainerFrame(extractor, x, y, this.imageWidth, this.imageHeight, 0xFFF59E0B);

        // 2. Llama de combustible (renderizado programático visible sobre el indicador)
        if (this.menu.isLit()) {
            int burnHeight = Math.max(2, this.menu.getBurnProgress());
            int flameX = x + 69;
            int flameY = y + 65 + (14 - burnHeight);
            extractor.fill(flameX, flameY, flameX + 12, y + 79, 0xFFFF6D00);
            if (burnHeight > 4) {
                extractor.fill(flameX + 2, flameY + 2, flameX + 10, y + 79, 0xFFFFD54F);
            }
        }

        // 3. Progreso de horneado (barra animada + flecha iluminada + porcentaje)
        int cookWidth = this.menu.getCookProgress();
        int barX = x + 92;
        int barY = y + 66;
        int barW = 34;
        extractor.fill(barX, barY, barX + barW, barY + 8, 0xFF3E2723);
        if (cookWidth > 0) {
            int fillW = Math.min(barW, (cookWidth * barW) / 24);
            extractor.fill(barX, barY, barX + fillW, barY + 8, 0xFFFF9800);
            extractor.fill(barX, barY, barX + fillW, barY + 2, 0xFFFFCC80);
            int pct = Math.min(100, (cookWidth * 100) / 24);
            extractor.text(this.font, Component.literal("§e" + pct + "%"), barX + 8, y + 76, 0xFFFFFF, true);
        } else {
            extractor.text(this.font, Component.literal("§70%"), barX + 10, y + 76, 0xAAAAAA, false);
        }

        // 4. Etiqueta destacada de rendimiento
        extractor.text(this.font, Component.literal("§6§lRendimiento x2"), x + 90, y + 43, 0xFFFFDD, false);
    }
}
