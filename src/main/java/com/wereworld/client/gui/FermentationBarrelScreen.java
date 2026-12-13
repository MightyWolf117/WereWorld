package com.wereworld.client.gui;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.wereworld.WereWorld;
import com.wereworld.menu.FermentationBarrelMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FermentationBarrelScreen extends AbstractContainerScreen<FermentationBarrelMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/container/fermentation_barrel.png");
    private Button modeButton;

    public FermentationBarrelScreen(FermentationBarrelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 240, 220);
        this.titleLabelX = 38;
        this.titleLabelY = 25;
        this.inventoryLabelX = 38;
        this.inventoryLabelY = 114;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;

        this.modeButton = Button.builder(this.getModeButtonText(), btn -> {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
            }
        }).bounds(x + 46, y + 88, 106, 20).build();

        this.addRenderableWidget(this.modeButton);
    }

    private Component getModeButtonText() {
        return this.menu.getMode() == 0
                ? Component.literal("§6Modo: Oxigenación")
                : Component.literal("§dModo: Fermentación");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        int x = this.leftPos;
        int y = this.topPos;

        // Actualizar etiqueta del botón según el modo
        if (this.modeButton != null) {
            this.modeButton.setMessage(this.getModeButtonText());
        }

        // 1. Fondo del Barril de Fermentación + marco Gótico Plateado
        extractor.blit(pipeline, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        GothicUiHelper.drawGothicContainerFrame(extractor, x, y, this.imageWidth, this.imageHeight, 0xFF22C55E);

        // 2. Estado Térmico en texto
        int heat = this.menu.getHeatStatus();
        Component heatText = switch (heat) {
            case 1 -> Component.literal("§a🔥 Óptimo");
            case 2 -> Component.literal("§c⚠ ¡Quemado!");
            default -> Component.literal("§b❄ Frío");
        };
        extractor.text(this.font, heatText, x + 162, y + 93, 0xFFFFFF, false);

        // 3. Indicador de Agua
        int water = this.menu.getWaterLevel();
        Component waterText = Component.literal("§9Agua: " + water + "/3");
        extractor.text(this.font, waterText, x + 46, y + 42, 0xFFFFFF, false);

        // 4. Barra de progreso de fermentación / oxigenación y flecha animada
        int progress = this.menu.getProgress();
        int maxProgress = Math.max(1, this.menu.getMaxProgress());
        boolean isFermenting = this.menu.getMode() == 1;
        int fillColor = isFermenting ? 0xFFAB47BC : 0xFFFFA726;

        // Flecha animada entre entradas y salida
        if (progress > 0) {
            int arrowW = Math.min(28, (progress * 28) / maxProgress);
            if (arrowW > 0) {
                extractor.fill(x + 142, y + 60, x + 142 + arrowW, y + 66, fillColor);
            }
        }

        // Barra inferior con porcentaje
        int barX = x + 46;
        int barY = y + 76;
        int barW = 154;
        extractor.fill(barX, barY, barX + barW, barY + 8, 0xFF1A130E);
        if (progress > 0) {
            int fillW = Math.min(barW, (progress * barW) / maxProgress);
            extractor.fill(barX, barY, barX + fillW, barY + 8, fillColor);
            int pct = Math.min(100, (progress * 100) / maxProgress);
            Component statusText = Component.literal((isFermenting ? "Fermentando: " : "Oxigenando: ") + pct + "%");
            int tw = this.font.width(statusText);
            extractor.text(this.font, statusText, barX + (barW - tw) / 2, barY, 0xFFFFFFFF, true);
        } else {
            Component idleText = Component.literal("En espera");
            int tw = this.font.width(idleText);
            extractor.text(this.font, idleText, barX + (barW - tw) / 2, barY, 0xFFBBBBBB, false);
        }
    }
}
