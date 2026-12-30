package com.wereworld.client.gui;

import com.unlimited.client.handler.VisualUiHandler;
import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientCorruptionData;
import com.wereworld.client.ClientFactionData;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.client.ClientProgressionData;
import com.wereworld.client.ClientRpgStatsData;
import com.wereworld.faction.FactionType;
import com.wereworld.nutrition.NutritionManager;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interfaz de Inventario RPG Moderna construida sobre UnlimitedContainerScreen:
 * - Ventana amplia de 352x214 con distribución en dos paneles (Personaje + Área de Inventario / Stats / Menú RPG).
 * - Reubica limpiamente los 46 slots de InventoryMenu mediante {@link VisualUiHandler#setSlotPosition}.
 */
public class WereWorldInventoryScreen extends UnlimitedContainerScreen<InventoryMenu> {

    private static final int WIN_W = 352;
    private static final int WIN_H = 214;

    private static int activeInvMode = 0; // 0=Inventario, 1=Stats RPG, 2=Menú RPG
    private static int statsCategoryTab = 0; // 0=Vida, 1=Ataque, 2=Defensa, 3=Sets, 4=Hab., 5=Bestia

    private final EffectsInInventory effects;
    private float xMouse;
    private float yMouse;

    private Button tabInvBtn;
    private Button tabStatsBtn;
    private Button tabMenuBtn;
    private Button shortcutGearBtn;
    private Button shortcutSkillsBtn;
    private Button shortcutCodexBtn;
    private final Button[] statsSubTabBtns = new Button[6];
    private Button statsLeftActionBtn;
    private Button statsRightActionBtn;
    private Button statsWideActionBtn;
    private final List<Button> rpgMenuBtns = new ArrayList<>();

    public WereWorldInventoryScreen() {
        super(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_inventory"),
                Minecraft.getInstance().player.inventoryMenu,
                Minecraft.getInstance().player.getInventory(),
                Component.translatable("container.crafting"),
                WIN_W,
                WIN_H
        );
        this.effects = new EffectsInInventory(this);
        this.titleLabelX = -2000;
        this.titleLabelY = -2000;
        this.inventoryLabelX = -2000;
        this.inventoryLabelY = -2000;
    }

    private int getAccentColor() {
        if (ClientLycanthropyData.isTransformed) {
            return ClientLycanthropyData.isAlpha ? GothicUiHelper.LYCAN_ALPHA_ACCENT : GothicUiHelper.LYCAN_BLOOD_ACCENT;
        }
        return GothicUiHelper.LYCAN_MOON_ACCENT;
    }

    @Override
    public void onWindowInit() {
        int accent = getAccentColor();
        this.setWindowTheme(GothicUiHelper.createTheme(accent));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_inventory_main"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, accent, 8.0F));
        applySlotLayout();
    }

    @Override
    protected void init() {
        if (this.minecraft != null && this.minecraft.player != null && this.minecraft.player.hasInfiniteMaterials()) {
            this.minecraft.gui.setScreen(new CreativeModeInventoryScreen(
                    this.minecraft.player,
                    this.minecraft.player.connection.enabledFeatures(),
                    this.minecraft.options.operatorItemsTab().get()
            ));
            return;
        }
        super.init();

        int x = this.leftPos;
        int y = this.topPos;

        this.tabInvBtn = this.addRenderableWidget(Button.builder(Component.literal("Inventario"), b -> setMode(0))
                .bounds(x + 150, y + 6, 60, 16).build());
        this.tabStatsBtn = this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.stats_button"), b -> setMode(1))
                .bounds(x + 214, y + 6, 60, 16).build());
        this.tabMenuBtn = this.addRenderableWidget(Button.builder(Component.literal("Menú RPG"), b -> setMode(2))
                .bounds(x + 278, y + 6, 64, 16).build());

        this.shortcutGearBtn = this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.gear_button"), b -> sendCmd("wereworld gear"))
                .bounds(x + 244, y + 32, 92, 15).build());
        this.shortcutSkillsBtn = this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.skills_button"), b -> sendCmd("wereworld skills"))
                .bounds(x + 244, y + 49, 92, 15).build());
        this.shortcutCodexBtn = this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.codex_button"),
                        b -> Minecraft.getInstance().gui.setScreen(new WereWorldCodexScreen(this)))
                .bounds(x + 244, y + 66, 92, 15).build());

        // Sub-pestañas de Stats (widgets reales invisibles sobre tarjetas góticas)
        int px = x + 150;
        int py = y + 28;
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            Button subBtn = Button.builder(Component.empty(), b -> {
                statsCategoryTab = idx;
                refreshTabButtons();
            }).bounds(px + 3 + i * 31, py + 18, 30, 14).build();
            subBtn.setAlpha(0.0F);
            this.statsSubTabBtns[i] = this.addRenderableWidget(subBtn);
        }

        this.statsLeftActionBtn = this.addRenderableWidget(makeHiddenActionBtn(px + 8, py + 156, 86, 16, b -> {
            if (statsCategoryTab == 5) {
                sendCmd("wereworld form");
            } else {
                sendCmd("wereworld menu");
            }
        }));
        this.statsRightActionBtn = this.addRenderableWidget(makeHiddenActionBtn(px + 98, py + 156, 86, 16, b -> {
            if (statsCategoryTab == 5) {
                sendCmd("wereworld menu");
            } else if (this.minecraft != null && this.minecraft.gui != null) {
                this.minecraft.gui.setScreen(new HudLayoutScreen(this));
            }
        }));
        this.statsWideActionBtn = this.addRenderableWidget(makeHiddenActionBtn(px + 8, py + 156, 176, 16, b -> {
            if (statsCategoryTab == 3) {
                sendCmd("wereworld gear");
            } else if (statsCategoryTab == 4) {
                sendCmd("wereworld skills");
            }
        }));

        // Tarjetas de Centro RPG (widgets reales invisibles sobre tarjetas góticas)
        this.rpgMenuBtns.clear();
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 8, py + 32, 86, 17, b -> sendCmd("wereworld skills"))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 98, py + 32, 86, 17, b -> sendCmd("wereworld gear"))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 8, py + 52, 86, 17,
                b -> Minecraft.getInstance().gui.setScreen(new NutritionTableScreen(this)))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 98, py + 52, 86, 17,
                b -> Minecraft.getInstance().gui.setScreen(new PredatorVisionScreen(this)))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 8, py + 86, 86, 17,
                b -> Minecraft.getInstance().gui.setScreen(new WereWorldCodexScreen(this)))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 98, py + 86, 86, 17,
                b -> Minecraft.getInstance().gui.setScreen(new ExplorationJournalScreen(this)))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 8, py + 106, 86, 17,
                b -> Minecraft.getInstance().gui.setScreen(new AchievementsScreen(this)))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 98, py + 106, 86, 17,
                b -> Minecraft.getInstance().gui.setScreen(new WorldDifficultyScreen(this)))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 8, py + 140, 86, 17,
                b -> Minecraft.getInstance().gui.setScreen(new HudLayoutScreen(this)))));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 98, py + 140, 86, 17, b -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.isCreative()) {
                mc.gui.setScreen(new CreativeStatsScreen(this));
            } else {
                mc.gui.setScreen(new FactionScreen(this));
            }
        })));
        this.rpgMenuBtns.add(this.addRenderableWidget(makeHiddenActionBtn(px + 8, py + 159, 176, 15, b -> sendCmd("wereworld menu"))));

        refreshTabButtons();
    }

    private static Button makeHiddenActionBtn(int x, int y, int w, int h, Button.OnPress onPress) {
        Button btn = Button.builder(Component.empty(), onPress).bounds(x, y, w, h).build();
        btn.setAlpha(0.0F);
        return btn;
    }

    private void setMode(int mode) {
        activeInvMode = mode;
        applySlotLayout();
        refreshTabButtons();
    }

    private void refreshTabButtons() {
        if (this.tabInvBtn != null) this.tabInvBtn.active = (activeInvMode != 0);
        if (this.tabStatsBtn != null) this.tabStatsBtn.active = (activeInvMode != 1);
        if (this.tabMenuBtn != null) this.tabMenuBtn.active = (activeInvMode != 2);

        boolean invMode = (activeInvMode == 0);
        boolean statsMode = (activeInvMode == 1);
        boolean menuMode = (activeInvMode == 2);
        if (this.shortcutGearBtn != null) { this.shortcutGearBtn.visible = invMode; this.shortcutGearBtn.active = invMode; }
        if (this.shortcutSkillsBtn != null) { this.shortcutSkillsBtn.visible = invMode; this.shortcutSkillsBtn.active = invMode; }
        if (this.shortcutCodexBtn != null) { this.shortcutCodexBtn.visible = invMode; this.shortcutCodexBtn.active = invMode; }

        for (Button sub : this.statsSubTabBtns) {
            if (sub != null) {
                sub.visible = statsMode;
                sub.active = statsMode;
            }
        }
        boolean splitAction = statsMode && (statsCategoryTab <= 2 || statsCategoryTab == 5);
        boolean wideAction = statsMode && (statsCategoryTab == 3 || statsCategoryTab == 4);
        if (this.statsLeftActionBtn != null) { this.statsLeftActionBtn.visible = splitAction; this.statsLeftActionBtn.active = splitAction; }
        if (this.statsRightActionBtn != null) { this.statsRightActionBtn.visible = splitAction; this.statsRightActionBtn.active = splitAction; }
        if (this.statsWideActionBtn != null) { this.statsWideActionBtn.visible = wideAction; this.statsWideActionBtn.active = wideAction; }

        for (Button mb : this.rpgMenuBtns) {
            if (mb != null) {
                mb.visible = menuMode;
                mb.active = menuMode;
            }
        }
    }

    private void applySlotLayout() {
        List<Slot> slots = this.menu.slots;
        if (slots.size() < 46) return;

        if (activeInvMode != 0) {
            for (Slot slot : slots) {
                VisualUiHandler.setSlotPosition(slot, -2000, -2000);
            }
            return;
        }

        // Resultado de crafteo (0) y cuadrícula 2x2 (1..4)
        VisualUiHandler.setSlotPosition(slots.get(InventoryMenu.RESULT_SLOT), 217, 51);
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 2; c++) {
                VisualUiHandler.setSlotPosition(slots.get(InventoryMenu.CRAFT_SLOT_START + r * 2 + c),
                        158 + c * 18, 42 + r * 18);
            }
        }

        // Armadura (5..8) y mano secundaria (45) en columna izquierda
        for (int i = 0; i < 4; i++) {
            VisualUiHandler.setSlotPosition(slots.get(InventoryMenu.ARMOR_SLOT_START + i), 16, 34 + i * 18);
        }
        VisualUiHandler.setSlotPosition(slots.get(InventoryMenu.SHIELD_SLOT), 16, 110);

        // Inventario principal 3x9 (9..35)
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                VisualUiHandler.setSlotPosition(slots.get(InventoryMenu.INV_SLOT_START + r * 9 + c),
                        165 + c * 18, 104 + r * 18);
            }
        }

        // Hotbar 1x9 (36..44)
        for (int c = 0; c < 9; c++) {
            VisualUiHandler.setSlotPosition(slots.get(InventoryMenu.USE_ROW_SLOT_START + c),
                    165 + c * 18, 168);
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (this.minecraft != null && this.minecraft.player != null && this.minecraft.player.hasInfiniteMaterials()) {
            this.minecraft.gui.setScreen(new CreativeModeInventoryScreen(
                    this.minecraft.player,
                    this.minecraft.player.connection.enabledFeatures(),
                    this.minecraft.options.operatorItemsTab().get()
            ));
        }
    }

    @Override
    public boolean showsActiveEffects() {
        return this.effects.canSeeEffects();
    }

    @Override
    public void onClose() {
        VisualUiHandler.restoreSlotPositions(this.menu);
        super.onClose();
    }

    private void sendCmd(String cmd) {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().sendCommand(cmd);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean inBox(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int xm, int ym) {
        // Etiquetas dibujadas dentro de los paneles vectoriales propios
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        this.effects.extractRenderState(g, mouseX, mouseY);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        this.xMouse = mouseX;
        this.yMouse = mouseY;

        if (activeInvMode == 1 && statsCategoryTab == 5) {
            renderCorruptionStageTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        int x = this.leftPos;
        int y = this.topPos;
        int accent = getAccentColor();
        Player player = this.minecraft != null ? this.minecraft.player : null;

        // 1. Insignia de identidad superior izquierda
        String formBadge = ClientLycanthropyData.isTransformed
                ? (ClientLycanthropyData.isAlpha ? "♛ ALFA" : "🐺 FERAL")
                : "☾ HUMANO";
        String idLabel = formBadge + " · Nv." + ClientProgressionData.progLevel;
        GothicUiHelper.drawGothicBadge(g, x + 10, y + 6, 134, 16, accent, 235);
        g.text(this.font, idLabel, x + 18, y + 10, 0xFFF5ECE6, true);

        // 2. Panel izquierdo persistente: Vitrina del Personaje & Telemetría RPG (x+10..144, y+28..206)
        UiShapes.fillChamferedPanel(g, x + 10, y + 28, 134, 178, 5.0F, 0xEE110D16, 0xF6060508, 0xFF575055);

        if (activeInvMode == 0) {
            for (int i = 0; i < 4; i++) {
                drawVectorSlot(g, x + 15, y + 33 + i * 18, accent);
            }
            drawVectorSlot(g, x + 15, y + 109, accent);
        }

        // Pedestal 3D del jugador con escala autoajustada a la altura de Humano / Licántropo / Alfa / Bestia Arcana
        int pedX = activeInvMode == 0 ? (x + 37) : (x + 18);
        int pedW = activeInvMode == 0 ? 100 : 118;
        UiShapes.fillChamferedPanel(g, pedX, y + 33, pedW, 95, 4.0F, 0xF009070C, 0xF8040306, 0xFF443E43);
        UiShapes.drawLine(g, pedX + 12.0F, y + 123.0F, pedX + pedW - 12.0F, y + 123.0F, 1.4F,
                0x33B91C1C, accent);
        if (player != null) {
            int dollScale;
            float dollYOffset;
            if (ClientCorruptionData.arcaneBeast) {
                dollScale = activeInvMode == 0 ? 12 : 14;
                dollYOffset = 0.55F;
            } else if (ClientLycanthropyData.isTransformed && ClientLycanthropyData.isAlpha) {
                dollScale = activeInvMode == 0 ? 15 : 17;
                dollYOffset = 0.45F;
            } else if (ClientLycanthropyData.isTransformed) {
                dollScale = activeInvMode == 0 ? 22 : 24;
                dollYOffset = 0.28F;
            } else {
                dollScale = activeInvMode == 0 ? 36 : 41;
                dollYOffset = 0.0625F;
            }
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    g, pedX + 2, y + 35, pedX + pedW - 2, y + 124,
                    dollScale, dollYOffset, this.xMouse, this.yMouse, player);
        }

        // Tarjeta inferior del personaje (sin colisión entre Prog. y Agi incluso en Nv.100+)
        UiShapes.fillChamferedPanel(g, x + 15, y + 133, 124, 67, 4.0F, 0xD8140F19, 0xEB070509, 0xFF443E43);
        float xpRatio = ClientProgressionData.progXpNext > 0
                ? Math.clamp((float) ClientProgressionData.progXp / ClientProgressionData.progXpNext, 0.0F, 1.0F)
                : 0.0F;
        g.text(this.font, String.format(Locale.ROOT, "Prog. %d", ClientProgressionData.progLevel), x + 20, y + 137, 0xFFF59E0B, true);
        String agiStr = "Agi " + ClientProgressionData.agilityLevel;
        g.text(this.font, agiStr, x + 134 - this.font.width(agiStr), y + 137, 0xFFE7DFD8, true);
        GothicUiHelper.drawSlantedMeter(g, x + 20, y + 148, 114, 5, 2.0F, xpRatio, 0.0F, accent, 0xFF08060A, 0xFF575055);

        FactionType fac = ClientFactionData.getFaction();
        Component facTxt = Component.translatable("faction.wereworld." + fac.id);
        g.text(this.font, facTxt, x + 20, y + 157, fac.colorRgb, true);

        g.text(this.font, String.format(Locale.ROOT, "PV %.0f  |  Atq %.0f",
                ClientRpgStatsData.finalMaxHealth, ClientRpgStatsData.finalAttack), x + 20, y + 171, 0xFFE7DFD8, false);
        g.text(this.font, String.format(Locale.ROOT, "Def %.0f | Crít %.0f%%",
                ClientRpgStatsData.finalDefense, ClientRpgStatsData.finalCritChance), x + 20, y + 184, 0xFFC7BEB8, false);

        // 3. Panel derecho (x+150..342, y+28..206)
        int rx = x + 150;
        int ry = y + 28;
        if (activeInvMode == 0) {
            renderRightInventoryArea(g, rx, ry, accent, player);
        } else if (activeInvMode == 1) {
            renderStatsArea(g, rx, ry, player, mouseX, mouseY);
        } else {
            renderRpgMenuArea(g, rx, ry, player, mouseX, mouseY);
        }
    }

    private void renderRightInventoryArea(GuiGraphicsExtractor g, int rx, int ry, int accent, Player player) {
        // Sub-panel Fabricación + Accesos rápidos (192x56)
        UiShapes.fillChamferedPanel(g, rx, ry, 192, 56, 5.0F, 0xEE130E18, 0xF6070509, 0xFF575055);
        g.text(this.font, Component.translatable("container.crafting"), rx + 8, ry + 4, 0xFFD6CEC8, true);
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 2; c++) {
                drawVectorSlot(g, rx + 7 + c * 18, ry + 13 + r * 18, accent);
            }
        }
        UiShapes.fillParallelogram(g, rx + 47.0F, ry + 28.0F, 13.0F, 4.0F, 1.5F, accent, 0xFFE7DFD8);
        drawVectorSlot(g, rx + 66, ry + 22, 0xFFD97706);

        // Sub-panel Inventario principal 3x9 + Hotbar 1x9 (192x118)
        UiShapes.fillChamferedPanel(g, rx, ry + 60, 192, 118, 5.0F, 0xEE110D16, 0xF6060508, 0xFF575055);
        g.text(this.font, Component.translatable("container.inventory"), rx + 14, ry + 64, 0xFFB0A7A2, true);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                drawVectorSlot(g, rx + 14 + c * 18, ry + 75 + r * 18, 0xFF5E565C);
            }
        }

        UiShapes.drawLine(g, rx + 12.0F, ry + 134.0F, rx + 180.0F, ry + 134.0F, 1.0F, 0x55B91C1C, 0x44A39E9B);

        int heldSlot = player != null ? player.getInventory().getSelectedSlot() : -1;
        for (int c = 0; c < 9; c++) {
            drawVectorSlot(g, rx + 14 + c * 18, ry + 139, c == heldSlot ? 0xFFF59E0B : accent);
        }

        g.centeredText(this.font, Component.literal("[V] Forma · [H] Menú · [X] Tormenta"), rx + 96, ry + 163, 0xFF78716C);
    }

    private void renderStatsArea(GuiGraphicsExtractor g, int px, int py, Player player, double mx, double my) {
        int panelW = 192;
        int panelH = 178;
        UiShapes.fillChamferedPanel(g, px, py, panelW, panelH, 5.0F, 0xEE110D16, 0xF6060508, getAccentColor());
        g.text(this.font, Component.translatable("gui.wereworld.stats_title"), px + 8, py + 6, 0xFFF59E0B, true);

        String[] catLabels = {"Vida", "Ataq.", "Def.", "Sets", "Hab.", "Best."};
        int[] catCols = {0xFFDC2626, 0xFFD97706, 0xFFA39E9B, 0xFFC084FC, 0xFF9333EA, 0xFFB91C1C};
        for (int i = 0; i < 6; i++) {
            int tx = px + 3 + i * 31;
            int ty = py + 18;
            boolean active = (statsCategoryTab == i);
            UiShapes.fillChamferedPanel(g, tx, ty, 30, 14, 2.0F,
                    active ? 0xFF221928 : 0xFF0C0910,
                    active ? 0xFF120D16 : 0xFF060508,
                    active ? catCols[i] : 0xFF3F3A3E);
            g.centeredText(this.font, catLabels[i], tx + 15, ty + 3, active ? 0xFFF5ECE6 : 0xFFA39E9B);
        }

        int y = py + 38;
        int step = 15;
        switch (statsCategoryTab) {
            case 0 -> {
                g.text(this.font, Component.translatable("gui.wereworld.stats_group.life"), px + 8, y, 0xFFFF8A80, true);
                if (ClientRpgStatsData.creativeStatsActive) {
                    String tag = "§e[Creativo]";
                    g.text(this.font, tag, px + panelW - 8 - this.font.width(tag), y, 0xFFFDE047, true);
                }
                y += 16;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.max_health"),
                        formatStatBonus(ClientRpgStatsData.finalMaxHealth, ClientRpgStatsData.flatHealth, ClientRpgStatsData.pctHealth, false), 0xFFFF5555);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.lifesteal"),
                        formatStatBonus(ClientRpgStatsData.finalLifesteal, ClientRpgStatsData.finalLifesteal, 0.0, true), 0xFFFF7096);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.luck"),
                        formatStatBonus(ClientRpgStatsData.finalLuck, ClientRpgStatsData.finalLuck, 0.0, false), 0xFF66FF99);
                y += step + 4;
                if (player != null && player.getAbsorptionAmount() > 0.05F) {
                    drawStatRow(g, px, panelW, y, Component.literal("Absorción"),
                            String.format(Locale.ROOT, "%.1f / %.1f", player.getAbsorptionAmount(), ClientRpgStatsData.getMaxAbsorptionCap()), 0xFFFACC15);
                }
            }
            case 1 -> {
                g.text(this.font, Component.translatable("gui.wereworld.stats_group.attack"), px + 8, y, 0xFFFFB74D, true);
                if (ClientRpgStatsData.creativeStatsActive) {
                    String tag = "§e[Creativo]";
                    g.text(this.font, tag, px + panelW - 8 - this.font.width(tag), y, 0xFFFDE047, true);
                }
                y += 16;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.attack"),
                        formatStatBonus(ClientRpgStatsData.finalAttack, ClientRpgStatsData.flatAttack, ClientRpgStatsData.pctAttack, false), 0xFFFF9800);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.piercing"),
                        formatStatBonus(ClientRpgStatsData.finalPiercing, ClientRpgStatsData.flatPiercing, ClientRpgStatsData.pctPiercing, true), 0xFFCE93D8);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.crit_chance"),
                        formatStatBonus(ClientRpgStatsData.finalCritChance, ClientRpgStatsData.flatCritChance, ClientRpgStatsData.pctCritChance, true), 0xFFFFEE58);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.crit_damage"),
                        formatStatBonus(ClientRpgStatsData.finalCritDamage, ClientRpgStatsData.flatCritDamage, ClientRpgStatsData.pctCritDamage, true), 0xFFFF5252);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.damage_dealt"),
                        String.format(Locale.ROOT, "+%.1f%%", ClientRpgStatsData.finalDamageDealt), 0xFFFF7043);
            }
            case 2 -> {
                g.text(this.font, Component.translatable("gui.wereworld.stats_group.defense"), px + 8, y, 0xFF81D4FA, true);
                if (ClientRpgStatsData.creativeStatsActive) {
                    String tag = "§e[Creativo]";
                    g.text(this.font, tag, px + panelW - 8 - this.font.width(tag), y, 0xFFFDE047, true);
                }
                y += 16;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.defense"),
                        formatStatBonus(ClientRpgStatsData.finalDefense, ClientRpgStatsData.flatDefense, ClientRpgStatsData.pctDefense, false), 0xFF55CCFF);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.resistance"),
                        formatStatBonus(ClientRpgStatsData.finalResistance, ClientRpgStatsData.flatResistance, ClientRpgStatsData.pctResistance, true), 0xFF66BB6A);
                y += step;
                double def = ClientRpgStatsData.finalDefense;
                double toughness = player != null ? player.getAttributeValue(Attributes.ARMOR_TOUGHNESS) : 0.0;
                double effectiveArmorPts = Math.min(20.0, Math.max(def / 5.0, def - 10.0 / (2.0 + toughness / 4.0)));
                double armorRed = Math.clamp(effectiveArmorPts / 25.0, 0.0, 0.80);
                double resPct = Math.clamp(ClientRpgStatsData.finalResistance, 0.0, 95.0) / 100.0;
                double dietDr = switch (NutritionManager.clientDietType) {
                    case BALANCED -> 0.10;
                    case VEGETARIAN -> 0.15;
                    default -> 0.0;
                };
                double totalDmgRed = (1.0 - (1.0 - armorRed) * (1.0 - resPct) * (1.0 - dietDr)) * 100.0;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.damage_reduction"),
                        String.format(Locale.ROOT, "%.1f%%", totalDmgRed), 0xFF4DD0E1);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.deep_wounds"),
                        String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalDeepWounds), 0xFF66BB6A);
                y += step;
                drawStatRow(g, px, panelW, y, Component.translatable("stat.wereworld.crit_resistance"),
                        String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalCritResistance), 0xFF38BDF8);
            }
            case 3 -> renderActiveSetsSection(g, player, px, y, step);
            case 4 -> {
                String activeBr = switch (ClientRpgStatsData.activeSkillBranch) {
                    case 0 -> "Depred.";
                    case 1 -> "Mistic.";
                    case 2 -> "Anocher.";
                    case 3 -> "Ōkami";
                    default -> "Ninguna";
                };
                g.text(this.font, Component.literal("§eRama: §f" + activeBr + " §7| Pas: §a"
                        + ClientRpgStatsData.getActiveUltCount() + "/" + ClientRpgStatsData.getMaxActiveUlts()),
                        px + 8, y, 0xFFE1BEE7, true);
                y += 16;
                drawSkillLine(g, px, panelW, y, Component.translatable("gui.wereworld.skill.short_apex"), ClientRpgStatsData.activeApexPassive, 0);
                y += step;
                drawSkillLine(g, px, panelW, y, Component.translatable("gui.wereworld.skill.short_spirit"), ClientRpgStatsData.activeSpiritMagic, 0);
                y += step;
                drawSkillLine(g, px, panelW, y, Component.translatable("gui.wereworld.skill.short_wall"), ClientRpgStatsData.activeImmovableWall, ClientRpgStatsData.fortressCooldownTicks);
                y += step;
                drawSkillLine(g, px, panelW, y, Component.translatable("gui.wereworld.skill.short_okami"), ClientRpgStatsData.activeOkamiGod, ClientRpgStatsData.okamiCooldownTicks);
            }
            default -> renderBeastAndCorruptionTab(g, player, px, panelW, y, step);
        }

        // Botones de navegación e interacción directa dentro de cada sub-sección
        switch (statsCategoryTab) {
            case 0, 1, 2 -> {
                drawMenuCard(g, px + 8, py + 156, 86, 16, Component.literal("Progreso / Pts"), 0xFFD97706, mx, my);
                drawMenuCard(g, px + 98, py + 156, 86, 16, Component.literal("Fijar en HUD"), 0xFFA39E9B, mx, my);
            }
            case 3 -> drawMenuCard(g, px + 8, py + 156, 176, 16, Component.translatable("gui.wereworld.gear_button"), 0xFFC084FC, mx, my);
            case 4 -> drawMenuCard(g, px + 8, py + 156, 176, 16, Component.translatable("gui.wereworld.skills_button"), 0xFF9333EA, mx, my);
            case 5 -> {
                drawMenuCard(g, px + 8, py + 156, 86, 16, Component.literal("Cambiar Forma"), 0xFFB91C1C, mx, my);
                drawMenuCard(g, px + 98, py + 156, 86, 16, Component.literal("Menú Bestia"), 0xFFD97706, mx, my);
            }
        }
    }

    private void renderBeastAndCorruptionTab(GuiGraphicsExtractor g, Player player, int px, int panelW, int y, int step) {
        Component formComp = ClientLycanthropyData.isTransformed
                ? Component.translatable(ClientLycanthropyData.isAlpha ? "hud.wereworld.alpha" : "hud.wereworld.savage")
                : Component.translatable("hud.wereworld.human");
        g.text(this.font, formComp, px + 8, y, ClientLycanthropyData.isAlpha ? 0xFFFBBF24 : 0xFFFB7185, true);
        y += 14;

        int karma = ClientLycanthropyData.karma;
        String karmaSigned = String.format(Locale.ROOT, "%+d", karma);
        Component karmaComp = karma >= 20
                ? Component.translatable("hud.wereworld.karma_protector", karmaSigned)
                : (karma <= -20
                    ? Component.translatable("hud.wereworld.karma_predator", karmaSigned)
                    : Component.translatable("hud.wereworld.karma_neutral", karmaSigned));
        g.text(this.font, karmaComp, px + 8, y, 0xFFE2E8F0, false);
        y += step;

        g.text(this.font, Component.translatable("hud.wereworld.path_levels",
                ClientLycanthropyData.controlLevel, ClientLycanthropyData.wildLevel), px + 8, y, 0xFF7DD3FC, false);
        y += step;

        int ctrlMult = karma > 0 ? 2 : (karma == 0 ? 1 : 0);
        int wildMult = karma < 0 ? 2 : (karma == 0 ? 1 : 0);
        if (ClientLycanthropyData.isTransformed) {
            double spdBonus = 50.0 + (ClientLycanthropyData.alphaSpd * 1.5);
            int extraAtk = ClientLycanthropyData.alphaAtk + (ClientLycanthropyData.wildLevel >= 10 && wildMult > 0 ? 2 * wildMult : 0);
            int reach = ClientLycanthropyData.isAlpha ? 5 : 3;
            g.text(this.font, String.format(Locale.ROOT, "⚔+%.0f ⚡+%.0f%% 🖐+%dm 🛡+%d",
                    (double) extraAtk, spdBonus, reach, ClientLycanthropyData.alphaDef), px + 8, y, 0xFFFDE047, true);
        } else {
            double extraHp = (ClientLycanthropyData.controlLevel >= 5 && ctrlMult > 0 ? 2.0 * ctrlMult : 0.0)
                    + (ClientLycanthropyData.controlLevel > 50 && ctrlMult > 0 ? (ClientLycanthropyData.controlLevel - 50) * 0.5 * ctrlMult : 0.0)
                    + ClientLycanthropyData.alphaHp;
            g.text(this.font, Component.translatable("hud.wereworld.human_bonus", (int) Math.round(extraHp)), px + 8, y, 0xFFA5D6A7, false);
        }
        y += step;

        if (player != null) {
            StringBuilder effSb = new StringBuilder();
            for (var eff : player.getActiveEffects()) {
                var h = eff.getEffect();
                if (h.is(ModMobEffects.LYCANTHROPY_INFECTION.getId())) effSb.append("Infección ");
                else if (h.is(ModMobEffects.LYCANTHROPY_RESISTANCE.getId())) effSb.append("Res.Lic ");
                else if (h.is(ModMobEffects.SILVER_POISON.getId())) effSb.append("Plata ");
                else if (h.is(ModMobEffects.ANTISEPTIC_PROTECTION.getId())) effSb.append("Antisépt. ");
                else if (h.is(ModMobEffects.BURNING_PURIFICATION.getId())) effSb.append("Purif. ");
            }
            if (!effSb.isEmpty()) {
                g.text(this.font, Component.literal("§d" + effSb.toString().trim()), px + 8, y, 0xFFE9D5FF, false);
                y += 12;
            }
        }

        int stIdx = Math.clamp(ClientCorruptionData.stage, 0, 6);
        String stName = Component.translatable("hud.wereworld.corruption_stage.name." + stIdx).getString();
        String corrTitle = String.format(Locale.ROOT, "%s: %.1f%% (%d/6 · %s)",
                Component.translatable("gui.wereworld.corruption_header").getString(),
                ClientCorruptionData.corruption, stIdx, stName);
        int corrCol = stIdx >= 5 ? 0xFFA855F7 : (stIdx >= 3 ? 0xFFFB7185 : 0xFFE2E8F0);
        for (var line : this.font.split(Component.literal(corrTitle), panelW - 16)) {
            g.text(this.font, line, px + 8, y, corrCol, true);
            y += 10;
        }
        var wrapped = this.font.split(Component.translatable("hud.wereworld.corruption_stage.desc." + stIdx), panelW - 16);
        for (int i = 0; i < Math.min(2, wrapped.size()); i++) {
            g.text(this.font, wrapped.get(i), px + 8, y + i * 9, 0xFF94A3B8, false);
        }
    }

    private void renderCorruptionStageTooltip(GuiGraphicsExtractor g, int mx, int my) {
        int px = this.leftPos + 150;
        int py = this.topPos + 28;
        if (mx >= px + 6 && mx <= px + 186 && my >= py + 115 && my <= py + 174) {
            int stIdx = Math.clamp(ClientCorruptionData.stage, 0, 6);
            List<net.minecraft.util.FormattedCharSequence> lines = new ArrayList<>();
            for (int s = 1; s <= 6; s++) {
                String nm = Component.translatable("hud.wereworld.corruption_stage.name." + s).getString();
                String ds = Component.translatable("hud.wereworld.corruption_stage.desc." + s).getString();
                String prefix = (s == stIdx ? "§d▶ " : "§7") + "E" + s + " (" + nm + "): §f" + ds;
                lines.addAll(this.font.split(Component.literal(prefix), 220));
            }
            g.setTooltipForNextFrame(this.font, lines, mx, my);
        }
    }

    private void renderActiveSetsSection(GuiGraphicsExtractor g, Player player, int px, int y, int step) {
        g.text(this.font, Component.literal("— Sets Equipados —"), px + 8, y, 0xFF22D3EE, true);
        y += 15;
        boolean any = false;

        if (ClientRpgStatsData.ironSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.ironSetPieces;
            int pct = n >= 6 ? 70 : (n >= 4 ? 45 : 20);
            g.text(this.font, String.format(Locale.ROOT, "Hierro %d/6: Golpe Blindado", n), px + 8, y, 0xFFE2E8F0, true);
            y += 10;
            g.text(this.font, String.format(Locale.ROOT, " +%d%% Def | Atq=0 | Daño=%.1f", pct, ClientRpgStatsData.finalDefense), px + 8, y, 0xFF94A3B8, false);
            y += 13;
        }
        if (ClientRpgStatsData.goldSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.goldSetPieces;
            g.text(this.font, String.format(Locale.ROOT, "Oro %d/6: 7 de la Suerte", n), px + 8, y, 0xFFFACC15, true);
            y += 10;
            double mitChance = com.wereworld.rpg.RpgStatsProfile.computeLuckySevenMitigationChance(n, ClientRpgStatsData.finalLuck);
            g.text(this.font, String.format(Locale.ROOT, " +%.0f%%/200%% Drops | Def %.1f%%",
                    ClientRpgStatsData.luckySevenDropBonusPct, mitChance), px + 8, y, 0xFFFDE047, false);
            y += 13;
        }
        if (ClientRpgStatsData.diamondSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.diamondSetPieces;
            g.text(this.font, String.format(Locale.ROOT, "Diamante %d/6: Dureza", n), px + 8, y, 0xFF38BDF8, true);
            y += 10;
            g.text(this.font, String.format(Locale.ROOT, " Perf %.0f%% | Rango +%.1fm", ClientRpgStatsData.finalPiercing, ClientRpgStatsData.diamondBonusRange), px + 8, y, 0xFF7DD3FC, false);
            y += 13;
        }
        if (ClientRpgStatsData.netheriteSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.netheriteSetPieces;
            double dmg30 = (player != null ? player.getMaxHealth() : ClientRpgStatsData.finalMaxHealth) * 0.30;
            g.text(this.font, String.format(Locale.ROOT, "Netherite %d/6: Vitalidad", n), px + 8, y, 0xFFF87171, true);
            y += 10;
            g.text(this.font, String.format(Locale.ROOT, " Base=%.1f (30%%HP) | Ignora Def", dmg30), px + 8, y, 0xFFFCA5A5, false);
            y += 13;
        }
        if (ClientRpgStatsData.wolfiteSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.wolfiteSetPieces;
            String absState = ClientRpgStatsData.finalCritDamage > 400.0 ? "Abs 5% ON" : "Abs >400%DC";
            g.text(this.font, String.format(Locale.ROOT, "Wolfita %d/6: Desatada", n), px + 8, y, 0xFFFB7185, true);
            y += 10;
            g.text(this.font, String.format(Locale.ROOT, " Res.Crít %.0f%% | %s", ClientRpgStatsData.finalCritResistance, absState), px + 8, y, 0xFFFDA4AF, false);
            y += 13;
        }
        if (ClientRpgStatsData.trueWolfiteSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.trueWolfiteSetPieces;
            int pct = n >= 6 ? 29 : (n >= 4 ? 18 : 12);
            g.text(this.font, String.format(Locale.ROOT, "Wolfita V. %d/6: Unidad", n), px + 8, y, 0xFFC084FC, true);
            y += 10;
            g.text(this.font, String.format(Locale.ROOT, " +%d%% Todas Stats (Máx 300%%)", pct), px + 8, y, 0xFFE9D5FF, false);
            y += 13;
        }

        if (!any) {
            g.text(this.font, Component.literal("Sin Set Activo (2/4/6)"), px + 8, y, 0xFF94A3B8, false);
            y += step;
            g.text(this.font, String.format(Locale.ROOT, "Fe:%d Au:%d Dia:%d Neth:%d",
                    ClientRpgStatsData.ironSetPieces, ClientRpgStatsData.goldSetPieces,
                    ClientRpgStatsData.diamondSetPieces, ClientRpgStatsData.netheriteSetPieces), px + 8, y, 0xFF64748B, false);
            y += step;
            g.text(this.font, String.format(Locale.ROOT, "Wolf:%d WolfV:%d",
                    ClientRpgStatsData.wolfiteSetPieces, ClientRpgStatsData.trueWolfiteSetPieces), px + 8, y, 0xFF64748B, false);
        }
    }

    private void renderRpgMenuArea(GuiGraphicsExtractor g, int px, int py, Player player, double mx, double my) {
        UiShapes.fillChamferedPanel(g, px, py, 192, 178, 5.0F, 0xEE110D16, 0xF6060508, GothicUiHelper.LYCAN_BLOOD_ACCENT);
        g.text(this.font, Component.literal("☾ Centro RPG WereWorld"), px + 8, py + 6, 0xFFF59E0B, true);

        g.text(this.font, Component.literal("▸ Personaje y Combate"), px + 8, py + 21, 0xFFEF4444, true);
        drawMenuCard(g, px + 8, py + 32, 86, 17, Component.translatable("gui.wereworld.skills_button"), 0xFFB91C1C, mx, my);
        drawMenuCard(g, px + 98, py + 32, 86, 17, Component.translatable("gui.wereworld.gear_button"), 0xFFA39E9B, mx, my);
        drawMenuCard(g, px + 8, py + 52, 86, 17, Component.translatable("gui.wereworld.nutrition_button"), 0xFFD97706, mx, my);
        drawMenuCard(g, px + 98, py + 52, 86, 17, Component.translatable("gui.wereworld.vision_button"), 0xFFDC2626, mx, my);

        g.text(this.font, Component.literal("▸ Mundo y Progreso"), px + 8, py + 75, 0xFFD97706, true);
        drawMenuCard(g, px + 8, py + 86, 86, 17, Component.translatable("gui.wereworld.codex_button"), 0xFFD97706, mx, my);
        drawMenuCard(g, px + 98, py + 86, 86, 17, Component.translatable("gui.wereworld.journal_button"), 0xFF65A30D, mx, my);
        drawMenuCard(g, px + 8, py + 106, 86, 17, Component.translatable("gui.wereworld.achievements_button"), 0xFFF59E0B, mx, my);
        drawMenuCard(g, px + 98, py + 106, 86, 17, Component.translatable("gui.wereworld.difficulty_button"), 0xFF9333EA, mx, my);

        g.text(this.font, Component.literal("▸ Sistema e Interfaz"), px + 8, py + 129, 0xFFA39E9B, true);
        drawMenuCard(g, px + 8, py + 140, 86, 17, Component.literal("Editor HUD"), 0xFFA39E9B, mx, my);
        if (player != null && player.isCreative()) {
            drawMenuCard(g, px + 98, py + 140, 86, 17, Component.translatable("gui.wereworld.creative_stats_button"), 0xFFF59E0B, mx, my);
        } else {
            drawMenuCard(g, px + 98, py + 140, 86, 17, Component.translatable("gui.wereworld.faction_button"), 0xFFD97706, mx, my);
        }
        drawMenuCard(g, px + 8, py + 159, 176, 15, Component.literal("🐺 Licantropía y Progresión"), 0xFFB91C1C, mx, my);
    }

    private void drawMenuCard(GuiGraphicsExtractor g, int x, int y, int w, int h,
                              Component label, int accent, double mx, double my) {
        boolean hover = inBox(mx, my, x, y, w, h);
        GothicUiHelper.drawGothicBadge(g, x, y, w, h, hover ? 0xFFF5ECE6 : accent, hover ? 255 : 230);
        if (hover) {
            g.fill(x + 3, y + 1, x + w - 1, y + h - 1, 0x26B91C1C);
        }
        int lw = this.font.width(label);
        int maxW = Math.max(8, w - 8);
        if (lw > maxW) {
            float sc = (float) maxW / (float) lw;
            g.pose().pushMatrix();
            g.pose().translate(x + 5.0F, y + 4.5F + (1.0F - sc) * 4.0F);
            g.pose().scale(sc, sc);
            g.text(this.font, label, 0, 0, hover ? 0xFFFFFFFF : 0xFFE7DFD8, true);
            g.pose().popMatrix();
        } else {
            g.text(this.font, label, x + 3 + (w - 4 - lw) / 2, y + 5, hover ? 0xFFFFFFFF : 0xFFE7DFD8, true);
        }
    }

    private static void drawVectorSlot(GuiGraphicsExtractor g, int x, int y, int borderAccent) {
        UiShapes.fillChamferedPanel(g, x, y, 18, 18, 2.0F, 0xFF0A070D, 0xFF141019, borderAccent);
    }

    private static String formatStatBonus(double total, double flat, double pct, boolean isPercent) {
        String totalStr = isPercent
                ? String.format(Locale.ROOT, "%.1f%%", total)
                : String.format(Locale.ROOT, "%.1f", total);
        String flatStr = Math.abs(flat - Math.rint(flat)) < 0.05
                ? String.format(Locale.ROOT, "+%.0f", flat)
                : String.format(Locale.ROOT, "+%.1f", flat);
        return String.format(Locale.ROOT, "%s §7(%s|+%.0f%%)", totalStr, flatStr, pct);
    }

    private void drawStatRow(GuiGraphicsExtractor g, int px, int panelW, int y, Component label, String value, int valColor) {
        g.text(this.font, label, px + 8, y, 0xFFD0D7DE, false);
        int vw = this.font.width(value);
        g.text(this.font, value, px + panelW - 8 - vw, y, valColor, true);
    }

    private void drawSkillLine(GuiGraphicsExtractor g, int px, int panelW, int y, Component name, boolean owned, int cdTicks) {
        g.text(this.font, name, px + 8, y, owned ? 0xFFA5D6A7 : 0xFF6E7681, false);
        String status;
        int col;
        if (!owned) {
            status = "---";
            col = 0xFF6E7681;
        } else if (cdTicks > 0) {
            int sec = cdTicks / 20;
            status = String.format(Locale.ROOT, "%02d:%02d", sec / 60, sec % 60);
            col = 0xFFFFAB40;
        } else {
            status = "OK";
            col = 0xFF66FF66;
        }
        int sw = this.font.width(status);
        g.text(this.font, status, px + panelW - 8 - sw, y, col, true);
    }
}
