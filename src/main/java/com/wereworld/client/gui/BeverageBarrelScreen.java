package com.wereworld.client.gui;

import com.wereworld.block.entity.BeverageBarrelBlockEntity;
import com.wereworld.menu.BeverageBarrelMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BeverageBarrelScreen extends AbstractContainerScreen<BeverageBarrelMenu> {

    public BeverageBarrelScreen(BeverageBarrelMenu menu, Inventory playerInventory, Component title) {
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

        CookingPotScreen.drawPanel(g, x, y, this.imageWidth, this.imageHeight);

        // Panel superior estilo bodega/madera envejecida
        g.fill(x + 7, y + 17, x + 213, y + 79, 0xFF2E2219);
        CookingPotScreen.drawBorder(g, x + 7, y + 17, 206, 62, 0xFF17100B, 0xFF664C3A);

        // 5 slots del Barril de Bebidas
        CookingPotScreen.drawSlotBox(g, x + 23, y + 43);  // Agua
        CookingPotScreen.drawSlotBox(g, x + 61, y + 43);  // Miel / Azúcar
        CookingPotScreen.drawSlotBox(g, x + 99, y + 43);  // Levadura
        CookingPotScreen.drawSlotBox(g, x + 141, y + 43); // Botella
        CookingPotScreen.drawSlotBox(g, x + 179, y + 43); // Salida

        g.text(this.font, Component.translatable("gui.wereworld.slot.water"), x + 20, y + 33, 0xFF7FD4FF, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.base"), x + 59, y + 33, 0xFFFFD54F, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.yeast"), x + 93, y + 33, 0xFFC5E1A5, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.bottle"), x + 139, y + 33, 0xFFB0BEC5, false);
        g.text(this.font, Component.translatable("gui.wereworld.slot.out"), x + 178, y + 33, 0xFFFFFFFF, false);

        // Estado superior: Agua + Receta seleccionada
        Component waterComp = Component.translatable(
                this.menu.hasWater() ? "gui.wereworld.status.water_yes" : "gui.wereworld.status.water_no");
        g.text(this.font, waterComp, x + 14, y + 21, this.menu.hasWater() ? 0xFF55CCFF : 0xFFAAAAAA, true);

        int prodCode = this.menu.getPortionsReady() > 0 ? this.menu.getReadyProductCode() : this.menu.getIngredientCode();
        Component recipeComp = switch (prodCode) {
            case 1 -> Component.translatable("gui.wereworld.barrel.recipe_mead");
            case 2 -> Component.translatable("gui.wereworld.barrel.recipe_liquor");
            default -> Component.translatable("gui.wereworld.barrel.recipe_none");
        };
        g.text(this.font, recipeComp, x + 114, y + 21, prodCode == 1 ? 0xFFFFCA28 : (prodCode == 2 ? 0xFFE0F7FA : 0xFF9E9E9E), true);

        // Barra de fermentación
        int barX = x + 14;
        int barY = y + 66;
        int barW = 192;
        g.fill(barX, barY, barX + barW, barY + 8, 0xFF1A130E);
        int progress = this.menu.getProgress();
        if (this.menu.getPortionsReady() > 0) {
            g.fill(barX, barY, barX + barW, barY + 8, 0xFF4CAF50);
        } else if (progress > 0) {
            int fillW = (progress * barW) / BeverageBarrelBlockEntity.FERMENTATION_TIME;
            g.fill(barX, barY, barX + fillW, barY + 8, 0xFFFFB300);
        }

        Component statusText;
        if (this.menu.getPortionsReady() > 0) {
            statusText = Component.translatable("gui.wereworld.barrel.portions", this.menu.getPortionsReady());
        } else if (progress > 0) {
            int pct = (progress * 100) / BeverageBarrelBlockEntity.FERMENTATION_TIME;
            statusText = Component.translatable("gui.wereworld.barrel.fermenting", pct);
        } else {
            statusText = Component.translatable(
                    this.menu.hasYeast() ? "gui.wereworld.barrel.yeast_yes" : "gui.wereworld.barrel.yeast_no");
        }
        int tw = this.font.width(statusText);
        g.text(this.font, statusText, barX + (barW - tw) / 2, barY, 0xFFFFFFFF, true);

        // Inventario del jugador
        CookingPotScreen.drawPlayerInventorySlots(g, x + 29, y + 93);
    }
}
