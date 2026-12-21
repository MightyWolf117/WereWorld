package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.menu.BreadOvenMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class BreadOvenScreen extends UnlimitedContainerScreen<BreadOvenMenu> {

    public BreadOvenScreen(BreadOvenMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "bread_oven"), menu, playerInventory, title, 232, 216);
        this.titleLabelX = 12;
        this.titleLabelY = 7;
        this.inventoryLabelX = 35;
        this.inventoryLabelY = 113;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFFF59E0B));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "bread_oven_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFFF59E0B, 7.0F));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        // Cámara del horno de ladrillo / piedra
        UiShapes.fillChamferedPanel(g, x + 10.0F, y + 21.0F, 212.0F, 88.0F, 5.0F, 0xFF1D1512, 0xFF0E0A08, 0xFF78350F);

        // Etiquetas laterales claras
        g.text(this.font, Component.literal("Masa"), x + 24, y + 49, 0xFFFDE68A, true);
        g.text(this.font, Component.literal("Fuego"), x + 24, y + 87, 0xFFFDBA74, true);
        g.text(this.font, Component.literal("Pan"), x + 165, y + 68, 0xFFFFFFFF, true);

        // Indicador vectorial de llama entre SLOT_INPUT (66,45) y SLOT_FUEL (66,83)
        int flameBoxX = x + 68;
        int flameBoxY = y + 65;
        g.fill(flameBoxX, flameBoxY, flameBoxX + 12, flameBoxY + 14, 0xFF0B0908);
        if (this.menu.isLit()) {
            int burnHeight = Math.clamp(this.menu.getBurnProgress(), 2, 13);
            int flameTop = flameBoxY + (14 - burnHeight);
            g.fill(flameBoxX + 1, flameTop, flameBoxX + 11, flameBoxY + 13, 0xFFFF6D00);
            if (burnHeight > 4) {
                g.fill(flameBoxX + 3, flameTop + 2, flameBoxX + 9, flameBoxY + 13, 0xFFFFD54F);
            }
        }

        // Progreso de horneado entre (66,64) y (140,64)
        int cookWidth = this.menu.getCookProgress();
        float cookRatio = Math.clamp(cookWidth / 24.0F, 0.0F, 1.0F);
        int barX = x + 90;
        int barY = y + 67;
        GothicUiHelper.drawSlantedMeter(g, barX, barY, 42.0F, 8.0F, 2.5F, cookRatio, 0.0F,
                0xFFF59E0B, 0xFF140D08, 0xFF92400E);

        g.text(this.font, Component.literal("§6§lRendimiento x2"), x + 88, y + 48, 0xFFFFDD, true);
        int pct = Math.min(100, (cookWidth * 100) / 24);
        g.centeredText(this.font, Component.literal(cookWidth > 0 ? "§e" + pct + "%" : "§70%"), barX + 21, y + 79, 0xFFFFFFFF);

        // Ranuras exactamente alineadas a BreadOvenMenu.slots
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFFF59E0B, i -> i == BreadOvenMenu.SLOT_OUTPUT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 24,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }
}
