package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.block.entity.CookingPotBlockEntity;
import com.wereworld.menu.CookingPotMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CookingPotScreen extends UnlimitedContainerScreen<CookingPotMenu> {

    public CookingPotScreen(CookingPotMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "cooking_pot"), menu, playerInventory, title, 220, 176);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 30;
        this.inventoryLabelY = 82;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFFF59E0B));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "cooking_pot_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFFF59E0B, 7.0F));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        // Panel superior de estación (madera/cobre cálido)
        g.fill(x + 7, y + 17, x + 213, y + 79, 0xFF4A382C);
        drawBorder(g, x + 7, y + 17, 206, 62, 0xFF2B1F18, 0xFF8C6E58);

        // Etiquetas cortas sobre cada slot
        g.text(this.font, Component.translatable("gui.wereworld.slot.water"), x + 20, y + 33, 0xFF7FD4FF, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.rice"), x + 58, y + 33, 0xFFFFE58A, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.extra"), x + 96, y + 33, 0xFF98F59A, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.bowl"), x + 136, y + 33, 0xFFD8B88C, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.out"), x + 178, y + 33, 0xFFFFFFFF, false);

        // Indicador superior: Estado de fogata y agua
        Component heatComp = this.menu.isCampfireLit()
                ? Component.translatable("gui.wereworld.cooking_pot.heat_on")
                : Component.translatable("gui.wereworld.cooking_pot.heat_off");
        g.text(this.font, heatComp, x + 14, y + 21, this.menu.isCampfireLit() ? 0xFFFFAA33 : 0xFFFF5555, true);

        Component waterComp = Component.translatable(
                this.menu.hasWater() ? "gui.wereworld.status.water_yes" : "gui.wereworld.status.water_no");
        g.text(this.font, waterComp, x + 142, y + 21, this.menu.hasWater() ? 0xFF55CCFF : 0xFFAAAAAA, true);

        // Barra de progreso de cocción
        int barX = x + 14;
        int barY = y + 66;
        int barW = 192;
        int progress = this.menu.getCookingProgress();
        float ratio = this.menu.getPortionsReady() > 0
                ? 1.0F
                : (progress > 0 ? Math.clamp(progress / (float) CookingPotBlockEntity.COOK_TIME, 0.0F, 1.0F) : 0.0F);
        int fillCol = this.menu.getPortionsReady() > 0 ? 0xFF4CAF50 : 0xFFFF9800;
        GothicUiHelper.drawSlantedMeter(g, barX, barY, barW, 8, 2.5F, ratio, 0.0F, fillCol, 0xFF1A1614, 0xFF8C6E58);

        // Texto de resumen
        Component statusLine;
        if (this.menu.getPortionsReady() > 0) {
            statusLine = Component.translatable("gui.wereworld.cooking_pot.portions", this.menu.getPortionsReady());
        } else if (progress > 0) {
            int pct = (progress * 100) / CookingPotBlockEntity.COOK_TIME;
            statusLine = Component.translatable("gui.wereworld.cooking_pot.cooking", pct, this.menu.getExtraCount());
        } else {
            statusLine = Component.translatable("gui.wereworld.cooking_pot.counts", this.menu.getRiceCount(), this.menu.getExtraCount());
        }
        int tw = this.font.width(statusLine);
        g.text(this.font, statusLine, barX + (barW - tw) / 2, barY, 0xFFFFFFFF, true);

        // Ranuras de los 5 slots + inventario exactamente alineadas
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFFF59E0B, i -> i == 4);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 16,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }

    static void drawPanel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        GothicUiHelper.drawGothicWindow(g, x, y, w, h, 0xFFF59E0B);
    }

    static void drawBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int topLeft, int bottomRight) {
        g.fill(x, y, x + w, y + 1, topLeft);
        g.fill(x, y, x + 1, y + h, topLeft);
        g.fill(x, y + h - 1, x + w, y + h, bottomRight);
        g.fill(x + w - 1, y, x + w, y + h, bottomRight);
    }

    static void drawSlotBox(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, 0xFF0F1622);
        drawBorder(g, x, y, 18, 18, 0xFF334155, 0xFF64748B);
    }

    static void drawPlayerInventorySlots(GuiGraphicsExtractor g, int startX, int startY) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(g, startX + col * 18, startY + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(g, startX + col * 18, startY + 58);
        }
    }
}
