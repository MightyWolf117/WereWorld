package com.wereworld.client.gui;

import com.wereworld.block.entity.CookingPotBlockEntity;
import com.wereworld.menu.CookingPotMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CookingPotScreen extends AbstractContainerScreen<CookingPotMenu> {

    public CookingPotScreen(CookingPotMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 220, 176);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 30;
        this.inventoryLabelY = 82;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        // Fondo de panel estilo Minecraft con marco biselado
        drawPanel(g, x, y, this.imageWidth, this.imageHeight);

        // Panel superior de estación (oscuro cálido de cocina)
        g.fill(x + 7, y + 17, x + 213, y + 79, 0xFF2B2420);
        drawBorder(g, x + 7, y + 17, 206, 62, 0xFF14100E, 0xFF5A4E46);

        // Ranuras de los 5 slots de la Olla
        drawSlotBox(g, x + 23, y + 43);  // Agua
        drawSlotBox(g, x + 61, y + 43);  // Arroz
        drawSlotBox(g, x + 99, y + 43);  // Extra
        drawSlotBox(g, x + 141, y + 43); // Cuenco
        drawSlotBox(g, x + 179, y + 43); // Salida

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
        g.fill(barX, barY, barX + barW, barY + 8, 0xFF1A1614);
        int progress = this.menu.getCookingProgress();
        int fillW = (progress * barW) / CookingPotBlockEntity.COOK_TIME;
        if (this.menu.getPortionsReady() > 0) {
            g.fill(barX, barY, barX + barW, barY + 8, 0xFF4CAF50);
        } else if (fillW > 0) {
            g.fill(barX, barY, barX + fillW, barY + 8, 0xFFFF9800);
        }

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

        // Ranuras del inventario del jugador (3x9 + 1x9)
        drawPlayerInventorySlots(g, x + 29, y + 93);
    }

    static void drawPanel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFFC6C6C6);
        g.fill(x, y, x + w, y + 2, 0xFFFFFFFF);
        g.fill(x, y, x + 2, y + h, 0xFFFFFFFF);
        g.fill(x, y + h - 2, x + w, y + h, 0xFF555555);
        g.fill(x + w - 2, y, x + w, y + h, 0xFF555555);
    }

    static void drawBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int topLeft, int bottomRight) {
        g.fill(x, y, x + w, y + 1, topLeft);
        g.fill(x, y, x + 1, y + h, topLeft);
        g.fill(x, y + h - 1, x + w, y + h, bottomRight);
        g.fill(x + w - 1, y, x + w, y + h, bottomRight);
    }

    static void drawSlotBox(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        drawBorder(g, x, y, 18, 18, 0xFF373737, 0xFFFFFFFF);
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
