package com.wereworld.mixin.client;

import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.client.gui.GothicUiHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reemplaza el fondo gris vanilla de InventoryScreen por un diseño RPG Gótico Plateado
 * manteniendo exactamente las coordenadas de los 46 slots de InventoryMenu.
 */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {

    @Shadow
    private float xMouse;

    @Shadow
    private float yMouse;

    protected InventoryScreenMixin(InventoryMenu menu, RecipeBookComponent<?> recipeBookComponent, Inventory playerInventory, Component title) {
        super(menu, recipeBookComponent, playerInventory, title);
    }

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void wereworld$drawGothicInventoryBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ci.cancel();
        int xo = this.leftPos;
        int yo = this.topPos;

        int accent = ClientLycanthropyData.isTransformed
                ? (ClientLycanthropyData.isAlpha ? 0xFFF59E0B : 0xFFE11D48)
                : 0xFF38BDF8;

        // 1. Lienzo principal Gótico Plateado (176x166)
        GothicUiHelper.drawGothicWindow(g, xo, yo, this.imageWidth, this.imageHeight, accent);

        // 2. Pedestal oscuro del jugador (26..75, 8..78)
        g.fill(xo + 26, yo + 8, xo + 75, yo + 78, 0xFF070A10);
        g.fill(xo + 25, yo + 7, xo + 76, yo + 8, 0xFF475569);
        g.fill(xo + 25, yo + 78, xo + 76, yo + 79, 0xFF64748B);
        g.fill(xo + 25, yo + 8, xo + 26, yo + 78, 0xFF475569);
        g.fill(xo + 75, yo + 8, xo + 76, yo + 78, 0xFF64748B);

        // 3. Slots de Armadura (4) y Mano Secundaria (1)
        for (int i = 0; i < 4; i++) {
            drawGothicSlot(g, xo + 7, yo + 7 + i * 18);
        }
        drawGothicSlot(g, xo + 76, yo + 61);

        // 4. Cuadrícula de Crafteo 2x2 + Flecha + Resultado
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 2; c++) {
                drawGothicSlot(g, xo + 97 + c * 18, yo + 17 + r * 18);
            }
        }
        // Flecha plateada de crafteo
        g.fill(xo + 136, yo + 34, xo + 146, yo + 37, 0xFF94A3B8);
        g.fill(xo + 146, yo + 31, xo + 148, yo + 40, 0xFFCBD5E1);
        g.fill(xo + 148, yo + 33, xo + 150, yo + 38, 0xFFE2E8F0);
        g.fill(xo + 150, yo + 35, xo + 151, yo + 36, 0xFFFFFFFF);
        drawGothicSlot(g, xo + 153, yo + 27);

        // 5. Inventario Principal (3x9) y Hotbar (1x9)
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                drawGothicSlot(g, xo + 7 + c * 18, yo + 83 + r * 18);
            }
        }
        for (int c = 0; c < 9; c++) {
            drawGothicSlot(g, xo + 7 + c * 18, yo + 141);
        }

        // 6. Modelo del jugador siguiendo el cursor
        if (this.minecraft != null && this.minecraft.player != null) {
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    g, xo + 26, yo + 8, xo + 75, yo + 78,
                    30, 0.0625F, this.xMouse, this.yMouse, this.minecraft.player);
        }
    }

    @Inject(method = "extractLabels", at = @At("HEAD"), cancellable = true)
    private void wereworld$drawGothicInventoryLabels(GuiGraphicsExtractor g, int xm, int ym, CallbackInfo ci) {
        ci.cancel();
        g.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFE2E8F0, true);
    }

    private static void drawGothicSlot(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, 0xFF0E141F);
        g.fill(x, y, x + 18, y + 1, 0xFF1E293B);
        g.fill(x, y, x + 1, y + 18, 0xFF1E293B);
        g.fill(x, y + 17, x + 18, y + 18, 0xFF475569);
        g.fill(x + 17, y, x + 18, y + 18, 0xFF475569);
    }
}
