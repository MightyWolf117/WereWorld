package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.wereworld.WereWorld;
import com.wereworld.nutrition.DietType;
import com.wereworld.nutrition.NutritionManager;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Locale;

/**
 * Tabla de Alimentación (50/50 Hambre y Saturación + Dieta Activa) sobre UnlimitedScreen.
 */
public class NutritionTableScreen extends WereWorldScreen {

    public NutritionTableScreen(Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "nutrition_table"),
                Component.translatable("gui.wereworld.nutrition.title"), parent);
    }

    @Override
    public void onWindowInit() {
        int px = (this.width - 280) / 2;
        int py = (this.height / 2) - 112;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "nutrition_panel"),
                UiRect.of(px, py, 280, 224), null, 0xFFF97316, 7.0F));
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int cy = this.height / 2;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.close"), b -> {
                    if (this.minecraft != null && this.minecraft.gui != null) {
                        this.minecraft.gui.setScreen(this.parent);
                    }
                })
                .bounds(cx - 50, cy + 88, 100, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 280;
        int panelH = 224;
        int px = cx - panelW / 2;
        int py = cy - 112;

        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(this.font, this.title, cx, py + 8, 0xFFFFD54F);

        int y = py + 26;
        // Hambre 50/50
        double h = NutritionManager.clientHunger;
        double s = NutritionManager.clientSaturation;
        g.text(this.font, String.format(Locale.ROOT, "Hambre: %.1f / 50.0", h), px + 14, y, 0xFFFFCC80, false);
        drawBar(g, px + 14, y + 10, panelW - 28, 8, h / 50.0, 0xFFEF6C00);
        y += 24;

        g.text(this.font, String.format(Locale.ROOT, "Saturación: %.1f / 50.0", s), px + 14, y, 0xFFFFE082, false);
        drawBar(g, px + 14, y + 10, panelW - 28, 8, s / 50.0, 0xFFFFD700);
        y += 26;

        // Dieta Activa
        DietType diet = NutritionManager.clientDietType;
        int dietColor = switch (diet) {
            case BALANCED -> 0xFF66FF99;
            case CARNIVORE -> 0xFFFF5252;
            case VEGETARIAN -> 0xFF55CCFF;
            case NONE -> 0xFFB0BEC5;
        };
        g.text(this.font, Component.translatable("gui.wereworld.nutrition.diet." + diet.name().toLowerCase(Locale.ROOT)),
                px + 14, y, dietColor, true);
        y += 14;
        g.text(this.font, Component.translatable("gui.wereworld.nutrition.diet_desc." + diet.name().toLowerCase(Locale.ROOT)),
                px + 14, y, 0xFFD0D7DE, false);
        y += 18;

        // Contadores de tabla
        g.text(this.font, String.format(Locale.ROOT, "Solo Animal: %d   |   Solo Vegetal: %d",
                NutritionManager.clientAnimalCount, NutritionManager.clientPlantCount), px + 14, y, 0xFFE0E0E0, false);
        y += 12;
        g.text(this.font, String.format(Locale.ROOT, "Mixtos (Animal + Vegetal): %d / 11 para Balanceada",
                NutritionManager.clientMixedCount), px + 14, y, 0xFFA5D6A7, false);
        y += 16;

        g.fill(px + 12, y, px + panelW - 12, y + 1, 0xFF3A3F4B);
        y += 6;
        g.text(this.font, Component.translatable("gui.wereworld.nutrition.recent"), px + 14, y, 0xFFFFD54F, false);
        y += 12;

        List<String> recent = NutritionManager.clientRecentFoods;
        for (int i = 0; i < Math.min(5, recent.size()); i++) {
            String raw = recent.get(i);
            String[] parts = raw.split("\\|", 2);
            String tag = parts.length > 0 ? parts[0] : "V";
            String name = parts.length > 1 ? parts[1] : raw;
            int col = "M".equals(tag) ? 0xFF66FF99 : ("A".equals(tag) ? 0xFFFF8A65 : 0xFF81C784);
            g.text(this.font, "[" + tag + "] " + name, px + 16, y, col, false);
            y += 11;
        }
    }

    private static void drawBar(GuiGraphicsExtractor g, int x, int y, int w, int h, double ratio, int color) {
        GothicUiHelper.drawSlantedMeter(g, x, y, w, h, 2.5F, (float) Math.clamp(ratio, 0.0, 1.0), 0.0F,
                color, 0xE60B0F17, 0xFF475569);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
