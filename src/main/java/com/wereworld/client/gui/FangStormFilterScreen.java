package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.wereworld.WereWorld;
import com.wereworld.network.CancelFangStormPayload;
import com.wereworld.network.OpenFangStormFilterPayload.TargetEntry;
import com.wereworld.network.StartFangStormPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FangStormFilterScreen extends WereWorldScreen {

    private final List<TargetEntry> entries;
    private final Set<String> selectedIds = new HashSet<>();
    private final List<Button> toggleButtons = new ArrayList<>();
    private boolean confirmed = false;

    public FangStormFilterScreen(List<TargetEntry> entries) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "fang_storm_filter"),
                Component.translatable("gui.wereworld.fang_storm.title"), null);
        this.entries = entries;
        for (TargetEntry e : entries) {
            if ("HOSTILE".equals(e.categoryTag())) {
                selectedIds.add(e.typeId());
            }
        }
    }

    @Override
    public void onWindowInit() {
        int panelW = 280;
        int panelH = Math.min(240, 96 + entries.size() * 22);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "fang_storm_panel"),
                UiRect.of(left, top, panelW, panelH), null, 0xFFE11D48, 7.0F));
    }

    @Override
    protected void init() {
        super.init();
        toggleButtons.clear();
        int panelW = 280;
        int panelH = Math.min(240, 96 + entries.size() * 22);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        // Botones de filtro rápido
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.fang_storm.filter_hostile"), b -> {
            selectedIds.clear();
            for (TargetEntry e : entries) {
                if ("HOSTILE".equals(e.categoryTag())) selectedIds.add(e.typeId());
            }
            refreshToggleLabels();
        }).bounds(left + 10, top + 28, 82, 18).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.fang_storm.filter_all"), b -> {
            for (TargetEntry e : entries) selectedIds.add(e.typeId());
            refreshToggleLabels();
        }).bounds(left + 98, top + 28, 82, 18).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.fang_storm.filter_none"), b -> {
            selectedIds.clear();
            refreshToggleLabels();
        }).bounds(left + 186, top + 28, 82, 18).build());

        int maxVisible = Math.min(entries.size(), 6);
        for (int i = 0; i < maxVisible; i++) {
            final TargetEntry entry = entries.get(i);
            Button btn = Button.builder(formatLabel(entry), b -> {
                if (selectedIds.contains(entry.typeId())) {
                    selectedIds.remove(entry.typeId());
                } else {
                    selectedIds.add(entry.typeId());
                }
                b.setMessage(formatLabel(entry));
            }).bounds(left + 12, top + 52 + i * 22, panelW - 24, 20).build();
            toggleButtons.add(btn);
            this.addRenderableWidget(btn);
        }

        int btnY = top + panelH - 28;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.fang_storm.start"), b -> {
            confirmed = true;
            Minecraft mc = Minecraft.getInstance();
            if (mc.getConnection() != null) {
                mc.getConnection().send(new ServerboundCustomPayloadPacket(
                        new StartFangStormPayload(new ArrayList<>(selectedIds))));
            }
            this.onClose();
        }).bounds(left + 14, btnY, 122, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.fang_storm.cancel"), b -> {
            this.onClose();
        }).bounds(left + panelW - 136, btnY, 122, 20).build());
    }

    private void refreshToggleLabels() {
        for (int i = 0; i < toggleButtons.size() && i < entries.size(); i++) {
            toggleButtons.get(i).setMessage(formatLabel(entries.get(i)));
        }
    }

    private Component formatLabel(TargetEntry e) {
        boolean on = selectedIds.contains(e.typeId());
        String mark = on ? "§a[✔] " : "§7[ ] ";
        return Component.literal(mark + "§f" + e.displayName() + " §8(" + e.categoryTag() + " x" + e.count() + ")");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int panelH = Math.min(240, 96 + entries.size() * 22);
        int top = (this.height - panelH) / 2;

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, top + 10, 0xFFFCA5A5);
    }

    @Override
    public void onClose() {
        if (!confirmed) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getConnection() != null) {
                mc.getConnection().send(new ServerboundCustomPayloadPacket(new CancelFangStormPayload()));
            }
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
