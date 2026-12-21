package com.wereworld.client;

import java.util.Locale;

import com.wereworld.WereWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.lang.reflect.Field;

/**
 * Interfaz RPG de cliente:
 * 1. Ventana de Estadísticas RPG acoplada al Inventario (con botón toggle).
 * 2. Cuadro flotante de vida del objetivo al mirar fijamente a una entidad en forma licántropa.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class RpgClientHandler {

    private static int activeInvMode = 0; // 0 = Inventario, 1 = Stats RPG, 2 = Menú RPG
    private static int statsCategoryTab = 0; // 0=Vida, 1=Ataque, 2=Defensa, 3=Habilidades, 4=Bestia
    private static Field leftPosField;
    private static Field topPosField;

    public static boolean isStatsWindowOpen() {
        return activeInvMode != 0;
    }

    static {
        try {
            leftPosField = AbstractContainerScreen.class.getDeclaredField("leftPos");
            leftPosField.setAccessible(true);
            topPosField = AbstractContainerScreen.class.getDeclaredField("topPos");
            topPosField.setAccessible(true);
        } catch (Exception ignored) {}
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof net.minecraft.client.gui.screens.inventory.SmithingScreen smithingScreen) {
            com.wereworld.event.DeepWoundsAndCerberusHandler.patchSmithingAdditionSlot(smithingScreen.getMenu());
            return;
        }
        if (event.getScreen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen creativeInv) {
            Minecraft mcCheck = Minecraft.getInstance();
            if (mcCheck.player != null && mcCheck.player.isCreative()) {
                int cLeft = (creativeInv.width - 195) / 2;
                int cTop = (creativeInv.height - 136) / 2;
                if (leftPosField != null && topPosField != null) {
                    try {
                        cLeft = leftPosField.getInt(creativeInv);
                        cTop = topPosField.getInt(creativeInv);
                    } catch (Exception ignored) {}
                }
                Button creativeBtn = Button.builder(Component.translatable("gui.wereworld.creative_stats_button"), b -> {
                            Minecraft mc = Minecraft.getInstance();
                            if (mc != null && mc.gui != null && mc.player != null && mc.player.isCreative()) {
                                mc.gui.setScreen(new com.wereworld.client.gui.CreativeStatsScreen(creativeInv));
                            }
                        })
                        .bounds(Math.max(4, cLeft - 58), cTop + 4, 54, 16)
                        .build();
                event.addListener(creativeBtn);
            }
            return;
        }
        if (!(event.getScreen() instanceof InventoryScreen inv)) {
            return;
        }
        int left = (inv.width - 176) / 2;
        int top = (inv.height - 166) / 2;
        if (leftPosField != null && topPosField != null) {
            try {
                left = leftPosField.getInt(inv);
                top = topPosField.getInt(inv);
            } catch (Exception ignored) {}
        }

        // Solo 3 pestañas superiores limpias organizadas por secciones RPG (caben dentro de 176px)
        Button tabInvBtn = Button.builder(Component.literal("Inventario"), b -> activeInvMode = 0)
                .bounds(left + 2, top - 18, 56, 16)
                .build();
        event.addListener(tabInvBtn);

        Button tabStatsBtn = Button.builder(Component.translatable("gui.wereworld.stats_button"), b -> activeInvMode = (activeInvMode == 1 ? 0 : 1))
                .bounds(left + 60, top - 18, 56, 16)
                .build();
        event.addListener(tabStatsBtn);

        Button tabMenuBtn = Button.builder(Component.literal("Menú RPG"), b -> activeInvMode = (activeInvMode == 2 ? 0 : 2))
                .bounds(left + 118, top - 18, 56, 16)
                .build();
        event.addListener(tabMenuBtn);
    }

    private static final net.minecraft.resources.Identifier INV_UI_TEX =
            net.minecraft.resources.Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/inventory_rpg_ui.png");

    @SubscribeEvent
    public static void onScreenMousePre(ScreenEvent.MouseButtonPressed.Pre event) {
        if (activeInvMode == 0 || !(event.getScreen() instanceof InventoryScreen inv)) return;
        int left = (inv.width - 176) / 2;
        int top = (inv.height - 166) / 2;
        if (leftPosField != null && topPosField != null) {
            try {
                left = leftPosField.getInt(inv);
                top = topPosField.getInt(inv);
            } catch (Exception ignored) {}
        }
        double mx = event.getMouseX();
        double my = event.getMouseY();
        if (mx >= left && mx <= left + 176 && my >= top && my <= top + 166) {
            if (activeInvMode == 1) {
                if (my >= top + 18 && my <= top + 32) {
                    int relX = (int) (mx - (left + 4));
                    if (relX >= 0 && relX < 168) {
                        statsCategoryTab = Math.clamp(relX / 28, 0, 5);
                    }
                }
            } else if (activeInvMode == 2) {
                handleRpgMenuClick(inv, left, top, mx, my);
            }
            event.setCanceled(true);
        }
    }

    private static void handleRpgMenuClick(InventoryScreen inv, int px, int py, double mx, double my) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null) return;
        // Sección 1: Personaje y Combate
        if (inBox(mx, my, px + 8, py + 31, 78, 16) && mc.getConnection() != null) {
            mc.getConnection().sendCommand("wereworld skills");
        } else if (inBox(mx, my, px + 90, py + 31, 78, 16) && mc.getConnection() != null) {
            mc.getConnection().sendCommand("wereworld gear");
        } else if (inBox(mx, my, px + 8, py + 50, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.NutritionTableScreen(inv));
        } else if (inBox(mx, my, px + 90, py + 50, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.PredatorVisionScreen(inv));
        }
        // Sección 2: Mundo y Progreso
        else if (inBox(mx, my, px + 8, py + 83, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.WereWorldCodexScreen());
        } else if (inBox(mx, my, px + 90, py + 83, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.ExplorationJournalScreen());
        } else if (inBox(mx, my, px + 8, py + 102, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.AchievementsScreen(inv));
        } else if (inBox(mx, my, px + 90, py + 102, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.WorldDifficultyScreen(inv));
        }
        // Sección 3: Sistema
        else if (inBox(mx, my, px + 8, py + 135, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.HudLayoutScreen(inv));
        } else if (mc.player != null && mc.player.isCreative() && inBox(mx, my, px + 90, py + 135, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.CreativeStatsScreen(inv));
        } else if (mc.player != null && !mc.player.isCreative() && inBox(mx, my, px + 90, py + 135, 78, 16)) {
            mc.gui.setScreen(new com.wereworld.client.gui.FactionScreen(inv));
        }
    }

    private static boolean inBox(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen inv)) {
            return;
        }

        int left = (inv.width - 176) / 2;
        int top = (inv.height - 166) / 2;
        if (leftPosField != null && topPosField != null) {
            try {
                left = leftPosField.getInt(inv);
                top = topPosField.getInt(inv);
            } catch (Exception ignored) {}
        }

        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = Minecraft.getInstance().font;
        var mcPlayer = Minecraft.getInstance().player;

        // 1. Retrato circular con zoom por encima de los hombros (Humano o Licántropo/Alfa)
        if (mcPlayer != null) {
            int portX = Math.max(4, left - 80);
            int portY = top + 4;
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, INV_UI_TEX, portX, portY, 0.0F, 0.0F, 76, 76, 256, 256);
            float portraitOffsetY = ClientLycanthropyData.isTransformed
                    ? (ClientLycanthropyData.isAlpha ? 1.25F : 1.15F)
                    : 0.82F;
            int portraitScale = ClientLycanthropyData.isTransformed ? 38 : 46;
            g.enableScissor(portX + 8, portY + 8, portX + 68, portY + 68);
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    g, portX + 8, portY + 8, portX + 68, portY + 68,
                    portraitScale, portraitOffsetY, event.getMouseX(), event.getMouseY(), mcPlayer);
            g.disableScissor();
        }

        if (activeInvMode == 0) {
            return;
        }
        if (activeInvMode == 2) {
            renderRpgMenuSection(g, font, mcPlayer, left, top, event.getMouseX(), event.getMouseY());
            return;
        }

        // 2. Limpiar el área del inventario (176x166) y poblarla con las Stats por categoría
        int px = left;
        int py = top;
        int panelW = 176;
        int panelH = 166;

        // Fondo oscuro Gótico Plateado cubriendo exactamente el área del inventario (176x166)
        com.wereworld.client.gui.GothicUiHelper.drawGothicWindow(g, px, py, panelW, panelH, 0xFF38BDF8);

        g.text(font, Component.translatable("gui.wereworld.stats_title"), px + 6, py + 5, 0xFFFDE047, true);

        // 6 Pestañas de Categoría dentro de la ventana de inventario (incluye sección Sets y Bestia)
        String[] catLabels = {"Vida", "Ataq.", "Def.", "Sets", "Hab.", "Best."};
        int[] catCols = {0xFFEF4444, 0xFFF59E0B, 0xFF38BDF8, 0xFF22D3EE, 0xFFA855F7, 0xFFE11D48};
        for (int i = 0; i < 6; i++) {
            int tx = px + 4 + i * 28;
            int ty = py + 18;
            boolean active = (statsCategoryTab == i);
            g.fill(tx, ty, tx + 27, ty + 14, active ? 0xFF1E293B : 0xFF0F172A);
            g.fill(tx, ty, tx + 27, ty + 1, active ? 0xFF94A3B8 : 0xFF334155);
            g.fill(tx, ty + 13, tx + 27, ty + 14, active ? catCols[i] : 0xFF334155);
            int lw = font.width(catLabels[i]);
            g.text(font, catLabels[i], tx + (27 - lw) / 2, ty + 3, active ? 0xFFFFFFFF : 0xFF94A3B8, true);
        }

        int y = py + 38;
        int step = 14;

        switch (statsCategoryTab) {
            case 0 -> {
                g.text(font, Component.translatable("gui.wereworld.stats_group.life"), px + 8, y, 0xFFFF8A80, true);
                y += 14;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.max_health"),
                        formatStatBonus(ClientRpgStatsData.finalMaxHealth, ClientRpgStatsData.flatHealth, ClientRpgStatsData.pctHealth, false), 0xFFFF5555);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.lifesteal"),
                        formatStatBonus(ClientRpgStatsData.finalLifesteal, ClientRpgStatsData.finalLifesteal, 0.0, true), 0xFFFF7096);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.luck"),
                        formatStatBonus(ClientRpgStatsData.finalLuck, ClientRpgStatsData.finalLuck, 0.0, false), 0xFF66FF99);
            }
            case 1 -> {
                g.text(font, Component.translatable("gui.wereworld.stats_group.attack"), px + 8, y, 0xFFFFB74D, true);
                y += 14;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.attack"),
                        formatStatBonus(ClientRpgStatsData.finalAttack, ClientRpgStatsData.flatAttack, ClientRpgStatsData.pctAttack, false), 0xFFFF9800);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.piercing"),
                        formatStatBonus(ClientRpgStatsData.finalPiercing, ClientRpgStatsData.flatPiercing, ClientRpgStatsData.pctPiercing, true), 0xFFCE93D8);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.crit_chance"),
                        formatStatBonus(ClientRpgStatsData.finalCritChance, ClientRpgStatsData.flatCritChance, ClientRpgStatsData.pctCritChance, true), 0xFFFFEE58);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.crit_damage"),
                        formatStatBonus(ClientRpgStatsData.finalCritDamage, ClientRpgStatsData.flatCritDamage, ClientRpgStatsData.pctCritDamage, true), 0xFFFF5252);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.damage_dealt"),
                        String.format(Locale.ROOT, "+%.1f%%", ClientRpgStatsData.finalDamageDealt), 0xFFFF7043);
            }
            case 2 -> {
                g.text(font, Component.translatable("gui.wereworld.stats_group.defense"), px + 8, y, 0xFF81D4FA, true);
                y += 14;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.defense"),
                        formatStatBonus(ClientRpgStatsData.finalDefense, ClientRpgStatsData.flatDefense, ClientRpgStatsData.pctDefense, false), 0xFF55CCFF);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.resistance"),
                        formatStatBonus(ClientRpgStatsData.finalResistance, ClientRpgStatsData.flatResistance, ClientRpgStatsData.pctResistance, true), 0xFF66BB6A);
                y += step;
                double def = ClientRpgStatsData.finalDefense;
                double toughness = mcPlayer != null ? mcPlayer.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS) : 0.0;
                double refDamage = 10.0;
                double effectiveArmorPts = Math.min(20.0, Math.max(def / 5.0, def - refDamage / (2.0 + toughness / 4.0)));
                double armorRed = Math.clamp(effectiveArmorPts / 25.0, 0.0, 0.80);

                double resPct = Math.clamp(ClientRpgStatsData.finalResistance, 0.0, 95.0) / 100.0;
                double dietDr = switch (com.wereworld.nutrition.NutritionManager.clientDietType) {
                    case BALANCED -> 0.10;
                    case VEGETARIAN -> 0.15;
                    default -> 0.0;
                };
                double totalDmgRed = (1.0 - (1.0 - armorRed) * (1.0 - resPct) * (1.0 - dietDr)) * 100.0;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.damage_reduction"),
                        String.format(Locale.ROOT, "%.1f%%", totalDmgRed), 0xFF4DD0E1);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.deep_wounds"),
                        String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalDeepWounds), 0xFF66BB6A);
                y += step;
                drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.crit_resistance"),
                        String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalCritResistance), 0xFF38BDF8);
            }
            case 3 -> {
                renderActiveSetsSection(g, font, mcPlayer, px, y, step);
            }
            case 4 -> {
                g.text(font, Component.translatable("gui.wereworld.stats_skills_header"), px + 8, y, 0xFFE1BEE7, true);
                y += 14;
                drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_apex"),
                        ClientRpgStatsData.hasApexPassive, 0);
                y += step;
                drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_spirit"),
                        ClientRpgStatsData.hasSpiritMagic, 0);
                y += step;
                drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_wall"),
                        ClientRpgStatsData.hasImmovableWall, ClientRpgStatsData.fortressCooldownTicks);
                y += step;
                drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_okami"),
                        ClientRpgStatsData.hasOkamiGod, ClientRpgStatsData.okamiCooldownTicks);
            }
            default -> {
                Component formComp = ClientLycanthropyData.isTransformed
                        ? Component.translatable(ClientLycanthropyData.isAlpha ? "hud.wereworld.alpha" : "hud.wereworld.savage")
                        : Component.translatable("hud.wereworld.human");
                g.text(font, formComp, px + 6, y, ClientLycanthropyData.isAlpha ? 0xFFFBBF24 : 0xFFFB7185, true);
                y += 14;

                int karma = ClientLycanthropyData.karma;
                String karmaSigned = String.format(Locale.ROOT, "%+d", karma);
                Component karmaComp = karma >= 20
                        ? Component.translatable("hud.wereworld.karma_protector", karmaSigned)
                        : (karma <= -20
                            ? Component.translatable("hud.wereworld.karma_predator", karmaSigned)
                            : Component.translatable("hud.wereworld.karma_neutral", karmaSigned));
                g.text(font, karmaComp, px + 6, y, 0xFFE2E8F0, false);
                y += step;

                Component levelsComp = Component.translatable("hud.wereworld.path_levels",
                        ClientLycanthropyData.controlLevel, ClientLycanthropyData.wildLevel);
                g.text(font, levelsComp, px + 6, y, 0xFF7DD3FC, false);
                y += step;

                if (ClientLycanthropyData.isTransformed) {
                    double spdBonus = 50.0 + (ClientLycanthropyData.alphaSpd * 1.5);
                    int extraAtk = ClientLycanthropyData.alphaAtk + (ClientLycanthropyData.wildLevel >= 5 ? 2 : 0);
                    int reach = ClientLycanthropyData.isAlpha ? 5 : 3;
                    String bonusText = String.format(Locale.ROOT, "⚔+%.0f ⚡+%.0f%% 🖐+%dm 🛡+%d",
                            (double) extraAtk, spdBonus, reach, ClientLycanthropyData.alphaDef);
                    g.text(font, Component.literal(bonusText), px + 6, y, 0xFFFDE047, true);
                } else {
                    int extraHp = (ClientLycanthropyData.controlLevel >= 5 ? 2 : 0) + ClientLycanthropyData.alphaHp;
                    g.text(font, Component.translatable("hud.wereworld.human_bonus", extraHp), px + 6, y, 0xFFA5D6A7, false);
                }
                y += step;

                if (mcPlayer != null) {
                    StringBuilder effSb = new StringBuilder();
                    for (var eff : mcPlayer.getActiveEffects()) {
                        var h = eff.getEffect();
                        if (h.is(com.wereworld.registry.ModMobEffects.LYCANTHROPY_INFECTION.getId())) effSb.append("Infección ");
                        else if (h.is(com.wereworld.registry.ModMobEffects.LYCANTHROPY_RESISTANCE.getId())) effSb.append("Res.Lic ");
                        else if (h.is(com.wereworld.registry.ModMobEffects.SILVER_POISON.getId())) effSb.append("Plata ");
                        else if (h.is(com.wereworld.registry.ModMobEffects.ANTISEPTIC_PROTECTION.getId())) effSb.append("Antisépt. ");
                        else if (h.is(com.wereworld.registry.ModMobEffects.BURNING_PURIFICATION.getId())) effSb.append("Purif. ");
                    }
                    if (!effSb.isEmpty()) {
                        g.text(font, Component.literal("§d" + effSb.toString().trim()), px + 6, y, 0xFFE9D5FF, false);
                        y += 12;
                    }
                }

                // Sección Corrupción Lunar + descripción de la etapa activa (y tooltip con las 6 etapas)
                int corrY = y + 2;
                int stIdx = Math.clamp(ClientCorruptionData.stage, 0, 6);
                String stName = Component.translatable("hud.wereworld.corruption_stage.name." + stIdx).getString();
                String corrTitle = String.format(Locale.ROOT, "%s: %.1f%% (%d/6 · %s)",
                        Component.translatable("gui.wereworld.corruption_header").getString(),
                        ClientCorruptionData.corruption, stIdx, stName);
                int corrCol = stIdx >= 5 ? 0xFFA855F7 : (stIdx >= 3 ? 0xFFFB7185 : 0xFFE2E8F0);
                var titleLines = font.split(Component.literal(corrTitle), panelW - 14);
                int titleShown = Math.min(2, titleLines.size());
                for (int i = 0; i < titleShown; i++) {
                    g.text(font, titleLines.get(i), px + 6, corrY + i * 10, corrCol, true);
                }
                int descY = corrY + titleShown * 10 + 1;
                var wrapped = font.split(Component.translatable("hud.wereworld.corruption_stage.desc." + stIdx), panelW - 14);
                int shown = Math.min(2, wrapped.size());
                for (int i = 0; i < shown; i++) {
                    g.text(font, wrapped.get(i), px + 6, descY + i * 9, 0xFF94A3B8, false);
                }

                int mx = event.getMouseX();
                int my = event.getMouseY();
                if (mx >= px + 4 && mx <= px + panelW - 4 && my >= corrY - 2 && my <= py + panelH - 4) {
                    java.util.List<net.minecraft.util.FormattedCharSequence> lines = new java.util.ArrayList<>();
                    for (int s = 1; s <= 6; s++) {
                        String nm = Component.translatable("hud.wereworld.corruption_stage.name." + s).getString();
                        String ds = Component.translatable("hud.wereworld.corruption_stage.desc." + s).getString();
                        String prefix = (s == stIdx ? "§d▶ " : "§7") + "E" + s + " (" + nm + "): §f" + ds;
                        lines.addAll(font.split(Component.literal(prefix), 220));
                    }
                    g.setTooltipForNextFrame(font, lines, mx, my);
                }
            }
        }
    }

    private static void renderActiveSetsSection(GuiGraphicsExtractor g, Font font, net.minecraft.world.entity.player.Player player,
                                                int px, int y, int step) {
        g.text(font, Component.literal("— Sets Equipados —"), px + 8, y, 0xFF22D3EE, true);
        y += 14;
        boolean any = false;

        if (ClientRpgStatsData.ironSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.ironSetPieces;
            int pct = n >= 6 ? 70 : (n >= 4 ? 45 : 20);
            g.text(font, String.format(Locale.ROOT, "Hierro %d/6: Golpe Blindado", n), px + 6, y, 0xFFE2E8F0, true);
            y += 10;
            g.text(font, String.format(Locale.ROOT, " +%d%% Def | Atq=0 | Daño=%.1f", pct, ClientRpgStatsData.finalDefense), px + 6, y, 0xFF94A3B8, false);
            y += 13;
        }
        if (ClientRpgStatsData.goldSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.goldSetPieces;
            g.text(font, String.format(Locale.ROOT, "Oro %d/6: 7 de la Suerte", n), px + 6, y, 0xFFFACC15, true);
            y += 10;
            g.text(font, String.format(Locale.ROOT, " +%.0f%% Drops (Min/Jefes) | Crit=0", ClientRpgStatsData.luckySevenDropBonusPct), px + 6, y, 0xFFFDE047, false);
            y += 13;
        }
        if (ClientRpgStatsData.diamondSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.diamondSetPieces;
            g.text(font, String.format(Locale.ROOT, "Diamante %d/6: Dureza", n), px + 6, y, 0xFF38BDF8, true);
            y += 10;
            g.text(font, String.format(Locale.ROOT, " Perf %.0f%% | Rango +%.1fm (AoE)", ClientRpgStatsData.finalPiercing, ClientRpgStatsData.diamondBonusRange), px + 6, y, 0xFF7DD3FC, false);
            y += 13;
        }
        if (ClientRpgStatsData.netheriteSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.netheriteSetPieces;
            double dmg30 = (player != null ? player.getMaxHealth() : ClientRpgStatsData.finalMaxHealth) * 0.30;
            g.text(font, String.format(Locale.ROOT, "Netherite %d/6: Vitalidad", n), px + 6, y, 0xFFF87171, true);
            y += 10;
            g.text(font, String.format(Locale.ROOT, " Base=%.1f (30%%HP) | Ignora Def", dmg30), px + 6, y, 0xFFFCA5A5, false);
            y += 13;
        }
        if (ClientRpgStatsData.wolfiteSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.wolfiteSetPieces;
            String absState = ClientRpgStatsData.finalCritDamage > 400.0 ? "Abs 5% ON" : "Abs >400%DC";
            g.text(font, String.format(Locale.ROOT, "Wolfita %d/6: Desatada", n), px + 6, y, 0xFFFB7185, true);
            y += 10;
            g.text(font, String.format(Locale.ROOT, " Res.Crít %.0f%% | %s", ClientRpgStatsData.finalCritResistance, absState), px + 6, y, 0xFFFDA4AF, false);
            y += 13;
        }
        if (ClientRpgStatsData.trueWolfiteSetPieces >= 2) {
            any = true;
            int n = ClientRpgStatsData.trueWolfiteSetPieces;
            int pct = n >= 6 ? 25 : (n >= 4 ? 14 : 8);
            g.text(font, String.format(Locale.ROOT, "Wolfita V. %d/6: Unidad", n), px + 6, y, 0xFFC084FC, true);
            y += 10;
            g.text(font, String.format(Locale.ROOT, " +%d%% Todas Stats (Máx 300%%)", pct), px + 6, y, 0xFFE9D5FF, false);
            y += 13;
        }

        if (!any) {
            g.text(font, Component.literal("Sin Set Activo (2/4/6)"), px + 6, y, 0xFF94A3B8, false);
            y += step;
            g.text(font, String.format(Locale.ROOT, "Fe:%d Au:%d Dia:%d Neth:%d",
                    ClientRpgStatsData.ironSetPieces, ClientRpgStatsData.goldSetPieces,
                    ClientRpgStatsData.diamondSetPieces, ClientRpgStatsData.netheriteSetPieces), px + 6, y, 0xFF64748B, false);
            y += step;
            g.text(font, String.format(Locale.ROOT, "Wolf:%d WolfV:%d",
                    ClientRpgStatsData.wolfiteSetPieces, ClientRpgStatsData.trueWolfiteSetPieces), px + 6, y, 0xFF64748B, false);
        }
    }

    private static void renderRpgMenuSection(GuiGraphicsExtractor g, Font font, net.minecraft.world.entity.player.Player player,
                                             int px, int py, double mx, double my) {
        com.wereworld.client.gui.GothicUiHelper.drawGothicWindow(g, px, py, 176, 166, 0xFFA855F7);
        g.text(font, Component.literal("✦ Menú RPG WereWorld"), px + 8, py + 6, 0xFFFDE047, true);

        // Sección 1: Personaje y Combate
        g.text(font, Component.literal("▸ Personaje y Combate"), px + 8, py + 20, 0xFF38BDF8, true);
        drawMenuCard(g, font, px + 8, py + 31, 78, 16, Component.translatable("gui.wereworld.skills_button"), 0xFF38BDF8, mx, my);
        drawMenuCard(g, font, px + 90, py + 31, 78, 16, Component.translatable("gui.wereworld.gear_button"), 0xFF38BDF8, mx, my);
        drawMenuCard(g, font, px + 8, py + 50, 78, 16, Component.translatable("gui.wereworld.nutrition_button"), 0xFFF97316, mx, my);
        drawMenuCard(g, font, px + 90, py + 50, 78, 16, Component.translatable("gui.wereworld.vision_button"), 0xFFE11D48, mx, my);

        // Sección 2: Mundo y Progreso
        g.text(font, Component.literal("▸ Mundo y Progreso"), px + 8, py + 72, 0xFFF59E0B, true);
        drawMenuCard(g, font, px + 8, py + 83, 78, 16, Component.translatable("gui.wereworld.codex_button"), 0xFFF59E0B, mx, my);
        drawMenuCard(g, font, px + 90, py + 83, 78, 16, Component.translatable("gui.wereworld.journal_button"), 0xFF22C55E, mx, my);
        drawMenuCard(g, font, px + 8, py + 102, 78, 16, Component.translatable("gui.wereworld.achievements_button"), 0xFFFACC15, mx, my);
        drawMenuCard(g, font, px + 90, py + 102, 78, 16, Component.translatable("gui.wereworld.difficulty_button"), 0xFFA855F7, mx, my);

        // Sección 3: Sistema e Interfaz
        g.text(font, Component.literal("▸ Sistema e Interfaz"), px + 8, py + 124, 0xFFA855F7, true);
        drawMenuCard(g, font, px + 8, py + 135, 78, 16, Component.literal("Editor HUD"), 0xFF38BDF8, mx, my);
        if (player != null && player.isCreative()) {
            drawMenuCard(g, font, px + 90, py + 135, 78, 16, Component.translatable("gui.wereworld.creative_stats_button"), 0xFFFACC15, mx, my);
        } else {
            drawMenuCard(g, font, px + 90, py + 135, 78, 16, Component.translatable("gui.wereworld.faction_button"), 0xFFF59E0B, mx, my);
        }
    }

    private static void drawMenuCard(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h,
                                     Component label, int accent, double mx, double my) {
        boolean hover = inBox(mx, my, x, y, w, h);
        com.wereworld.client.gui.GothicUiHelper.drawGothicBadge(g, x, y, w, h, hover ? 0xFFF8FAFC : accent, hover ? 255 : 220);
        if (hover) {
            g.fill(x + 3, y + 1, x + w - 1, y + h - 1, 0x2238BDF8);
        }
        int lw = font.width(label);
        int maxW = Math.max(8, w - 8);
        if (lw > maxW) {
            float sc = (float) maxW / (float) lw;
            g.pose().pushMatrix();
            g.pose().translate(x + 4.0F, y + 4.0F + (1.0F - sc) * 4.0F);
            g.pose().scale(sc, sc);
            g.text(font, label, 0, 0, hover ? 0xFFFFFFFF : 0xFFE2E8F0, true);
            g.pose().popMatrix();
        } else {
            g.text(font, label, x + 3 + (w - 4 - lw) / 2, y + 4, hover ? 0xFFFFFFFF : 0xFFE2E8F0, true);
        }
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

    private static void drawStatRow(GuiGraphicsExtractor g, Font font, int px, int panelW, int y, Component label, String value, int valColor) {
        g.text(font, label, px + 6, y, 0xFFD0D7DE, false);
        int vw = font.width(value);
        g.text(font, value, px + panelW - 6 - vw, y, valColor, true);
    }

    private static void drawSkillLine(GuiGraphicsExtractor g, Font font, int px, int panelW, int y, Component name, boolean owned, int cdTicks) {
        g.text(font, name, px + 6, y, owned ? 0xFFA5D6A7 : 0xFF6E7681, false);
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
        int sw = font.width(status);
        g.text(font, status, px + panelW - 6 - sw, y, col, true);
    }

    // La placa de vida del objetivo en forma licántropa ahora se renderiza mediante WereWorldHudOverlays.TargetPlateOverlay en Unlimited API.
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
    }

    private static LivingEntity findLookedAtEntity(Minecraft mc, double range) {
        if (mc.crosshairPickEntity instanceof LivingEntity living) {
            return living;
        }
        var cam = mc.getCameraEntity();
        if (cam == null) return null;

        Vec3 eyePos = cam.getEyePosition(1.0F);
        Vec3 lookVec = cam.getViewVector(1.0F);
        Vec3 endPos = eyePos.add(lookVec.scale(range));
        AABB searchBox = cam.getBoundingBox().expandTowards(lookVec.scale(range)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                cam, eyePos, endPos, searchBox,
                e -> !e.isSpectator() && e.isPickable() && e instanceof LivingEntity,
                range * range);
        return (hit != null && hit.getEntity() instanceof LivingEntity living) ? living : null;
    }
}
