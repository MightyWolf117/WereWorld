package com.wereworld.client.gui;

import com.wereworld.WereWorld;
import com.wereworld.client.ClientRpgStatsData;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.joml.Vector3fc;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Núcleo compartido para indicadores flotantes de daño 3D->2D, alertas temporales,
 * sacudida de HUD y catálogo de estadísticas fijables; el renderizado modular del HUD
 * corre sobre Unlimited API en {@link WereWorldHudOverlays}.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class RpgPlayerHudOverlay {

    public record FloatingDamage(double x, double y, double z, float amount, boolean isCrit, long createdAtMs) {}
    public record StatusAlert(String key, String label, int colorRgb, long expiresAtMs) {}

    private static final List<FloatingDamage> DAMAGE_NUMBERS = new CopyOnWriteArrayList<>();
    private static final List<StatusAlert> STATUS_ALERTS = new CopyOnWriteArrayList<>();
    private static final long INDICATOR_LIFETIME_MS = 1000L;
    private static long hudShakeUntilMs = 0L;
    private static int hudShakeIntensity = 0;

    public static void triggerHudShake(int ticks, int intensity) {
        hudShakeUntilMs = System.currentTimeMillis() + Math.max(200L, ticks * 50L);
        hudShakeIntensity = Math.max(1, intensity);
    }

    public static boolean isHudShaking() {
        return System.currentTimeMillis() < hudShakeUntilMs && hudShakeIntensity > 0;
    }

    public static float[] consumeHudShakeOffset() {
        if (!isHudShaking()) return null;
        return new float[]{
                (float) ((Math.random() * 2.0 - 1.0) * hudShakeIntensity),
                (float) ((Math.random() * 2.0 - 1.0) * hudShakeIntensity)
        };
    }

    public static List<StatusAlert> getStatusAlerts() {
        return STATUS_ALERTS;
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
    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }
        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = mc.font;
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        renderFloatingDamageNumbers(g, font, mc, screenW, screenH);
    }

    public static final String[] SELECTABLE_STATS = {
            "max_health", "attack", "defense", "crit_chance", "crit_damage",
            "piercing", "resistance", "crit_resistance", "lifesteal", "luck",
            "deep_wounds", "damage_dealt", "diamond_range", "absorption"
    };

    public static String getStatShortLabel(String key) {
        return switch (key) {
            case "max_health" -> "Vida Máx.";
            case "attack" -> "Ataque";
            case "defense" -> "Defensa";
            case "crit_chance" -> "Prob.Crít";
            case "crit_damage" -> "Daño Crít";
            case "piercing" -> "Perforac.";
            case "resistance" -> "Resist.";
            case "crit_resistance" -> "Res.Crít";
            case "lifesteal" -> "Robo Vida";
            case "luck" -> "Suerte";
            case "deep_wounds" -> "Her.Prof";
            case "damage_dealt" -> "Daño+%";
            case "diamond_range" -> "Rango Diam";
            case "absorption" -> "Absorción";
            default -> "Ataque";
        };
    }

    public static String getStatFormattedValue(String key, Player player) {
        return switch (key) {
            case "max_health" -> String.format(Locale.ROOT, "%.1f", ClientRpgStatsData.finalMaxHealth);
            case "attack" -> String.format(Locale.ROOT, "%.1f", ClientRpgStatsData.finalAttack);
            case "defense" -> String.format(Locale.ROOT, "%.1f", ClientRpgStatsData.finalDefense);
            case "crit_chance" -> String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalCritChance);
            case "crit_damage" -> String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalCritDamage);
            case "piercing" -> String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalPiercing);
            case "resistance" -> String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalResistance);
            case "crit_resistance" -> String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalCritResistance);
            case "lifesteal" -> String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalLifesteal);
            case "luck" -> String.format(Locale.ROOT, "%.1f", ClientRpgStatsData.finalLuck);
            case "deep_wounds" -> String.format(Locale.ROOT, "%.1f%%", ClientRpgStatsData.finalDeepWounds);
            case "damage_dealt" -> String.format(Locale.ROOT, "+%.1f%%", ClientRpgStatsData.finalDamageDealt);
            case "diamond_range" -> String.format(Locale.ROOT, "+%.1fm", ClientRpgStatsData.diamondBonusRange);
            case "absorption" -> String.format(Locale.ROOT, "%.1f", player != null ? player.getAbsorptionAmount() : 0.0F);
            default -> "0";
        };
    }

    public static int getStatColor(String key) {
        return switch (key) {
            case "max_health" -> 0xFFFF5555;
            case "attack" -> 0xFFFF9800;
            case "defense" -> 0xFF55CCFF;
            case "crit_chance" -> 0xFFFFEE58;
            case "crit_damage" -> 0xFFFF5252;
            case "piercing" -> 0xFFCE93D8;
            case "resistance" -> 0xFF66BB6A;
            case "crit_resistance" -> 0xFF38BDF8;
            case "lifesteal" -> 0xFFFF7096;
            case "luck" -> 0xFF66FF99;
            case "deep_wounds" -> 0xFFA3E635;
            case "damage_dealt" -> 0xFFFF7043;
            case "diamond_range" -> 0xFF22D3EE;
            case "absorption" -> 0xFFFACC15;
            default -> 0xFFE2E8F0;
        };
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
