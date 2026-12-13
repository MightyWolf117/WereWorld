package com.wereworld.client.gui;

import com.wereworld.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Editor visual In-Game del HUD RPG:
 * - Accesible desde Pausa -> Mods -> WereWorld -> Config o el botón HUD del inventario.
 * - Permite arrastrar directamente con el mouse los módulos (Vitales, Combate, Durabilidad) en pantalla.
 */
public class HudLayoutScreen extends Screen {

    private final Screen parent;
    private final Screen modConfigScreen;
    private int selectedModule = 0; // 0 = Vitales, 1 = Combate, 2 = Durabilidad, 3 = Olfato Feral
    private boolean dragging = false;
    private int dragStartMouseX = 0;
    private int dragStartMouseY = 0;
    private int dragStartOffX = 0;
    private int dragStartOffY = 0;

    private static final int[] HP_PRESETS = {0xEF4444, 0xE11D48, 0x22C55E, 0xF59E0B, 0xA855F7, 0x06B6D4};
    private static final int[] DEF_PRESETS = {0x38BDF8, 0x3B82F6, 0xCBD5E1, 0x14B8A6, 0x6366F1};
    private static final int[] FOOD_PRESETS = {0xF59E0B, 0xF97316, 0x84CC16, 0xFB7185, 0xEAB308};

    private Button scaleLabelBtn;
    private Button toggleVitalBtn;
    private Button toggleCombatBtn;
    private Button toggleDurabBtn;
    private Button toggleProgBtn;
    private Button toggleHunterBtn;
    private Button colorHpBtn;
    private Button colorDefBtn;
    private Button colorFoodBtn;

    public HudLayoutScreen(Screen parent) {
        this(parent, null);
    }

    public HudLayoutScreen(Screen parent, Screen modConfigScreen) {
        super(Component.translatable("gui.wereworld.hud_layout.title"));
        this.parent = parent;
        this.modConfigScreen = modConfigScreen;
    }

