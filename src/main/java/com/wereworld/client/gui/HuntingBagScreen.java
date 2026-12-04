package com.wereworld.client.gui;

import com.wereworld.menu.HuntingBagMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class HuntingBagScreen extends AbstractContainerScreen<HuntingBagMenu> {

    public HuntingBagScreen(HuntingBagMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;
        g.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF1A1E28);
        g.fill(x, y, x + this.imageWidth, y + 1, 0xFF8D6E63);
        g.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, 0xFF8D6E63);
        g.fill(x, y, x + 1, y + this.imageHeight, 0xFF8D6E63);
        g.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, 0xFF8D6E63);

        // Dibujar slots de la Bolsa (3x5)
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 5; c++) {
                int sx = x + 43 + c * 18;
                int sy = y + 17 + r * 18;
                g.fill(sx, sy, sx + 18, sy + 18, 0xFF2B3140);
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF12151C);
            }
        }
        // Dibujar slots del inventario del jugador
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                int sx = x + 7 + c * 18;
                int sy = y + 83 + r * 18;
                g.fill(sx, sy, sx + 18, sy + 18, 0xFF2B3140);
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF12151C);
            }
        }
        for (int c = 0; c < 9; c++) {
            int sx = x + 7 + c * 18;
            int sy = y + 141;
            g.fill(sx, sy, sx + 18, sy + 18, 0xFF2B3140);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF12151C);
        }
    }
}
