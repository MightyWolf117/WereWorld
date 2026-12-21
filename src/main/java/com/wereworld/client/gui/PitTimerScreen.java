package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.wereworld.WereWorld;
import com.wereworld.network.StartPitRunPayload;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Pantalla de entrada del Foso de los Caídos sobre UnlimitedScreen.
 */
public class PitTimerScreen extends WereWorldScreen {

    private static final String[] SACRIFICE_KEYS = {"", "attack", "defense", "max_health", "piercing", "crit_chance", "crit_damage"};

    private final int passiveId;
    private int selectedMinutes = 5;
    private int sacrificeIdx = 1;

    public PitTimerScreen(int passiveId) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "pit_timer"),
                Component.translatable("gui.wereworld.pit.title"), null);
        this.passiveId = passiveId;
    }

    @Override
    public void onWindowInit() {
        int px = (this.width - 280) / 2;
        int py = (this.height / 2) - 94;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "pit_timer_panel"),
                UiRect.of(px, py, 280, 190), null, 0xFFA855F7, 7.0F));
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int cy = this.height / 2;

        int[] durations = {3, 5, 10, 15};
        for (int i = 0; i < durations.length; i++) {
            int mins = durations[i];
            this.addRenderableWidget(Button.builder(Component.literal(mins + " min"), b -> selectedMinutes = mins)
                    .bounds(cx - 110 + i * 56, cy - 10, 52, 20)
                    .build());
        }

        if (passiveId == 7) {
            this.addRenderableWidget(Button.builder(getSacrificeLabel(), b -> {
                        sacrificeIdx = 1 + (sacrificeIdx % (SACRIFICE_KEYS.length - 1));
                        b.setMessage(getSacrificeLabel());
                    })
                    .bounds(cx - 110, cy + 18, 220, 20)
                    .build());
        }

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.pit.start"), b -> {
                    String stat = (passiveId == 7) ? SACRIFICE_KEYS[sacrificeIdx] : "";
                    ClientPacketDistributor.sendToServer(new StartPitRunPayload(selectedMinutes, stat));
                    this.onClose();
                })
                .bounds(cx - 105, cy + 50, 100, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.cancel"), b -> this.onClose())
                .bounds(cx + 5, cy + 50, 100, 20)
                .build());
    }

    private Component getSacrificeLabel() {
        return Component.translatable("gui.wereworld.pit.sacrifice", SACRIFICE_KEYS[sacrificeIdx]);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 280;
        int panelH = 190;
        int px = cx - panelW / 2;
        int py = cy - 94;

        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(this.font, this.title, cx, py + 8, 0xFFFFD54F);
        g.centeredText(this.font, Component.translatable("message.wereworld.pit_roulette_result", passiveId), cx, py + 22, 0xFFE1BEE7);
        var wrapped = this.font.split(Component.translatable("message.wereworld.pit_passive_" + passiveId), panelW - 24);
        int dy = py + 34;
        for (var line : wrapped) {
            g.text(this.font, line, px + 12, dy, 0xFFFFCC80, false);
            dy += 10;
        }
        g.centeredText(this.font, Component.translatable("gui.wereworld.pit.selected_time", selectedMinutes), cx, py + 68, 0xFFA5D6A7);
    }
}
