package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.menu.RpgGearMenu;
import com.wereworld.registry.ModDataComponents;
import com.wereworld.registry.ModDataComponents.AccessoryData;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class RpgGearScreen extends UnlimitedContainerScreen<RpgGearMenu> {

    public RpgGearScreen(RpgGearMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_gear"), menu, playerInventory, title, 256, 186);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 48;
        this.inventoryLabelY = 92;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFFA855F7));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_gear_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFFA855F7, 7.0F));
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.gear.apply"), b -> {
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
                    }
                }).bounds(this.leftPos + 162, this.topPos + 54, 78, 16).build()
        );
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        // Panel izquierdo amplio (142px): 6 slots de equipamiento especial
        g.fill(x + 7, y + 17, x + 150, y + 90, 0xFF1A1E29);
        CookingPotScreen.drawBorder(g, x + 7, y + 17, 143, 73, 0xFF0E1016, 0xFF454E66);

        for (int i = 0; i < 6; i++) {
            int sx = x + ((i < 3) ? 13 : 85);
            int sy = y + 23 + (i % 3) * 24;
            CookingPotScreen.drawSlotBox(g, sx, sy);
        }

        // Etiquetas holgadas para cada uno de los 6 slots
        g.text(this.font, Component.translatable("gui.wereworld.gear.gloves"), x + 34, y + 28, 0xFFB0BEC5, false);
        g.text(this.font, Component.translatable("gui.wereworld.gear.necklace"), x + 34, y + 52, 0xFFB0BEC5, false);
        g.text(this.font, Component.translatable("gui.wereworld.gear.earrings"), x + 34, y + 76, 0xFFB0BEC5, false);
        g.text(this.font, Component.translatable("gui.wereworld.gear.belt"), x + 106, y + 28, 0xFFB0BEC5, false);
        g.text(this.font, Component.translatable("gui.wereworld.gear.pauldrons"), x + 106, y + 52, 0xFFB0BEC5, false);
        g.text(this.font, Component.translatable("gui.wereworld.gear.bracers"), x + 106, y + 76, 0xFFB0BEC5, false);

        // Panel derecho amplio (94px): Estación de Engarce (5 slots) & Wolfita Pura
        g.fill(x + 154, y + 17, x + 249, y + 90, 0xFF211729);
        CookingPotScreen.drawBorder(g, x + 154, y + 17, 95, 73, 0xFF120C16, 0xFF5D3F73);

        CookingPotScreen.drawSlotBox(g, x + 169, y + 32); // Accesorio
        g.text(this.font, "+", x + 197, y + 37, 0xFFCE93D8, true);
        CookingPotScreen.drawSlotBox(g, x + 213, y + 32); // Mineral o Wolfita Verdadera

        Component socketTitle = Component.translatable("gui.wereworld.gear.socket_title");
        int stw = this.font.width(socketTitle);
        g.text(this.font, socketTitle, x + 154 + (95 - stw) / 2, y + 20, 0xFFE1BEE7, false);

        // 5 indicadores de engarce (slots llenos vs vacíos)
        ItemStack workAcc = this.menu.getWorkAccessory();
        AccessoryData data = workAcc.isEmpty()
                ? AccessoryData.EMPTY
                : workAcc.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
        int filled = data.sockets().size();
        for (int s = 0; s < 5; s++) {
            int ix = x + 167 + s * 14;
            int iy = y + 75;
            g.fill(ix, iy, ix + 10, iy + 10, s < filled ? 0xFFAB47BC : 0xFF141018);
            CookingPotScreen.drawBorder(g, ix, iy, 10, 10, 0xFF0A080C, data.pureWolfite() ? 0xFFFFD54F : 0xFF7B5EA7);
        }

        // Ranuras exactamente alineadas
        GothicUiHelper.drawMenuSlots(g, this.menu, x, y, 0xFFA855F7, i -> i < 8);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 16,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }
}
