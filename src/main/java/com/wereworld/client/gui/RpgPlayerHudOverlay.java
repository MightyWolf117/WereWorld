package com.wereworld.client.gui;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientRpgStatsData;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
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

        // 2. Barras RPG numéricas de Vida, Armadura y Hambre (Supervivencia / Aventura)
        if (com.wereworld.Config.VITAL_HUD_ENABLED.get() && mc.gameMode != null && mc.gameMode.canHurtPlayer()) {
            renderRpgVitalBars(g, font, mc.player, screenW, screenH);
            renderCombatIndicators(g, font, screenW, screenH);
            renderEquipmentDurability(g, font, mc.player, screenW, screenH);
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
        int w = font.width(label) + 10;
        int x = (screenW - w) / 2;
        int y = 24;
        g.fill(x, y, x + w, y + 12, 0xB8140E1C);
        g.fill(x, y, x + w, y + 1, 0xFFA855F7);
        g.fill(x, y + 11, x + w, y + 12, 0xFF6B21A8);
        drawCenteredText(g, font, label, x, y + 2, w, 0xFFE9D5FF);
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
            int bg = (Math.min(185, alpha) << 24) | 0x0D111A;
            int border = (alpha << 24) | rgb;
            int textCol = (alpha << 24) | 0xF8FAFC;
            int w = font.width(alert.label()) + 14;
            int x = baseX - w;
            int y = baseY + idx * 17;
            g.fill(x, y, x + w, y + 14, bg);
            g.fill(x, y, x + w, y + 1, border);
            g.fill(x, y + 13, x + w, y + 14, border);
            g.fill(x, y, x + 3, y + 14, border);
            g.text(font, alert.label(), x + 6, y + 3, textCol, true);
            idx++;
        }
    }

    private static void renderCombatIndicators(GuiGraphicsExtractor g, Font font, int screenW, int screenH) {
        int x = screenW / 2 - 58;
        int y = screenH - 68;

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

        // Chips de estado activos (Abrumar / Bloqueo Perforación / Arrebatar)
        if (ClientRpgStatsData.overwhelmPrep) {
            String t = "✦ Abrumar: 100% Perf.";
            int w = font.width(t) + 10;
            g.fill(screenW / 2 - w / 2, y, screenW / 2 + w / 2, y + 11, 0xCC1C1917);
            g.fill(screenW / 2 - w / 2, y, screenW / 2 + w / 2, y + 1, 0xFFFACC15);
            drawCenteredText(g, font, t, screenW / 2 - w / 2, y + 2, w, 0xFFFDE047);
            y -= 12;
        } else if (ClientRpgStatsData.pierceLockSecs > 0) {
            String t = "✖ Perf. 0 (" + ClientRpgStatsData.pierceLockSecs + "s)";
            int w = font.width(t) + 10;
            g.fill(screenW / 2 - w / 2, y, screenW / 2 + w / 2, y + 11, 0xCC111827);
            g.fill(screenW / 2 - w / 2, y, screenW / 2 + w / 2, y + 1, 0xFF9CA3AF);
            drawCenteredText(g, font, t, screenW / 2 - w / 2, y + 2, w, 0xFFD1D5DB);
            y -= 12;
        }
        if (ClientRpgStatsData.snatchSecs > 0) {
            String t = "✦ Robo Stats (" + ClientRpgStatsData.snatchSecs + "s)";
            int w = font.width(t) + 10;
            g.fill(screenW / 2 - w / 2, y, screenW / 2 + w / 2, y + 11, 0xCC1E1B2E);
            g.fill(screenW / 2 - w / 2, y, screenW / 2 + w / 2, y + 1, 0xFFA855F7);
            drawCenteredText(g, font, t, screenW / 2 - w / 2, y + 2, w, 0xFFE9D5FF);
            y -= 12;
        }
        if (ClientRpgStatsData.foodBuffSecs > 0 && !ClientRpgStatsData.foodBuffLabel.isEmpty()) {
            int mins = ClientRpgStatsData.foodBuffSecs / 60;
            int secs = ClientRpgStatsData.foodBuffSecs % 60;
            String dur = mins > 0 ? String.format(Locale.ROOT, "%d:%02d", mins, secs) : (secs + "s");
            String t = ClientRpgStatsData.foodBuffLabel + " [" + dur + "]";
            int w = font.width(t) + 10;
            int rgb = ClientRpgStatsData.foodBuffColor & 0x00FFFFFF;
            g.fill(screenW / 2 - w / 2, y, screenW / 2 + w / 2, y + 11, 0xCC0D131A);
            g.fill(screenW / 2 - w / 2, y, screenW / 2 + w / 2, y + 1, 0xFF000000 | rgb);
            drawCenteredText(g, font, t, screenW / 2 - w / 2, y + 2, w, 0xFFF8FAFC);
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
        int x = 6;
        int startY = screenH - 8 - DURABILITY_SCRATCH.size() * rowH;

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

    private static void renderRpgVitalBars(GuiGraphicsExtractor g, Font font, Player player, int screenW, int screenH) {
        String anchor = com.wereworld.Config.VITAL_HUD_ANCHOR.get().toUpperCase(Locale.ROOT);
        int offX = com.wereworld.Config.VITAL_HUD_OFFSET_X.get();
        int offY = com.wereworld.Config.VITAL_HUD_OFFSET_Y.get();

        int centerX = screenW / 2;
        int barW = 80;
        int leftX;
        int rightX;
        int row1Y;
        int row2Y;

        if ("BOTTOM_CENTER".equals(anchor)) {
            // Deja 22px libres en el centro para el nivel de XP y 6px sobre la barra de XP (screenH - 29)
            leftX = centerX - 91 + offX;
            rightX = centerX + 11 + offX;
            row1Y = screenH - 41 + offY;
            row2Y = row1Y - 12;
        } else {
            // En modos de esquina o CUSTOM, apila las 3 barras limpiamente en una columna compacta (110px de ancho)
            barW = 112;
            int baseX;
            int baseY;
            switch (anchor) {
                case "TOP_LEFT" -> { baseX = 8; baseY = 8; }
                case "TOP_RIGHT" -> { baseX = screenW - barW - 8; baseY = 8; }
                case "BOTTOM_LEFT" -> { baseX = 8; baseY = screenH - 42; }
                case "BOTTOM_RIGHT" -> { baseX = screenW - barW - 8; baseY = screenH - 42; }
                default -> { baseX = 0; baseY = 0; } // CUSTOM: coordenadas absolutas via offX, offY
            }
            leftX = Math.clamp(baseX + offX, 4, Math.max(4, screenW - barW - 4));
            rightX = leftX;
            row2Y = Math.clamp(baseY + offY, 4, Math.max(4, screenH - 36));
            row1Y = row2Y + 12;
        }

        // --- A. VIDA NUMÉRICA ---
        float hp = player.getHealth();
        float maxHp = Math.max(1.0F, player.getMaxHealth());
        float abs = player.getAbsorptionAmount();
        float hpRatio = Math.clamp(hp / maxHp, 0.0F, 1.0F);

        int hpColor = 0xFFD32F2F;
        if (player.hasEffect(MobEffects.WITHER)) {
            hpColor = 0xFF4A148C;
        } else if (player.hasEffect(MobEffects.POISON)) {
            hpColor = 0xFF558B2F;
        } else if (player.isFreezing()) {
            hpColor = 0xFF29B6F6;
        }

        drawRpgBar(g, leftX, row1Y, barW, 11, hpRatio, 0xCC180B0D, hpColor, 0xFF5C1E22);
        if (abs > 0.0F) {
            int absW = Math.min(barW, Math.max(2, (int) ((abs / maxHp) * barW)));
            g.fill(leftX, row1Y + 9, leftX + absW, row1Y + 11, 0xFFFFD54F);
        }
        String hpText = abs > 0.05F
                ? String.format(Locale.ROOT, "❤ %.1f+%.0f / %.0f", hp, abs, maxHp)
                : String.format(Locale.ROOT, "❤ %.1f / %.1f", hp, maxHp);
        drawCenteredText(g, font, hpText, leftX, row1Y + 2, barW, 0xFFFFFFFF);

        // --- B. ARMADURA Y RESISTENCIA (sin límite artificial de 30) ---
        double armor = Math.max(player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR), ClientRpgStatsData.finalDefense);
        double res = ClientRpgStatsData.finalResistance;
        double maxArmorScale = Math.max(30.0, Math.ceil(armor / 30.0) * 30.0);
        float armorRatio = Math.clamp((float) (armor / maxArmorScale), 0.0F, 1.0F);
        drawRpgBar(g, leftX, row2Y, barW, 9, armorRatio, 0xCC0D1622, 0xFF42A5F5, 0xFF2A4D6E);
        String armorText = res > 0.5
                ? String.format(Locale.ROOT, "🛡 %.0f | %.0f%%", armor, res)
                : String.format(Locale.ROOT, "🛡 %.0f", armor);
        drawCenteredText(g, font, armorText, leftX, row2Y + 1, barW, 0xFFE3F2FD);

        // --- C. HAMBRE Y SATURACIÓN (50 / 50) ---
        int foodRowY = "BOTTOM_CENTER".equals(anchor) ? row1Y : row1Y + 13;
        double food = com.wereworld.nutrition.NutritionManager.clientHunger;
        double sat = com.wereworld.nutrition.NutritionManager.clientSaturation;
        float foodRatio = Math.clamp((float) (food / 50.0), 0.0F, 1.0F);
        int foodColor = player.hasEffect(MobEffects.HUNGER) ? 0xFF7CB342 : 0xFFEF6C00;

        drawRpgBar(g, rightX, foodRowY, barW, 11, foodRatio, 0xCC1B1208, foodColor, 0xFF6E3B08);
        if (sat > 0.0) {
            float satRatio = Math.clamp((float) (sat / 50.0), 0.0F, 1.0F);
            int satW = (int) (barW * satRatio);
            g.fill(rightX, foodRowY, rightX + satW, foodRowY + 2, 0xFFFFD700);
        }
        String foodText = String.format(Locale.ROOT, "%.0f/50 ⚡%.1f", food, sat);
        drawCenteredText(g, font, foodText, rightX, foodRowY + 2, barW, 0xFFFFF8E1);

        // --- D. OXÍGENO (reemplaza burbujas vanilla, ubicado encima de la barra de hambre) ---
        int air = Math.max(0, player.getAirSupply());
        int maxAir = Math.max(1, player.getMaxAirSupply());
        if (player.isUnderWater() || air < maxAir) {
            int airRowY = "BOTTOM_CENTER".equals(anchor) ? row2Y : foodRowY + 13;
            float airRatio = Math.clamp(air / (float) maxAir, 0.0F, 1.0F);
            int airPct = Math.round(airRatio * 100.0F);
            int airColor = airPct <= 25 ? 0xFFFF5252 : 0xFF00BCD4;
            drawRpgBar(g, rightX, airRowY, barW, 9, airRatio, 0xCC06181C, airColor, 0xFF006064);
            String airText = String.format(Locale.ROOT, "O₂ %d%%", airPct);
            drawCenteredText(g, font, airText, rightX, airRowY + 1, barW, 0xFFE0F7FA);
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
