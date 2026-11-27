package com.wereworld.client.gui;

import com.wereworld.client.ClientExplorationJournalData;
import com.wereworld.rpg.RpgStatsManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Diario de Exploración:
 * Muestra los mobs eliminados por el jugador, su vista previa 3D,
 * sus estadísticas escaladas a la dificultad actual y sus atributos RPG.
 */
public class ExplorationJournalScreen extends Screen {

    private static final int ROWS_PER_PAGE = 9;

    private List<Map.Entry<String, Integer>> entries = List.of();
    private int selectedIdx = 0;
    private int listPage = 0;

    private final List<Button> rowButtons = new ArrayList<>();
    private Button prevPageBtn;
    private Button nextPageBtn;

    private final Map<String, LivingEntity> previewCache = new HashMap<>();

    public ExplorationJournalScreen() {
        super(Component.translatable("gui.wereworld.journal_title"));
    }

    private int getWinW() {
        return Math.max(280, Math.min(this.width - 16, 408));
    }

    private int getWinH() {
        return Math.max(200, Math.min(this.height - 16, 228));
    }

    @Override
    protected void init() {
        super.init();
        this.entries = new ArrayList<>(ClientExplorationJournalData.getKills().entrySet());
        this.entries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        int w = getWinW();
        int h = getWinH();
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;

        this.rowButtons.clear();
        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            final int row = i;
            Button btn = this.addRenderableWidget(
                    Button.builder(Component.empty(), b -> {
                        int idx = this.listPage * ROWS_PER_PAGE + row;
                        if (idx < this.entries.size()) {
                            this.selectedIdx = idx;
                            refreshListButtons();
                        }
                    }).bounds(left + 10, top + 28 + i * 18, 134, 16).build());
            this.rowButtons.add(btn);
        }

        this.prevPageBtn = this.addRenderableWidget(
                Button.builder(Component.literal("<"), b -> {
                    if (this.listPage > 0) {
                        this.listPage--;
                        refreshListButtons();
                    }
                }).bounds(left + 10, top + h - 24, 28, 16).build());

        this.nextPageBtn = this.addRenderableWidget(
                Button.builder(Component.literal(">"), b -> {
                    int maxPage = Math.max(0, (this.entries.size() - 1) / ROWS_PER_PAGE);
                    if (this.listPage < maxPage) {
                        this.listPage++;
                        refreshListButtons();
                    }
                }).bounds(left + 116, top + h - 24, 28, 16).build());

        this.addRenderableWidget(
                Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                        .bounds(left + w - 88, top + h - 24, 78, 16).build());

