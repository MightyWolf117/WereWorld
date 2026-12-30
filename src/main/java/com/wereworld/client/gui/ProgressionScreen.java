package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientProgressionData;
import com.wereworld.network.CreativeProgressionBoostPayload;
import com.wereworld.network.InvestSkillPointPayload;
import com.wereworld.network.ResetBuildPayload;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pantalla dedicada de Subida de Nivel, Progresión RPG, Agilidad e inversión de puntos (+1 / +5 / +10).
 */
public class ProgressionScreen extends WereWorldScreen {

    private static final int WIN_W = 304;
    private static final int WIN_H = 236;

    private int px;
    private int py;

    private final List<Button> investButtons = new ArrayList<>();
    private Button resetBuildBtn;
    private Button creativeLvl1Btn;
    private Button creativeLvl10Btn;
    private Button creativeAgi5Btn;

    public ProgressionScreen(@Nullable Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "progression_screen"),
                Component.literal("Progresión y Puntos RPG"), parent);
    }

    @Override
    public void onWindowInit() {
        this.px = (this.width - WIN_W) / 2;
        this.py = (this.height - WIN_H) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "progression_panel"),
                UiRect.of(px, py, WIN_W, WIN_H), null, GothicUiHelper.LYCAN_ALPHA_ACCENT, 8.0F));
    }

    @Override
    protected void init() {
        super.init();
        this.investButtons.clear();

        String[] cats = {"attack", "defense", "life"};
        int[] rowYs = {py + 82, py + 106, py + 130};
        for (int i = 0; i < 3; i++) {
            final String cat = cats[i];
            int ry = rowYs[i];
            this.investButtons.add(this.addRenderableWidget(
                    Button.builder(Component.literal("+1"), b -> sendInvest(cat, 1))
                            .bounds(px + 174, ry, 34, 18).build()));
            this.investButtons.add(this.addRenderableWidget(
                    Button.builder(Component.literal("+5"), b -> sendInvest(cat, 5))
                            .bounds(px + 212, ry, 36, 18).build()));
            this.investButtons.add(this.addRenderableWidget(
                    Button.builder(Component.literal("+10"), b -> sendInvest(cat, 10))
                            .bounds(px + 252, ry, 38, 18).build()));
        }

        this.creativeLvl1Btn = this.addRenderableWidget(
                Button.builder(Component.literal("§d+1 Nv"), b -> sendCreativeBoost(1, 0))
                        .bounds(px + 206, py + 28, 40, 15).build());
        this.creativeLvl10Btn = this.addRenderableWidget(
                Button.builder(Component.literal("§d+10"), b -> sendCreativeBoost(10, 0))
                        .bounds(px + 250, py + 28, 40, 15).build());
        this.creativeAgi5Btn = this.addRenderableWidget(
                Button.builder(Component.literal("§b+5 Agi"), b -> sendCreativeBoost(0, 5))
                        .bounds(px + 236, py + 160, 54, 15).build());

        this.resetBuildBtn = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.prog.reset_btn", ClientProgressionData.resetCost),
                                b -> sendResetBuild())
                        .bounds(px + 14, py + 188, 276, 18).build());

        this.addRenderableWidget(
                Button.builder(Component.literal("Habilidades →"), b -> {
                    if (this.minecraft != null && this.minecraft.gui != null) {
                        this.minecraft.gui.setScreen(new AbilitiesScreen(this));
                    }
                }).bounds(px + 14, py + 210, 134, 18).build());

        this.addRenderableWidget(
                Button.builder(Component.literal("Volver"), b -> this.onClose())
                        .bounds(px + 156, py + 210, 134, 18).build());

        refreshButtons();
    }

    private boolean isCreativeMode() {
        return this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative();
    }

    private void refreshButtons() {
        boolean hasPts = ClientProgressionData.skillPoints > 0;
        for (Button btn : this.investButtons) {
            btn.active = hasPts;
        }
        boolean creative = isCreativeMode();
        if (this.creativeLvl1Btn != null) {
            this.creativeLvl1Btn.visible = creative;
            this.creativeLvl1Btn.active = creative && ClientProgressionData.progLevel < 100;
        }
        if (this.creativeLvl10Btn != null) {
            this.creativeLvl10Btn.visible = creative;
            this.creativeLvl10Btn.active = creative && ClientProgressionData.progLevel < 100;
        }
        if (this.creativeAgi5Btn != null) {
            this.creativeAgi5Btn.visible = creative;
            this.creativeAgi5Btn.active = creative;
        }
        int investedTotal = ClientProgressionData.invAttack + ClientProgressionData.invDefense + ClientProgressionData.invLife;
        int xpLvl = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;
        if (this.resetBuildBtn != null) {
            this.resetBuildBtn.setMessage(Component.translatable("gui.wereworld.prog.reset_btn", ClientProgressionData.resetCost));
            this.resetBuildBtn.active = investedTotal > 0 && (creative || xpLvl >= ClientProgressionData.resetCost);
        }
    }

    private void sendInvest(String category, int amount) {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundCustomPayloadPacket(
                    new InvestSkillPointPayload(category, amount)));
        }
    }

    private void sendCreativeBoost(int progLvls, int agiLvls) {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundCustomPayloadPacket(
                    new CreativeProgressionBoostPayload(progLvls, agiLvls)));
        }
    }

    private void sendResetBuild() {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundCustomPayloadPacket(new ResetBuildPayload()));
        }
    }

    @Override
    public void tick() {
        super.tick();
        refreshButtons();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        g.centeredText(this.font, Component.literal("§6§lSubida de Nivel y Puntos RPG"), px + WIN_W / 2, py + 10, 0xFFFBBF24);

        // Bloque superior: Nivel y XP de Progresión
        int lvl = ClientProgressionData.progLevel;
        int xp = ClientProgressionData.progXp;
        int xpNext = Math.max(1, ClientProgressionData.progXpNext);
        float xpRatio = lvl >= 100 ? 1.0F : Math.clamp((float) xp / xpNext, 0.0F, 1.0F);
        g.text(this.font, String.format(Locale.ROOT, "Nivel %d / 100  (Hitos +15%%: %d/4)", lvl, lvl / 25),
                px + 16, py + 30, 0xFFFDE047, true);
        GothicUiHelper.drawSlantedMeter(g, px + 16, py + 44, WIN_W - 32, 9, 3.0F, xpRatio, xpRatio, 0xFFD97706, 0xDD0A070D, 0xFF78716C);
        g.centeredText(this.font, lvl >= 100 ? "NIVEL MÁXIMO" : (xp + " / " + xpNext + " XP Progresión"),
                px + WIN_W / 2, py + 45, 0xFFF8FAFC);

        // Puntos disponibles
        UiShapes.fillChamferedPanel(g, px + 14, py + 60, WIN_W - 28, 17, 3.0F, 0xEE18121E, 0xF40B080F, 0xFF4ADE80);
        g.centeredText(this.font, "Puntos de Habilidad Disponibles: §a§l" + ClientProgressionData.skillPoints + " §7(3/nivel)",
                px + WIN_W / 2, py + 65, 0xFFE2E8F0);

        // Filas de inversión
        drawCategoryRow(g, py + 82, "Ataque General", ClientProgressionData.invAttack, 0xFFF87171);
        drawCategoryRow(g, py + 106, "Defensa General", ClientProgressionData.invDefense, 0xFF38BDF8);
        drawCategoryRow(g, py + 130, "Vida General", ClientProgressionData.invLife, 0xFF4ADE80);

        String h25 = (lvl >= 25 ? "§a" : "§8") + "Nv25:+15%HP";
        String h50 = (lvl >= 50 ? "§c" : "§8") + "Nv50:+15%Atq";
        String h75 = (lvl >= 75 ? "§b" : "§8") + "Nv75:+15%Def";
        String h100 = (lvl >= 100 ? "§6" : "§8") + "Nv100:+15%Daño";
        g.centeredText(this.font, h25 + " §7· " + h50 + " §7· " + h75 + " §7· " + h100,
                px + WIN_W / 2, py + 150, 0xFFE2E8F0);

        // Bloque inferior: Agilidad y entrenamiento
        int agi = ClientProgressionData.agilityLevel;
        int txp = ClientProgressionData.trainingXp;
        int txpNext = Math.max(1, ClientProgressionData.trainingXpNext);
        float tRatio = Math.clamp((float) txp / txpNext, 0.0F, 1.0F);
        String redStr = String.format(Locale.ROOT, "%.1f%%", Math.min(80.0, agi * 0.1));
        g.text(this.font, "§bAgilidad: §f" + agi + " §7(-" + redStr + " Caída / Explosiones)",
                px + 16, py + 162, 0xFF7DD3FC, true);
        GothicUiHelper.drawSlantedMeter(g, px + 16, py + 174, WIN_W - 32, 8, 3.0F, tRatio, tRatio, 0xFF0EA5E9, 0xDD0A070D, 0xFF575055);
        g.centeredText(this.font, txp + " / " + txpNext + " XP Entrenamiento",
                px + WIN_W / 2, py + 174, 0xFFE2E8F0);
    }

    private void drawCategoryRow(GuiGraphicsExtractor g, int ry, String label, int invested, int accent) {
        UiShapes.fillChamferedPanel(g, px + 14, ry, 156, 18, 3.0F, 0xEE14101A, 0xF509070D, accent);
        g.text(this.font, label, px + 22, ry + 5, 0xFFF5ECE6, true);
        String val = String.format(Locale.ROOT, "+%.1f%%", invested * 0.2);
        g.text(this.font, val, px + 164 - this.font.width(val), ry + 5, accent, true);
    }
}
