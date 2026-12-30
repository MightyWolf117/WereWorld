package com.wereworld.client.gui;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientProgressionData;
import com.wereworld.menu.LycanthropeMenu;
import com.wereworld.network.CreativeProgressionBoostPayload;
import com.wereworld.network.InvestSkillPointPayload;
import com.wereworld.network.ResetBuildPayload;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.Locale;

public class LycanthropeScreen extends UnlimitedContainerScreen<LycanthropeMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/lycanthrope_screen.png");

    private int currentTab = 0; // 0 = Karma, 1 = Dominación, 2 = Evolución Alfa, 3 = Progresión & Agilidad

    private Button formToggleButton;
    private Button tabKarmaButton;
    private Button tabDominationButton;
    private Button tabEvolutionButton;
    private Button tabProgressionButton;

    // Tab 0/1/2: Accesos a ventanas dedicadas
    private Button openKarmaScreenButton;
    private Button openDominationScreenButton;
    private Button openAlphaStatsScreenButton;

    // Tab 3: Progresión & Agilidad
    private final java.util.List<Button> investButtons = new java.util.ArrayList<>();
    private Button openProgressionScreenButton;
    private Button openAbilitiesScreenButton;
    private Button resetBuildButton;
    private Button creativeLvl1Button;
    private Button creativeLvl10Button;
    private Button creativeAgi5Button;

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
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_menu"), menu, playerInventory, title, 240, 220);
        this.titleLabelX = 12;
        this.titleLabelY = 8;
        this.inventoryLabelY = -1000; // Ocultar etiqueta estándar de inventario
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFFE11D48));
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
                .bounds(x + 6, y + 26, 54, 17)
                .build()
        );

        this.tabDominationButton = this.addRenderableWidget(
            Button.builder(Component.literal("Dominac."), b -> switchTab(1))
                .bounds(x + 63, y + 26, 54, 17)
                .build()
        );

        this.tabEvolutionButton = this.addRenderableWidget(
            Button.builder(Component.literal("Evoluc."), b -> switchTab(2))
                .bounds(x + 120, y + 26, 54, 17)
                .build()
        );

        this.tabProgressionButton = this.addRenderableWidget(
            Button.builder(Component.literal("Progreso"), b -> switchTab(3))
                .bounds(x + 177, y + 26, 57, 17)
                .build()
        );

        // 2.5. Accesos a ventanas divididas (Karma / Dominación / Habilidades Alfa)
        this.openKarmaScreenButton = this.addRenderableWidget(
            Button.builder(Component.literal("§eAbrir Ventana Karma"), b -> {
                if (this.minecraft != null && this.minecraft.gui != null) {
                    this.minecraft.gui.setScreen(new KarmaScreen(this.menu, this));
                }
            }).bounds(x + 44, y + 190, 152, 18).build()
        );
        this.openDominationScreenButton = this.addRenderableWidget(
            Button.builder(Component.literal("§bVer Dominación Amplia"), b -> {
                if (this.minecraft != null && this.minecraft.gui != null) {
                    this.minecraft.gui.setScreen(new DominationScreen(this.menu, this));
                }
            }).bounds(x + 44, y + 168, 152, 18).build()
        );
        this.openAlphaStatsScreenButton = this.addRenderableWidget(
            Button.builder(Component.literal("§6Habilidades Alfa"), b -> {
                if (this.minecraft != null && this.minecraft.gui != null) {
                    this.minecraft.gui.setScreen(new AlphaStatsScreen(this.menu, this));
                }
            }).bounds(x + 45, y + 194, 150, 18).build()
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

        // 5. Botones de Progresión & Agilidad (Tab 3)
        this.investButtons.clear();
        String[] cats = {"attack", "defense", "life"};
        int[] rowYs = {y + 104, y + 121, y + 138};
        for (int i = 0; i < 3; i++) {
            final String cat = cats[i];
            int ry = rowYs[i];
            this.investButtons.add(this.addRenderableWidget(
                    Button.builder(Component.literal("+1"), b -> sendInvest(cat, 1))
                            .bounds(x + 76, ry, 46, 15).build()));
            this.investButtons.add(this.addRenderableWidget(
                    Button.builder(Component.literal("+5"), b -> sendInvest(cat, 5))
                            .bounds(x + 126, ry, 48, 15).build()));
            this.investButtons.add(this.addRenderableWidget(
                    Button.builder(Component.literal("+10"), b -> sendInvest(cat, 10))
                            .bounds(x + 178, ry, 50, 15).build()));
        }
        this.creativeLvl1Button = this.addRenderableWidget(
            Button.builder(Component.literal("§d+1 Nv"), b -> sendCreativeBoost(1, 0))
                .bounds(x + 170, y + 50, 28, 14)
                .build()
        );
        this.creativeLvl10Button = this.addRenderableWidget(
            Button.builder(Component.literal("§d+10"), b -> sendCreativeBoost(10, 0))
                .bounds(x + 200, y + 50, 28, 14)
                .build()
        );
        this.creativeAgi5Button = this.addRenderableWidget(
            Button.builder(Component.literal("§b+5 Agi"), b -> sendCreativeBoost(0, 5))
                .bounds(x + 178, y + 157, 50, 14)
                .build()
        );
        this.openProgressionScreenButton = this.addRenderableWidget(
            Button.builder(Component.literal("§eSubida de Nivel"), b -> {
                if (this.minecraft != null && this.minecraft.gui != null) {
                    this.minecraft.gui.setScreen(new ProgressionScreen(this));
                }
            }).bounds(x + 12, y + 175, 105, 17).build()
        );
        this.openAbilitiesScreenButton = this.addRenderableWidget(
            Button.builder(Component.literal("§cHabilidades"), b -> {
                if (this.minecraft != null && this.minecraft.gui != null) {
                    this.minecraft.gui.setScreen(new AbilitiesScreen(this));
                }
            }).bounds(x + 123, y + 175, 105, 17).build()
        );
        this.resetBuildButton = this.addRenderableWidget(
            Button.builder(Component.translatable("gui.wereworld.prog.reset_btn", ClientProgressionData.resetCost), b -> sendResetBuild())
                .bounds(x + 12, y + 195, 216, 17)
                .build()
        );

        updateWidgetVisibility();
    }

    private boolean isCreativeMode() {
        return this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative();
    }

    private boolean hasCerberusHeart() {
        if (this.minecraft == null || this.minecraft.player == null) return false;
        var heartItem = com.wereworld.registry.ModItems.CERBERUS_HEART.get();
        var inv = this.minecraft.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var st = inv.getItem(i);
            if (!st.isEmpty() && st.is(heartItem)) {
                return true;
            }
        }
        return false;
    }

    private void sendCreativeBoost(int progLvls, int agiLvls) {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundCustomPayloadPacket(
                    new CreativeProgressionBoostPayload(progLvls, agiLvls)));
        }
    }

    private void sendInvest(String category, int amount) {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundCustomPayloadPacket(
                    new InvestSkillPointPayload(category, amount)));
        }
    }

    private void sendResetBuild() {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new ServerboundCustomPayloadPacket(new ResetBuildPayload()));
        }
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
        this.tabProgressionButton.active = (this.currentTab != 3);

        // Visibilidad Tab 3 (Progresión & Agilidad)
        boolean showProg = (this.currentTab == 3);
        boolean hasPts = ClientProgressionData.skillPoints > 0;
        boolean creative = isCreativeMode();
        for (Button btn : this.investButtons) {
            btn.visible = showProg;
            btn.active = showProg && hasPts;
        }
        this.openProgressionScreenButton.visible = showProg;
        this.openAbilitiesScreenButton.visible = showProg;
        this.openProgressionScreenButton.active = showProg;
        this.openAbilitiesScreenButton.active = showProg;
        this.resetBuildButton.visible = showProg;
        this.creativeLvl1Button.visible = showProg && creative;
        this.creativeLvl10Button.visible = showProg && creative;
        this.creativeAgi5Button.visible = showProg && creative;
        this.creativeLvl1Button.active = showProg && creative && ClientProgressionData.progLevel < 100;
        this.creativeLvl10Button.active = showProg && creative && ClientProgressionData.progLevel < 100;
        this.creativeAgi5Button.active = showProg && creative;

        int investedTotal = ClientProgressionData.invAttack + ClientProgressionData.invDefense + ClientProgressionData.invLife;
        int xpLvl = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;
        this.resetBuildButton.setMessage(Component.translatable("gui.wereworld.prog.reset_btn", ClientProgressionData.resetCost));
        this.resetBuildButton.active = showProg && investedTotal > 0 && (creative || xpLvl >= ClientProgressionData.resetCost);

        // Visibilidad Tab 0/1/2 accesos a ventanas dedicadas
        this.openKarmaScreenButton.visible = (this.currentTab == 0);
        this.openKarmaScreenButton.active = (this.currentTab == 0);
        this.openDominationScreenButton.visible = (this.currentTab == 1);
        this.openDominationScreenButton.active = (this.currentTab == 1);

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
        this.openAlphaStatsScreenButton.visible = showEvo && isAlpha;
        this.openAlphaStatsScreenButton.active = showEvo && isAlpha;

        boolean canAffordAlpha = isCreativeMode() || this.menu.getEvolutionPoints() >= 1 || hasCerberusHeart();
        this.statHpButton.visible = showEvo && isAlpha;
        this.statDefButton.visible = showEvo && isAlpha;
        this.statSpdButton.visible = showEvo && isAlpha;
        this.statJumpButton.visible = showEvo && isAlpha;
        this.statAtkButton.visible = showEvo && isAlpha;

        if (showEvo && isAlpha) {
            this.statHpButton.active = this.menu.getAlphaStat(0) < 20 && canAffordAlpha;
            this.statDefButton.active = this.menu.getAlphaStat(1) < 20 && canAffordAlpha;
            this.statSpdButton.active = this.menu.getAlphaStat(2) < 20 && canAffordAlpha;
            this.statJumpButton.active = this.menu.getAlphaStat(3) < 20 && canAffordAlpha;
            this.statAtkButton.active = this.menu.getAlphaStat(4) < 20 && canAffordAlpha;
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

        // 1. Marco principal de la GUI + marco Gótico Plateado
        extractor.blit(pipeline, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        GothicUiHelper.drawGothicContainerFrame(extractor, x, y, this.imageWidth, this.imageHeight, 0xFFE11D48);

        // 2. Línea indicadora de pestaña activa
        int tabIndicatorX = switch (this.currentTab) {
            case 0 -> x + 6;
            case 1 -> x + 63;
            case 2 -> x + 120;
            case 3 -> x + 177;
            default -> x + 6;
        };
        int tabWidth = (this.currentTab == 3) ? 57 : 54;
        extractor.fill(tabIndicatorX, y + 43, tabIndicatorX + tabWidth, y + 45, 0xFFCC2233);

        // 3. Renderizado de contenido según la pestaña activa
        switch (this.currentTab) {
            case 0 -> renderKarmaTab(extractor, x, y);
            case 1 -> renderDominationTab(extractor, x, y);
            case 2 -> renderEvolutionTab(extractor, x, y);
            case 3 -> renderProgressionTab(extractor, x, y);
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
        int karma = this.menu.getKarma();
        extractor.text(this.font, "§eXP Disponible: §f" + playerXp, x + 14, y + 52, 0xFFFFFFFF, true);
        String kNote = karma > 0 ? "§aKarma+: CONTROL x2" : (karma < 0 ? "§cKarma-: SALVAJE x2" : "§eNeutral: x1 ambas");
        extractor.text(this.font, kNote, x + 226 - this.font.width(kNote), y + 52, 0xFFFFFFFF, true);

        // Columna Izquierda: RAMA CONTROL
        int col1X = x + 12;
        int ctrlLvl = this.menu.getControlLevel();
        extractor.text(this.font, "§b§lCONTROL", col1X, y + 67, 0xFF55FFFF, true);
        extractor.text(this.font, "Nv. §f" + ctrlLvl + "§7/100", col1X, y + 79, 0xFFAAAAAA, false);
        int cY = y + 93;
        extractor.text(this.font, (ctrlLvl >= 5 ? "§a" : "§8") + "• +Salud (Nv.5)", col1X, cY, 0xFFFFFFFF, false);
        extractor.text(this.font, (ctrlLvl >= 10 ? "§a" : "§8") + "• -Daño host. (10)", col1X, cY + 12, 0xFFFFFFFF, false);
        extractor.text(this.font, (ctrlLvl >= 20 ? "§a" : "§8") + "• Prot. hora (20)", col1X, cY + 24, 0xFFFFFFFF, false);
        extractor.text(this.font, (ctrlLvl >= 50 ? "§a" : "§8") + "• +Suerte (Nv.50)", col1X, cY + 36, 0xFFFFFFFF, false);

        // Columna Derecha: RAMA SALVAJE
        int col2X = x + 124;
        int wildLvl = this.menu.getWildLevel();
        extractor.text(this.font, "§c§lSALVAJE", col2X, y + 67, 0xFFFF5555, true);
        extractor.text(this.font, "Nv. §f" + wildLvl + "§7/100", col2X, y + 79, 0xFFAAAAAA, false);
        int wY = y + 93;
        extractor.text(this.font, (wildLvl >= 5 ? "§c" : "§8") + "• +Daño tot. (Nv.5)", col2X, wY, 0xFFFFFFFF, false);
        extractor.text(this.font, (wildLvl >= 10 ? "§c" : "§8") + "• +Daño atq (Nv.10)", col2X, wY + 12, 0xFFFFFFFF, false);
        extractor.text(this.font, (wildLvl >= 15 ? "§c" : "§8") + "• Robo vida (Nv.15)", col2X, wY + 24, 0xFFFFFFFF, false);
        extractor.text(this.font, (wildLvl >= 100 ? "§c" : "§8") + "• Brutal [B] (100)", col2X, wY + 36, 0xFFFFFFFF, false);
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
            renderAlphaStatRow(extractor, x, y + 100, "Defensa (+1 Def)", this.menu.getAlphaStat(1));
            renderAlphaStatRow(extractor, x, y + 122, "Velocidad (Lobo)", this.menu.getAlphaStat(2));
            renderAlphaStatRow(extractor, x, y + 144, "Salto (Lobo)", this.menu.getAlphaStat(3));
            renderAlphaStatRow(extractor, x, y + 166, "Ataque (+1 Daño)", this.menu.getAlphaStat(4));

            extractor.text(this.font, "§7Costo: 1 Pto Evol. o 1 Corazón Cerbero", x + 14, y + 183, 0xFFCBD5E1, false);
        }
    }

    private void renderAlphaStatRow(GuiGraphicsExtractor extractor, int x, int y, String label, int value) {
        extractor.text(this.font, label + ": §f" + value + "/20", x + 14, y, 0xFFFFFFFF, false);
        // Barra mini desplazada para no solapar texto
        int barWidth = (int) ((value / 20.0F) * 44.0F);
        extractor.fill(x + 156, y + 1, x + 200, y + 7, 0xFF222228);
        if (barWidth > 0) {
            extractor.fill(x + 156, y + 1, x + 156 + barWidth, y + 7, 0xFFCC3333);
        }
    }

    private void renderProgressionTab(GuiGraphicsExtractor extractor, int x, int y) {
        int lvl = ClientProgressionData.progLevel;
        extractor.text(this.font, "§eNivel de Progresión: §f" + lvl + "/100 §7(Hitos +15%: " + (lvl / 25) + "/4)", x + 12, y + 52, 0xFFFFFFFF, true);
        extractor.text(this.font, "§7XP Progresión: §f" + ClientProgressionData.progXp + " / " + ClientProgressionData.progXpNext, x + 12, y + 64, 0xFFCCCCCC, true);
        extractor.text(this.font, "§aPuntos Disponibles: §f" + ClientProgressionData.skillPoints + " §7(3/nivel)", x + 12, y + 76, 0xFF88FF88, true);
        extractor.text(this.font, String.format(Locale.ROOT, "§7Invertidos: §cAtq +%.1f%% §7| §bDef +%.1f%% §7| §aVida +%.1f%%",
                ClientProgressionData.invAttack * 0.2, ClientProgressionData.invDefense * 0.2, ClientProgressionData.invLife * 0.2),
                x + 12, y + 90, 0xFFDDDDDD, true);

        extractor.text(this.font, "§cAtaque", x + 14, y + 108, 0xFFF87171, true);
        extractor.text(this.font, "§bDefensa", x + 14, y + 125, 0xFF38BDF8, true);
        extractor.text(this.font, "§aVida", x + 14, y + 142, 0xFF4ADE80, true);

        int agi = ClientProgressionData.agilityLevel;
        String redStr = String.format("%.1f", Math.min(80.0, agi * 0.1));
        extractor.text(this.font, "§bAgilidad: §f" + agi + " §7(-" + redStr + "% Caída/Expl.)", x + 12, y + 159, 0xFF7DD3FC, true);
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
