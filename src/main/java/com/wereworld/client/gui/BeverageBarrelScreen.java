package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.block.entity.BeverageBarrelBlockEntity;
import com.wereworld.menu.BeverageBarrelMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class BeverageBarrelScreen extends UnlimitedContainerScreen<BeverageBarrelMenu> {

    public BeverageBarrelScreen(BeverageBarrelMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "beverage_barrel"), menu, playerInventory, title, 220, 176);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 30;
        this.inventoryLabelY = 82;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFFF59E0B));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "beverage_barrel_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFFF59E0B, 7.0F));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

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

        // Indicador dedicado de agua cargada (0/3 .. 3/3 y mB) + Receta seleccionada
        int waterLvl = Math.clamp(this.menu.getWaterLevel(), 0, BeverageBarrelBlockEntity.MAX_WATER_LEVEL);
        int waterMb = switch (waterLvl) {
            case 1 -> 333;
            case 2 -> 667;
            case 3 -> 1000;
            default -> 0;
        };
        float waterRatio = waterLvl / (float) BeverageBarrelBlockEntity.MAX_WATER_LEVEL;
        int wBoxX = x + 12;
        int wBoxY = y + 19;
        int wBoxW = 98;
        GothicUiHelper.drawSlantedMeter(g, wBoxX, wBoxY, wBoxW, 11.0F, 2.5F, waterRatio, 0.0F,
                0xFF0EA5E9, 0xFF09131C, 0xFF38BDF8);
        Component waterComp = Component.translatable("gui.wereworld.barrel.water_tank", waterLvl, BeverageBarrelBlockEntity.MAX_WATER_LEVEL, waterMb);
        int wtw = this.font.width(waterComp);
        if (wtw > wBoxW - 6) {
            float scale = Math.max(0.65F, (wBoxW - 6.0F) / (float) wtw);
            g.pose().pushMatrix();
            g.pose().translate(wBoxX + wBoxW / 2.0F, wBoxY + 2.0F);
            g.pose().scale(scale, scale);
            g.centeredText(this.font, waterComp, 0, 0, 0xFFFFFFFF);
            g.pose().popMatrix();
        } else {
            g.centeredText(this.font, waterComp, wBoxX + wBoxW / 2, wBoxY + 2, 0xFFFFFFFF);
        }

        int prodCode = this.menu.getPortionsReady() > 0 ? this.menu.getReadyProductCode() : this.menu.getIngredientCode();
        Component recipeComp = switch (prodCode) {
            case 1 -> Component.translatable("gui.wereworld.barrel.recipe_mead");
            case 2 -> Component.translatable("gui.wereworld.barrel.recipe_liquor");
            default -> Component.translatable("gui.wereworld.barrel.recipe_none");
        };
        g.text(this.font, recipeComp, x + 115, y + 21, prodCode == 1 ? 0xFFFFCA28 : (prodCode == 2 ? 0xFFE0F7FA : 0xFF9E9E9E), true);

        // Barra de fermentación
        int barX = x + 14;
        int barY = y + 66;
        int barW = 192;
        int progress = this.menu.getProgress();
        float ratio = this.menu.getPortionsReady() > 0
                ? 1.0F
                : (progress > 0 ? Math.clamp(progress / (float) BeverageBarrelBlockEntity.FERMENTATION_TIME, 0.0F, 1.0F) : 0.0F);
        int fillCol = this.menu.getPortionsReady() > 0 ? 0xFF4CAF50 : 0xFFFFB300;
        GothicUiHelper.drawSlantedMeter(g, barX, barY, barW, 8, 2.5F, ratio, 0.0F, fillCol, 0xFF1A130E, 0xFF664C3A);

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

        // Ranuras exactamente alineadas
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFFF59E0B, i -> i == 4);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 16,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }
}
