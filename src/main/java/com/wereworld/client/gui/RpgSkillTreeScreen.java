package com.wereworld.client.gui;

import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UnlimitedContainerScreen;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.client.ClientRpgStatsData;
import com.wereworld.menu.RpgSkillTreeMenu;
import com.wereworld.rpg.SkillTreeData;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class RpgSkillTreeScreen extends UnlimitedContainerScreen<RpgSkillTreeMenu> {

    private int currentTab = 0; // 0=Depredación, 1=Misticismo, 2=Anochecer, 3=Ōkami no kami

    private Button[] tabButtons = new Button[4];
    private Button buy1Button;
    private Button buy5Button;
    private Button unlockUltButton;

    public RpgSkillTreeScreen(RpgSkillTreeMenu menu, Inventory playerInventory, Component title) {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_skill_tree"), menu, playerInventory, title, 340, 244);
        this.titleLabelX = 12;
        this.titleLabelY = 8;
        this.inventoryLabelY = -1000;
    }

    @Override
    public void onWindowInit() {
        this.setWindowTheme(GothicUiHelper.createTheme(0xFFA855F7));
        this.addPanel(new GothicUiHelper.ChamferedRpgPanel(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_skill_tree_panel"),
                UiRect.of(this.leftPos, this.topPos, this.imageWidth, this.imageHeight), null, 0xFFA855F7, 7.0F));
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
        int tabW = 78;
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            this.tabButtons[i] = this.addRenderableWidget(
                    Button.builder(Component.translatable(keys[i]), b -> switchTab(idx))
                            .bounds(x + 10 + i * (tabW + 3), y + 24, tabW, 18)
                            .build()
            );
        }

        this.buy1Button = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.skill.buy1"), b -> clickBtn(this.currentTab))
                        .bounds(x + 12, y + 114, 154, 18)
                        .build()
        );
        this.buy5Button = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.skill.buy5"), b -> clickBtn(10 + this.currentTab))
                        .bounds(x + 174, y + 114, 154, 18)
                        .build()
        );
        this.unlockUltButton = this.addRenderableWidget(
                Button.builder(Component.translatable("gui.wereworld.skill.unlock_ult"), b -> clickBtn(20 + this.currentTab))
                        .bounds(x + 60, y + 216, 220, 18)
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

        this.renderPanels(g, this.font, mouseX, mouseY, partialTick);

        int xp = (this.minecraft != null && this.minecraft.player != null) ? this.minecraft.player.experienceLevel : 0;
        g.text(this.font, Component.translatable("gui.wereworld.skill.xp", xp), x + 236, y + 8, 0xFF80FF80, true);

        // Panel superior de progreso de rama
        g.fill(x + 10, y + 46, x + 330, y + 108, 0xFF14101A);
        int steps = getSteps(this.currentTab);
        g.text(this.font, Component.translatable("gui.wereworld.skill.steps", steps, 50), x + 16, y + 51, 0xFFFFD54F, true);

        // Barra de progreso 50 pasos
        int barW = 306;
        int col = switch (this.currentTab) {
            case 0 -> 0xFFE53935;
            case 1 -> 0xFF29B6F6;
            case 2 -> 0xFF94A3B8;
            default -> 0xFFFFCA28;
        };
        GothicUiHelper.drawSlantedMeter(g, x + 16, y + 63, barW, 6, 2.0F, Math.clamp(steps / 50.0F, 0.0F, 1.0F),
                0.0F, col, 0xFF221D28, 0xFF475569);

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
                    g.text(this.font, req, x + 16, y + 96, 0xFFFF8A80, false);
                }
            }
        }
        g.text(this.font, summary1, x + 16, y + 74, 0xFFE0E6ED, false);
        g.text(this.font, summary2, x + 16, y + 85, 0xFFAAB4C0, false);

        // Panel inferior moderno de Pasiva Definitiva con lista COMPLETA de requisitos y conteo actual
        g.fill(x + 10, y + 137, x + 330, y + 212, 0xFF1A1324);
        String ultTitleKey = "gui.wereworld.skill.ult_title_" + this.currentTab;
        boolean hasUlt = hasUlt(this.currentTab);
        g.text(this.font, Component.translatable(ultTitleKey), x + 16, y + 142, hasUlt ? 0xFF4ADE80 : 0xFFE9D5FF, true);
        if (hasUlt) {
            g.text(this.font, Component.translatable("gui.wereworld.skill.ult_owned"), x + 232, y + 142, 0xFF4ADE80, true);
        }

        int ry = y + 155;
        var player = this.minecraft != null ? this.minecraft.player : null;
        switch (this.currentTab) {
            case 0 -> {
                ry = drawReqLine(g, x + 16, ry, "Bloque de Wolfita Verdadera", countInvItem(player, com.wereworld.registry.ModBlocks.TRUE_WOLFITE_BLOCK.get().asItem()), 1);
                ry = drawReqLine(g, x + 16, ry, "Bloque de Netherita", countInvItem(player, net.minecraft.world.level.block.Blocks.NETHERITE_BLOCK.asItem()), 1);
                ry = drawReqLine(g, x + 16, ry, "Fragmento de Energía Arcana", countInvItem(player, com.wereworld.registry.ModItems.ARCANE_ENERGY_FRAGMENT.get()), 64);
                drawReqLine(g, x + 16, ry, "Niveles de XP Vanilla", xp, 100);
            }
            case 1 -> {
                ry = drawReqLine(g, x + 16, ry, "Bloque de Esmeralda (2 stacks)", countInvItem(player, net.minecraft.world.level.block.Blocks.EMERALD_BLOCK.asItem()), 128);
                ry = drawReqLine(g, x + 16, ry, "Bloque de Wolfita", countInvItem(player, com.wereworld.registry.ModBlocks.WOLFITE_BLOCK.get().asItem()), 10);
                drawReqLine(g, x + 16, ry, "Niveles de XP Vanilla", xp, 100);
            }
            case 2 -> {
                ry = drawReqLine(g, x + 16, ry, "Bloque de Acero (10 stacks)", countInvItem(player, com.wereworld.registry.ModBlocks.STEEL_BLOCK.get().asItem()), 640);
                ry = drawReqLine(g, x + 16, ry, "Acero Encantado", countInvItem(player, com.wereworld.registry.ModItems.ENCHANTED_MINERALS.get("steel").get()), 64);
                drawReqLine(g, x + 16, ry, "Bloque de Netherita", countInvItem(player, net.minecraft.world.level.block.Blocks.NETHERITE_BLOCK.asItem()), 5);
            }
            case 3 -> {
                boolean prevUlts = ClientRpgStatsData.hasApexPassive && ClientRpgStatsData.hasSpiritMagic && ClientRpgStatsData.hasImmovableWall;
                g.text(this.font, (prevUlts ? "§a✔" : "§c✗") + " Las 3 pasivas previas (APEX, Magia, Muro)", x + 16, ry, 0xFFE2E8F0, false);
                ry += 11;
                boolean hpOk = ClientRpgStatsData.finalMaxHealth >= 100.0;
                g.text(this.font, (hpOk ? "§a✔" : "§c✗") + " Vida Máxima ≥ 100 (actual: " + String.format("%.0f", ClientRpgStatsData.finalMaxHealth) + ")", x + 16, ry, 0xFFE2E8F0, false);
                ry += 11;
                ry = drawReqLine(g, x + 16, ry, "Bloque de Wolfita Verdadera", countInvItem(player, com.wereworld.registry.ModBlocks.TRUE_WOLFITE_BLOCK.get().asItem()), 64);
                drawReqLine(g, x + 16, ry, "Niveles de XP Vanilla", xp, 100);
            }
        }
    }

    private int drawReqLine(GuiGraphicsExtractor g, int x, int y, String name, int have, int need) {
        boolean ok = have >= need;
        String line = (ok ? "§a✔ " : "§c✗ ") + name + ": §f" + have + " §7/ " + need;
        g.text(this.font, line, x, y, 0xFFE2E8F0, false);
        return y + 12;
    }

    private static int countInvItem(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.Item item) {
        if (player == null) return 0;
        int total = 0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) total += st.getCount();
        }
        return total;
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

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        GothicUiHelper.drawRpgContainerLabels(
                g, this.font, this.title, this.titleLabelX, this.titleLabelY, 158,
                this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY);
    }
}
