package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.wereworld.WereWorld;
import com.wereworld.network.ApplyGuaranteedEnchantPayload;
import com.wereworld.network.OpenGuaranteedEnchantPayload.EnchantEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * Selector de Encantamiento Garantizado sobre UnlimitedScreen.
 */
public class GuaranteedEnchantScreen extends WereWorldScreen {

    private final List<EnchantEntry> entries;
    private int page = 0;
    private static final int PER_PAGE = 7;

    public GuaranteedEnchantScreen(Screen parent, List<EnchantEntry> entries) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "guaranteed_enchant"),
                Component.translatable("gui.wereworld.guaranteed_enchant.title"), parent);
        this.entries = entries;
    }

    @Override
    public void onWindowInit() {
        int px = (this.width - 260) / 2;
        int py = (this.height - 222) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "guaranteed_enchant_panel"),
                UiRect.of(px, py, 260, 222), null, 0xFFA855F7, 7.0F));
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();
        int panelW = 260;
        int panelH = 222;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        int totalPages = Math.max(1, (entries.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.clamp(page, 0, totalPages - 1);
        int start = page * PER_PAGE;
        int end = Math.min(entries.size(), start + PER_PAGE);

        for (int i = start; i < end; i++) {
            final EnchantEntry e = entries.get(i);
            int row = i - start;
            String label = e.displayName() + " " + toRoman(e.maxLevel());
            this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.getConnection() != null) {
                    mc.getConnection().send(new ServerboundCustomPayloadPacket(
                            new ApplyGuaranteedEnchantPayload(e.id(), e.maxLevel())));
                }
                this.onClose();
            }).bounds(px + 12, py + 28 + row * 22, panelW - 24, 20).build());
        }

        int navY = py + panelH - 30;
        Button prev = this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            page--;
            init();
        }).bounds(px + 12, navY, 28, 20).build());
        prev.active = page > 0;

        Button next = this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            page++;
            init();
        }).bounds(px + 44, navY, 28, 20).build());
        next.active = page < totalPages - 1;

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.guaranteed_enchant.cancel"), b -> this.onClose())
                .bounds(px + panelW - 102, navY, 90, 20).build());
    }

    private static String toRoman(int n) {
        return switch (n) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(n);
        };
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int panelW = 260;
        int panelH = 222;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(this.font, this.title, this.width / 2, py + 10, 0xFFE9D5FF);

        int totalPages = Math.max(1, (entries.size() + PER_PAGE - 1) / PER_PAGE);
        g.centeredText(this.font, Component.literal((page + 1) + "/" + totalPages), px + 115, py + panelH - 24, 0xFFCBD5E1);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
