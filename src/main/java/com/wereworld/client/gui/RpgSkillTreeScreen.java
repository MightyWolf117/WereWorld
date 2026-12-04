package com.wereworld.client.gui;

import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.client.ClientRpgStatsData;
import com.wereworld.menu.RpgSkillTreeMenu;
import com.wereworld.rpg.SkillTreeData;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class RpgSkillTreeScreen extends AbstractContainerScreen<RpgSkillTreeMenu> {

    private int currentTab = 0; // 0=Depredación, 1=Misticismo, 2=Anochecer, 3=Ōkami no kami

    private Button[] tabButtons = new Button[4];
    private Button buy1Button;
    private Button buy5Button;
    private Button unlockUltButton;

    public RpgSkillTreeScreen(RpgSkillTreeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 284, 212);
        this.titleLabelX = 10;
        this.titleLabelY = 8;
        this.inventoryLabelY = -1000;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;

        String[] keys = {
                "gui.wereworld.skill.tab_predation",
                "gui.wereworld.skill.tab_mysticism",
                "gui.wereworld.skill.tab_dusk",
                "gui.wereworld.skill.tab_okami"
        };
        int tabW = 64;
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            this.tabButtons[i] = this.addRenderableWidget(
                    Button.builder(Component.translatable(keys[i]), b -> switchTab(idx))
                            .bounds(x + 8 + i * (tabW + 4), y + 24, tabW, 18)
                            .build()
            );
        }

        this.buy1Button = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.skill.buy1"), b -> clickBtn(this.currentTab))
                        .bounds(x + 12, y + 120, 126, 18)
                        .build()
        );
        this.buy5Button = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.skill.buy5"), b -> clickBtn(10 + this.currentTab))
                        .bounds(x + 146, y + 120, 126, 18)
                        .build()
        );
        this.unlockUltButton = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.skill.unlock_ult"), b -> clickBtn(20 + this.currentTab))
                        .bounds(x + 42, y + 184, 200, 18)
                        .build()
        );
        refreshButtons();
    }

    private void switchTab(int tab) {
        this.currentTab = tab;
        refreshButtons();
    }

    private void clickBtn(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    private void refreshButtons() {
        for (int i = 0; i < 4; i++) {
            this.tabButtons[i].active = (i != this.currentTab);
        }
        int steps = getSteps(this.currentTab);
        boolean unlockedUlt = hasUlt(this.currentTab);
        boolean okamiAllowed = this.currentTab != 3 || (ClientLycanthropyData.isLycanthrope
                && ClientLycanthropyData.isAlpha
                && ClientRpgStatsData.predationSteps >= 50
                && ClientRpgStatsData.mysticismSteps >= 50
                && ClientRpgStatsData.duskSteps >= 50
                && (ClientRpgStatsData.hasApexPassive || ClientRpgStatsData.hasSpiritMagic || ClientRpgStatsData.hasImmovableWall));

        this.buy1Button.active = okamiAllowed && steps < 50;
        this.buy5Button.active = okamiAllowed && steps < 50;
        this.unlockUltButton.active = okamiAllowed && !unlockedUlt;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        refreshButtons();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;

        // Fondo oscuro RPG
        g.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xEE0E1118);
        g.fill(x - 1, y - 1, x + this.imageWidth + 1, y, 0xFF7B5EA7);
        g.fill(x - 1, y + this.imageHeight, x + this.imageWidth + 1, y + this.imageHeight + 1, 0xFF7B5EA7);
        g.fill(x - 1, y, x, y + this.imageHeight, 0xFF7B5EA7);
        g.fill(x + this.imageWidth, y, x + this.imageWidth + 1, y + this.imageHeight, 0xFF7B5EA7);

        int xp = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;
        g.text(this.font, Component.translatable("gui.wereworld.skill.xp", xp), x + 172, y + 8, 0xFF80FF80, true);

        // Panel superior de progreso de rama
        g.fill(x + 8, y + 46, x + 276, y + 114, 0xFF171B26);
        int steps = getSteps(this.currentTab);
        g.text(this.font, Component.translatable("gui.wereworld.skill.steps", steps, 50), x + 14, y + 52, 0xFFFFD54F, true);

        // Barra de progreso 50 pasos
        int barW = 252;
        g.fill(x + 14, y + 64, x + 14 + barW, y + 70, 0xFF282E3D);
        int fillW = (steps * barW) / 50;
        if (fillW > 0) {
            int col = switch (this.currentTab) {
                case 0 -> 0xFFE53935;
                case 1 -> 0xFF29B6F6;
                case 2 -> 0xFF78909C;
                default -> 0xFFFFCA28;
            };
            g.fill(x + 14, y + 64, x + 14 + fillW, y + 70, col);
        }

        // Totales actuales de la rama
        String summary1 = "";
        String summary2 = "";
        switch (this.currentTab) {
            case 0 -> {
                var b = SkillTreeData.getPredationTotal(steps);
                summary1 = String.format("Ataque: +%.0f/30  |  Prob. Crít: +%.1f%%/40%%", b.flatAtk(), b.pctCritChance());
                summary2 = String.format("Daño Crítico: +%.1f%%/50%%", b.pctCritDmg());
            }
            case 1 -> {
                var b = SkillTreeData.getMysticismTotal(steps);
                summary1 = String.format("Vida Máx: +%.1f/50  |  +%.1f%%/30%% HP", b.flatHp(), b.pctHp());
                summary2 = String.format("XP Obtenida: +%.0f%%/250%%", b.pctXpGain());
            }
            case 2 -> {
                var b = SkillTreeData.getDuskTotal(steps);
                summary1 = String.format("Defensa: +%.0f/40  |  +%.1f%%/40%% Def.", b.flatDef(), b.pctDef());
                summary2 = String.format("Resistencia: +%.1f%%/20%%", b.pctRes());
            }
            case 3 -> {
                var b = SkillTreeData.getOkamiTotal(steps);
                summary1 = String.format("Todas las Stats: +%.1f%%/60%%", b.pctAllStats());
                summary2 = String.format("Daño Recibido: +%.0f%%/250%%", b.pctDamageTaken());
                boolean isLycan = ClientLycanthropyData.isLycanthrope;
                boolean isAlpha = ClientLycanthropyData.isAlpha;
                boolean all150 = ClientRpgStatsData.predationSteps >= 50
                        && ClientRpgStatsData.mysticismSteps >= 50
                        && ClientRpgStatsData.duskSteps >= 50;
                boolean oneUlt = ClientRpgStatsData.hasApexPassive
                        || ClientRpgStatsData.hasSpiritMagic
                        || ClientRpgStatsData.hasImmovableWall;
                if (!(isLycan && isAlpha && all150 && oneUlt)) {
                    String req = (isLycan ? "§a✔Licántropo" : "§c✗Licántropo")
                            + "  " + (isAlpha ? "§a✔Alfa" : "§c✗Alfa")
                            + "  " + (all150 ? "§a✔3x50" : "§c✗3x50")
                            + "  " + (oneUlt ? "§a✔Pasiva" : "§c✗Pasiva");
                    g.text(this.font, req, x + 14, y + 105, 0xFFFF8A80, false);
                }
            }
        }
        g.text(this.font, summary1, x + 14, y + 78, 0xFFE0E6ED, false);
        g.text(this.font, summary2, x + 14, y + 92, 0xFFAAB4C0, false);

        // Panel inferior de Pasiva Definitiva (con ajuste de línea para evitar desbordes)
        g.fill(x + 8, y + 142, x + 276, y + 205, 0xFF1D1528);
        String ultTitleKey = "gui.wereworld.skill.ult_title_" + this.currentTab;
        String ultCostKey = "gui.wereworld.skill.ult_cost_" + this.currentTab;
        boolean hasUlt = hasUlt(this.currentTab);
        int textY = y + 147;
        for (var line : this.font.split(Component.translatable(ultTitleKey), 256)) {
            g.text(this.font, line, x + 14, textY, hasUlt ? 0xFF66FF66 : 0xFFE1BEE7, true);
            textY += 10;
        }
        for (var line : this.font.split(Component.translatable(ultCostKey), 256)) {
            g.text(this.font, line, x + 14, textY, 0xFFFFCA28, false);
            textY += 10;
        }
        if (hasUlt && textY <= y + 195) {
            g.text(this.font, Component.translatable("gui.wereworld.skill.ult_owned"), x + 14, textY, 0xFF55FF55, true);
        }
    }

    private int getSteps(int tab) {
        return switch (tab) {
            case 0 -> ClientRpgStatsData.predationSteps;
            case 1 -> ClientRpgStatsData.mysticismSteps;
            case 2 -> ClientRpgStatsData.duskSteps;
            case 3 -> ClientRpgStatsData.okamiSteps;
            default -> 0;
        };
    }

    private boolean hasUlt(int tab) {
        return switch (tab) {
            case 0 -> ClientRpgStatsData.hasApexPassive;
            case 1 -> ClientRpgStatsData.hasSpiritMagic;
            case 2 -> ClientRpgStatsData.hasImmovableWall;
            case 3 -> ClientRpgStatsData.hasOkamiGod;
            default -> false;
        };
    }
}
