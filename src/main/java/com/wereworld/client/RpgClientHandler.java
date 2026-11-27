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

        int panelW = 166;
        int panelH = 228;
        int px = left - panelW - 4;
        // Si el libro de recetas desplazó el inventario hacia la derecha, ubicar Stats a la derecha
        if (left > (inv.width - 176) / 2 + 10 || px < 4) {
            px = left + 176 + 4;
        }
        int py = Math.max(4, top - 12);

        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = Minecraft.getInstance().font;

        // Fondo oscuro RPG elegante
        g.fill(px, py, px + panelW, py + panelH, 0xEE10131A);
        g.fill(px - 1, py - 1, px + panelW + 1, py, 0xFF6B4C9A);
        g.fill(px - 1, py + panelH, px + panelW + 1, py + panelH + 1, 0xFF6B4C9A);
        g.fill(px - 1, py, px, py + panelH, 0xFF6B4C9A);
        g.fill(px + panelW, py, px + panelW + 1, py + panelH, 0xFF6B4C9A);

        g.text(font, Component.translatable("gui.wereworld.stats_title"), px + 6, py + 6, 0xFFFFD54F, true);
        g.fill(px + 5, py + 17, px + panelW - 5, py + 18, 0xFF3A3F4B);

        int y = py + 22;
        int step = 14;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.max_health"),
                String.format(Locale.ROOT, "%.1f", ClientRpgStatsData.finalMaxHealth), 0xFFFF5555);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.defense"),
                String.format(Locale.ROOT, "%.1f", ClientRpgStatsData.finalDefense), 0xFF55CCFF);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.attack"),
                String.format(Locale.ROOT, "%.1f", ClientRpgStatsData.finalAttack), 0xFFFF9800);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.resistance"),
                String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalResistance), 0xFF66BB6A);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.piercing"),
                String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalPiercing), 0xFFCE93D8);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.crit_chance"),
                String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalCritChance), 0xFFFFEE58);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.crit_damage"),
                String.format(Locale.ROOT, "+%.0f%%", ClientRpgStatsData.finalCritDamage), 0xFFFF5252);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.luck"),
                String.format(Locale.ROOT, "%.1f", ClientRpgStatsData.finalLuck), 0xFF66FF99);
        y += step;
        drawStatRow(g, font, px, panelW, y, Component.translatable("stat.wereworld.lifesteal"),
                String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalLifesteal), 0xFFFF7096);

        // Sección de Habilidades Adquiridas y Cooldowns
        y += step + 2;
        g.fill(px + 5, y, px + panelW - 5, y + 1, 0xFF3A3F4B);
        y += 4;
        g.text(font, Component.translatable("gui.wereworld.stats_skills_header"), px + 6, y, 0xFFE1BEE7, true);
        y += 12;

        drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_apex"),
                ClientRpgStatsData.hasApexPassive, 0);
        y += 12;
        drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_spirit"),
                ClientRpgStatsData.hasSpiritMagic, 0);
        y += 12;
        drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_wall"),
                ClientRpgStatsData.hasImmovableWall, ClientRpgStatsData.fortressCooldownTicks);
        y += 12;
        drawSkillLine(g, font, px, panelW, y, Component.translatable("gui.wereworld.skill.short_okami"),
                ClientRpgStatsData.hasOkamiGod, ClientRpgStatsData.okamiCooldownTicks);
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
