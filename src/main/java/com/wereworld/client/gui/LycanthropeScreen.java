package com.wereworld.client.gui;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.wereworld.WereWorld;
import com.wereworld.menu.LycanthropeMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class LycanthropeScreen extends AbstractContainerScreen<LycanthropeMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/lycanthrope_screen.png");

    private int currentTab = 0; // 0 = Karma, 1 = Dominación, 2 = Evolución Alfa

    private Button formToggleButton;
    private Button tabKarmaButton;
    private Button tabDominationButton;
    private Button tabEvolutionButton;

    // Tab 1: Dominación
    private Button upgradeControlButton;
    private Button upgradeWildButton;

    // Tab 2: Evolución Alfa
    private Button evolveAlphaButton;
    private Button statHpButton;
    private Button statDefButton;
    private Button statSpdButton;
    private Button statJumpButton;
    private Button statAtkButton;

    public LycanthropeScreen(LycanthropeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 240, 220);
        this.titleLabelX = 12;
        this.titleLabelY = 8;
        this.inventoryLabelY = -1000; // Ocultar etiqueta estándar de inventario
    }

    @Override
    protected void init() {
        super.init();

        int x = this.leftPos;
        int y = this.topPos;

        // 1. Botón superior para alternar forma (Humano <-> Lobo/Alfa)
        this.formToggleButton = this.addRenderableWidget(
            Button.builder(getFormButtonText(), b -> clickMenuButton(0))
                .bounds(x + 115, y + 4, 118, 17)
                .build()
        );

        // 2. Pestañas de navegación
        this.tabKarmaButton = this.addRenderableWidget(
            Button.builder(Component.literal("Karma"), b -> switchTab(0))
                .bounds(x + 6, y + 26, 72, 17)
                .build()
        );

        this.tabDominationButton = this.addRenderableWidget(
            Button.builder(Component.literal("Dominación"), b -> switchTab(1))
                .bounds(x + 81, y + 26, 78, 17)
                .build()
        );

        this.tabEvolutionButton = this.addRenderableWidget(
            Button.builder(Component.literal("Evolución"), b -> switchTab(2))
                .bounds(x + 162, y + 26, 72, 17)
                .build()
        );

        // 3. Botones de Dominación (Tab 1)
        this.upgradeControlButton = this.addRenderableWidget(
            Button.builder(Component.literal("+1 Nivel (-1 XP)"), b -> clickMenuButton(1))
                .bounds(x + 12, y + 192, 104, 18)
                .build()
        );

        this.upgradeWildButton = this.addRenderableWidget(
            Button.builder(Component.literal("+1 Nivel (-1 XP)"), b -> clickMenuButton(2))
                .bounds(x + 124, y + 192, 104, 18)
                .build()
        );

        // 4. Botones de Evolución Alfa (Tab 2)
        this.evolveAlphaButton = this.addRenderableWidget(
            Button.builder(Component.literal("¡Evolucionar a Alfa!"), b -> clickMenuButton(3))
                .bounds(x + 45, y + 185, 150, 20)
                .build()
        );

        this.statHpButton = this.addRenderableWidget(
            Button.builder(Component.literal("+"), b -> clickMenuButton(4))
                .bounds(x + 205, y + 74, 20, 16)
                .build()
        );

        this.statDefButton = this.addRenderableWidget(
            Button.builder(Component.literal("+"), b -> clickMenuButton(5))
                .bounds(x + 205, y + 96, 20, 16)
                .build()
        );

        this.statSpdButton = this.addRenderableWidget(
            Button.builder(Component.literal("+"), b -> clickMenuButton(6))
                .bounds(x + 205, y + 118, 20, 16)
                .build()
        );

        this.statJumpButton = this.addRenderableWidget(
            Button.builder(Component.literal("+"), b -> clickMenuButton(7))
                .bounds(x + 205, y + 140, 20, 16)
                .build()
        );

        this.statAtkButton = this.addRenderableWidget(
            Button.builder(Component.literal("+"), b -> clickMenuButton(8))
                .bounds(x + 205, y + 162, 20, 16)
                .build()
        );

        updateWidgetVisibility();
    }

    private void clickMenuButton(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private void switchTab(int tab) {
        this.currentTab = tab;
        updateWidgetVisibility();
    }

    private void updateWidgetVisibility() {
        this.tabKarmaButton.active = (this.currentTab != 0);
        this.tabDominationButton.active = (this.currentTab != 1);
        this.tabEvolutionButton.active = (this.currentTab != 2);

        // Visibilidad Tab 1 (Dominación)
        boolean showDom = (this.currentTab == 1);
        this.upgradeControlButton.visible = showDom;
        this.upgradeWildButton.visible = showDom;

        int playerXp = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;
        boolean canSpendXp = playerXp >= 1 || (this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative());
        this.upgradeControlButton.active = showDom && canSpendXp && this.menu.getControlLevel() < 100;
        this.upgradeWildButton.active = showDom && canSpendXp && this.menu.getWildLevel() < 100;

        // Visibilidad Tab 2 (Evolución Alfa)
        boolean showEvo = (this.currentTab == 2);
        boolean isAlpha = this.menu.isAlpha();

        this.evolveAlphaButton.visible = showEvo && !isAlpha;
        this.evolveAlphaButton.active = showEvo && !isAlpha && (this.menu.getEvolutionPoints() >= 100 || (this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative()));

        this.statHpButton.visible = showEvo && isAlpha;
        this.statDefButton.visible = showEvo && isAlpha;
        this.statSpdButton.visible = showEvo && isAlpha;
        this.statJumpButton.visible = showEvo && isAlpha;
        this.statAtkButton.visible = showEvo && isAlpha;

        if (showEvo && isAlpha) {
            this.statHpButton.active = this.menu.getAlphaStat(0) < 20;
            this.statDefButton.active = this.menu.getAlphaStat(1) < 20;
            this.statSpdButton.active = this.menu.getAlphaStat(2) < 20;
            this.statJumpButton.active = this.menu.getAlphaStat(3) < 20;
            this.statAtkButton.active = this.menu.getAlphaStat(4) < 20;
        }

        if (this.formToggleButton != null) {
            this.formToggleButton.setMessage(getFormButtonText());
        }
    }

    private Component getFormButtonText() {
        if (this.menu.isTransformed()) {
            return this.menu.isAlpha() ? Component.literal("§4Forma: ALFA") : Component.literal("§cForma: LOBO");
        } else {
            return Component.literal("§aForma: HUMANO");
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateWidgetVisibility();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Marco principal de la GUI
        extractor.blit(pipeline, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        // 2. Línea indicadora de pestaña activa
        int tabIndicatorX = switch (this.currentTab) {
            case 0 -> x + 6;
            case 1 -> x + 81;
            case 2 -> x + 162;
            default -> x + 6;
        };
        int tabWidth = (this.currentTab == 1) ? 78 : 72;
        extractor.fill(tabIndicatorX, y + 43, tabIndicatorX + tabWidth, y + 45, 0xFFCC2233);

        // 3. Renderizado de contenido según la pestaña activa
        switch (this.currentTab) {
            case 0 -> renderKarmaTab(extractor, x, y);
            case 1 -> renderDominationTab(extractor, x, y);
            case 2 -> renderEvolutionTab(extractor, x, y);
        }
    }

    private void renderKarmaTab(GuiGraphicsExtractor extractor, int x, int y) {
        int karma = this.menu.getKarma();

        // Título del Karma
        String karmaText = "Karma Actual: " + (karma > 0 ? "+" + karma : String.valueOf(karma));
        extractor.text(this.font, karmaText, x + 14, y + 54, 0xFFFFFFFF, true);

        // Estado del Karma
        if (karma > 100) {
            extractor.text(this.font, "§a§lGUARDIÁN DE LA NOCHE (POSITIVO)", x + 14, y + 66, 0xFF55FF55, true);
        } else if (karma < -100) {
            extractor.text(this.font, "§c§lBESTIA SANGUINARIA (NEGATIVO)", x + 14, y + 66, 0xFFFF5555, true);
        } else {
            extractor.text(this.font, "§e§lACECHADOR NEUTRAL (NEUTRAL)", x + 14, y + 66, 0xFFFFAA00, true);
        }

        // Barra de Karma
        int barX = x + 40;
        int barY = y + 80;
        RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
        extractor.blit(pipeline, TEXTURE, barX, barY, 0.0F, 224.0F, 160, 8, 256, 256);

        // Marcador deslizante de Karma (-200 a +200)
        int clampedKarma = Math.clamp(karma, -200, 200);
        int knobOffset = (int) (((clampedKarma + 200.0F) / 400.0F) * 153.0F);
        extractor.blit(pipeline, TEXTURE, barX + knobOffset - 3, barY - 1, 164.0F, 224.0F, 7, 9, 256, 256);

        // Leyendas de los extremos
        extractor.text(this.font, "§c-200", barX - 26, barY, 0xFFAA3333, false);
        extractor.text(this.font, "§a+200", barX + 164, barY, 0xFF33AA55, false);

        // Efectos y mecánicas activas según el Karma
        int listY = y + 98;
        if (karma > 100) {
            extractor.text(this.font, "§a✔ Mobs pacíficos no te temen", x + 14, listY, 0xFF55FF55, false);
            extractor.text(this.font, "§a✔ Aldeanos te lanzan regalos periódicos", x + 14, listY + 14, 0xFF55FF55, false);
            extractor.text(this.font, "§a✔ 10% descuento pasivo con aldeanos", x + 14, listY + 28, 0xFF55FF55, false);
            extractor.text(this.font, "§a✔ Lobos salvajes se doman con 1 hueso", x + 14, listY + 42, 0xFF55FF55, false);
            extractor.text(this.font, "§a✔ Daño mortal a mascotas a 100m va a ti", x + 14, listY + 56, 0xFF55FF55, false);
        } else if (karma < -100) {
            extractor.text(this.font, "§c✖ Mobs pacíficos huyen aterrados", x + 14, listY, 0xFFFF5555, false);
            extractor.text(this.font, "§c✖ Gatos y ocelotes rechazan domesticación", x + 14, listY + 14, 0xFFFF5555, false);
            extractor.text(this.font, "§c✖ Aldeanos huyen e inflan sus precios", x + 14, listY + 28, 0xFFFF5555, false);
            extractor.text(this.font, "§c✖ Golems de hierro atacan a la vista", x + 14, listY + 42, 0xFFFF5555, false);
            extractor.text(this.font, "§4✔ 20% drop de esmeraldas al matar aldeano", x + 14, listY + 56, 0xFFFF8888, false);
        } else {
            extractor.text(this.font, "§e~ Mobs pacíficos huyen con cautela", x + 14, listY, 0xFFFFAA00, false);
            extractor.text(this.font, "§e~ Golems atacan si dañas aldeanos", x + 14, listY + 15, 0xFFFFAA00, false);
            extractor.text(this.font, "§7Asesina monstruos para ganar Karma (+)", x + 14, listY + 34, 0xFFAAAAAA, false);
            extractor.text(this.font, "§7Asesina aldeanos/fauna para bajar Karma (-)", x + 14, listY + 49, 0xFFAAAAAA, false);
        }
    }

    private void renderDominationTab(GuiGraphicsExtractor extractor, int x, int y) {
        int playerXp = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;
        extractor.text(this.font, "§eNivel de Experiencia Disponible: §f" + playerXp, x + 14, y + 52, 0xFFFFFFFF, true);

        // Columna Izquierda: RAMA CONTROL
        int col1X = x + 12;
        int ctrlLvl = this.menu.getControlLevel();
        extractor.text(this.font, "§b§lRAMA CONTROL", col1X, y + 66, 0xFF55FFFF, true);
        extractor.text(this.font, "Nivel: §f" + ctrlLvl + "§7 / 100", col1X, y + 78, 0xFFAAAAAA, false);

        int cY = y + 90;
        extractor.text(this.font, (ctrlLvl >= 5 ? "§a" : "§8") + "• +10% Salud hum. (Nv.5)", col1X, cY, 0xFFFFFFFF, false);
        extractor.text(this.font, (ctrlLvl >= 10 ? "§a" : "§8") + "• -2% Daño hostil (Nv.10)", col1X, cY + 12, 0xFFFFFFFF, false);
        extractor.text(this.font, (ctrlLvl >= 15 ? "§a" : "§8") + "• Regen HP < 10% (Nv.15)", col1X, cY + 24, 0xFFFFFFFF, false);
        extractor.text(this.font, (ctrlLvl >= 20 ? "§a" : "§8") + "• Prot. solar (Nv.20)", col1X, cY + 36, 0xFFFFFFFF, false);
        extractor.text(this.font, (ctrlLvl >= 25 ? "§a" : "§8") + "• Comer sin penal. (Nv.25)", col1X, cY + 48, 0xFFFFFFFF, false);
        extractor.text(this.font, (ctrlLvl >= 50 ? "§a" : "§8") + "• +20% Suerte (Nv.50)", col1X, cY + 60, 0xFFFFFFFF, false);
        if (ctrlLvl > 50) {
            float extraHp = (ctrlLvl - 50) * 0.5F;
            extractor.text(this.font, "§a• Extra: +" + extraHp + " HP", col1X, cY + 72, 0xFF55FF55, false);
        } else {
            extractor.text(this.font, "§8• +0.5 HP/nv (51-100)", col1X, cY + 72, 0xFF888888, false);
        }

        // Columna Derecha: RAMA SALVAJE
        int col2X = x + 124;
        int wildLvl = this.menu.getWildLevel();
        extractor.text(this.font, "§c§lRAMA SALVAJE", col2X, y + 66, 0xFFFF5555, true);
        extractor.text(this.font, "Nivel: §f" + wildLvl + "§7 / 100", col2X, y + 78, 0xFFAAAAAA, false);

        int wY = y + 92;
        extractor.text(this.font, (wildLvl >= 5 ? "§c" : "§8") + "• +8% Daño total (Nv.5)", col2X, wY, 0xFFFFFFFF, false);
        extractor.text(this.font, (wildLvl >= 10 ? "§c" : "§8") + "• +2 Daño ataque (Nv.10)", col2X, wY + 13, 0xFFFFFFFF, false);
        extractor.text(this.font, (wildLvl >= 15 ? "§c" : "§8") + "• 5% Robo de vida (Nv.15)", col2X, wY + 26, 0xFFFFFFFF, false);
        extractor.text(this.font, (wildLvl >= 20 ? "§c" : "§8") + "• Curación veloz (Nv.20)", col2X, wY + 39, 0xFFFFFFFF, false);
        extractor.text(this.font, (wildLvl >= 25 ? "§c" : "§8") + "• +1% Daño/% HP (Nv.25)", col2X, wY + 52, 0xFFFFFFFF, false);
        extractor.text(this.font, (wildLvl >= 50 ? "§c" : "§8") + "• Dieta carnívora (Nv.50)", col2X, wY + 65, 0xFFFFFFFF, false);
        if (wildLvl > 50) {
            int extraPct = Math.min(99, wildLvl) - 50;
            extractor.text(this.font, "§c• +" + extraPct + "% Daño Licán. (51-99)", col2X, wY + 77, 0xFFFF7777, false);
        } else {
            extractor.text(this.font, "§8• +1% Daño/nv (51-99)", col2X, wY + 77, 0xFF888888, false);
        }
        extractor.text(this.font, (wildLvl >= 100 ? "§c" : "§8") + "• Carrera Brutal [B] (Nv.100)", col2X, wY + 89, 0xFFFFFFFF, false);
    }

    private void renderEvolutionTab(GuiGraphicsExtractor extractor, int x, int y) {
        boolean isAlpha = this.menu.isAlpha();

        if (!isAlpha) {
            extractor.text(this.font, "§c§lASCENSIÓN A LICÁNTROPO ALFA", x + 14, y + 54, 0xFFFF5555, true);
            extractor.text(this.font, "Bajas totales: §f" + this.menu.getKillCount(), x + 14, y + 72, 0xFFFFFFFF, false);
            extractor.text(this.font, "Puntos de Evolución: §6" + this.menu.getEvolutionPoints() + "§7 / 100", x + 14, y + 86, 0xFFFFFFFF, false);

            // Barra de progreso de puntos de evolución
            int barX = x + 50;
            int barY = y + 104;
            RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
            extractor.blit(pipeline, TEXTURE, barX, barY, 0.0F, 240.0F, 140, 6, 256, 256);

            int evoPoints = Math.clamp(this.menu.getEvolutionPoints(), 0, 100);
            int fillWidth = (int) ((evoPoints / 100.0F) * 140.0F);
            if (fillWidth > 0) {
                extractor.blit(pipeline, TEXTURE, barX, barY, 0.0F, 248.0F, fillWidth, 6, 256, 256);
            }

            extractor.text(this.font, "§7Cada 100 bajas otorga 1 punto de evolución.", x + 14, y + 124, 0xFFAAAAAA, false);
            extractor.text(this.font, "§7Al alcanzar 100 puntos desbloquearás la", x + 14, y + 138, 0xFFAAAAAA, false);
            extractor.text(this.font, "§7capacidad de ascender a Licántropo Alfa.", x + 14, y + 150, 0xFFAAAAAA, false);

            if (evoPoints >= 100) {
                extractor.text(this.font, "§a§l¡LISTO PARA ASCENDER A ALFA!", x + 40, y + 168, 0xFF55FF55, true);
            }
        } else {
            extractor.text(this.font, "§4§l¡HAS ASCENDIDO A LICÁNTROPO ALFA!", x + 14, y + 54, 0xFFFF3333, true);
            extractor.text(this.font, "§6Estadísticas Alfa Especiales (Máx. 20 c/u):", x + 14, y + 66, 0xFFFFAA00, false);

            renderAlphaStatRow(extractor, x, y + 78, "Vida (+1 HP)", this.menu.getAlphaStat(0));
            renderAlphaStatRow(extractor, x, y + 100, "Defensa (+1 Armadura)", this.menu.getAlphaStat(1));
            renderAlphaStatRow(extractor, x, y + 122, "Velocidad (+0.5 Lobo)", this.menu.getAlphaStat(2));
            renderAlphaStatRow(extractor, x, y + 144, "Salto (+0.5 Lobo)", this.menu.getAlphaStat(3));
            renderAlphaStatRow(extractor, x, y + 166, "Ataque (+1 Daño)", this.menu.getAlphaStat(4));

            extractor.text(this.font, "§8(Velocidad y salto aplican solo en forma de Lobo)", x + 14, y + 192, 0xFF888888, false);
        }
    }

    private void renderAlphaStatRow(GuiGraphicsExtractor extractor, int x, int y, String label, int value) {
        extractor.text(this.font, label + ": §f" + value + "/20", x + 16, y, 0xFFFFFFFF, false);
        // Barra mini
        int barWidth = (int) ((value / 20.0F) * 50.0F);
        extractor.fill(x + 150, y + 1, x + 200, y + 7, 0xFF222228);
        if (barWidth > 0) {
            extractor.fill(x + 150, y + 1, x + 150 + barWidth, y + 7, 0xFFCC3333);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        extractor.text(this.font, Component.literal("§4§lWEREWORLD"), this.titleLabelX, this.titleLabelY, 0xFFFFFFFF, true);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (com.wereworld.WereWorldClient.KEY_LYCANTHROPE_MENU.matches(event) ||
            (this.minecraft != null && this.minecraft.options.keyInventory.matches(event))) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
