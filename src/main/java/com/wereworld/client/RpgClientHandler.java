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

    private static boolean showStatsWindow = true;
    private static Field leftPosField;
    private static Field topPosField;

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

        Button skillsBtn = Button.builder(Component.translatable("gui.wereworld.skills_button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player != null && mc.getConnection() != null) {
                        mc.getConnection().sendCommand("wereworld skills");
                    }
                })
                .bounds(left + 12, top - 16, 60, 14)
                .build();
        event.addListener(skillsBtn);

        Button gearBtn = Button.builder(Component.translatable("gui.wereworld.gear_button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player != null && mc.getConnection() != null) {
                        mc.getConnection().sendCommand("wereworld gear");
                    }
                })
                .bounds(left + 76, top - 16, 48, 14)
                .build();
        event.addListener(gearBtn);

        Button toggleBtn = Button.builder(Component.translatable("gui.wereworld.stats_button"), b -> showStatsWindow = !showStatsWindow)
                .bounds(left + 128, top - 16, 48, 14)
                .build();
        event.addListener(toggleBtn);

        Button codexBtn = Button.builder(Component.translatable("gui.wereworld.codex_button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc != null && mc.gui != null) {
                        mc.gui.setScreen(new com.wereworld.client.gui.WereWorldCodexScreen());
                    }
                })
                .bounds(left + 12, top - 32, 60, 14)
                .build();
        event.addListener(codexBtn);

        Button journalBtn = Button.builder(Component.translatable("gui.wereworld.journal_button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc != null && mc.gui != null) {
                        mc.gui.setScreen(new com.wereworld.client.gui.ExplorationJournalScreen());
                    }
                })
                .bounds(left + 76, top - 32, 60, 14)
                .build();
        event.addListener(journalBtn);

        Button dietBtn = Button.builder(Component.translatable("gui.wereworld.nutrition_button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc != null && mc.gui != null) {
                        mc.gui.setScreen(new com.wereworld.client.gui.NutritionTableScreen(inv));
                    }
                })
                .bounds(left + 12, top - 48, 44, 14)
                .build();
        event.addListener(dietBtn);

        Button visionBtn = Button.builder(Component.translatable("gui.wereworld.vision_button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc != null && mc.gui != null) {
                        mc.gui.setScreen(new com.wereworld.client.gui.PredatorVisionScreen(inv));
                    }
                })
                .bounds(left + 58, top - 48, 48, 14)
                .build();
        event.addListener(visionBtn);

        Button diffBtn = Button.builder(Component.translatable("gui.wereworld.difficulty_button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc != null && mc.gui != null) {
                        mc.gui.setScreen(new com.wereworld.client.gui.WorldDifficultyScreen(inv));
                    }
                })
                .bounds(left + 108, top - 48, 56, 14)
                .build();
        event.addListener(diffBtn);

        Button achBtn = Button.builder(Component.translatable("gui.wereworld.achievements_button"), b -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc != null && mc.gui != null) {
                        mc.gui.setScreen(new com.wereworld.client.gui.AchievementsScreen(inv));
                    }
                })
                .bounds(left + 140, top - 32, 48, 14)
                .build();
        event.addListener(achBtn);

        Minecraft mcCheck = Minecraft.getInstance();
        if (mcCheck.player != null && mcCheck.player.isCreative()) {
            Button creativeBtn = Button.builder(Component.translatable("gui.wereworld.creative_stats_button"), b -> {
                        Minecraft mc = Minecraft.getInstance();
                        if (mc != null && mc.gui != null && mc.player != null && mc.player.isCreative()) {
                            mc.gui.setScreen(new com.wereworld.client.gui.CreativeStatsScreen(inv));
                        }
                    })
                    .bounds(left + 166, top - 48, 52, 14)
                    .build();
            event.addListener(creativeBtn);
        }
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!showStatsWindow || !(event.getScreen() instanceof InventoryScreen inv)) {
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

        int panelW = 204;
        int panelH = 292;
        int px = left - panelW - 4;
        // Si el libro de recetas desplazó el inventario o no cabe a la izquierda, colocar a la derecha sin solapar el inventario
        if (left > (inv.width - 176) / 2 + 10 || px < 4) {
            int rightPx = left + 176 + 4;
            if (rightPx + panelW <= inv.width - 4) {
                px = rightPx;
            } else {
                px = Math.max(4, left - panelW - 4);
            }
        }
        int py = Math.max(4, top - 28);

        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = Minecraft.getInstance().font;

        // Fondo oscuro RPG elegante
        g.fill(px, py, px + panelW, py + panelH, 0xEE10131A);
        g.fill(px - 1, py - 1, px + panelW + 1, py, 0xFF6B4C9A);
        g.fill(px - 1, py + panelH, px + panelW + 1, py + panelH + 1, 0xFF6B4C9A);
        g.fill(px - 1, py, px, py + panelH, 0xFF6B4C9A);
        g.fill(px + panelW, py, px + panelW + 1, py + panelH, 0xFF6B4C9A);

        g.text(font, Component.translatable("gui.wereworld.stats_title"), px + 6, py + 5, 0xFFFFD54F, true);
        g.fill(px + 5, py + 15, px + panelW - 5, py + 16, 0xFF3A3F4B);

        int y = py + 19;
        int step = 12;

        // GRUPO 1: STATS DE VIDA
        g.text(font, Component.translatable("gui.wereworld.stats_group.life"), px + 6, y, 0xFFFF8A80, true);
        y += 11;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.max_health"),
                formatStatBonus(ClientRpgStatsData.finalMaxHealth, ClientRpgStatsData.flatHealth, ClientRpgStatsData.pctHealth, false), 0xFFFF5555);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.lifesteal"),
                formatStatBonus(ClientRpgStatsData.finalLifesteal, ClientRpgStatsData.finalLifesteal, 0.0, true), 0xFFFF7096);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.luck"),
                formatStatBonus(ClientRpgStatsData.finalLuck, ClientRpgStatsData.finalLuck, 0.0, false), 0xFF66FF99);
        y += step + 3;

        // GRUPO 2: STATS DE ATAQUE
        g.text(font, Component.translatable("gui.wereworld.stats_group.attack"), px + 6, y, 0xFFFFB74D, true);
        y += 11;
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
        y += step + 3;

        // GRUPO 3: STATS DE DEFENSA
        g.text(font, Component.translatable("gui.wereworld.stats_group.defense"), px + 6, y, 0xFF81D4FA, true);
        y += 11;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.defense"),
                formatStatBonus(ClientRpgStatsData.finalDefense, ClientRpgStatsData.flatDefense, ClientRpgStatsData.pctDefense, false), 0xFF55CCFF);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.resistance"),
                formatStatBonus(ClientRpgStatsData.finalResistance, ClientRpgStatsData.flatResistance, ClientRpgStatsData.pctResistance, true), 0xFF66BB6A);
        y += step;
        var mcPlayer = Minecraft.getInstance().player;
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

        // Sección de Habilidades Adquiridas y Cooldowns
        y += step + 4;
        g.fill(px + 5, y, px + panelW - 5, y + 1, 0xFF3A3F4B);
        y += 4;
        g.text(font, Component.translatable("gui.wereworld.stats_skills_header"), px + 6, y, 0xFFE1BEE7, true);
        y += 11;

        drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_apex"),
                ClientRpgStatsData.hasApexPassive, 0);
        y += 11;
        drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_spirit"),
                ClientRpgStatsData.hasSpiritMagic, 0);
        y += 11;
        drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_wall"),
                ClientRpgStatsData.hasImmovableWall, ClientRpgStatsData.fortressCooldownTicks);
        y += 11;
        drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_okami"),
                ClientRpgStatsData.hasOkamiGod, ClientRpgStatsData.okamiCooldownTicks);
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

    // =========================================================================
    // CUADRO DE VIDA DEL OBJETIVO AL MIRAR FIJAMENTE EN FORMA LICÁNTROPA
    // =========================================================================
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!ClientLycanthropyData.isTransformed) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null || mc.level == null) {
            return;
        }

        LivingEntity target = findLookedAtEntity(mc, 24.0);
        if (target == null || !target.isAlive() || target instanceof ArmorStand) {
            return;
        }

        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = mc.font;
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        float hp = Math.max(0.0F, target.getHealth());
        float maxHp = Math.max(1.0F, target.getMaxHealth());
        float ratio = Math.clamp(hp / maxHp, 0.0F, 1.0F);

        Component name = target.getDisplayName();
        String hpText = String.format(Locale.ROOT, "%.1f / %.1f ♥", hp, maxHp);

        int boxW = Math.max(126, Math.max(font.width(name), font.width(hpText)) + 16);
        int boxH = 30;
        int bx = (screenW - boxW) / 2;
        int by = (screenH / 2) - 46;

        g.fill(bx, by, bx + boxW, by + boxH, 0xDD120508);
        int borderCol = ClientLycanthropyData.isAlpha ? 0xFFDAA520 : 0xFFCC2222;
        g.fill(bx - 1, by - 1, bx + boxW + 1, by, borderCol);
        g.fill(bx - 1, by + boxH, bx + boxW + 1, by + boxH + 1, borderCol);
        g.fill(bx - 1, by, bx, by + boxH, borderCol);
        g.fill(bx + boxW, by, bx + boxW + 1, by + boxH, borderCol);

        int nameW = font.width(name);
        g.text(font, name, bx + (boxW - nameW) / 2, by + 3, 0xFFFFFFFF, true);

        int barX = bx + 6;
        int barY = by + 13;
        int barW = boxW - 12;
        g.fill(barX, barY, barX + barW, barY + 5, 0xFF2B1115);
        int fillW = (int) (barW * ratio);
        if (fillW > 0) {
            int barCol = ratio > 0.5F ? 0xFF4CAF50 : (ratio > 0.25F ? 0xFFFF9800 : 0xFFE53935);
            g.fill(barX, barY, barX + fillW, barY + 5, barCol);
        }

        int hpW = font.width(hpText);
        g.text(font, hpText, bx + (boxW - hpW) / 2, by + 20, 0xFFFFD5D5, true);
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
