package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.wereworld.WereWorld;
import com.wereworld.network.HunterAmbushChoicePayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Interacción forzada de Emboscada de Cazadores sobre UnlimitedScreen.
 */
public class HunterAmbushScreen extends WereWorldScreen {

    public HunterAmbushScreen() {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "hunter_ambush"),
                Component.translatable("gui.wereworld.ambush.title"), null);
    }

    @Override
    public void onWindowInit() {
        int px = (this.width - 310) / 2;
        int py = (this.height - 176) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "hunter_ambush_panel"),
                UiRect.of(px, py, 310, 176), null, 0xFFEF4444, 7.0F));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // Interacción forzada: el jugador debe elegir una opción
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int cy = this.height / 2;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.ambush.give_hunters"), b -> choose(true))
                .bounds(cx - 140, cy + 28, 280, 22).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.ambush.keep_wolves"), b -> choose(false))
                .bounds(cx - 140, cy + 56, 280, 22).build());
    }

    private void choose(boolean giveToHunters) {
        ClientPacketDistributor.sendToServer(new HunterAmbushChoicePayload(giveToHunters));
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(null);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int w = 310;
        int h = 176;
        int px = cx - w / 2;
        int py = cy - h / 2;

        super.extractRenderState(g, mouseX, mouseY, partialTick);

        g.centeredText(this.font, this.title, cx, py + 12, 0xFFFCA5A5);
        g.centeredText(this.font, Component.translatable("gui.wereworld.ambush.desc1"), cx, py + 34, 0xFFE2E8F0);
        g.centeredText(this.font, Component.translatable("gui.wereworld.ambush.desc2"), cx, py + 48, 0xFFCBD5E1);
        g.centeredText(this.font, Component.translatable("gui.wereworld.ambush.desc3"), cx, py + 64, 0xFFFDE047);
    }
}
