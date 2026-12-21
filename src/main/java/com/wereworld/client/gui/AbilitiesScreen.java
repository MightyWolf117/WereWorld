package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.wereworld.WereWorld;
import com.wereworld.WereWorldClient;
import com.wereworld.client.ClientCorruptionData;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.client.ClientProgressionData;
import com.wereworld.faction.FactionType;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/**
 * Pantalla dedicada de Habilidades Licántropas, Agilidad y Corrupción.
 */
public class AbilitiesScreen extends WereWorldScreen {

    private static final int WIN_W = 352;
    private static final int WIN_H = 250;

    private int px;
    private int py;
    private Button lunarPassiveToggleBtn;

    public AbilitiesScreen(@Nullable Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "abilities_screen"),
                Component.literal("Habilidades Licántropas"), parent);
    }

    @Override
    public void onWindowInit() {
        this.px = (this.width - WIN_W) / 2;
        this.py = (this.height - WIN_H) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "abilities_panel"),
                UiRect.of(px, py, WIN_W, WIN_H), null, GothicUiHelper.LYCAN_BLOOD_ACCENT, 8.0F));
    }

    @Override
    protected void init() {
        super.init();

        this.lunarPassiveToggleBtn = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.lunar_passive.toggle_on"), b -> {
                    if (this.minecraft != null && this.minecraft.getConnection() != null) {
                        this.minecraft.getConnection().sendCommand("wereworld faction passive toggle");
                    }
                }).bounds(px + WIN_W - 96, py + 159, 78, 16).build());

        this.addRenderableWidget(Button.builder(Component.literal("← Progresión"), b -> {
            if (this.minecraft != null && this.minecraft.gui != null) {
                this.minecraft.gui.setScreen(new ProgressionScreen(this));
            }
        }).bounds(px + 14, py + 222, 104, 18).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.skills_button"), b -> {
            if (this.minecraft != null && this.minecraft.getConnection() != null) {
                this.minecraft.getConnection().sendCommand("wereworld skills");
            }
        }).bounds(px + 124, py + 222, 104, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Volver"), b -> this.onClose())
                .bounds(px + 234, py + 222, 104, 18).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        FactionType passiveFac = FactionType.byId(ClientCorruptionData.lunarPassiveFaction);
        boolean hasPassive = passiveFac != FactionType.NONE;
        boolean pEnabled = hasPassive && ClientCorruptionData.lunarPassiveEnabled;
        if (this.lunarPassiveToggleBtn != null) {
            this.lunarPassiveToggleBtn.active = hasPassive;
            this.lunarPassiveToggleBtn.setMessage(Component.translatable(
                    pEnabled ? "gui.wereworld.lunar_passive.toggle_off" : "gui.wereworld.lunar_passive.toggle_on"));
        }

        super.extractRenderState(g, mouseX, mouseY, partialTick);

        g.centeredText(this.font, Component.literal("§c§lHabilidades Licántropas y de Agilidad"), px + WIN_W / 2, py + 9, 0xFFF87171);

        int lvl = ClientProgressionData.progLevel;
        int agi = ClientProgressionData.agilityLevel;
        double corr = ClientCorruptionData.corruption;
        boolean lycan = ClientLycanthropyData.isLycanthrope;

        String essenceKey = "[" + WereWorldClient.KEY_CORRUPT_ESSENCE.getTranslatedKeyMessage().getString() + "]";
        String stormKey = "[" + WereWorldClient.KEY_FANG_STORM.getTranslatedKeyMessage().getString() + "]";

        int y = py + 26;
        drawAbilityCard(g, px + 14, y, WIN_W - 28, 23,
                "Evasión de Explosiones", "Requiere Nv.10 Progresión · Probabilidad de eludir explosiones.",
                lvl >= 10, 0xFF38BDF8);
        y += 25;
        drawAbilityCard(g, px + 14, y, WIN_W - 28, 23,
                "Impulso en Pared", "Requiere Nv.20 Progresión · Salto potenciado al tocar muros.",
                lvl >= 20, 0xFF38BDF8);
        y += 25;
        drawAbilityCard(g, px + 14, y, WIN_W - 28, 23,
                "Combo Mazo 3D (Licántropo)", "Requiere Nv.40 Progresión · Caída cinemática en área (3m).",
                lvl >= 40, 0xFFFBBF24);
        y += 25;
        drawAbilityCard(g, px + 14, y, WIN_W - 28, 23,
                stormKey + " Tormenta de Colmillos", "Arma pequeña · Hambre y Sat. ≥80% · 10s en radio de 20m.",
                lycan, 0xFFEF4444);
        y += 25;
        drawAbilityCard(g, px + 14, y, WIN_W - 28, 23,
                essenceKey + " Esencia Corrupta (1:6)", "Licántropo · Corrupción ≥70% · Agilidad >30 (actual: " + agi + ").",
                lycan && corr >= 70.0 && agi > 30, 0xFFA855F7);

        // Barra exclusiva de Pasiva de Portal Lunar con toggle ON/OFF
        int pAccent = hasPassive ? passiveFac.colorRgb : 0xFF64748B;
        GothicUiHelper.drawGothicBadge(g, px + 14, py + 156, WIN_W - 28, 22, pAccent, 230);
        String pName = Component.translatable("gui.wereworld.lunar_passive." + passiveFac.id).getString();
        String pState = hasPassive
                ? Component.translatable(pEnabled ? "gui.wereworld.lunar_passive.state_on" : "gui.wereworld.lunar_passive.state_off").getString()
                : "";
        String pLine = Component.translatable("gui.wereworld.lunar_passive.label", pName).getString()
                + (pState.isEmpty() ? "" : " " + pState);
        int maxTextW = WIN_W - 122;
        int rawW = this.font.width(pLine);
        float pScale = rawW > maxTextW ? Math.max(0.62F, (float) maxTextW / rawW) : 0.86F;
        CodexCanvasRenderer.drawScaledText(g, this.font, pLine, px + 22.0F, py + 163.0F, pScale,
                pEnabled ? 0xFFE2E8F0 : 0xFF94A3B8, true);

        // Barra compacta de Corrupción actual
        int cy = py + 183;
        int stIdx = Math.clamp(ClientCorruptionData.stage, 0, 6);
        String stName = Component.translatable("hud.wereworld.corruption_stage.name." + stIdx).getString();
        float cRatio = Math.clamp((float) (corr / 100.0), 0.0F, 1.0F);
        g.text(this.font, String.format(Locale.ROOT, "Corrupción Actual: %.1f%%  (Etapa %d/6 · %s)", corr, stIdx, stName),
                px + 16, cy, stIdx >= 5 ? 0xFFA855F7 : 0xFFE2E8F0, true);
        GothicUiHelper.drawSlantedMeter(g, px + 16, cy + 12, WIN_W - 32, 9, 3.0F, cRatio, cRatio, 0xFFA855F7, 0xDD0A070D, 0xFF575055);
    }

    private void drawAbilityCard(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                 String title, String desc, boolean unlocked, int accent) {
        int border = unlocked ? accent : 0xFF3F3A3E;
        UiShapes.fillChamferedPanel(g, x, y, w, h, 3.0F,
                unlocked ? 0xEE18121E : 0xDD0D0A10,
                unlocked ? 0xF50B080F : 0xEE070509, border);
        String badge = unlocked ? "§a✔ ACTIVA" : "§8✖ BLOQ.";
        g.text(this.font, title, x + 8, y + 3, unlocked ? 0xFFF5ECE6 : 0xFF8A8482, true);
        g.text(this.font, badge, x + w - 8 - this.font.width(badge), y + 3, unlocked ? 0xFF4ADE80 : 0xFF6B7280, true);
        g.text(this.font, desc, x + 8, y + 13, unlocked ? 0xFFCBD5E1 : 0xFF64748B, false);
    }
}
