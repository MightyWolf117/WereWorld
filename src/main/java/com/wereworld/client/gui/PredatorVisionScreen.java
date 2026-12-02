package com.wereworld.client.gui;

import com.wereworld.Config;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Menú de ajustes de Visión de Depredador en forma licántropa:
 * - Distancia de detección (10 - 300 bloques)
 * - Filtro de tipo de mobs (Todos, Hostiles, Pasivos, Neutrales)
 * - Cantidad máxima simultánea (1 - 500 o Sin Límites)
 */
public class PredatorVisionScreen extends Screen {

    private final Screen parent;
    private double radius;
    private Config.PredatorFilterMode filterMode;
    private int maxCount; // 0 = sin límites, 1..500 = límite numérico

    private Button filterButton;

    public PredatorVisionScreen(Screen parent) {
        super(Component.translatable("gui.wereworld.predator_vision.title"));
        this.parent = parent;
        this.radius = Config.HUNTER_SENSE_RADIUS.get();
        this.filterMode = Config.HUNTER_SENSE_FILTER.get();
        this.maxCount = Config.HUNTER_SENSE_MAX_COUNT.get();
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int cy = this.height / 2;
        int w = 220;

        // 1. Slider de distancia (10 .. 300)
        double radiusNorm = Math.clamp((radius - 10.0) / 290.0, 0.0, 1.0);
        this.addRenderableWidget(new AbstractSliderButton(cx - w / 2, cy - 44, w, 20, Component.empty(), radiusNorm) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                this.setMessage(Component.translatable("gui.wereworld.predator_vision.radius", (int) Math.round(radius)));
            }

            @Override
            protected void applyValue() {
                radius = Math.round(10.0 + this.value * 290.0);
            }
        });

        // 2. Botón de filtro de mobs
        this.filterButton = Button.builder(getFilterLabel(), b -> {
                    Config.PredatorFilterMode[] vals = Config.PredatorFilterMode.values();
                    filterMode = vals[(filterMode.ordinal() + 1) % vals.length];
                    b.setMessage(getFilterLabel());
                })
                .bounds(cx - w / 2, cy - 16, w, 20)
                .build();
        this.addRenderableWidget(this.filterButton);

        // 3. Slider de cantidad máxima (1 .. 500, extremo derecho = Sin Límites [0])
        double countNorm = maxCount <= 0 ? 1.0 : Math.clamp((maxCount - 1) / 500.0, 0.0, 1.0);
        this.addRenderableWidget(new AbstractSliderButton(cx - w / 2, cy + 12, w, 20, Component.empty(), countNorm) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                if (maxCount <= 0) {
                    this.setMessage(Component.translatable("gui.wereworld.predator_vision.max_unlimited"));
                } else {
                    this.setMessage(Component.translatable("gui.wereworld.predator_vision.max_count", maxCount));
                }
            }

            @Override
            protected void applyValue() {
                int raw = (int) Math.round(1 + this.value * 500.0);
                maxCount = raw > 500 ? 0 : Math.max(1, raw);
            }
        });

        // 4. Botón Guardar y Volver
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.save_close"), b -> {
                    applyAndSave();
                    if (this.minecraft != null && this.minecraft.gui != null) {
                        this.minecraft.gui.setScreen(this.parent);
                    }
                })
                .bounds(cx - 105, cy + 48, 100, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.cancel"), b -> {
                    if (this.minecraft != null && this.minecraft.gui != null) {
                        this.minecraft.gui.setScreen(this.parent);
                    }
                })
                .bounds(cx + 5, cy + 48, 100, 20)
                .build());
    }

    private Component getFilterLabel() {
        return Component.translatable("gui.wereworld.predator_vision.filter",
                Component.translatable("gui.wereworld.predator_vision.filter." + filterMode.name().toLowerCase()));
    }

    private void applyAndSave() {
        Config.HUNTER_SENSE_RADIUS.set(radius);
        Config.HUNTER_SENSE_FILTER.set(filterMode);
        Config.HUNTER_SENSE_MAX_COUNT.set(maxCount);
        Config.SPEC.save();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 250;
        int panelH = 156;
        int px = cx - panelW / 2;
        int py = cy - 76;

        g.fill(px, py, px + panelW, py + panelH, 0xE810131A);
        g.fill(px - 1, py - 1, px + panelW + 1, py, 0xFFCC2222);
        g.fill(px - 1, py + panelH, px + panelW + 1, py + panelH + 1, 0xFFCC2222);
        g.fill(px - 1, py, px, py + panelH, 0xFFCC2222);
        g.fill(px + panelW, py, px + panelW + 1, py + panelH, 0xFFCC2222);

        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(this.font, this.title, cx, py + 10, 0xFFFFD54F);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