    @Override
    protected void init() {
        int barW = 380;
        int bx = (this.width - barW) / 2;
        int by = this.height - 74;

        // Fila 0: Colores de barras configurables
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
        // Fila 1 de controles en la parte inferior para dejar libre la pantalla al arrastrar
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

        // Fila 2: Escala, Opciones del Mod, Restablecer, Guardar
        int row2Y = by + 22;
        this.addRenderableWidget(Button.builder(Component.literal("-"), b -> changeScale(-0.05))
                .bounds(bx, row2Y, 20, 18).build());
        this.scaleLabelBtn = this.addRenderableWidget(Button.builder(Component.literal(formatScale()), b -> {
            Config.HUD_SCALE.set(1.0);
            refreshButtons();
        }).bounds(bx + 22, row2Y, 44, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("+"), b -> changeScale(0.05))
                .bounds(bx + 68, row2Y, 20, 18).build());

        if (modConfigScreen != null) {
            this.addRenderableWidget(Button.builder(Component.literal("Config Mod"), b -> {
                Config.SPEC.save();
                Minecraft.getInstance().gui.setScreen(modConfigScreen);
            }).bounds(bx + 96, row2Y, 88, 18).build());
        }

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.hud_layout.reset"), b -> resetDefaults())
                .bounds(bx + 190, row2Y, 92, 18).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.hud_layout.save"), b -> {
            Config.SPEC.save();
            this.onClose();
        }).bounds(bx + 288, row2Y, 92, 18).build());

        refreshButtons();
    }

    private int[] getModuleBounds(int modIdx, int sW, int sH) {
        return switch (modIdx) {
            case 0 -> RpgPlayerHudOverlay.getVitalFrameBounds(sW, sH);
            case 1 -> RpgPlayerHudOverlay.getCombatFrameBounds(sW, sH);
            case 2 -> RpgPlayerHudOverlay.getDurabilityFrameBounds(sW, sH);
            default -> {
                int[] vb = RpgPlayerHudOverlay.getVitalFrameBounds(sW, sH);
                yield LycanthropeHudOverlay.getHunterBannerBounds(sW, vb[0], vb[1], vb[2], vb[3]);
            }
        };
    }

    private void setCustomOrigin(int modIdx, int x, int y) {
        int cx = Math.clamp(x, 0, 2000);
        int cy = Math.clamp(y, 0, 2000);
        switch (modIdx) {
            case 0 -> {
                Config.VITAL_HUD_ANCHOR.set("CUSTOM");
                Config.VITAL_HUD_OFFSET_X.set(cx);
                Config.VITAL_HUD_OFFSET_Y.set(cy);
            }
            case 1 -> {
                Config.COMBAT_HUD_ANCHOR.set("CUSTOM");
                Config.COMBAT_HUD_OFFSET_X.set(cx);
                Config.COMBAT_HUD_OFFSET_Y.set(cy);
            }
            case 2 -> {
                Config.DURABILITY_HUD_ANCHOR.set("CUSTOM");
                Config.DURABILITY_HUD_OFFSET_X.set(cx);
                Config.DURABILITY_HUD_OFFSET_Y.set(cy);
            }
            case 3 -> {
                Config.HUNTER_BANNER_MODE.set("CUSTOM");
                Config.HUNTER_BANNER_X.set(cx);
                Config.HUNTER_BANNER_Y.set(cy);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() == 0 || event.button() == 1) {
            float scale = (float) Math.clamp(Config.HUD_SCALE.get(), 0.65, 1.50);
            int sW = Math.max(1, Math.round(this.width / scale));
            int sH = Math.max(1, Math.round(this.height / scale));
            int mx = Math.round((float) event.x() / scale);
            int my = Math.round((float) event.y() / scale);

            for (int i = 0; i < 4; i++) {
                int[] b = getModuleBounds(i, sW, sH);
                if (mx >= b[0] && mx <= b[0] + b[2] && my >= b[1] && my <= b[1] + b[3]) {
                    selectedModule = i;
                    dragging = true;
                    dragStartMouseX = mx;
                    dragStartMouseY = my;
                    dragStartOffX = b[0];
                    dragStartOffY = b[1];
                    setCustomOrigin(i, b[0], b[1]);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging) {
            float scale = (float) Math.clamp(Config.HUD_SCALE.get(), 0.65, 1.50);
            int mx = Math.round((float) event.x() / scale);
            int my = Math.round((float) event.y() / scale);
            int newX = dragStartOffX + (mx - dragStartMouseX);
            int newY = dragStartOffY + (my - dragStartMouseY);
            setCustomOrigin(selectedModule, newX, newY);
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(event);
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
        double next = Math.clamp(Math.round((Config.HUD_SCALE.get() + delta) * 20.0) / 20.0, 0.65, 1.50);
        Config.HUD_SCALE.set(next);
        refreshButtons();
    }

    private String formatScale() {
        return String.format(Locale.ROOT, "%.2fx", Config.HUD_SCALE.get());
    }

    private void resetDefaults() {
        Config.VITAL_HUD_ENABLED.set(true);
        Config.VITAL_HUD_ANCHOR.set("TOP_LEFT");
        Config.VITAL_HUD_OFFSET_X.set(0);
        Config.VITAL_HUD_OFFSET_Y.set(0);
        Config.COMBAT_HUD_ANCHOR.set("BOTTOM_CENTER");
        Config.COMBAT_HUD_OFFSET_X.set(0);
        Config.COMBAT_HUD_OFFSET_Y.set(0);
        Config.DURABILITY_HUD_ANCHOR.set("BOTTOM_LEFT");
        Config.DURABILITY_HUD_OFFSET_X.set(0);
        Config.DURABILITY_HUD_OFFSET_Y.set(0);
        Config.HUD_SCALE.set(1.0);
        Config.HUD_SHOW_PROGRESSION.set(true);
        Config.HUD_SHOW_COMBAT.set(true);
        Config.HUD_SHOW_DURABILITY.set(true);
        Config.HUD_COLOR_HP.set(0xEF4444);
        Config.HUD_COLOR_DEFENSE.set(0x38BDF8);
        Config.HUD_COLOR_HUNGER.set(0xF59E0B);
        Config.HUNTER_BANNER_MODE.set("AUTO");
        Config.HUNTER_BANNER_X.set(0);
        Config.HUNTER_BANNER_Y.set(4);
        refreshButtons();
    }

    private void refreshButtons() {
        this.scaleLabelBtn.setMessage(Component.literal(formatScale()));
        this.toggleVitalBtn.setMessage(Component.literal("HUD: " + (Config.VITAL_HUD_ENABLED.get() ? "§aON" : "§cOFF")));
        this.toggleProgBtn.setMessage(Component.literal("Nivel: " + (Config.HUD_SHOW_PROGRESSION.get() ? "§aON" : "§cOFF")));
        this.toggleCombatBtn.setMessage(Component.literal("Combate: " + (Config.HUD_SHOW_COMBAT.get() ? "§aON" : "§cOFF")));
        this.toggleDurabBtn.setMessage(Component.literal("Equipo: " + (Config.HUD_SHOW_DURABILITY.get() ? "§aON" : "§cOFF")));
        this.toggleHunterBtn.setMessage(Component.literal("Olfato: " + ("OFF".equalsIgnoreCase(Config.HUNTER_BANNER_MODE.get()) ? "§cOFF" : "§aON")));
        this.colorHpBtn.setMessage(Component.literal("Color Vida").withColor(Config.HUD_COLOR_HP.get()));
        this.colorDefBtn.setMessage(Component.literal("Color Def").withColor(Config.HUD_COLOR_DEFENSE.get()));
        this.colorFoodBtn.setMessage(Component.literal("Color Hambre").withColor(Config.HUD_COLOR_HUNGER.get()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0x55050810);
        g.centeredText(this.font, Component.literal("§bArrastra cualquier módulo del HUD con el mouse para moverlo"), this.width / 2, 10, 0xFFE2E8F0);

        float scale = (float) Math.clamp(Config.HUD_SCALE.get(), 0.65, 1.50);
        int sW = Math.max(1, Math.round(this.width / scale));
        int sH = Math.max(1, Math.round(this.height / scale));

        String[] names = {"Vitales (Media Luna)", "Combate / Buffs", "Durabilidad Equipo", "Olfato Feral"};
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        for (int i = 0; i < 4; i++) {
            int[] b = getModuleBounds(i, sW, sH);
            boolean sel = (i == selectedModule);
            int border = sel ? 0xFF38BDF8 : 0xFF64748B;
            int bg = sel ? 0x550EA5E9 : 0x441E293B;
            g.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], bg);
            g.fill(b[0], b[1], b[0] + b[2], b[1] + 1, border);
            g.fill(b[0], b[1] + b[3] - 1, b[0] + b[2], b[1] + b[3], border);
            g.fill(b[0], b[1], b[0] + 1, b[1] + b[3], border);
            g.fill(b[0] + b[2] - 1, b[1], b[0] + b[2], b[1] + b[3], border);
            g.text(this.font, names[i], b[0] + 4, b[1] + 4, sel ? 0xFF7DD3FC : 0xFFCBD5E1, true);
        }
        g.pose().popMatrix();

        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        Config.SPEC.save();
        Minecraft.getInstance().gui.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
