package com.wereworld.client.gui;

import com.unlimited.client.ui.UiAnimator;
import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.wereworld.WereWorld;
import com.wereworld.entity.WerewolfEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Códice, Bestiario 3D y Wiki Oficial de WereWorld v3.2.0 sobre UnlimitedScreen.
 * Utiliza renders 3D en vivo, radar pentagonal animado, anillos segmentados, medidores inclinados
 * y desplazamiento vertical en el panel de detalles.
 */
public class WereWorldCodexScreen extends WereWorldScreen {

    private static final int LIST_ROWS = 7;

    private int currentTab = 0; // 0=Bestiario 3D, 1=Habilidades, 2=Sets/Recetas, 3=Mundo/Wiki
    private int selectedIndex = 0;
    private int listPage = 0;
    private int detailScroll = 0;
    private int maxDetailScroll = 0;

    private final Button[] tabButtons = new Button[4];
    private final Button[] listButtons = new Button[LIST_ROWS];
    private Button prevListBtn;
    private Button nextListBtn;

    private final Map<String, LivingEntity> previewCache = new HashMap<>();
    private final UiAnimator.AnimatedValue[] radarAnim = new UiAnimator.AnimatedValue[5];

    public WereWorldCodexScreen() {
        this(null);
    }

    public WereWorldCodexScreen(@Nullable Screen parent) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "codex"),
                Component.translatable("gui.wereworld.codex_title"), parent);
        float[] initial = CodexData.BESTIARY.getFirst().radar5();
        for (int i = 0; i < 5; i++) {
            this.radarAnim[i] = new UiAnimator.AnimatedValue(initial[i], 9.0F);
        }
    }

    @Override
    public void onWindowInit() {
        int w = getCodexWidth();
        int h = getCodexHeight();
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "codex_panel"),
                UiRect.of(left, top, w, h), null, 0xFFD97706, 8.0F));
    }

    private int getCodexWidth() {
        return Math.max(330, Math.min(this.width - 14, 444));
    }

    private int getCodexHeight() {
        return Math.max(216, Math.min(this.height - 14, 250));
    }

    private int getTabCount(int tab) {
        return switch (tab) {
            case 0 -> CodexData.BESTIARY.size();
            case 1 -> CodexData.SKILLS_TOPICS.size();
            case 2 -> CodexData.RECIPES_TOPICS.size();
            default -> CodexData.WORLD_TOPICS.size();
        };
    }

    private int getTabAccent(int tab) {
        return switch (tab) {
            case 0 -> CodexData.BESTIARY.get(Math.clamp(this.selectedIndex, 0, CodexData.BESTIARY.size() - 1)).accentColor();
            case 1 -> CodexData.SKILLS_TOPICS.get(Math.clamp(this.selectedIndex, 0, CodexData.SKILLS_TOPICS.size() - 1)).accentColor();
            case 2 -> CodexData.RECIPES_TOPICS.get(Math.clamp(this.selectedIndex, 0, CodexData.RECIPES_TOPICS.size() - 1)).accentColor();
            default -> CodexData.WORLD_TOPICS.get(Math.clamp(this.selectedIndex, 0, CodexData.WORLD_TOPICS.size() - 1)).accentColor();
        };
    }

    private static boolean isSpanish() {
        Minecraft mc = Minecraft.getInstance();
        String lang = (mc != null && mc.getLanguageManager() != null) ? mc.getLanguageManager().getSelected() : "en_us";
        return lang != null && lang.startsWith("es");
    }

    @Override
    protected void init() {
        super.init();
        int w = getCodexWidth();
        int h = getCodexHeight();
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;

        String[] tabKeys = {
                "gui.wereworld.codex.tab_bestiary",
                "gui.wereworld.codex.tab_skills",
                "gui.wereworld.codex.tab_recipes",
                "gui.wereworld.codex.tab_wiki"
        };
        int tabGap = 4;
        int tabW = (w - 20 - tabGap * 3) / 4;
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            this.tabButtons[i] = this.addRenderableWidget(
                    Button.builder(Component.translatable(tabKeys[i]), b -> {
                        this.currentTab = idx;
                        this.selectedIndex = 0;
                        this.listPage = 0;
                        onSelectionChanged();
                        refreshNav();
                    }).bounds(left + 10 + i * (tabW + tabGap), top + 21, tabW, 17).build());
        }

        int listW = 108;
        int listX = left + 10;
        int listY = top + 43;
        for (int i = 0; i < LIST_ROWS; i++) {
            final int row = i;
            this.listButtons[i] = this.addRenderableWidget(
                    Button.builder(Component.empty(), b -> {
                        int idx = this.listPage * LIST_ROWS + row;
                        if (idx < getTabCount(this.currentTab)) {
                            this.selectedIndex = idx;
                            onSelectionChanged();
                            refreshNav();
                        }
                    }).bounds(listX, listY + i * 21, listW, 19).build());
        }

        this.prevListBtn = this.addRenderableWidget(
                Button.builder(Component.literal("<"), b -> {
                    if (this.listPage > 0) {
                        this.listPage--;
                        refreshNav();
                    }
                }).bounds(listX, top + h - 24, 28, 16).build());
        this.nextListBtn = this.addRenderableWidget(
                Button.builder(Component.literal(">"), b -> {
                    int maxPage = Math.max(0, (getTabCount(this.currentTab) - 1) / LIST_ROWS);
                    if (this.listPage < maxPage) {
                        this.listPage++;
                        refreshNav();
                    }
                }).bounds(listX + listW - 28, top + h - 24, 28, 16).build());

        this.addRenderableWidget(
                Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                        .bounds(left + w - 90, top + h - 24, 80, 16).build());

        onSelectionChanged();
        refreshNav();
    }

    private void onSelectionChanged() {
        this.detailScroll = 0;
        this.maxDetailScroll = 0;
        if (this.currentTab == 0) {
            int idx = Math.clamp(this.selectedIndex, 0, CodexData.BESTIARY.size() - 1);
            float[] targets = CodexData.BESTIARY.get(idx).radar5();
            for (int i = 0; i < 5; i++) {
                this.radarAnim[i].setTarget(targets[i]);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int w = getCodexWidth();
        int h = getCodexHeight();
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;
        int detailX = left + 124;
        int detailY = top + 43;
        int detailW = w - 134;
        int detailH = h - 71;
        if (this.maxDetailScroll > 0
                && mouseX >= detailX && mouseX <= detailX + detailW
                && mouseY >= detailY && mouseY <= detailY + detailH) {
            int delta = scrollY > 0 ? -1 : 1;
            this.detailScroll = Math.clamp(this.detailScroll + delta, 0, this.maxDetailScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void refreshNav() {
        boolean es = isSpanish();
        for (int i = 0; i < 4; i++) {
            this.tabButtons[i].active = (i != this.currentTab);
        }
        int total = getTabCount(this.currentTab);
        int maxPage = Math.max(0, (total - 1) / LIST_ROWS);
        this.listPage = Math.clamp(this.listPage, 0, maxPage);
        this.selectedIndex = Math.clamp(this.selectedIndex, 0, Math.max(0, total - 1));

        boolean showPaging = total > LIST_ROWS;
        this.prevListBtn.visible = showPaging;
        this.nextListBtn.visible = showPaging;
        this.prevListBtn.active = this.listPage > 0;
        this.nextListBtn.active = this.listPage < maxPage;

        for (int i = 0; i < LIST_ROWS; i++) {
            int idx = this.listPage * LIST_ROWS + i;
            Button btn = this.listButtons[i];
            if (idx < total) {
                String label = getListLabel(this.currentTab, idx, es);
                if (label.length() > 17) {
                    label = label.substring(0, 16) + "…";
                }
                btn.setMessage(Component.literal(label));
                btn.visible = true;
                btn.active = (idx != this.selectedIndex);
            } else {
                btn.visible = false;
            }
        }
    }

    private String getListLabel(int tab, int idx, boolean es) {
        return switch (tab) {
            case 0 -> {
                CodexData.BestiaryEntry e = CodexData.BESTIARY.get(idx);
                yield es ? e.nameEs() : e.nameEn();
            }
            case 1 -> {
                CodexData.WikiTopic t = CodexData.SKILLS_TOPICS.get(idx);
                yield es ? t.listLabelEs() : t.listLabelEn();
            }
            case 2 -> {
                CodexData.WikiTopic t = CodexData.RECIPES_TOPICS.get(idx);
                yield es ? t.listLabelEs() : t.listLabelEn();
            }
            default -> {
                CodexData.WikiTopic t = CodexData.WORLD_TOPICS.get(idx);
                yield es ? t.listLabelEs() : t.listLabelEn();
            }
        };
    }

    private @Nullable LivingEntity getOrCreatePreview(String entityId) {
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
            living.setId(-2000 - this.previewCache.size());
            if (living instanceof WerewolfEntity ww) {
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
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        boolean es = isSpanish();
        int w = getCodexWidth();
        int h = getCodexHeight();
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;
        int accent = getTabAccent(this.currentTab);

        // Título principal y versión
        g.text(this.font, this.title, left + 12, top + 8, 0xFFFFD54F, true);
        String verTag = "v3.2.0 · Unlimited 3D";
        CodexCanvasRenderer.drawScaledText(g, this.font, verTag,
                left + w - 12 - Math.round(this.font.width(verTag) * 0.72F), top + 9.5F,
                0.72F, 0xFF94A3B8, false);

        // Subrayado luminoso de la pestaña activa
        Button activeTab = this.tabButtons[this.currentTab];
        UiShapes.fillParallelogram(g, activeTab.getX() + 1.0F, activeTab.getY() + activeTab.getHeight() - 1.5F,
                activeTab.getWidth() - 2.0F, 2.0F, 1.0F, accent, UiAnimator.lerpColor(accent, 0xFFFFFFFF, 0.35F));

        // Indicador lateral en la fila seleccionada
        int listW = 108;
        int listX = left + 10;
        int relRow = this.selectedIndex - (this.listPage * LIST_ROWS);
        if (relRow >= 0 && relRow < LIST_ROWS && this.listButtons[relRow].visible) {
            Button sb = this.listButtons[relRow];
            g.fill(sb.getX() - 2, sb.getY() + 1, sb.getX(), sb.getY() + sb.getHeight() - 1, accent);
            GothicUiHelper.drawDiamondPip(g, sb.getX() + sb.getWidth() - 6.0F, sb.getY() + sb.getHeight() * 0.5F,
                    2.0F, accent, 0xFFF8FAFC);
        }

        // Indicador de página lateral si aplica
        int total = getTabCount(this.currentTab);
        if (total > LIST_ROWS) {
            int maxPage = Math.max(0, (total - 1) / LIST_ROWS);
            String pgTxt = (this.listPage + 1) + "/" + (maxPage + 1);
            CodexCanvasRenderer.drawCenteredScaledText(g, this.font, pgTxt,
                    listX + listW * 0.5F, top + h - 19.5F, 0.75F, 0xFFCBD5E1, false);
        }

        // Panel de detalle derecho
        int detailX = left + 124;
        int detailY = top + 43;
        int detailW = w - 134;
        int detailH = h - 71;
        UiShapes.fillChamferedPanel(g, detailX, detailY, detailW, detailH, 6.0F,
                0xF2121018, 0xF609070D, UiAnimator.withAlpha(accent, 0.45F));

        if (this.currentTab == 0) {
            renderBestiaryDetail(g, detailX, detailY, detailW, detailH, es, mouseX, mouseY);
        } else {
            List<CodexData.WikiTopic> list = switch (this.currentTab) {
                case 1 -> CodexData.SKILLS_TOPICS;
                case 2 -> CodexData.RECIPES_TOPICS;
                default -> CodexData.WORLD_TOPICS;
            };
            CodexData.WikiTopic topic = list.get(Math.clamp(this.selectedIndex, 0, list.size() - 1));
            renderWikiTopicDetail(g, topic, detailX, detailY, detailW, detailH, es);
        }
    }

    private void renderBestiaryDetail(
            GuiGraphicsExtractor g,
            int x,
            int y,
            int w,
            int h,
            boolean es,
            int mouseX,
            int mouseY
    ) {
        int idx = Math.clamp(this.selectedIndex, 0, CodexData.BESTIARY.size() - 1);
        CodexData.BestiaryEntry entry = CodexData.BESTIARY.get(idx);
        int accent = entry.accentColor();

        // Cabecera
        CodexCanvasRenderer.drawSectionHeader(g, this.font, x + 6, y + 6, w - 12,
                es ? entry.nameEs() : entry.nameEn(),
                es ? entry.tierEs() : entry.tierEn(),
                accent);

        // Fila superior: Vitrina 3D + Gráfico Radar 5 ejes + Medidores inclinados
        int topRowY = y + 25;
        int topRowH = 82;
        int showcaseW = Math.min(86, Math.max(70, w / 3 - 8));
        LivingEntity preview = getOrCreatePreview(entry.entityId());
        if (preview != null && Minecraft.getInstance().player != null) {
            preview.tickCount = Minecraft.getInstance().player.tickCount;
        }
        CodexCanvasRenderer.drawEntityShowcase(g, this.font, x + 6, topRowY, showcaseW, topRowH,
                preview, accent, es ? entry.roleEs().split("·")[0].trim() : entry.roleEn().split("·")[0].trim(),
                mouseX, mouseY);

        // Radar pentagonal animado en la zona central derecha
        int rightX = x + 6 + showcaseW + 6;
        int rightW = w - showcaseW - 18;
        int radarAreaW = Math.min(84, Math.max(66, rightW / 2 - 2));
        float radarCx = rightX + radarAreaW * 0.5F;
        float radarCy = topRowY + topRowH * 0.5F + 1.0F;
        float radarR = Math.min(27.0F, radarAreaW * 0.34F);

        float[] smoothVals = new float[5];
        for (int i = 0; i < 5; i++) {
            smoothVals[i] = this.radarAnim[i].update();
        }
        String[] radarLabels = es
                ? new String[]{"HP", "ATQ", "DEF", "VEL", "PEL"}
                : new String[]{"HP", "ATK", "DEF", "SPD", "THR"};
        UiShapes.fillChamferedPanel(g, rightX, topRowY, radarAreaW, topRowH, 4.0F,
                0xC80D0B12, 0xD808060B, UiAnimator.withAlpha(accent, 0.32F));
        CodexCanvasRenderer.drawRadarChart(g, this.font, radarCx, radarCy, radarR, smoothVals, radarLabels, accent);

        // Medidores inclinados a la derecha del radar
        int barsX = rightX + radarAreaW + 6;
        int barsW = Math.max(50, x + w - 6 - barsX);
        int by = topRowY + 4;
        CodexCanvasRenderer.drawStatBarRow(g, this.font, barsX, by, barsW,
                es ? "Vida" : "Health", entry.hpText(), entry.hpRatio(), 0xFFEF4444);
        CodexCanvasRenderer.drawStatBarRow(g, this.font, barsX, by + 19, barsW,
                es ? "Ataque" : "Attack", entry.atkText(), entry.atkRatio(), 0xFFF59E0B);
        CodexCanvasRenderer.drawStatBarRow(g, this.font, barsX, by + 38, barsW,
                es ? "Defensa" : "Defense", entry.defText(), entry.defRatio(), 0xFF38BDF8);
        CodexCanvasRenderer.drawStatBarRow(g, this.font, barsX, by + 57, barsW,
                es ? "Velocidad" : "Speed", entry.spdText(), entry.spdRatio(), 0xFF22C55E);

        // Etiquetas biseladas (Vulnerabilidades / Rasgos)
        int tagsY = topRowY + topRowH + 5;
        CodexCanvasRenderer.drawTagChips(g, this.font, x + 6, tagsY, w - 12,
                es ? entry.tagsEs() : entry.tagsEn(), accent);

        // Separador sutil y detalles/pasivas
        int notesY = tagsY + 15;
        UiShapes.drawLine(g, x + 6, notesY - 2, x + w - 6, notesY - 2, 0.8F,
                UiAnimator.withAlpha(accent, 0.45F), 0x33475569);
        this.maxDetailScroll = CodexCanvasRenderer.drawScaledWrappedLines(g, this.font,
                es ? entry.detailsEs() : entry.detailsEn(),
                x + 8, notesY + 1, w - 16, y + h - 4, 0.78F, 0xFFE2E8F0,
                this.detailScroll, accent);
        this.detailScroll = Math.clamp(this.detailScroll, 0, this.maxDetailScroll);
    }

    private void renderWikiTopicDetail(
            GuiGraphicsExtractor g,
            CodexData.WikiTopic topic,
            int x,
            int y,
            int w,
            int h,
            boolean es
    ) {
        int accent = topic.accentColor();
        CodexCanvasRenderer.drawSectionHeader(g, this.font, x + 6, y + 6, w - 12,
                es ? topic.titleEs() : topic.titleEn(),
                es ? topic.badgeEs() : topic.badgeEn(),
                accent);

        int canvasY = y + 25;
        int canvasH = 74;
        UiShapes.fillChamferedPanel(g, x + 6, canvasY, w - 12, canvasH, 5.0F,
                0xDA0E0C14, 0xEA08060C, UiAnimator.withAlpha(accent, 0.35F));

        switch (topic.canvasKind()) {
            case CORRUPTION_WHEEL -> {
                float cx = x + 46.0F;
                float cy = canvasY + canvasH * 0.5F;
                CodexCanvasRenderer.drawSegmentedRing(g, this.font, cx, cy, 19.0F, 26.5F,
                        topic.ringTotal(), topic.ringActive(), CodexData.CORRUPTION_COLORS,
                        es ? topic.ringTopEs() : topic.ringTopEn(),
                        es ? topic.ringSubEs() : topic.ringSubEn());
                int rx = x + 86;
                int rw = Math.max(80, w - 98);
                List<ItemStack> icons = topic.iconSupplier().get();
                if (!icons.isEmpty()) {
                    CodexCanvasRenderer.drawScaledText(g, this.font,
                            es ? "Alcoholes de Purificación:" : "Purification Alcohols:",
                            rx, canvasY + 9.0F, 0.76F, 0xFF7DD3FC, false);
                    CodexCanvasRenderer.drawItemShowcaseRow(g, this.font, rx, canvasY + 20, rw, icons, false, accent);
                }
                if (!topic.bars().isEmpty()) {
                    CodexData.MetricBar mb = topic.bars().getFirst();
                    CodexCanvasRenderer.drawStatBarRow(g, this.font, rx, canvasY + 46, rw,
                            es ? mb.labelEs() : mb.labelEn(),
                            es ? mb.valEs() : mb.valEn(),
                            mb.ratio(), mb.color());
                }
            }
            case KARMA_BALANCE -> {
                CodexCanvasRenderer.drawKarmaBalanceBar(g, this.font, x + 12, canvasY + 4, w - 24,
                        es ? "◄ SALVAJE (x2)" : "◄ WILD (x2)",
                        es ? "KARMA 0 (x1)" : "KARMA 0 (x1)",
                        es ? "CONTROL (x2) ►" : "CONTROL (x2) ►");
                List<CodexData.MetricBar> bars = topic.bars();
                if (!bars.isEmpty()) {
                    CodexData.MetricBar mb0 = bars.get(0);
                    CodexCanvasRenderer.drawStatBarRow(g, this.font, x + 12, canvasY + 35, w - 24,
                            es ? mb0.labelEs() : mb0.labelEn(),
                            es ? mb0.valEs() : mb0.valEn(),
                            mb0.ratio(), mb0.color(), 7.5F, 4.0F);
                }
                if (bars.size() >= 2) {
                    CodexData.MetricBar mb1 = bars.get(1);
                    CodexCanvasRenderer.drawStatBarRow(g, this.font, x + 12, canvasY + 54, w - 24,
                            es ? mb1.labelEs() : mb1.labelEn(),
                            es ? mb1.valEs() : mb1.valEn(),
                            mb1.ratio(), mb1.color(), 7.5F, 4.0F);
                }
            }
            case SMITHING_FLOW_AND_BARS -> {
                List<ItemStack> icons = topic.iconSupplier().get();
                CodexCanvasRenderer.drawScaledText(g, this.font,
                        es ? "Mesa de Herrería — Espada Infernal" : "Smithing Table — Infernal Blade",
                        x + 14, canvasY + 7.0F, 0.74F, 0xFFFFD54F, false);
                CodexCanvasRenderer.drawItemShowcaseRow(g, this.font, x + 10, canvasY + 18, w - 20, icons, true, accent);
                if (!topic.bars().isEmpty()) {
                    CodexData.MetricBar mb = topic.bars().getFirst();
                    CodexCanvasRenderer.drawStatBarRow(g, this.font, x + 14, canvasY + 46, w - 28,
                            es ? mb.labelEs() : mb.labelEn(),
                            es ? mb.valEs() : mb.valEn(),
                            mb.ratio(), mb.color());
                }
            }
            case ITEM_ROW_AND_BARS -> {
                List<ItemStack> icons = topic.iconSupplier().get();
                List<CodexData.MetricBar> bars = topic.bars();
                int bx = x + 12;
                int bw = w - 24;
                if (bars.size() >= 3) {
                    if (!icons.isEmpty()) {
                        CodexCanvasRenderer.drawItemShowcaseRow(g, this.font, x + 10, canvasY + 4, w - 20, icons, false, accent);
                    }
                    int[] ys = {canvasY + 25, canvasY + 41, canvasY + 57};
                    for (int i = 0; i < 3; i++) {
                        CodexData.MetricBar mb = bars.get(i);
                        CodexCanvasRenderer.drawStatBarRow(g, this.font, bx, ys[i], bw,
                                es ? mb.labelEs() : mb.labelEn(),
                                es ? mb.valEs() : mb.valEn(),
                                mb.ratio(), mb.color(), 7.5F, 4.0F);
                    }
                } else {
                    if (!icons.isEmpty()) {
                        CodexCanvasRenderer.drawItemShowcaseRow(g, this.font, x + 10, canvasY + 5, w - 20, icons, false, accent);
                    }
                    int barStartY = !icons.isEmpty() ? canvasY + 29 : canvasY + 14;
                    for (int i = 0; i < bars.size(); i++) {
                        CodexData.MetricBar mb = bars.get(i);
                        CodexCanvasRenderer.drawStatBarRow(g, this.font, bx, barStartY + i * 21, bw,
                                es ? mb.labelEs() : mb.labelEn(),
                                es ? mb.valEs() : mb.valEn(),
                                mb.ratio(), mb.color());
                    }
                }
            }
            case BARS_AND_RING -> {
                float cx = x + 44.0F;
                float cy = canvasY + canvasH * 0.5F;
                int[] segCols = {accent, UiAnimator.lerpColor(accent, 0xFFFFF7ED, 0.25F), UiAnimator.lerpColor(accent, 0xFF38BDF8, 0.35F)};
                CodexCanvasRenderer.drawSegmentedRing(g, this.font, cx, cy, 18.0F, 24.5F,
                        topic.ringTotal(), topic.ringActive(), segCols,
                        es ? topic.ringTopEs() : topic.ringTopEn(),
                        es ? topic.ringSubEs() : topic.ringSubEn());
                int bx = x + 82;
                int bw = Math.max(80, w - 94);
                int by = canvasY + (topic.bars().size() <= 2 ? 15 : 8);
                int stepY = topic.bars().size() <= 2 ? 24 : 20;
                for (int i = 0; i < Math.min(3, topic.bars().size()); i++) {
                    CodexData.MetricBar mb = topic.bars().get(i);
                    CodexCanvasRenderer.drawStatBarRow(g, this.font, bx, by + i * stepY, bw,
                            es ? mb.labelEs() : mb.labelEn(),
                            es ? mb.valEs() : mb.valEn(),
                            mb.ratio(), mb.color());
                }
            }
        }

        // Texto descriptivo detallado debajo del canvas
        int textY = canvasY + canvasH + 7;
        UiShapes.drawLine(g, x + 6, textY - 3, x + w - 6, textY - 3, 0.8F,
                UiAnimator.withAlpha(accent, 0.45F), 0x33475569);
        this.maxDetailScroll = CodexCanvasRenderer.drawScaledWrappedLines(g, this.font,
                es ? topic.bulletsEs() : topic.bulletsEn(),
                x + 8, textY + 1, w - 16, y + h - 4, 0.80F, 0xFFE2E8F0,
                this.detailScroll, accent);
        this.detailScroll = Math.clamp(this.detailScroll, 0, this.maxDetailScroll);
    }

    @Override
    public void removed() {
        super.removed();
        this.previewCache.clear();
    }
}
