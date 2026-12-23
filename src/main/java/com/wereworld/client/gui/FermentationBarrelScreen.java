package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.menu.FermentationBarrelMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FermentationBarrelScreen extends UnlimitedContainerScreen<FermentationBarrelMenu> {
    private Button modeButton;

    public FermentationBarrelScreen(FermentationBarrelMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "fermentation_barrel"), menu, playerInventory, title, 238, 216);
        this.titleLabelX = 12;
        this.titleLabelY = 7;
        this.inventoryLabelX = 38;
        this.inventoryLabelY = 113;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFF22C55E));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "fermentation_barrel_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFF22C55E, 7.0F));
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
        }).bounds(x + 45, y + 89, 108, 18).build();

        this.addRenderableWidget(this.modeButton);
    }

    private Component getModeButtonText() {
        return this.menu.getMode() == 0
                ? Component.literal("§6Modo: Oxigenación")
                : Component.literal("§dModo: Fermentación");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        if (this.modeButton != null) {
            this.modeButton.setMessage(this.getModeButtonText());
        }

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        // Cámara interior de fermentación
        UiShapes.fillChamferedPanel(g, x + 10.0F, y + 21.0F, 218.0F, 89.0F, 5.0F, 0xFF15201A, 0xFF0A110E, 0xFF334155);

        // Campo dedicado de agua cargada (0/3 .. 3/3 y mB) + barra vertical junto al slot de Agua
        int water = Math.clamp(this.menu.getWaterLevel(), 0, 3);
        int waterMb = switch (water) {
            case 1 -> 333;
            case 2 -> 667;
            case 3 -> 1000;
            default -> 0;
        };
        float waterRatio = water / 3.0F;
        int wBoxX = x + 18;
        int wBoxY = y + 25;
        int wBoxW = 128;
        GothicUiHelper.drawSlantedMeter(g, wBoxX, wBoxY, wBoxW, 12.0F, 2.5F, waterRatio, 0.0F,
                0xFF0EA5E9, 0xFF09131C, 0xFF38BDF8);
        Component waterComp = Component.translatable("gui.wereworld.barrel.water_tank", water, 3, waterMb);
        g.centeredText(this.font, waterComp, wBoxX + wBoxW / 2, wBoxY + 2, 0xFFFFFFFF);

        // Mini tanque vertical de agua junto al slot de Agua (x=46, y=55)
        int vtX = x + 26;
        int vtY = y + 48;
        int vtW = 10;
        int vtH = 24;
        UiShapes.fillChamferedPanel(g, vtX - 1.0F, vtY - 1.0F, vtW + 2.0F, vtH + 2.0F, 2.0F, 0xFF09131C, 0xFF05090E, 0xFF38BDF8);
        int fillH = Math.round(vtH * waterRatio);
        if (fillH > 0) {
            g.fill(vtX, vtY + (vtH - fillH), vtX + vtW, vtY + vtH, 0xFF0EA5E9);
            g.fill(vtX + 1, vtY + (vtH - fillH), vtX + vtW - 2, vtY + (vtH - fillH) + Math.min(2, fillH), 0xFF7DD3FC);
        }

        int heat = this.menu.getHeatStatus();
        Component heatText = switch (heat) {
            case 1 -> Component.literal("§a🔥 Óptimo");
            case 2 -> Component.literal("§c⚠ ¡Quemado!");
            default -> Component.literal("§b❄ Frío");
        };
        g.text(this.font, heatText, x + 160, y + 94, 0xFFFFFF, true);

        // Etiquetas cortas sobre los 4 slots (x: 46, 82, 118, 184)
        g.centeredText(this.font, Component.literal("Agua"), x + 54, y + 43, 0xFF7FD4FF);
        g.centeredText(this.font, Component.literal("Base"), x + 90, y + 43, 0xFFFDE047);
        g.centeredText(this.font, Component.literal("Levad."), x + 126, y + 43, 0xFF98F59A);
        g.centeredText(this.font, Component.literal("Salida"), x + 192, y + 43, 0xFFFFFFFF);

        // Progreso entre Levadura (118,55) y Salida (184,55)
        int progress = this.menu.getProgress();
        int maxProgress = Math.max(1, this.menu.getMaxProgress());
        boolean isFermenting = this.menu.getMode() == 1;
        int fillColor = isFermenting ? 0xFFA855F7 : 0xFFF59E0B;
        float ratio = progress > 0 ? Math.clamp(progress / (float) maxProgress, 0.0F, 1.0F) : 0.0F;

        GothicUiHelper.drawSlantedMeter(g, x + 140.0F, y + 59.0F, 37.0F, 8.0F, 2.5F, ratio, 0.0F,
                fillColor, 0xFF090D16, 0xFF475569);

        // Barra inferior con porcentaje
        int barX = x + 45;
        int barY = y + 76;
        int barW = 156;
        GothicUiHelper.drawSlantedMeter(g, barX, barY, barW, 9.0F, 2.5F, ratio, 0.0F,
                fillColor, 0xFF090D16, 0xFF334155);

        Component statusText;
        if (progress > 0) {
            int pct = Math.min(100, (progress * 100) / maxProgress);
            statusText = Component.literal((isFermenting ? "Fermentando: " : "Oxigenando: ") + pct + "%");
        } else {
            statusText = Component.literal("§7En espera");
        }
        g.centeredText(this.font, statusText, barX + barW / 2, barY + 1, 0xFFFFFFFF);

        // Ranuras exactamente alineadas a FermentationBarrelMenu.slots
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFF22C55E, i -> i == FermentationBarrelMenu.SLOT_OUTPUT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 24,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }
}