        refreshListButtons();
    }

    private void refreshListButtons() {
        int maxPage = Math.max(0, (this.entries.size() - 1) / ROWS_PER_PAGE);
        this.listPage = Math.clamp(this.listPage, 0, maxPage);
        this.prevPageBtn.active = this.listPage > 0;
        this.nextPageBtn.active = this.listPage < maxPage;

        for (int i = 0; i < ROWS_PER_PAGE; i++) {
            int idx = this.listPage * ROWS_PER_PAGE + i;
            Button btn = this.rowButtons.get(i);
            if (idx < this.entries.size()) {
                var entry = this.entries.get(idx);
                String name = getMobDisplayName(entry.getKey()).getString();
                if (name.length() > 14) {
                    name = name.substring(0, 13) + "…";
                }
                btn.setMessage(Component.literal(name + " §7(" + entry.getValue() + ")"));
                btn.visible = true;
                btn.active = (idx != this.selectedIdx);
            } else {
                btn.visible = false;
            }
        }
    }

    private Component getMobDisplayName(String entityId) {
        Identifier id = Identifier.tryParse(entityId);
        if (id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            return BuiltInRegistries.ENTITY_TYPE.getValue(id).getDescription();
        }
        return Component.literal(entityId);
    }

    private LivingEntity getOrCreatePreview(String entityId) {
        if (this.previewCache.containsKey(entityId)) {
            return this.previewCache.get(entityId);
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        Identifier id = Identifier.tryParse(entityId);
        if (id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            return null;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(id);
        var created = type.create(mc.level, EntitySpawnReason.LOAD);
        if (created instanceof LivingEntity living) {
            living.setId(-1000 - this.previewCache.size());
            if (living instanceof com.wereworld.entity.WerewolfEntity ww) {
                ww.applyDifficultyScaling(mc.level.getDifficulty());
            }
            if (mc.player != null) {
                living.setPos(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            }
            living.yBodyRot = 0.0F;
            living.yHeadRot = 0.0F;
            this.previewCache.put(entityId, living);
            return living;
        }
        return null;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int w = getWinW();
        int h = getWinH();
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;

        g.fill(left, top, left + w, top + h, 0xF00D1017);
        g.fill(left - 1, top - 1, left + w + 1, top, 0xFF4CAF50);
        g.fill(left - 1, top + h, left + w + 1, top + h + 1, 0xFF4CAF50);
        g.fill(left - 1, top, left, top + h, 0xFF4CAF50);
        g.fill(left + w, top, left + w + 1, top + h, 0xFF4CAF50);

        g.text(this.font, this.title, left + 12, top + 8, 0xFF80E27E, true);

        int detailX = left + 152;
        int detailW = w - 162;
        int detailY = top + 28;
        int detailH = h - 58;
        g.fill(detailX, detailY, detailX + detailW, detailY + detailH, 0xFF151922);

        if (this.entries.isEmpty()) {
            Component emptyMsg = Component.translatable("gui.wereworld.journal.empty");
            int y = detailY + 20;
            for (FormattedCharSequence line : this.font.split(emptyMsg, detailW - 20)) {
                g.text(this.font, line, detailX + 10, y, 0xFFB0BEC5, false);
                y += 12;
            }
            return;
        }

        int idx = Math.clamp(this.selectedIdx, 0, this.entries.size() - 1);
        var selected = this.entries.get(idx);
        String entityId = selected.getKey();
        int kills = selected.getValue();

        // Fondo de la caja de vista previa del mob
        int previewW = 74;
        int previewH = 88;
        g.fill(detailX + 6, detailY + 6, detailX + 6 + previewW, detailY + 6 + previewH, 0xFF0C0F14);

        LivingEntity preview = getOrCreatePreview(entityId);

        // Estadísticas principales al lado de la vista previa
        int sx = detailX + 86;
        int sy = detailY + 8;
        g.text(this.font, getMobDisplayName(entityId), sx, sy, 0xFFFFD54F, true);
        sy += 13;

        Minecraft mc = Minecraft.getInstance();
        String diffName = mc.level != null ? mc.level.getDifficulty().getDisplayName().getString() : "-";
        g.text(this.font, Component.translatable("gui.wereworld.journal.diff_kills", diffName, kills), sx, sy, 0xFFE6EDF3, false);
        sy += 12;

        double hp = preview != null ? preview.getMaxHealth() : 0.0;
        double atk = (preview != null && preview.getAttribute(Attributes.ATTACK_DAMAGE) != null)
                ? preview.getAttributeValue(Attributes.ATTACK_DAMAGE) : 0.0;
        double def = (preview != null && preview.getAttribute(Attributes.ARMOR) != null)
                ? preview.getAttributeValue(Attributes.ARMOR) : 0.0;
        double spd = (preview != null && preview.getAttribute(Attributes.MOVEMENT_SPEED) != null)
                ? preview.getAttributeValue(Attributes.MOVEMENT_SPEED) : 0.0;
        double piercing = mc.level != null ? RpgStatsManager.getMobPiercingPercent(mc.level) : 0.0;

        g.text(this.font, Component.translatable("gui.wereworld.journal.stats_1",
                String.format(Locale.ROOT, "%.1f", hp),
                String.format(Locale.ROOT, "%.1f", atk)), sx, sy, 0xFFE6EDF3, false);
        sy += 12;
        g.text(this.font, Component.translatable("gui.wereworld.journal.stats_2",
                String.format(Locale.ROOT, "%.1f", def),
                String.format(Locale.ROOT, "%.2f", spd)), sx, sy, 0xFFE6EDF3, false);
        sy += 12;
        g.text(this.font, Component.translatable("gui.wereworld.journal.piercing",
                String.format(Locale.ROOT, "%.0f", piercing)), sx, sy, 0xFFE6EDF3, false);

        // Rasgos y atributos RPG relevantes debajo de la vista previa
        int infoY = detailY + 100;
        g.fill(detailX + 6, infoY - 3, detailX + detailW - 6, infoY - 2, 0xFF2B3240);

        List<Component> notes = buildRpgNotes(entityId, preview);
        for (Component note : notes) {
            for (FormattedCharSequence line : this.font.split(note, detailW - 16)) {
                if (infoY + 10 > detailY + detailH - 4) {
                    break;
                }
                g.text(this.font, line, detailX + 8, infoY, 0xFFD0D7DE, false);
                infoY += 11;
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        if (this.entries.isEmpty()) {
            return;
        }
        int w = getWinW();
        int h = getWinH();
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;
        int detailX = left + 152;
        int detailY = top + 28;
        int previewW = 74;
        int previewH = 88;

        int idx = Math.clamp(this.selectedIdx, 0, this.entries.size() - 1);
        String entityId = this.entries.get(idx).getKey();
        LivingEntity preview = getOrCreatePreview(entityId);
        if (preview != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                preview.tickCount = mc.player.tickCount;
            }
            try {
                int scale = Math.max(16, Math.min(36, (int) (46.0F / Math.max(0.8F, preview.getBbHeight()))));
                float angleX = (float) Math.sin((System.currentTimeMillis() % 6000L) / 6000.0 * Math.PI * 2.0) * 0.65F;
                InventoryScreen.renderEntityInInventoryFollowsAngle(
                        g,
                        detailX + 6, detailY + 6,
                        detailX + 6 + previewW, detailY + 6 + previewH,
                        scale,
                        0.0625F,
                        angleX,
                        -0.12F,
                        preview
                );
            } catch (Exception e) {
                com.wereworld.WereWorld.LOGGER.warn("Error rendering journal preview for {}: {}", entityId, e.getMessage());
            }
        }
    }

    private static List<Component> buildRpgNotes(String entityId, LivingEntity preview) {
        if ("wereworld:werewolf".equals(entityId)) {
            return List.of(
                    Component.translatable("gui.wereworld.journal.note.werewolf_1"),
                    Component.translatable("gui.wereworld.journal.note.werewolf_2"),
                    Component.translatable("gui.wereworld.journal.note.werewolf_3")
            );
        }
        if ("wereworld:alpha_werewolf".equals(entityId)) {
            return List.of(
                    Component.translatable("gui.wereworld.journal.note.alpha_1"),
                    Component.translatable("gui.wereworld.journal.note.alpha_2"),
                    Component.translatable("gui.wereworld.journal.note.alpha_3")
            );
        }
        if ("wereworld:nyxar_boss".equals(entityId)) {
            return List.of(
                    Component.translatable("gui.wereworld.journal.note.nyxar_1"),
                    Component.translatable("gui.wereworld.journal.note.nyxar_2"),
                    Component.translatable("gui.wereworld.journal.note.nyxar_3")
            );
        }
        if ("wereworld:hunter".equals(entityId)) {
            return List.of(
                    Component.translatable("gui.wereworld.journal.note.hunter_1"),
                    Component.translatable("gui.wereworld.journal.note.hunter_2")
            );
        }
        if (preview instanceof Enemy) {
            return List.of(
                    Component.translatable("gui.wereworld.journal.note.hostile_1"),
                    Component.translatable("gui.wereworld.journal.note.hostile_2")
            );
        }
        return List.of(
                Component.translatable("gui.wereworld.journal.note.passive_1"),
                Component.translatable("gui.wereworld.journal.note.passive_2")
        );
    }

    @Override
    public void removed() {
        super.removed();
        this.previewCache.clear();
    }
}
