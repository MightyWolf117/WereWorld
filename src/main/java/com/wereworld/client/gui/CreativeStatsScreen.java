package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientRpgStatsData;
import com.wereworld.network.UpdateCreativeStatsPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.Locale;

/**
 * Interfaz exclusiva de Modo Creativo sobre UnlimitedScreen.
 */
public class CreativeStatsScreen extends WereWorldScreen {

    private boolean creativeOverride;

    private EditBox hpBox, lsBox, luckBox;
    private EditBox atkBox, pierceBox, ccBox, cdBox;
    private EditBox defBox, resBox;

    public CreativeStatsScreen(Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "creative_stats"),
                Component.translatable("gui.wereworld.creative_stats.title"), parent);
        this.creativeOverride = ClientRpgStatsData.creativeStatsActive;
    }

    @Override
    public void onWindowInit() {
        int left = (this.width / 2) - 148;
        int top = (this.height / 2) - 102;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "creative_stats_main"),
                UiRect.of(left, top, 296, 216), null, 0xFFFACC15, 7.0F));
    }

    @Override
    protected void init() {
        super.init();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isCreative()) {
            this.onClose();
            return;
        }

        int cx = this.width / 2;
        int cy = this.height / 2;
        int col1 = cx - 135;
        int col2 = cx + 10;
        int y0 = cy - 75;

        hpBox = addNumBox(col1, y0, ClientRpgStatsData.finalMaxHealth);
        lsBox = addNumBox(col1, y0 + 26, ClientRpgStatsData.finalLifesteal);
        luckBox = addNumBox(col1, y0 + 52, ClientRpgStatsData.finalLuck);
        defBox = addNumBox(col1, y0 + 78, ClientRpgStatsData.finalDefense);
        resBox = addNumBox(col1, y0 + 104, ClientRpgStatsData.finalResistance);

        atkBox = addNumBox(col2, y0, ClientRpgStatsData.finalAttack);
        pierceBox = addNumBox(col2, y0 + 26, ClientRpgStatsData.finalPiercing);
        ccBox = addNumBox(col2, y0 + 52, ClientRpgStatsData.finalCritChance);
        cdBox = addNumBox(col2, y0 + 78, ClientRpgStatsData.finalCritDamage);

        int btnY = cy + 62;
        this.addRenderableWidget(Button.builder(getToggleText(), b -> {
                    creativeOverride = !creativeOverride;
                    b.setMessage(getToggleText());
                })
                .bounds(cx - 135, btnY, 130, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.creative_stats.apply"), b -> sendValues(true))
                .bounds(cx + 5, btnY, 130, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.creative_stats.reset"), b -> {
                    creativeOverride = false;
                    sendValues(false);
                    this.onClose();
                })
                .bounds(cx - 135, btnY + 24, 130, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(cx + 5, btnY + 24, 130, 20)
                .build());
    }

    private EditBox addNumBox(int x, int y, double initial) {
        EditBox box = new EditBox(this.font, x + 65, y, 60, 16, Component.empty());
        box.setMaxLength(10);
        box.setValue(String.format(Locale.ROOT, "%.1f", initial));
        this.addRenderableWidget(box);
        return box;
    }

    private Component getToggleText() {
        return Component.translatable(creativeOverride
                ? "gui.wereworld.creative_stats.on"
                : "gui.wereworld.creative_stats.off");
    }

    private double parseBox(EditBox box, double fallback) {
        try {
            return Double.parseDouble(box.getValue().trim().replace(',', '.'));
        } catch (Exception e) {
            return fallback;
        }
    }

    private void sendValues(boolean active) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isCreative()) return;
        creativeOverride = active;
        ClientRpgStatsData.creativeStatsActive = active;
        ClientPacketDistributor.sendToServer(new UpdateCreativeStatsPayload(
                active,
                parseBox(hpBox, 20.0),
                parseBox(lsBox, 0.0),
                parseBox(luckBox, 0.0),
                parseBox(atkBox, 1.0),
                parseBox(pierceBox, 0.0),
                parseBox(ccBox, 5.0),
                parseBox(cdBox, 50.0),
                parseBox(defBox, 0.0),
                parseBox(resBox, 0.0)
        ));
    }

    @Override
    public void tick() {
        super.tick();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isCreative()) {
            this.onClose();
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(this.parent);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int cy = this.height / 2;
        int top = cy - 102;

        g.centeredText(this.font, this.title, cx, top + 8, 0xFFFDE047);
        g.centeredText(this.font, Component.translatable("gui.wereworld.creative_stats.hint"), cx, top + 20, 0xFF94A3B8);

        int col1 = cx - 135;
        int col2 = cx + 10;
        int y0 = cy - 72;
        g.text(this.font, "Vida Máx:", col1, y0, 0xFFEF5350, false);
        g.text(this.font, "Robo Vida%:", col1, y0 + 26, 0xFFEC407A, false);
        g.text(this.font, "Suerte:", col1, y0 + 52, 0xFF66BB6A, false);
        g.text(this.font, "Defensa:", col1, y0 + 78, 0xFF42A5F5, false);
        g.text(this.font, "Resistencia%:", col1, y0 + 104, 0xFF26C6DA, false);

        g.text(this.font, "Ataque:", col2, y0, 0xFFFFA726, false);
        g.text(this.font, "Perforac.%:", col2, y0 + 26, 0xFFAB47BC, false);
        g.text(this.font, "Prob.Crít%:", col2, y0 + 52, 0xFFFFEE58, false);
        g.text(this.font, "Daño Crít%:", col2, y0 + 78, 0xFFFF7043, false);
    }
}
