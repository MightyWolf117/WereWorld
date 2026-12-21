package com.wereworld.client.gui;

import com.unlimited.client.handler.HudLayoutHandler;
import com.unlimited.client.ui.HudLayoutEditorScreen;
import com.unlimited.client.ui.UiRect;
import com.wereworld.Config;
import com.wereworld.WereWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Locale;

/**
 * Panel de configuración del HUD RPG sobre UnlimitedScreen:
 * - Botón directo al Editor Visual Interactivos de Unlimited ({@link HudLayoutEditorScreen}) para arrastrar y escalar todos los módulos (incluida la Brújula RPG).
 * - Selectores de colores de barras, las 3 Stats fijadas en el HUD y visibilidad rápida.
 */
public class HudLayoutScreen extends WereWorldScreen {

    private final Screen modConfigScreen;

    private static final int[] HP_PRESETS = {0xDC2626, 0xB91C1C, 0x991B1B, 0xEF4444, 0xD97706, 0x7E22CE};
    private static final int[] DEF_PRESETS = {0xA39E9B, 0xCBD5E1, 0x78716C, 0x64748B, 0x38BDF9};
    private static final int[] FOOD_PRESETS = {0xD97706, 0xB45309, 0xF59E0B, 0xEA580C, 0x65A30D};

    private Button scaleLabelBtn;
    private Button toggleVitalBtn;
    private Button toggleCombatBtn;
    private Button toggleDurabBtn;
    private Button toggleProgBtn;
    private Button toggleHunterBtn;
    private Button togglePinnedBtn;
    private Button pinStat1Btn;
    private Button pinStat2Btn;
    private Button pinStat3Btn;
    private Button colorHpBtn;
    private Button colorDefBtn;
    private Button colorFoodBtn;

    public HudLayoutScreen(Screen parent) {
        this(parent, null);
    }

