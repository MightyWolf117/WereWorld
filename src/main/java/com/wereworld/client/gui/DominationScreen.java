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
 * Ventana dedicada y amplia para Rama Control vs Rama Salvaje sin solapamientos,
 * indicando claramente la rama activa x2 según el Karma.
 */
public class DominationScreen extends WereWorldScreen {

    private static final int WIN_W = 356;
    private static final int WIN_H = 236;
    private final LycanthropeMenu menu;
    private int px;
    private int py;
    private Button upCtrlBtn;
    private Button upWildBtn;

    public DominationScreen(LycanthropeMenu menu, @Nullable Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "domination_screen"),
                Component.literal("Dominación: Control y Salvaje"), parent);
        this.menu = menu;
    }

    @Override
    public void onWindowInit() {
        this.px = (this.width - WIN_W) / 2;
        this.py = (this.height - WIN_H) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "domination_panel"),
                UiRect.of(px, py, WIN_W, WIN_H), null, GothicUiHelper.LYCAN_MOON_ACCENT, 8.0F));
    }

    @Override
    protected void init() {
        super.init();
        int colW = 160;
        this.upCtrlBtn = this.addRenderableWidget(Button.builder(Component.literal("+1 Control (-1 XP)"), b -> clickBtn(1))
                .bounds(px + 14, py + 184, colW, 18).build());
        this.upWildBtn = this.addRenderableWidget(Button.builder(Component.literal("+1 Salvaje (-1 XP)"), b -> clickBtn(2))
                .bounds(px + 182, py + 184, colW, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("← Karma"), b -> {
            if (this.minecraft != null && this.minecraft.gui != null) {
                this.minecraft.gui.setScreen(new KarmaScreen(this.menu, this));
            }
        }).bounds(px + 14, py + 208, 160, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("Volver"), b -> this.onClose())
                .bounds(px + 182, py + 208, 160, 18).build());
        refreshButtons();
    }

    private void clickBtn(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null && this.menu != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private void refreshButtons() {
        int xp = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;
        boolean creative = this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative();
        int ctrl = this.menu != null ? this.menu.getControlLevel() : ClientLycanthropyData.controlLevel;
        int wild = this.menu != null ? this.menu.getWildLevel() : ClientLycanthropyData.wildLevel;
        if (this.upCtrlBtn != null) this.upCtrlBtn.active = (xp >= 1 || creative) && ctrl < 100;
        if (this.upWildBtn != null) this.upWildBtn.active = (xp >= 1 || creative) && wild < 100;
    }

    @Override
    public void tick() {
        super.tick();
        refreshButtons();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int karma = this.menu != null ? this.menu.getKarma() : ClientLycanthropyData.karma;
        int ctrlLvl = this.menu != null ? this.menu.getControlLevel() : ClientLycanthropyData.controlLevel;
        int wildLvl = this.menu != null ? this.menu.getWildLevel() : ClientLycanthropyData.wildLevel;
        int xp = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;

        g.centeredText(this.font, Component.literal("§e§lDominación · Experiencia: §f" + xp), px + WIN_W / 2, py + 10, 0xFFFDE047);

        boolean ctrlActive = karma >= 0;
        boolean wildActive = karma <= 0;
        String ctrlBadge = karma > 0 ? "§a[x2 ACTIVA]" : (karma == 0 ? "§e[x1]" : "§8[BLOQ. KARMA-]");
        String wildBadge = karma < 0 ? "§c[x2 ACTIVA]" : (karma == 0 ? "§e[x1]" : "§8[BLOQ. KARMA+]");

        // Columna Control
        int cx = px + 14;
        int colW = 160;
        UiShapes.fillChamferedPanel(g, cx, py + 28, colW, 150, 4.0F, 0xEE101620, 0xF5080B10, ctrlActive ? 0xFF38BDF8 : 0xFF3F3A3E);
        g.text(this.font, "§b§lCONTROL", cx + 8, py + 34, 0xFF38BDF8, true);
        g.text(this.font, ctrlBadge, cx + colW - 8 - this.font.width(ctrlBadge), py + 34, 0xFFE2E8F0, true);
        g.text(this.font, "Nivel: §f" + ctrlLvl + " §7/ 100", cx + 8, py + 47, 0xFFCBD5E1, false);
        int cy = py + 62;
        int mC = karma > 0 ? 2 : 1;
        g.text(this.font, (ctrlLvl >= 5 ? "§a" : "§8") + "• +" + (10 * mC) + "% Salud hum. (Nv.5)", cx + 8, cy, 0xFFFFFFFF, false);
        g.text(this.font, (ctrlLvl >= 10 ? "§a" : "§8") + "• -" + (2 * mC) + "% Daño hostil (Nv.10)", cx + 8, cy + 13, 0xFFFFFFFF, false);
        g.text(this.font, (ctrlLvl >= 15 ? "§a" : "§8") + "• Regen HP < 10% (Nv.15)", cx + 8, cy + 26, 0xFFFFFFFF, false);
        g.text(this.font, (ctrlLvl >= 20 ? "§a" : "§8") + "• Prot. horaria x" + mC + " (Nv.20)", cx + 8, cy + 39, 0xFFFFFFFF, false);
        g.text(this.font, (ctrlLvl >= 25 ? "§a" : "§8") + "• Comer sin penal. (Nv.25)", cx + 8, cy + 52, 0xFFFFFFFF, false);
        g.text(this.font, (ctrlLvl >= 50 ? "§a" : "§8") + "• +" + (20 * mC) + "% Suerte (Nv.50)", cx + 8, cy + 65, 0xFFFFFFFF, false);
        float cExtra = ctrlLvl > 50 ? (ctrlLvl - 50) * 0.5F * mC : 0.0F;
        g.text(this.font, (ctrlLvl > 50 ? "§a" : "§8") + "• +" + (0.5F * mC) + " HP/nv (" + cExtra + ")", cx + 8, cy + 78, 0xFFFFFFFF, false);

        // Columna Salvaje
        int wx = px + 182;
        UiShapes.fillChamferedPanel(g, wx, py + 28, colW, 150, 4.0F, 0xEE1E1014, 0xF5100709, wildActive ? 0xFFEF4444 : 0xFF3F3A3E);
        g.text(this.font, "§c§lSALVAJE", wx + 8, py + 34, 0xFFF87171, true);
        g.text(this.font, wildBadge, wx + colW - 8 - this.font.width(wildBadge), py + 34, 0xFFE2E8F0, true);
        g.text(this.font, "Nivel: §f" + wildLvl + " §7/ 100", wx + 8, py + 47, 0xFFCBD5E1, false);
        int wy = py + 62;
        int mW = karma < 0 ? 2 : 1;
        g.text(this.font, (wildLvl >= 5 ? "§c" : "§8") + "• +" + (8 * mW) + "% Daño total (Nv.5)", wx + 8, wy, 0xFFFFFFFF, false);
        g.text(this.font, (wildLvl >= 10 ? "§c" : "§8") + "• +" + (2 * mW) + " Daño atq (Nv.10)", wx + 8, wy + 13, 0xFFFFFFFF, false);
        g.text(this.font, (wildLvl >= 15 ? "§c" : "§8") + "• " + (5 * mW) + "% Robo vida (Nv.15)", wx + 8, wy + 26, 0xFFFFFFFF, false);
        g.text(this.font, (wildLvl >= 20 ? "§c" : "§8") + "• Curación veloz (Nv.20)", wx + 8, wy + 39, 0xFFFFFFFF, false);
        g.text(this.font, (wildLvl >= 25 ? "§c" : "§8") + "• +" + mW + "% Daño/HP falt. (Nv.25)", wx + 8, wy + 52, 0xFFFFFFFF, false);
        g.text(this.font, (wildLvl >= 50 ? "§c" : "§8") + "• Dieta carnívora (Nv.50)", wx + 8, wy + 65, 0xFFFFFFFF, false);
        g.text(this.font, (wildLvl > 50 ? "§c" : "§8") + "• +" + mW + "% Daño/nv (51-99)", wx + 8, wy + 78, 0xFFFFFFFF, false);
        g.text(this.font, (wildLvl >= 100 ? "§c" : "§8") + "• Carrera Brutal [B] (100)", wx + 8, wy + 91, 0xFFFFFFFF, false);
    }
}
