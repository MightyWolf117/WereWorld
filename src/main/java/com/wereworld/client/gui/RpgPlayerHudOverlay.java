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

    private static final List<FloatingDamage> DAMAGE_NUMBERS = new CopyOnWriteArrayList<>();
    private static final long INDICATOR_LIFETIME_MS = 1000L;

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

        // 1. Indicadores flotantes de daño en pantalla
        renderFloatingDamageNumbers(g, font, mc, screenW, screenH);

        // 2. Barras RPG numéricas de Vida, Armadura y Hambre (Supervivencia / Aventura)
        if (com.wereworld.Config.VITAL_HUD_ENABLED.get() && mc.gameMode != null && mc.gameMode.canHurtPlayer()) {
            renderRpgVitalBars(g, font, mc.player, screenW, screenH);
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

        // --- B. ARMADURA Y RESISTENCIA ---
        double armor = player.getArmorValue();
        double res = ClientRpgStatsData.finalResistance;
        float armorRatio = Math.clamp((float) (armor / 30.0), 0.0F, 1.0F);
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