    public HudLayoutScreen(Screen parent, Screen modConfigScreen) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_layout"),
                Component.translatable("gui.wereworld.hud_layout.title"), parent);
        this.modConfigScreen = modConfigScreen;
    }

    @Override
    public void onWindowInit() {
        int panelW = 396;
        int panelH = 148;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_layout_panel"),
                UiRect.of(px, py, panelW, panelH), null, GothicUiHelper.LYCAN_BLOOD_ACCENT, 7.0F));
    }

    @Override
    protected void init() {
        super.init();
        int barW = 380;
        int bx = (this.width - barW) / 2;
        int py = (this.height - 148) / 2;
        int by = py + 22;

        // Fila 0: Acceso directo al Editor Interactivo de Posición y Escala de Unlimited
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.wereworld.hud_layout.open_unlimited_editor"),
                        b -> {
                            Config.SPEC.save();
                            Minecraft.getInstance().gui.setScreen(new HudLayoutEditorScreen(this));
                        })
                .bounds(bx, by, barW, 20)
                .build());

        by += 24;
        // Fila 1: 3 Stats fijadas en el HUD
        this.pinStat1Btn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.PINNED_STAT_1.set(nextStatKey(Config.PINNED_STAT_1.get()));
            refreshButtons();
        }).bounds(bx, by, 92, 18).build());
        this.pinStat2Btn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.PINNED_STAT_2.set(nextStatKey(Config.PINNED_STAT_2.get()));
            refreshButtons();
        }).bounds(bx + 96, by, 92, 18).build());
        this.pinStat3Btn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.PINNED_STAT_3.set(nextStatKey(Config.PINNED_STAT_3.get()));
            refreshButtons();
        }).bounds(bx + 192, by, 92, 18).build());
        this.togglePinnedBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.HUD_SHOW_PINNED_STATS.set(!Config.HUD_SHOW_PINNED_STATS.get());
            refreshButtons();
        }).bounds(bx + 288, by, 92, 18).build());

        by += 22;
        // Fila 2: Colores de barras configurables
        this.colorHpBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.HUD_COLOR_HP.set(nextPreset(Config.HUD_COLOR_HP.get(), HP_PRESETS));
            refreshButtons();
        }).bounds(bx, by, 122, 18).build());
        this.colorDefBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.HUD_COLOR_DEFENSE.set(nextPreset(Config.HUD_COLOR_DEFENSE.get(), DEF_PRESETS));
            refreshButtons();
        }).bounds(bx + 129, by, 122, 18).build());
        this.colorFoodBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.HUD_COLOR_HUNGER.set(nextPreset(Config.HUD_COLOR_HUNGER.get(), FOOD_PRESETS));
            refreshButtons();
        }).bounds(bx + 258, by, 122, 18).build());

        by += 22;
        // Fila 3: Toggles de visibilidad
        this.toggleVitalBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.VITAL_HUD_ENABLED.set(!Config.VITAL_HUD_ENABLED.get());
            refreshButtons();
        }).bounds(bx, by, 72, 18).build());
        this.toggleProgBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.HUD_SHOW_PROGRESSION.set(!Config.HUD_SHOW_PROGRESSION.get());
            refreshButtons();
        }).bounds(bx + 77, by, 72, 18).build());
        this.toggleCombatBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.HUD_SHOW_COMBAT.set(!Config.HUD_SHOW_COMBAT.get());
            refreshButtons();
        }).bounds(bx + 154, by, 72, 18).build());
        this.toggleDurabBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            Config.HUD_SHOW_DURABILITY.set(!Config.HUD_SHOW_DURABILITY.get());
            refreshButtons();
        }).bounds(bx + 231, by, 72, 18).build());
        this.toggleHunterBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            boolean off = "OFF".equalsIgnoreCase(Config.HUNTER_BANNER_MODE.get());
            Config.HUNTER_BANNER_MODE.set(off ? "AUTO" : "OFF");
            refreshButtons();
        }).bounds(bx + 308, by, 72, 18).build());

        by += 22;
        // Fila 4: Escala global Unlimited, Config Mod, Restablecer y Guardar
        this.addRenderableWidget(Button.builder(Component.literal("-"), b -> changeScale(-0.05))
                .bounds(bx, by, 20, 18).build());
        this.scaleLabelBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            HudLayoutHandler.setGlobalHudScale(1.0F);
            Config.HUD_SCALE.set(1.0);
            HudLayoutHandler.save();
            refreshButtons();
        }).bounds(bx + 22, by, 44, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("+"), b -> changeScale(0.05))
                .bounds(bx + 68, by, 20, 18).build());

        if (modConfigScreen != null) {
            this.addRenderableWidget(Button.builder(Component.literal("Config Mod"), b -> {
                Config.SPEC.save();
                Minecraft.getInstance().gui.setScreen(modConfigScreen);
            }).bounds(bx + 96, by, 88, 18).build());
        }

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.hud_layout.reset"), b -> resetDefaults())
                .bounds(bx + 190, by, 92, 18).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.hud_layout.save"), b -> {
            Config.SPEC.save();
            HudLayoutHandler.save();
            this.onClose();
        }).bounds(bx + 288, by, 92, 18).build());

        refreshButtons();
    }

    private static String nextStatKey(String current) {
        String[] keys = RpgPlayerHudOverlay.SELECTABLE_STATS;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(current)) {
                return keys[(i + 1) % keys.length];
            }
        }
        return keys[0];
    }

    private static int nextPreset(int current, int[] presets) {
        for (int i = 0; i < presets.length; i++) {
            if (presets[i] == current) {
                return presets[(i + 1) % presets.length];
            }
        }
        return presets[0];
    }

    private void changeScale(double delta) {
        float next = Math.clamp(Math.round((HudLayoutHandler.getGlobalHudScale() + delta) * 20.0F) / 20.0F, 0.50F, 1.75F);
        HudLayoutHandler.setGlobalHudScale(next);
        Config.HUD_SCALE.set((double) next);
        HudLayoutHandler.save();
        refreshButtons();
    }

    private String formatScale() {
        return String.format(Locale.ROOT, "%.0f%%", HudLayoutHandler.getGlobalHudScale() * 100.0F);
    }

    private void resetDefaults() {
        HudLayoutHandler.resetAll();
        Config.VITAL_HUD_ENABLED.set(true);
        Config.HUD_SCALE.set(1.0);
        Config.HUD_SHOW_PROGRESSION.set(true);
        Config.HUD_SHOW_COMBAT.set(true);
        Config.HUD_SHOW_DURABILITY.set(true);
        Config.HUD_COLOR_HP.set(0xEF4444);
        Config.HUD_COLOR_DEFENSE.set(0x38BDF8);
        Config.HUD_COLOR_HUNGER.set(0xF59E0B);
        Config.HUNTER_BANNER_MODE.set("AUTO");
        Config.HUD_SHOW_PINNED_STATS.set(true);
        Config.PINNED_STAT_1.set("attack");
        Config.PINNED_STAT_2.set("defense");
        Config.PINNED_STAT_3.set("crit_damage");
        refreshButtons();
    }

    private void refreshButtons() {
        this.scaleLabelBtn.setMessage(Component.literal(formatScale()));
        this.toggleVitalBtn.setMessage(Component.literal("HUD: " + (Config.VITAL_HUD_ENABLED.get() ? "§aON" : "§cOFF")));
        this.toggleProgBtn.setMessage(Component.literal("Nivel: " + (Config.HUD_SHOW_PROGRESSION.get() ? "§aON" : "§cOFF")));
        this.toggleCombatBtn.setMessage(Component.literal("Combate: " + (Config.HUD_SHOW_COMBAT.get() ? "§aON" : "§cOFF")));
        this.toggleDurabBtn.setMessage(Component.literal("Equipo: " + (Config.HUD_SHOW_DURABILITY.get() ? "§aON" : "§cOFF")));
        this.toggleHunterBtn.setMessage(Component.literal("Olfato: " + ("OFF".equalsIgnoreCase(Config.HUNTER_BANNER_MODE.get()) ? "§cOFF" : "§aON")));
        this.togglePinnedBtn.setMessage(Component.literal("3 Stats: " + (Config.HUD_SHOW_PINNED_STATS.get() ? "§aON" : "§cOFF")));
        this.pinStat1Btn.setMessage(Component.literal("1: " + RpgPlayerHudOverlay.getStatShortLabel(Config.PINNED_STAT_1.get())));
        this.pinStat2Btn.setMessage(Component.literal("2: " + RpgPlayerHudOverlay.getStatShortLabel(Config.PINNED_STAT_2.get())));
        this.pinStat3Btn.setMessage(Component.literal("3: " + RpgPlayerHudOverlay.getStatShortLabel(Config.PINNED_STAT_3.get())));
        this.colorHpBtn.setMessage(Component.literal("Color Vida").withColor(Config.HUD_COLOR_HP.get()));
        this.colorDefBtn.setMessage(Component.literal("Color Def").withColor(Config.HUD_COLOR_DEFENSE.get()));
        this.colorFoodBtn.setMessage(Component.literal("Color Hambre").withColor(Config.HUD_COLOR_HUNGER.get()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int py = (this.height - 148) / 2;
        g.centeredText(this.font, this.title, this.width / 2, py + 8, 0xFF7DD3FC);
    }

    @Override
    public void onClose() {
        Config.SPEC.save();
        HudLayoutHandler.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
