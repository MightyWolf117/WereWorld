package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.menu.LycanthropeMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Ventana dedicada de Karma y alineación de bonificaciones exclusivas x2.
 */
public class KarmaScreen extends WereWorldScreen {

    private static final int WIN_W = 300;
    private static final int WIN_H = 216;
    private final LycanthropeMenu menu;
    private int px;
    private int py;

    public KarmaScreen(LycanthropeMenu menu, @Nullable Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "karma_screen"),
                Component.literal("Alineación de Karma"), parent);
        this.menu = menu;
    }

    @Override
    public void onWindowInit() {
        this.px = (this.width - WIN_W) / 2;
        this.py = (this.height - WIN_H) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "karma_panel"),
                UiRect.of(px, py, WIN_W, WIN_H), null, GothicUiHelper.LYCAN_ALPHA_ACCENT, 8.0F));
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.literal("Ver Dominación →"), b -> {
            if (this.minecraft != null && this.minecraft.gui != null) {
                this.minecraft.gui.setScreen(new DominationScreen(this.menu, this));
            }
        }).bounds(px + 14, py + 186, 132, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("Volver"), b -> this.onClose())
                .bounds(px + 154, py + 186, 132, 18).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        int karma = this.menu != null ? this.menu.getKarma() : ClientLycanthropyData.karma;
        g.centeredText(this.font, Component.literal("§6§lAlineación de Karma"), px + WIN_W / 2, py + 10, 0xFFFBBF24);

        String stateLabel;
        int stateColor;
        String ruleText;
        if (karma > 0) {
            stateLabel = karma > 100 ? "GUARDIÁN DE LA NOCHE (POSITIVO)" : "INCLINACIÓN POSITIVA (CONTROL)";
            stateColor = 0xFF4ADE80;
            ruleText = "Solo bonos de Rama CONTROL activos · ¡Doblados x2!";
        } else if (karma < 0) {
            stateLabel = karma < -100 ? "BESTIA SANGUINARIA (NEGATIVO)" : "INCLINACIÓN NEGATIVA (SALVAJE)";
            stateColor = 0xFFF87171;
            ruleText = "Solo bonos de Rama SALVAJE activos · ¡Doblados x2!";
        } else {
            stateLabel = "ACECHADOR NEUTRAL (0)";
            stateColor = 0xFFFBBF24;
            ruleText = "Karma 0: ambas ramas activas en valor base (x1).";
        }

        g.centeredText(this.font, "Karma actual: " + (karma > 0 ? "+" + karma : karma), px + WIN_W / 2, py + 28, 0xFFFFFFFF);
        g.centeredText(this.font, stateLabel, px + WIN_W / 2, py + 41, stateColor);

        // Barra horizontal de Karma (-200..+200)
        float ratio = Math.clamp((karma + 200.0F) / 400.0F, 0.0F, 1.0F);
        int barCol = karma > 0 ? 0xFF22C55E : (karma < 0 ? 0xFFEF4444 : 0xFFEAB308);
        GothicUiHelper.drawSlantedMeter(g, px + 36, py + 58, WIN_W - 72, 10, 3.0F, ratio, ratio, barCol, 0xDD0A070D, 0xFF575055);
        g.text(this.font, "-200", px + 12, py + 59, 0xFFF87171, false);
        g.text(this.font, "+200", px + WIN_W - 34, py + 59, 0xFF4ADE80, false);

        UiShapes.fillChamferedPanel(g, px + 14, py + 76, WIN_W - 28, 22, 3.0F, 0xEE18121E, 0xF50B080F, stateColor);
        g.centeredText(this.font, ruleText, px + WIN_W / 2, py + 83, stateColor);

        int y = py + 108;
        if (karma > 100) {
            g.text(this.font, "§a✔ Mobs pacíficos no te temen", px + 18, y, 0xFFE2E8F0, false);
            g.text(this.font, "§a✔ Aldeanos te lanzan regalos periódicos", px + 18, y + 14, 0xFFE2E8F0, false);
            g.text(this.font, "§a✔ 10% descuento pasivo con aldeanos", px + 18, y + 28, 0xFFE2E8F0, false);
            g.text(this.font, "§a✔ Lobos salvajes se doman con 1 hueso", px + 18, y + 42, 0xFFE2E8F0, false);
            g.text(this.font, "§a✔ Daño mortal a mascotas a 100m va a ti", px + 18, y + 56, 0xFFE2E8F0, false);
        } else if (karma < -100) {
            g.text(this.font, "§c✖ Mobs pacíficos huyen aterrados", px + 18, y, 0xFFE2E8F0, false);
            g.text(this.font, "§c✖ Gatos y ocelotes rechazan domesticación", px + 18, y + 14, 0xFFE2E8F0, false);
            g.text(this.font, "§c✖ Aldeanos huyen e inflan sus precios", px + 18, y + 28, 0xFFE2E8F0, false);
            g.text(this.font, "§c✖ Golems de hierro atacan a la vista", px + 18, y + 42, 0xFFE2E8F0, false);
            g.text(this.font, "§4✔ 20% drop de esmeraldas al matar aldeano", px + 18, y + 56, 0xFFFCA5A5, false);
        } else {
            g.text(this.font, "§e~ Mobs pacíficos huyen con cautela", px + 18, y + 4, 0xFFE2E8F0, false);
            g.text(this.font, "§e~ Golems atacan si dañas aldeanos", px + 18, y + 18, 0xFFE2E8F0, false);
            g.text(this.font, "§7Asesina monstruos para subir Karma (+)", px + 18, y + 36, 0xFF94A3B8, false);
            g.text(this.font, "§7Asesina aldeanos o fauna para bajarlo (-)", px + 18, y + 50, 0xFF94A3B8, false);
        }
    }
}
