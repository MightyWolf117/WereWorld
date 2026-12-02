package com.wereworld.client.gui;

import com.wereworld.difficulty.WorldDifficultyData;
import com.wereworld.network.UpdateWorldDifficultyPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.Locale;

/**
 * Menú de Dificultad Modular por mundo:
 * Ajusta independientemente Vida (hasta 9999 HP), Ataque, Perforación de Mobs,
 * Multiplicador de Drops y Frecuencia de Spawns.
 */
public class WorldDifficultyScreen extends Screen {

    private final Screen parent;

    private boolean customEnabled;
    private double hpMultiplier;
    private double attackMultiplier;
    private double mobPiercingPercent;
    private double dropMultiplier;
    private double spawnMultiplier;

    public WorldDifficultyScreen(Screen parent) {
        super(Component.translatable("gui.wereworld.difficulty.title"));
        this.parent = parent;
        this.customEnabled = WorldDifficultyData.clientCustomEnabled;
        this.hpMultiplier = WorldDifficultyData.clientHpMultiplier;
        this.attackMultiplier = WorldDifficultyData.clientAttackMultiplier;
        this.mobPiercingPercent = WorldDifficultyData.clientMobPiercingPercent;
        this.dropMultiplier = WorldDifficultyData.clientDropMultiplier;
        this.spawnMultiplier = WorldDifficultyData.clientSpawnMultiplier;
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        int cy = this.height / 2;
        int w = 236;
        int x = cx - w / 2;
        int y = cy - 82;

        // Toggle Modo Modular
        this.addRenderableWidget(Button.builder(getToggleLabel(), b -> {
                    customEnabled = !customEnabled;
                    b.setMessage(getToggleLabel());
                })
                .bounds(x, y, w, 20)
                .build());
        y += 24;

        // 1. Multiplicador de Vida (0.1 .. 500.0, curva logarítmica para control fino en 0.1..10 y llegar hasta 500x)
        double hpNorm = Math.clamp(Math.log10(hpMultiplier / 0.1) / Math.log10(5000.0), 0.0, 1.0);
        this.addRenderableWidget(new AbstractSliderButton(x, y, w, 20, Component.empty(), hpNorm) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                this.setMessage(Component.translatable("gui.wereworld.difficulty.hp",
                        String.format(Locale.ROOT, "x%.2f", hpMultiplier)));
            }

            @Override
            protected void applyValue() {
                hpMultiplier = Math.round(0.1 * Math.pow(5000.0, this.value) * 100.0) / 100.0;
            }
        });
        y += 23;

        // 2. Multiplicador de Ataque (0.1 .. 50.0)
        double atkNorm = Math.clamp(Math.log10(attackMultiplier / 0.1) / Math.log10(500.0), 0.0, 1.0);
        this.addRenderableWidget(new AbstractSliderButton(x, y, w, 20, Component.empty(), atkNorm) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                this.setMessage(Component.translatable("gui.wereworld.difficulty.attack",
                        String.format(Locale.ROOT, "x%.2f", attackMultiplier)));
            }

            @Override
            protected void applyValue() {
                attackMultiplier = Math.round(0.1 * Math.pow(500.0, this.value) * 100.0) / 100.0;
            }
        });
        y += 23;

        // 3. Perforación de Mobs (0% .. 100%)
        double pierceNorm = Math.clamp(mobPiercingPercent / 100.0, 0.0, 1.0);
        this.addRenderableWidget(new AbstractSliderButton(x, y, w, 20, Component.empty(), pierceNorm) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                this.setMessage(Component.translatable("gui.wereworld.difficulty.piercing",
                        String.format(Locale.ROOT, "%.0f%%", mobPiercingPercent)));
            }

            @Override
            protected void applyValue() {
                mobPiercingPercent = Math.round(this.value * 100.0);
            }
        });
        y += 23;

        // 4. Multiplicador de Drops (0.1 .. 20.0)
        double dropNorm = Math.clamp((dropMultiplier - 0.1) / 19.9, 0.0, 1.0);
        this.addRenderableWidget(new AbstractSliderButton(x, y, w, 20, Component.empty(), dropNorm) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                this.setMessage(Component.translatable("gui.wereworld.difficulty.drops",
                        String.format(Locale.ROOT, "x%.1f", dropMultiplier)));
            }

            @Override
            protected void applyValue() {
                dropMultiplier = Math.round((0.1 + this.value * 19.9) * 10.0) / 10.0;
            }
        });
        y += 23;

        // 5. Frecuencia de Spawns (0.1 .. 5.0)
        double spawnNorm = Math.clamp((spawnMultiplier - 0.1) / 4.9, 0.0, 1.0);
        this.addRenderableWidget(new AbstractSliderButton(x, y, w, 20, Component.empty(), spawnNorm) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                this.setMessage(Component.translatable("gui.wereworld.difficulty.spawns",
                        String.format(Locale.ROOT, "x%.1f", spawnMultiplier)));
            }

            @Override
            protected void applyValue() {
                spawnMultiplier = Math.round((0.1 + this.value * 4.9) * 10.0) / 10.0;
            }
        });
        y += 27;

        // Botones de acción
        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.difficulty.reset"), b -> {
                    resetToVanillaDefault();
                    this.rebuildWidgets();
                })
                .bounds(x, y, 74, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.save_close"), b -> {
                    ClientPacketDistributor.sendToServer(new UpdateWorldDifficultyPayload(
                            customEnabled,
                            hpMultiplier,
                            attackMultiplier,
                            mobPiercingPercent,
                            dropMultiplier,
                            spawnMultiplier
                    ));
                    if (this.minecraft != null && this.minecraft.gui != null) {
                        this.minecraft.gui.setScreen(this.parent);
                    }
                })
                .bounds(x + 78, y, 80, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.wereworld.cancel"), b -> {
                    if (this.minecraft != null && this.minecraft.gui != null) {
                        this.minecraft.gui.setScreen(this.parent);
                    }
                })
                .bounds(x + 162, y, 74, 20)
                .build());
    }

    private Component getToggleLabel() {
        return Component.translatable("gui.wereworld.difficulty.toggle",
                Component.translatable(customEnabled ? "gui.wereworld.on" : "gui.wereworld.off"));
    }

    private void resetToVanillaDefault() {
        Minecraft mc = Minecraft.getInstance();
        Difficulty diff = mc.level != null ? mc.level.getDifficulty() : Difficulty.NORMAL;
        this.customEnabled = false;
        this.hpMultiplier = 1.0;
        this.attackMultiplier = 1.0;
        this.dropMultiplier = 1.0;
        this.spawnMultiplier = 1.0;
        this.mobPiercingPercent = switch (diff) {
            case PEACEFUL -> 0.0;
            case EASY -> 10.0;
            case NORMAL -> 25.0;
            case HARD -> 40.0;
        };
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 264;
        int panelH = 198;
        int px = cx - panelW / 2;
        int py = cy - 104;

        g.fill(px, py, px + panelW, py + panelH, 0xE810131A);
        g.fill(px - 1, py - 1, px + panelW + 1, py, 0xFF6B4C9A);
        g.fill(px - 1, py + panelH, px + panelW + 1, py + panelH + 1, 0xFF6B4C9A);
        g.fill(px - 1, py, px, py + panelH, 0xFF6B4C9A);
        g.fill(px + panelW, py, px + panelW + 1, py + panelH, 0xFF6B4C9A);

        super.extractRenderState(g, mouseX, mouseY, partialTick);
        g.centeredText(this.font, this.title, cx, py + 8, 0xFFFFD54F);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.gui != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
