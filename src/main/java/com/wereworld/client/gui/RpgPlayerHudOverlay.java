package com.wereworld.client.gui;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.client.ClientProgressionData;
import com.wereworld.client.ClientRpgStatsData;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Vector3fc;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Interfaz principal RPG del jugador:
 * 1. Reemplaza las barras vanilla de Vida, Armadura y Hambre por barras numéricas exactas.
 * 2. Renderiza indicadores flotantes de daño al golpear (blanco = simple, dorado brillante = crítico).
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class RpgPlayerHudOverlay {

    private record FloatingDamage(double x, double y, double z, float amount, boolean isCrit, long createdAtMs) {}
    private record StatusAlert(String key, String label, int colorRgb, long expiresAtMs) {}

    private static final Identifier RPG_HUD_TEX = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/gui/rpg_hud.png");
    private static final List<FloatingDamage> DAMAGE_NUMBERS = new CopyOnWriteArrayList<>();
    private static final List<StatusAlert> STATUS_ALERTS = new CopyOnWriteArrayList<>();
    private static final long INDICATOR_LIFETIME_MS = 1000L;
    private static long hudShakeUntilMs = 0L;
    private static int hudShakeIntensity = 0;

    public static void triggerHudShake(int ticks, int intensity) {
        hudShakeUntilMs = System.currentTimeMillis() + Math.max(200L, ticks * 50L);
        hudShakeIntensity = Math.max(1, intensity);
    }

    public static void addStatusAlert(String key, String label, int colorRgb, int durationMs) {
        long now = System.currentTimeMillis();
        STATUS_ALERTS.removeIf(a -> a.key().equals(key) || a.expiresAtMs() <= now);
        if (STATUS_ALERTS.size() >= 6) {
            STATUS_ALERTS.remove(0);
        }
        STATUS_ALERTS.add(new StatusAlert(key, label, colorRgb, now + Math.max(800, durationMs)));
    }

    public static void addDamageIndicator(double x, double y, double z, float amount, boolean isCrit) {
        if (DAMAGE_NUMBERS.size() >= 32) {
            DAMAGE_NUMBERS.remove(0);
        }
        double jitterX = (Math.random() - 0.5) * 0.35;
        double jitterZ = (Math.random() - 0.5) * 0.35;
        DAMAGE_NUMBERS.add(new FloatingDamage(x + jitterX, y, z + jitterZ, amount, isCrit, System.currentTimeMillis()));
    }

    @SubscribeEvent
    public static void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
        if (!com.wereworld.Config.VITAL_HUD_ENABLED.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) {
            return;
        }
        Identifier layer = event.getName();
        if (layer.equals(VanillaGuiLayers.PLAYER_HEALTH)
                || layer.equals(VanillaGuiLayers.ARMOR_LEVEL)
                || layer.equals(VanillaGuiLayers.FOOD_LEVEL)
                || layer.equals(VanillaGuiLayers.AIR_LEVEL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }
        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = mc.font;
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        boolean shaking = System.currentTimeMillis() < hudShakeUntilMs && hudShakeIntensity > 0;
        if (shaking) {
            float ox = (float) ((Math.random() * 2.0 - 1.0) * hudShakeIntensity);
            float oy = (float) ((Math.random() * 2.0 - 1.0) * hudShakeIntensity);
            g.pose().pushMatrix();
            g.pose().translate(ox, oy);
        }

        // 1. Indicadores flotantes de daño en pantalla y alertas de activación de efectos
        renderFloatingDamageNumbers(g, font, mc, screenW, screenH);
        renderStatusAlerts(g, font, screenW, screenH);
        renderNyxarEntranceIndicator(g, font, mc.player, screenW);

        // 2. Barras RPG modernas de Vida, Armadura, Hambre y Módulos configurables
        if (com.wereworld.Config.VITAL_HUD_ENABLED.get() && mc.gameMode != null && mc.gameMode.canHurtPlayer()) {
            float scale = (float) Math.clamp(com.wereworld.Config.HUD_SCALE.get(), 0.65, 1.50);
            int sW = Math.max(1, Math.round(screenW / scale));
            int sH = Math.max(1, Math.round(screenH / scale));
            g.pose().pushMatrix();
            g.pose().scale(scale, scale);
            renderRpgVitalBars(g, font, mc.player, sW, sH);
            if (com.wereworld.Config.HUD_SHOW_COMBAT.get()) {
                renderCombatIndicators(g, font, sW, sH);
            }
            if (com.wereworld.Config.HUD_SHOW_DURABILITY.get()) {
                renderEquipmentDurability(g, font, mc.player, sW, sH);
            }
            g.pose().popMatrix();
        }

        if (shaking) {
            g.pose().popMatrix();
        }
    }

    private static void renderNyxarEntranceIndicator(GuiGraphicsExtractor g, Font font, Player player, int screenW) {
        if (!ClientRpgStatsData.hasNyxarEntrance) return;
        double dx = (ClientRpgStatsData.nyxarX + 0.5) - player.getX();
        double dz = (ClientRpgStatsData.nyxarZ + 0.5) - player.getZ();
        int dist = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
        // Ángulo relativo respecto a la orientación horizontal del jugador
        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
        double rel = net.minecraft.util.Mth.wrapDegrees(targetYaw - player.getYRot());
        String arrow;
        if (rel >= -22.5 && rel < 22.5) arrow = "↑";
        else if (rel >= 22.5 && rel < 67.5) arrow = "↗";
        else if (rel >= 67.5 && rel < 112.5) arrow = "→";
        else if (rel >= 112.5 && rel < 157.5) arrow = "↘";
        else if (rel >= -67.5 && rel < -22.5) arrow = "↖";
        else if (rel >= -112.5 && rel < -67.5) arrow = "←";
        else if (rel >= -157.5 && rel < -112.5) arrow = "↙";
        else arrow = "↓";

        int dy = ClientRpgStatsData.nyxarY - player.getBlockY();
        String vArrow = dy > 4 ? " ▲" : (dy < -4 ? " ▼" : "");
        String label = "⛩ Nyxar " + dist + "m " + arrow + vArrow;
        int w = font.width(label) + 14;
        int x = (screenW - w) / 2;
        int y = 24;
        GothicUiHelper.drawGothicBadge(g, x, y, w, 13, 0xFFA855F7, 220);
        drawCenteredText(g, font, label, x, y + 3, w, 0xFFE9D5FF);
    }

    private static void renderStatusAlerts(GuiGraphicsExtractor g, Font font, int screenW, int screenH) {
        if (STATUS_ALERTS.isEmpty()) return;
        long now = System.currentTimeMillis();
        STATUS_ALERTS.removeIf(a -> a.expiresAtMs() <= now);
        int baseX = screenW - 10;
        int baseY = screenH / 2 - (STATUS_ALERTS.size() * 16) / 2;
        int idx = 0;
        for (StatusAlert alert : STATUS_ALERTS) {
            long rem = alert.expiresAtMs() - now;
            int alpha = rem < 400L ? Math.max(30, (int) (255 * (rem / 400.0))) : 230;
            int rgb = alert.colorRgb() & 0x00FFFFFF;
            int textCol = (alpha << 24) | 0xF8FAFC;
            int w = font.width(alert.label()) + 16;
            int x = Math.max(4, baseX - w);
            int y = baseY + idx * 17;
            GothicUiHelper.drawGothicBadge(g, x, y, w, 14, rgb, alpha);
            g.text(font, alert.label(), x + 7, y + 3, textCol, true);
            idx++;
        }
    }

    private static int[] resolveModuleOrigin(String anchorRaw, int offX, int offY, int modW, int modH, int screenW, int screenH, String defaultAnchor) {
        String anchor = (anchorRaw == null || anchorRaw.isEmpty()) ? defaultAnchor : anchorRaw.toUpperCase(Locale.ROOT);
        int baseX;
        int baseY;
        switch (anchor) {
            case "TOP_LEFT" -> { baseX = 8; baseY = 8; }
            case "TOP_RIGHT" -> { baseX = screenW - modW - 8; baseY = 8; }
            case "BOTTOM_LEFT" -> { baseX = 8; baseY = screenH - modH - 8; }
            case "BOTTOM_RIGHT" -> { baseX = screenW - modW - 8; baseY = screenH - modH - 8; }
            case "BOTTOM_CENTER" -> { baseX = (screenW - modW) / 2; baseY = screenH - modH - 42; }
            default -> { baseX = 0; baseY = 0; }
        }
        int x = Math.clamp(baseX + offX, 4, Math.max(4, screenW - modW - 4));
        int y = Math.clamp(baseY + offY, 4, Math.max(4, screenH - modH - 4));
        return new int[]{x, y};
    }

    private static void renderCombatIndicators(GuiGraphicsExtractor g, Font font, int screenW, int screenH) {
        int[] origin = resolveModuleOrigin(
                com.wereworld.Config.COMBAT_HUD_ANCHOR.get(),
                com.wereworld.Config.COMBAT_HUD_OFFSET_X.get(),
                com.wereworld.Config.COMBAT_HUD_OFFSET_Y.get(),
                124, 52, screenW, screenH, "BOTTOM_CENTER");
        int centerX = origin[0] + 62;
        int x = centerX - 58;
        int y = origin[1] + 24;

        // Barra de acumulación de Contraataque (Venganza 0..500)
        if (ClientRpgStatsData.vengeancePts > 0.05) {
            double pts = Math.min(500.0, ClientRpgStatsData.vengeancePts);
            float ratio = (float) (pts / 500.0);
            int barW = 116;
            boolean ready = pts >= 500.0;
            int fillCol = ready ? 0xFFFF9800 : 0xFFE65100;
            int borderCol = ready ? 0xFFFFD54F : 0xFF7C2D12;
            drawRpgBar(g, x, y, barW, 11, ratio, 0xCC160B05, fillCol, borderCol);
            String txt = ready
                    ? "⚔ Contraataque: 500/500 ¡LISTO!"
                    : String.format(Locale.ROOT, "⚔ Contraataque: %.0f / 500", pts);
            drawCenteredText(g, font, txt, x, y + 2, barW, ready ? 0xFFFFF59D : 0xFFFFFFFF);
            y -= 13;
        }

        // Chips de estado activos (Abrumar / Bloqueo Perforación / Arrebatar / Buff Comida)
        if (ClientRpgStatsData.overwhelmPrep) {
            String t = "✦ Abrumar · 100% Perf.";
            int w = font.width(t) + 14;
            int cx = Math.clamp(centerX - w / 2, 4, Math.max(4, screenW - w - 4));
            GothicUiHelper.drawGothicBadge(g, cx, y, w, 13, 0xFFFACC15, 235);
            drawCenteredText(g, font, t, cx + 2, y + 3, w - 2, 0xFFFDE047);
            y -= 15;
        } else if (ClientRpgStatsData.pierceLockSecs > 0) {
            String t = "✖ Perf. 0 · " + ClientRpgStatsData.pierceLockSecs + "s";
            int w = font.width(t) + 14;
            int cx = Math.clamp(centerX - w / 2, 4, Math.max(4, screenW - w - 4));
            GothicUiHelper.drawGothicBadge(g, cx, y, w, 13, 0xFF94A3B8, 225);
            drawCenteredText(g, font, t, cx + 2, y + 3, w - 2, 0xFFE2E8F0);
            y -= 15;
        }
        if (ClientRpgStatsData.snatchSecs > 0) {
            String t = "✦ Robo Stats · " + ClientRpgStatsData.snatchSecs + "s";
            int w = font.width(t) + 14;
            int cx = Math.clamp(centerX - w / 2, 4, Math.max(4, screenW - w - 4));
            GothicUiHelper.drawGothicBadge(g, cx, y, w, 13, 0xFFA855F7, 235);
            drawCenteredText(g, font, t, cx + 2, y + 3, w - 2, 0xFFE9D5FF);
            y -= 15;
        }
        if (ClientRpgStatsData.foodBuffSecs > 0 && !ClientRpgStatsData.foodBuffLabel.isEmpty()) {
            int mins = ClientRpgStatsData.foodBuffSecs / 60;
            int secs = ClientRpgStatsData.foodBuffSecs % 60;
            String dur = mins > 0 ? String.format(Locale.ROOT, "%d:%02d", mins, secs) : (secs + "s");
            String t = ClientRpgStatsData.foodBuffLabel + " · " + dur;
            int w = font.width(t) + 14;
            int cx = Math.clamp(centerX - w / 2, 4, Math.max(4, screenW - w - 4));
            int rgb = ClientRpgStatsData.foodBuffColor & 0x00FFFFFF;
            GothicUiHelper.drawGothicBadge(g, cx, y, w, 13, rgb, 235);
            drawCenteredText(g, font, t, cx + 2, y + 3, w - 2, 0xFFF8FAFC);
        }
    }

    private static final net.minecraft.world.entity.EquipmentSlot[] DURABILITY_SLOTS = {
            net.minecraft.world.entity.EquipmentSlot.HEAD,
            net.minecraft.world.entity.EquipmentSlot.CHEST,
            net.minecraft.world.entity.EquipmentSlot.LEGS,
            net.minecraft.world.entity.EquipmentSlot.FEET,
            net.minecraft.world.entity.EquipmentSlot.MAINHAND,
            net.minecraft.world.entity.EquipmentSlot.OFFHAND
    };
    private static final java.util.List<net.minecraft.world.item.ItemStack> DURABILITY_SCRATCH = new java.util.ArrayList<>(6);

    private static void renderEquipmentDurability(GuiGraphicsExtractor g, Font font, Player player, int screenW, int screenH) {
        DURABILITY_SCRATCH.clear();
        for (var s : DURABILITY_SLOTS) {
            var st = player.getItemBySlot(s);
            if (!st.isEmpty() && st.isDamageableItem() && st.getMaxDamage() > 0) {
                DURABILITY_SCRATCH.add(st);
            }
        }
        if (DURABILITY_SCRATCH.isEmpty()) return;

        int rowH = 18;
        int panelW = 74;
        int totalH = DURABILITY_SCRATCH.size() * rowH;
        int[] origin = resolveModuleOrigin(
                com.wereworld.Config.DURABILITY_HUD_ANCHOR.get(),
                com.wereworld.Config.DURABILITY_HUD_OFFSET_X.get(),
                com.wereworld.Config.DURABILITY_HUD_OFFSET_Y.get(),
                panelW, totalH, screenW, screenH, "BOTTOM_LEFT");
        int x = origin[0];
        int startY = origin[1];

        for (int i = 0; i < DURABILITY_SCRATCH.size(); i++) {
            var st = DURABILITY_SCRATCH.get(i);
            int max = st.getMaxDamage();
            int rem = Math.max(0, max - st.getDamageValue());
            float ratio = Math.clamp((float) rem / (float) max, 0.0F, 1.0F);
            int y = startY + i * rowH;

            g.fill(x, y, x + panelW, y + rowH - 1, 0xAA0F141E);
            g.fill(x, y, x + 2, y + rowH - 1, ratio > 0.5F ? 0xFF22C55E : (ratio > 0.2F ? 0xFFFACC15 : 0xFFEF4444));
            g.item(st, x + 3, y);

            String txt = rem + "/" + max;
            int col = ratio > 0.5F ? 0xFFE2E8F0 : (ratio > 0.2F ? 0xFFFDE047 : 0xFFFCA5A5);
            g.text(font, txt, x + 21, y + 3, col, true);

            // Mini barra de durabilidad debajo del texto
            int barX = x + 21;
            int barY = y + 13;
            int barW = panelW - 24;
            g.fill(barX, barY, barX + barW, barY + 2, 0xFF1E293B);
            int fillW = Math.max(1, Math.round(barW * ratio));
            int barCol = ratio > 0.5F ? 0xFF22C55E : (ratio > 0.2F ? 0xFFFACC15 : 0xFFEF4444);
            g.fill(barX, barY, barX + fillW, barY + 2, barCol);
        }
    }

    public static int[] getVitalFrameBounds(int screenW, int screenH) {
        String anchor = com.wereworld.Config.VITAL_HUD_ANCHOR.get().toUpperCase(Locale.ROOT);
        int offX = com.wereworld.Config.VITAL_HUD_OFFSET_X.get();
        int offY = com.wereworld.Config.VITAL_HUD_OFFSET_Y.get();
        int w = 218;
        int h = 64;
        if ("BOTTOM_CENTER".equals(anchor)) {
            int x = Math.clamp((screenW - w) / 2 + offX, 4, Math.max(4, screenW - w - 4));
            int y = Math.clamp(screenH - 42 - h + offY, 4, Math.max(4, screenH - h - 4));
            return new int[]{x, y, w, h};
        }
        int[] origin = resolveModuleOrigin(anchor, offX, offY, w, h, screenW, screenH, "TOP_LEFT");
        return new int[]{origin[0], origin[1], w, h};
    }

    public static int[] getCombatFrameBounds(int screenW, int screenH) {
        int w = 124;
        int h = 52;
        int[] origin = resolveModuleOrigin(
                com.wereworld.Config.COMBAT_HUD_ANCHOR.get(),
                com.wereworld.Config.COMBAT_HUD_OFFSET_X.get(),
                com.wereworld.Config.COMBAT_HUD_OFFSET_Y.get(),
                w, h, screenW, screenH, "BOTTOM_CENTER");
        return new int[]{origin[0], origin[1], w, h};
    }

    public static int[] getDurabilityFrameBounds(int screenW, int screenH) {
        int w = 74;
        int h = 72;
        int[] origin = resolveModuleOrigin(
                com.wereworld.Config.DURABILITY_HUD_ANCHOR.get(),
                com.wereworld.Config.DURABILITY_HUD_OFFSET_X.get(),
                com.wereworld.Config.DURABILITY_HUD_OFFSET_Y.get(),
                w, h, screenW, screenH, "BOTTOM_LEFT");
        return new int[]{origin[0], origin[1], w, h};
    }

    private static void renderRpgVitalBars(GuiGraphicsExtractor g, Font font, Player player, int screenW, int screenH) {
        int[] bounds = getVitalFrameBounds(screenW, screenH);
        int x = bounds[0];
        int y = bounds[1];

        var pipeline = RenderPipelines.GUI_TEXTURED;

        // 1. Fondos translúcidos y rellenos brillantes configurables detrás del marco metálico
        float hp = player.getHealth();
        float maxHp = Math.max(1.0F, player.getMaxHealth());
        float abs = player.getAbsorptionAmount();
        float hpRatio = Math.clamp(hp / maxHp, 0.0F, 1.0F);
        int hpRgb = com.wereworld.Config.HUD_COLOR_HP.get() & 0x00FFFFFF;
        if (player.hasEffect(MobEffects.WITHER)) hpRgb = 0x7E22CE;
        else if (player.hasEffect(MobEffects.POISON)) hpRgb = 0x65A30D;
        else if (player.isFreezing()) hpRgb = 0x0284C7;
        drawGlossySegmentedFill(g, x + 55, y + 12, 155, 11, hpRatio, 0xBB0A0E16, 0xFF000000 | hpRgb, 5);
        if (abs > 0.0F) {
            int absW = Math.min(155, Math.max(2, Math.round((abs / maxHp) * 155)));
            g.fill(x + 55, y + 21, x + 55 + absW, y + 23, 0xFFFACC15);
        }

        double armor = Math.max(player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR), ClientRpgStatsData.finalDefense);
        double res = ClientRpgStatsData.finalResistance;
        double maxArmorScale = Math.max(30.0, Math.ceil(armor / 30.0) * 30.0);
        float armorRatio = Math.clamp((float) (armor / maxArmorScale), 0.0F, 1.0F);
        int defRgb = com.wereworld.Config.HUD_COLOR_DEFENSE.get() & 0x00FFFFFF;
        drawGlossySegmentedFill(g, x + 55, y + 28, 136, 9, armorRatio, 0xBB0A0E16, 0xFF000000 | defRgb, 4);

        double food = com.wereworld.nutrition.NutritionManager.clientHunger;
        double sat = com.wereworld.nutrition.NutritionManager.clientSaturation;
        float foodRatio = Math.clamp((float) (food / 50.0), 0.0F, 1.0F);
        int foodRgb = player.hasEffect(MobEffects.HUNGER) ? 0x65A30D : (com.wereworld.Config.HUD_COLOR_HUNGER.get() & 0x00FFFFFF);
        drawGlossySegmentedFill(g, x + 55, y + 41, 120, 9, foodRatio, 0xBB0A0E16, 0xFF000000 | foodRgb, 4);
        if (sat > 0.0) {
            int satW = Math.round(120 * Math.clamp((float) (sat / 50.0), 0.0F, 1.0F));
            g.fill(x + 55, y + 41, x + 55 + satW, y + 42, 0xFFFEF08A);
        }

        // 2. Marco principal gótico de media luna plateada con garras
        g.blit(pipeline, RPG_HUD_TEX, x, y, 0.0F, 0.0F, 218, 64, 256, 256);

        // 3. Emblema de forma dentro de la media luna
        boolean transformed = ClientLycanthropyData.isLycanthrope && ClientLycanthropyData.isTransformed;
        boolean alpha = transformed && ClientLycanthropyData.isAlpha;
        float iconU = alpha ? 208.0F : (transformed ? 192.0F : 176.0F);
        g.blit(pipeline, RPG_HUD_TEX, x + 22, y + 24, iconU, 72.0F, 16, 16, 256, 256);

        // 4. Nivel de Progresión dentro de la insignia circular (48, 46)
        if (com.wereworld.Config.HUD_SHOW_PROGRESSION.get()) {
            String lvlStr = String.valueOf(ClientProgressionData.progLevel);
            int lw = font.width(lvlStr);
            g.text(font, lvlStr, x + 48 - lw / 2, y + 42, 0xFFFACC15, true);
        }

        // 5. Lecturas numéricas limpias sobre las barras
        String hpText = abs > 0.05F
                ? String.format(Locale.ROOT, "%.0f+%.0f / %.0f", hp, abs, maxHp)
                : String.format(Locale.ROOT, "%.0f / %.0f", hp, maxHp);
        drawCenteredText(g, font, hpText, x + 62, y + 14, 146, 0xFFFFFFFF);

        String armorText = res > 0.5
                ? String.format(Locale.ROOT, "%.0f | %.0f%%", armor, res)
                : String.format(Locale.ROOT, "%.0f", armor);
        drawCenteredText(g, font, armorText, x + 62, y + 29, 126, 0xFFE0F2FE);

        String foodText = String.format(Locale.ROOT, "%.0f/50 ⚡%.0f", food, sat);
        drawCenteredText(g, font, foodText, x + 62, y + 42, 110, 0xFFFFFBEB);

        // 6. Barra de oxígeno debajo cuando está bajo el agua
        int air = Math.max(0, player.getAirSupply());
        int maxAir = Math.max(1, player.getMaxAirSupply());
        if (player.isUnderWater() || air < maxAir) {
            float airRatio = Math.clamp(air / (float) maxAir, 0.0F, 1.0F);
            int airW = Math.round(114 * airRatio);
            g.fill(x + 59, y + 54, x + 175, y + 63, 0xCC06181C);
            if (airW > 0) {
                g.blit(pipeline, RPG_HUD_TEX, x + 60, y + 55, 0.0F, 104.0F, airW, 7, 256, 256);
            }
            drawCenteredText(g, font, Math.round(airRatio * 100.0F) + "% O₂", x + 60, y + 55, 114, 0xFFECFEFF);
        }
    }

    private static void drawModernHpBar(GuiGraphicsExtractor g, Font font, Player player, int x, int y, int w, int h) {
        float hp = player.getHealth();
        float maxHp = Math.max(1.0F, player.getMaxHealth());
        float abs = player.getAbsorptionAmount();
        float hpRatio = Math.clamp(hp / maxHp, 0.0F, 1.0F);

        int hpColor = 0xFFDC2626;
        if (player.hasEffect(MobEffects.WITHER)) hpColor = 0xFF581C87;
        else if (player.hasEffect(MobEffects.POISON)) hpColor = 0xFF65A30D;
        else if (player.isFreezing()) hpColor = 0xFF0284C7;

        drawRpgBar(g, x, y, w, h, hpRatio, 0xCC16090C, hpColor, 0xFF451A1E);
        if (abs > 0.0F) {
            int absW = Math.min(w, Math.max(2, (int) ((abs / maxHp) * w)));
            g.fill(x, y + h - 2, x + absW, y + h, 0xFFFACC15);
        }
        String hpText = abs > 0.05F
                ? String.format(Locale.ROOT, "❤ %.1f+%.0f / %.0f", hp, abs, maxHp)
                : String.format(Locale.ROOT, "❤ %.1f / %.1f", hp, maxHp);
        drawCenteredText(g, font, hpText, x, y + 2, w, 0xFFFFFFFF);
    }

    private static void drawModernArmorBar(GuiGraphicsExtractor g, Font font, Player player, int x, int y, int w, int h) {
        double armor = Math.max(player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR), ClientRpgStatsData.finalDefense);
        double res = ClientRpgStatsData.finalResistance;
        double maxArmorScale = Math.max(30.0, Math.ceil(armor / 30.0) * 30.0);
        float armorRatio = Math.clamp((float) (armor / maxArmorScale), 0.0F, 1.0F);
        drawRpgBar(g, x, y, w, h, armorRatio, 0xCC0A1624, 0xFF38BDF8, 0xFF1E3A5F);
        String armorText = res > 0.5
                ? String.format(Locale.ROOT, "🛡 %.0f | %.0f%%", armor, res)
                : String.format(Locale.ROOT, "🛡 %.0f", armor);
        drawCenteredText(g, font, armorText, x, y + 1, w, 0xFFE0F2FE);
    }

    private static void drawModernFoodBar(GuiGraphicsExtractor g, Font font, Player player, int x, int y, int w, int h) {
        double food = com.wereworld.nutrition.NutritionManager.clientHunger;
        double sat = com.wereworld.nutrition.NutritionManager.clientSaturation;
        float foodRatio = Math.clamp((float) (food / 50.0), 0.0F, 1.0F);
        int foodColor = player.hasEffect(MobEffects.HUNGER) ? 0xFF65A30D : 0xFFEA580C;

        drawRpgBar(g, x, y, w, h, foodRatio, 0xCC1A1108, foodColor, 0xFF5C2D0C);
        if (sat > 0.0) {
            float satRatio = Math.clamp((float) (sat / 50.0), 0.0F, 1.0F);
            int satW = (int) (w * satRatio);
            g.fill(x, y, x + satW, y + 2, 0xFFFACC15);
        }
        String foodText = String.format(Locale.ROOT, "%.0f/50 ⚡%.1f", food, sat);
        drawCenteredText(g, font, foodText, x, y + 1, w, 0xFFFFFBEB);
    }

    private static void drawModernAirBarIfNeeded(GuiGraphicsExtractor g, Font font, Player player, int x, int y, int w, int h) {
        int air = Math.max(0, player.getAirSupply());
        int maxAir = Math.max(1, player.getMaxAirSupply());
        if (player.isUnderWater() || air < maxAir) {
            float airRatio = Math.clamp(air / (float) maxAir, 0.0F, 1.0F);
            int airPct = Math.round(airRatio * 100.0F);
            int airColor = airPct <= 25 ? 0xFFEF4444 : 0xFF06B6D4;
            drawRpgBar(g, x, y, w, h, airRatio, 0xCC06181C, airColor, 0xFF155E75);
            String airText = String.format(Locale.ROOT, "O₂ %d%%", airPct);
            drawCenteredText(g, font, airText, x, y + 1, w, 0xFFECFEFF);
        }
    }

    private static void drawGlossySegmentedFill(GuiGraphicsExtractor g, int x, int y, int w, int h, float ratio, int bgCol, int fillCol, int segments) {
        g.fill(x, y, x + w, y + h, bgCol);
        int fillW = Math.round(w * ratio);
        if (fillW > 0) {
            g.fill(x, y, x + fillW, y + h, fillCol);
            // Brillo superior y sombra inferior para efecto biselado vibrante
            g.fill(x, y, x + fillW, y + 2, 0x55FFFFFF);
            g.fill(x, y + h - 2, x + fillW, y + h, 0x44000000);
            for (int s = 1; s < segments; s++) {
                int sx = x + (w * s) / segments;
                if (sx < x + fillW) {
                    g.fill(sx, y, sx + 1, y + h, 0x66090D16);
                }
            }
        }
    }

    private static void drawRpgBar(GuiGraphicsExtractor g, int x, int y, int w, int h, float ratio, int bgCol, int fillCol, int borderCol) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, borderCol);
        g.fill(x, y, x + w, y + h, bgCol);
        int fillW = (int) (w * ratio);
        if (fillW > 0) {
            g.fill(x, y, x + fillW, y + h, fillCol);
        }
    }

    private static void drawCenteredText(GuiGraphicsExtractor g, Font font, String text, int x, int y, int w, int color) {
        int tw = font.width(text);
        g.text(font, text, x + (w - tw) / 2, y, color, true);
    }

    private static void renderFloatingDamageNumbers(GuiGraphicsExtractor g, Font font, Minecraft mc, int screenW, int screenH) {
        if (DAMAGE_NUMBERS.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Camera camera = mc.gameRenderer.mainCamera();
        Vec3 camPos = camera.position();
        Vector3fc forward = camera.forwardVector();
        Vector3fc up = camera.upVector();
        Vector3fc left = camera.leftVector();

        double fovRad = Math.toRadians(mc.options.fov().get());
        double tanHalfFov = Math.tan(fovRad / 2.0);
        double aspect = (double) screenW / Math.max(1.0, screenH);

        Iterator<FloatingDamage> it = DAMAGE_NUMBERS.iterator();
        while (it.hasNext()) {
            FloatingDamage fd = it.next();
            long ageMs = now - fd.createdAtMs();
            if (ageMs >= INDICATOR_LIFETIME_MS) {
                DAMAGE_NUMBERS.remove(fd);
                continue;
            }

            double t = ageMs / (double) INDICATOR_LIFETIME_MS;
            double worldY = fd.y() + t * 0.85;
            double dx = fd.x() - camPos.x;
            double dy = worldY - camPos.y;
            double dz = fd.z() - camPos.z;

            double depth = dx * forward.x() + dy * forward.y() + dz * forward.z();
            if (depth <= 0.1) {
                continue;
            }

            double rightCoord = -(dx * left.x() + dy * left.y() + dz * left.z());
            double upCoord = dx * up.x() + dy * up.y() + dz * up.z();

            double ndcX = rightCoord / (depth * tanHalfFov * aspect);
            double ndcY = upCoord / (depth * tanHalfFov);

            int sx = (int) ((ndcX * 0.5 + 0.5) * screenW);
            int sy = (int) ((0.5 - ndcY * 0.5) * screenH);

            if (sx < -40 || sx > screenW + 40 || sy < -20 || sy > screenH + 20) {
                continue;
            }

            int alpha = t > 0.7 ? (int) (255 * (1.0 - (t - 0.7) / 0.3)) : 255;
            alpha = Math.clamp(alpha, 16, 255);

            String label = fd.isCrit()
                    ? String.format(Locale.ROOT, "✦ %.1f!", fd.amount())
                    : String.format(Locale.ROOT, "%.1f", fd.amount());
            int baseRgb = fd.isCrit() ? 0x00FFD700 : 0x00FFFFFF;
            int color = (alpha << 24) | baseRgb;

            Component comp = fd.isCrit()
                    ? Component.literal(label).withStyle(s -> s.withBold(true))
                    : Component.literal(label);
            int tw = font.width(comp);
            g.text(font, comp, sx - tw / 2, sy, color, true);
        }
    }
}
