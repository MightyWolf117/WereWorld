package com.wereworld.client.gui;

import com.unlimited.client.handler.HudLayoutHandler;
import com.unlimited.client.handler.VisualUiHandler;
import com.unlimited.client.ui.IConfigurableHudOverlay;
import com.unlimited.client.ui.UiAnimator;
import com.unlimited.client.ui.UiRect;
import com.unlimited.client.ui.UiShapes;
import com.wereworld.Config;
import com.wereworld.WereWorld;
import com.wereworld.client.ClientCorruptEssenceData;
import com.wereworld.client.ClientCorruptionData;
import com.wereworld.client.ClientLycanthropyData;
import com.wereworld.client.ClientProgressionData;
import com.wereworld.client.ClientRedMoonData;
import com.wereworld.client.ClientRpgStatsData;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Sistema completo de HUD RPG moderno de WereWorld construido íntegramente sobre Unlimited API:
 * - {@link HudLayoutHandler} ({@link IConfigurableHudOverlay}) para arrastre, escala por módulo, snap y guardado persistente.
 * - {@link VisualUiHandler} para ocultar barras vanilla y gestionar capas.
 * - {@link UiShapes} + {@link UiAnimator} para Brújula RPG, medidores vectoriales, radar feral y placas de objetivo.
 */
public final class WereWorldHudOverlays {

    private static volatile boolean initialized = false;

    private static final UiAnimator.AnimatedValue HP_TRAIL = new UiAnimator.AnimatedValue(20.0F, 4.5F);
    private static final UiAnimator.AnimatedValue TARGET_HP_TRAIL = new UiAnimator.AnimatedValue(20.0F, 6.0F);
    private static UUID lastTargetUuid = null;

    private static long lastPreyScanTick = -100L;
    private static int cachedPreyCount = 0;

    private static final EquipmentSlot[] DURABILITY_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };
    private static final List<ItemStack> DURABILITY_SCRATCH = new ArrayList<>(6);

    private WereWorldHudOverlays() {}

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        // Ocultar capas vanilla reemplazadas cuando el HUD Vital está activo
        VisualUiHandler.registerHudPreRule(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "hide_vanilla_vitals"),
                com.unlimited.engine.RulePriority.NORMAL,
                event -> {
                    if (!Config.VITAL_HUD_ENABLED.get()) return;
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
        );

        HudLayoutHandler.registerOverlayAboveAll(new CompassOverlay());
        HudLayoutHandler.registerOverlayAboveAll(new VitalsOverlay());
        HudLayoutHandler.registerOverlayAboveAll(new PinnedStatsOverlay());
        HudLayoutHandler.registerOverlayAboveAll(new CombatStatusOverlay());
        HudLayoutHandler.registerOverlayAboveAll(new DurabilityOverlay());
        HudLayoutHandler.registerOverlayAboveAll(new FeralSenseOverlay());
        HudLayoutHandler.registerOverlayAboveAll(new TargetPlateOverlay());
        HudLayoutHandler.registerOverlayAboveAll(new StatusAlertsOverlay());

        // Reemplazar InventoryScreen (Survival/Aventura) por WereWorldInventoryScreen (352x214)
        VisualUiHandler.registerScreenReplacement(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "rpg_inventory_replacement"),
                com.unlimited.engine.RulePriority.NORMAL,
                screen -> {
                    Minecraft mc = Minecraft.getInstance();
                    return screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen
                            && mc.player != null
                            && !mc.player.hasInfiniteMaterials();
                },
                screen -> new WereWorldInventoryScreen()
        );
    }

    private static boolean pushShakeIfActive(GuiGraphicsExtractor g) {
        float[] off = RpgPlayerHudOverlay.consumeHudShakeOffset();
        if (off != null) {
            g.pose().pushMatrix();
            g.pose().translate(off[0], off[1]);
            return true;
        }
        return false;
    }

    private static void popShakeIfActive(GuiGraphicsExtractor g, boolean pushed) {
        if (pushed) {
            g.pose().popMatrix();
        }
    }

    private static int resolveLycanHudAccent() {
        if (ClientRedMoonData.isRedMoonActive) {
            return 0xFFDC2626;
        }
        if (ClientLycanthropyData.isTransformed) {
            return ClientLycanthropyData.isAlpha ? GothicUiHelper.LYCAN_ALPHA_ACCENT : GothicUiHelper.LYCAN_BLOOD_ACCENT;
        }
        return GothicUiHelper.LYCAN_MOON_ACCENT;
    }

    // =========================================================================
    // 1. BRÚJULA RPG MODERNA (Superior Central)
    // =========================================================================
    private static final class CompassOverlay implements IConfigurableHudOverlay {
        private static final Identifier ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_compass");
        private static final String[] CARDINALS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

        @Override
        public Identifier getOverlayId() { return ID; }

        @Override
        public Component getDisplayName() { return Component.translatable("hud.wereworld.module.compass"); }

        @Override
        public UiRect getDefaultBounds(int sw, int sh) {
            int w = 240;
            return UiRect.of(Math.max(8, (sw - w) / 2), 6, w, 34);
        }

        @Override
        public boolean isOverlayVisible() {
            Minecraft mc = Minecraft.getInstance();
            return !mc.gui.hud.isHidden() && mc.player != null;
        }

        @Override
        public void renderOverlay(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            renderCompass(g, mc, mc.player, false);
        }

        @Override
        public void renderPreview(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            renderCompass(g, mc, mc.player, true);
        }

        private void renderCompass(GuiGraphicsExtractor g, Minecraft mc, Player player, boolean preview) {
            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            int x = b.x();
            int y = b.y();
            int w = b.width();

            boolean shaking = !preview && pushShakeIfActive(g);

            int accent = resolveLycanHudAccent();

            // Chasis biselado superior de la brújula (obsidiana nocturna y plata lunar)
            UiShapes.fillChamferedPanel(g, x, y, w, 20, 5.0F, 0xEB100C14, 0xF4060508, UiAnimator.lerpColor(0xFF575055, accent, 0.52F));
            UiShapes.drawLine(g, x + 10.0F, y + 1.0F, x + w - 10.0F, y + 1.0F, 1.0F, UiAnimator.withAlpha(accent, 0.55F), UiAnimator.withAlpha(accent, 0.55F));

            float yaw = preview
                    ? ((UiAnimator.timeSeconds() * 24.0F) % 360.0F)
                    : Mth.wrapDegrees(player.getYRot());
            int centerX = x + w / 2;
            float pxPerDeg = 1.65F;

            // Cinta cardinal con ticks de 15° y etiquetas cardinales
            g.enableScissor(x + 8, y + 1, x + w - 8, y + 19);
            for (int deg = -180; deg < 180; deg += 15) {
                float rel = Mth.wrapDegrees(deg - yaw);
                float tx = centerX + rel * pxPerDeg;
                if (tx < x + 4 || tx > x + w - 4) continue;

                boolean major = (deg % 45 == 0);
                if (major) {
                    int idx = Math.floorMod(deg + 180, 360) / 45;
                    String label = CARDINALS[idx];
                    boolean isNorth = "N".equals(label);
                    int col = isNorth ? (ClientRedMoonData.isRedMoonActive ? 0xFFEF4444 : 0xFFD97706) : 0xFFE7DFD8;
                    UiShapes.drawLine(g, tx, y + 14.0F, tx, y + 18.0F, 1.2F, col, col);
                    g.centeredText(mc.font, label, Math.round(tx), y + 4, col);
                } else {
                    UiShapes.drawLine(g, tx, y + 15.0F, tx, y + 18.0F, 1.0F, 0x7778716C, 0x7778716C);
                }
            }

            // Marcador direccional a la Mazmorra de Nyxar (si está activo)
            if (ClientRpgStatsData.hasNyxarEntrance && player != null) {
                double dx = (ClientRpgStatsData.nyxarX + 0.5) - player.getX();
                double dz = (ClientRpgStatsData.nyxarZ + 0.5) - player.getZ();
                double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
                float relNyxar = Mth.wrapDegrees((float) targetYaw - yaw);
                float mx = Math.clamp(centerX + relNyxar * pxPerDeg, x + 14.0F, x + w - 14.0F);
                int nyxCol = Math.abs(relNyxar) < 12.0F ? 0xFFE879F9 : 0xFFA855F7;
                GothicUiHelper.drawDiamondPip(g, mx, y + 10.0F, 3.8F, nyxCol, 0xFFFFFFFF);
            }
            g.disableScissor();

            // Puntero central romboidal sobre el rumbo actual
            GothicUiHelper.drawDiamondPip(g, centerX, y + 1.5F, 2.8F, accent, 0xFFFFFFFF);

            // Barra inferior de telemetría: Fase Lunar / Red Moon (izquierda) y Nyxar / Bioma / Corrupción (derecha)
            String leftChip;
            int leftAcc;
            if (ClientRedMoonData.isRedMoonActive) {
                int s = Math.max(0, ClientRedMoonData.remainingTicks / 20);
                leftChip = String.format(Locale.ROOT, "☾ Luna Roja %d:%02d", s / 60, s % 60);
                leftAcc = 0xFFEF4444;
            } else if (player != null && mc.level != null) {
                boolean night = mc.level.getSkyDarken() >= 4;
                leftChip = night ? "☾ Noche · Caza" : "☀ Día";
                leftAcc = night ? 0xFFB91C1C : 0xFFD97706;
            } else {
                leftChip = "☾ Fase Lunar";
                leftAcc = 0xFFB91C1C;
            }
            int lw = Math.min(116, mc.font.width(leftChip) + 12);
            GothicUiHelper.drawGothicBadge(g, x + 2, y + 21, lw, 12, leftAcc, 215);
            g.text(mc.font, leftChip, x + 8, y + 23, 0xFFF8FAFC, true);

            String rightChip;
            int rightAcc;
            if (ClientRpgStatsData.hasNyxarEntrance && player != null) {
                double dx = (ClientRpgStatsData.nyxarX + 0.5) - player.getX();
                double dz = (ClientRpgStatsData.nyxarZ + 0.5) - player.getZ();
                int dist = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
                int dy = ClientRpgStatsData.nyxarY - player.getBlockY();
                String v = dy > 4 ? " ▲" : (dy < -4 ? " ▼" : "");
                rightChip = "⛩ Nyxar " + dist + "m" + v;
                rightAcc = 0xFFA855F7;
            } else if (ClientCorruptionData.corruption >= 1.0) {
                rightChip = String.format(Locale.ROOT, "☣ Corrupción %.0f%%", ClientCorruptionData.corruption);
                rightAcc = 0xFFDC2626;
            } else if (player != null) {
                rightChip = String.format(Locale.ROOT, "%d, %d, %d", player.getBlockX(), player.getBlockY(), player.getBlockZ());
                rightAcc = accent;
            } else {
                rightChip = "⛩ Brújula RPG";
                rightAcc = accent;
            }
            int rw = Math.min(120, mc.font.width(rightChip) + 12);
            int rx = x + w - rw - 2;
            GothicUiHelper.drawGothicBadge(g, rx, y + 21, rw, 12, rightAcc, 215);
            g.text(mc.font, rightChip, rx + 6, y + 23, 0xFFF8FAFC, true);

            popShakeIfActive(g, shaking);
        }
    }

    // =========================================================================
    // 2. PANEL PRINCIPAL DE VITALES + MEDALLÓN RADIAL
    // =========================================================================
    private static final class VitalsOverlay implements IConfigurableHudOverlay {
        private static final Identifier ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_vitals");

        @Override
        public Identifier getOverlayId() { return ID; }

        @Override
        public Component getDisplayName() { return Component.translatable("hud.wereworld.module.vitals"); }

        @Override
        public UiRect getDefaultBounds(int sw, int sh) {
            return UiRect.of(8, 8, 224, 68);
        }

        @Override
        public boolean isOverlayVisible() {
            Minecraft mc = Minecraft.getInstance();
            return Config.VITAL_HUD_ENABLED.get()
                    && !mc.gui.hud.isHidden()
                    && mc.player != null
                    && mc.gameMode != null
                    && mc.gameMode.canHurtPlayer();
        }

        @Override
        public void renderOverlay(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            renderVitals(g, mc.font, mc.player, false);
        }

        @Override
        public void renderPreview(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            renderVitals(g, mc.font, mc.player, true);
        }

        private void renderVitals(GuiGraphicsExtractor g, Font font, Player player, boolean preview) {
            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            int x = b.x();
            int y = b.y();

            boolean shaking = !preview && pushShakeIfActive(g);

            float hp = preview ? 84.0F : player.getHealth();
            float maxHp = preview ? 100.0F : Math.max(1.0F, player.getMaxHealth());
            float abs = preview ? 24.0F : player.getAbsorptionAmount();
            float hpRatio = Math.clamp(hp / maxHp, 0.0F, 1.0F);
            HP_TRAIL.setTarget(hpRatio);
            float hpGhost = HP_TRAIL.update();

            int hpRgb = Config.HUD_COLOR_HP.get() & 0x00FFFFFF;
            if (!preview && player != null) {
                if (player.hasEffect(MobEffects.WITHER)) hpRgb = 0x7E22CE;
                else if (player.hasEffect(MobEffects.POISON)) hpRgb = 0x65A30D;
                else if (player.isFreezing()) hpRgb = 0x0284C7;
            }
            int hpColor = 0xFF000000 | hpRgb;

            double armor = preview ? 42.0 : Math.max(player.getAttributeValue(Attributes.ARMOR), ClientRpgStatsData.finalDefense);
            double res = preview ? 18.0 : ClientRpgStatsData.finalResistance;
            double maxArmorScale = Math.max(30.0, Math.ceil(armor / 30.0) * 30.0);
            float armorRatio = Math.clamp((float) (armor / maxArmorScale), 0.0F, 1.0F);
            int rawDefCfg = Config.HUD_COLOR_DEFENSE.get() & 0x00FFFFFF;
            // Migrar visualmente el antiguo azul neón por defecto (0x38BDF8) a plata lunar forjada (0xA39E9B)
            int defRgb = (rawDefCfg == 0x38BDF8) ? 0xA39E9B : rawDefCfg;
            int defColor = 0xFF000000 | defRgb;

            double food = preview ? 42.0 : com.wereworld.nutrition.NutritionManager.clientHunger;
            double sat = preview ? 26.0 : com.wereworld.nutrition.NutritionManager.clientSaturation;
            float foodRatio = Math.clamp((float) (food / 50.0), 0.0F, 1.0F);
            int foodRgb = (!preview && player != null && player.hasEffect(MobEffects.HUNGER))
                    ? 0x65A30D
                    : (Config.HUD_COLOR_HUNGER.get() & 0x00FFFFFF);
            int foodColor = 0xFF000000 | foodRgb;

            boolean transformed = preview || (ClientLycanthropyData.isLycanthrope && ClientLycanthropyData.isTransformed);
            boolean alpha = !preview && transformed && ClientLycanthropyData.isAlpha;
            int medallionAccent = alpha ? GothicUiHelper.LYCAN_ALPHA_ACCENT
                    : (transformed ? GothicUiHelper.LYCAN_BLOOD_ACCENT : GothicUiHelper.LYCAN_MOON_ACCENT);

            // Placa de obsidiana gótica detrás de los medidores
            UiShapes.fillChamferedPanel(g, x + 36, y + 6, 184, 48, 5.0F, 0xDF100C14, 0xEC060508, 0xBB575055);
            GothicUiHelper.drawDiamondPip(g, x + 216.0F, y + 10.0F, 1.8F, medallionAccent, GothicUiHelper.CORNER_HIGHLIGHT);
            GothicUiHelper.drawDiamondPip(g, x + 216.0F, y + 50.0F, 1.8F, medallionAccent, GothicUiHelper.CORNER_HIGHLIGHT);

            // Medidores inclinados vectoriales con surcos oscuros de hierro
            GothicUiHelper.drawSlantedMeter(g, x + 56, y + 10, 154, 12, 5.0F, hpRatio, hpGhost, hpColor, 0xDC08060A, 0xFF78716C);
            if (abs > 0.0F) {
                float maxAbsCap = preview ? 80.0F : (float) Math.max(1.0, ClientRpgStatsData.getMaxAbsorptionCap());
                float absFillW = Math.min(154.0F, Math.max(4.0F, (abs / maxAbsCap) * 154.0F));
                UiShapes.fillParallelogram(g, x + 56.0F, y + 20.0F, absFillW, 2.5F, 1.0F, 0xFFD97706, 0xFFFDE047);
            }
            GothicUiHelper.drawSlantedMeter(g, x + 56, y + 26, 140, 10, 4.0F, armorRatio, armorRatio, defColor, 0xDC08060A, 0xFF575055);
            GothicUiHelper.drawSlantedMeter(g, x + 56, y + 39, 126, 10, 4.0F, foodRatio, foodRatio, foodColor, 0xDC08060A, 0xFF575055);
            if (sat > 0.0) {
                float satW = Math.clamp((float) (sat / 50.0), 0.0F, 1.0F) * 126.0F;
                UiShapes.fillParallelogram(g, x + 56.5F, y + 39.2F, satW, 2.0F, 0.8F, 0xFFFDE047, 0xFFD97706);
            }

            // Medallón octogonal lupino + Anillo radial de XP de Progresión
            float cx = x + 28.0F;
            float cy = y + 30.0F;
            UiShapes.fillRegularPolygon(g, cx, cy, 24.0F, 8, (float) (Math.PI / 8.0), 0xFF17111B, 0xFF060508);
            UiShapes.strokeRegularPolygon(g, cx, cy, 24.0F, 8, (float) (Math.PI / 8.0), 1.5F, medallionAccent);

            float xpRatio = ClientProgressionData.progXpNext > 0
                    ? Math.clamp((float) ClientProgressionData.progXp / ClientProgressionData.progXpNext, 0.0F, 1.0F)
                    : 0.0F;
            if (preview) xpRatio = 0.65F;
            GothicUiHelper.drawRadialGauge(g, cx, cy, 18.0F, 21.5F, xpRatio, 0x771C1621, medallionAccent, 0xFFF59E0B);

            if (player != null) {
                int baseScale;
                float pYOffset;
                if (ClientCorruptionData.arcaneBeast) {
                    baseScale = 18;
                    pYOffset = 1.50F;
                } else if (alpha) {
                    baseScale = 20;
                    pYOffset = 1.45F;
                } else if (transformed) {
                    baseScale = 24;
                    pYOffset = 1.25F;
                } else {
                    baseScale = 36;
                    pYOffset = 0.90F;
                }
                // Transformar coordenadas locales de HudLayoutHandler al espacio real de pantalla para GuiEntityRenderState
                float scx = g.pose().m00() * cx + g.pose().m20();
                float scy = g.pose().m11() * cy + g.pose().m21();
                float sScale = Math.max(0.25F, Math.abs(g.pose().m00()));
                int r = Math.max(8, Math.round(16.0F * sScale));
                int px1 = Math.round(scx) - r;
                int py1 = Math.round(scy) - r;
                int px2 = Math.round(scx) + r;
                int py2 = Math.round(scy) + r;
                int pScale = Math.max(8, Math.round(baseScale * sScale));
                g.pose().pushMatrix();
                g.pose().identity();
                InventoryScreen.extractEntityInInventoryFollowsMouse(
                        g, px1, py1, px2, py2, pScale, pYOffset,
                        scx + 12.0F * sScale, scy - 4.0F * sScale, player);
                g.pose().popMatrix();
            } else {
                String formGlyph = alpha ? "♛" : (transformed ? "🐺" : "☾");
                g.centeredText(font, formGlyph, Math.round(cx), Math.round(cy) - 5, alpha ? 0xFFFBBF24 : (transformed ? 0xFFF87171 : 0xFFE7DFD8));
            }

            if (Config.HUD_SHOW_PROGRESSION.get()) {
                int lvl = preview ? 15 : ClientProgressionData.progLevel;
                UiShapes.fillRegularPolygon(g, x + 46.0F, y + 46.0F, 9.5F, 8, 0.0F, 0xFF1B141F, 0xFF070509);
                UiShapes.strokeRegularPolygon(g, x + 46.0F, y + 46.0F, 9.5F, 8, 0.0F, 1.1F, 0xFFD97706);
                g.centeredText(font, String.valueOf(lvl), x + 46, y + 42, 0xFFFBBF24);
            }

            // Valores numéricos sobre las barras
            String hpText = abs > 0.05F
                    ? String.format(Locale.ROOT, "%.0f+%.0f / %.0f", hp, abs, maxHp)
                    : String.format(Locale.ROOT, "%.0f / %.0f", hp, maxHp);
            g.centeredText(font, hpText, x + 135, y + 12, 0xFFF8F5F2);

            String armorText = res > 0.5
                    ? String.format(Locale.ROOT, "%.0f | %.0f%%", armor, res)
                    : String.format(Locale.ROOT, "%.0f", armor);
            g.centeredText(font, armorText, x + 128, y + 27, 0xFFE7DFD8);

            String foodText = String.format(Locale.ROOT, "%.0f/50 ⚡%.0f", food, sat);
            g.centeredText(font, foodText, x + 121, y + 40, 0xFFFEF3C7);

            // Badge de Absorción & Barra O2 sumergida
            boolean underWater = !preview && player != null && (player.isUnderWater() || player.getAirSupply() < player.getMaxAirSupply());
            if (abs > 0.05F) {
                int absY = underWater ? (y + 66) : (y + 56);
                String absText = String.format(Locale.ROOT, "🛡 +%.1f Abs.", abs);
                int absW = Math.max(76, font.width(absText) + 14);
                GothicUiHelper.drawGothicBadge(g, x + 56, absY, absW, 12, 0xFFFACC15, 230);
                g.text(font, absText, x + 63, absY + 2, 0xFFFEF08A, true);
            }
            if (underWater) {
                int air = Math.max(0, player.getAirSupply());
                int maxAir = Math.max(1, player.getMaxAirSupply());
                float airRatio = Math.clamp(air / (float) maxAir, 0.0F, 1.0F);
                GothicUiHelper.drawSlantedMeter(g, x + 56, y + 56, 114, 8, 3.0F, airRatio, airRatio, 0xFF06B6D4, 0xD006181C, 0xFF22D3EE);
                g.centeredText(font, Math.round(airRatio * 100.0F) + "% O₂", x + 114, y + 56, 0xFFECFEFF);
            }

            popShakeIfActive(g, shaking);
        }
    }

    // =========================================================================
    // 3. PANEL DE 3 STATS FIJADAS
    // =========================================================================
    private static final class PinnedStatsOverlay implements IConfigurableHudOverlay {
        private static final Identifier ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_pinned_stats");

        @Override
        public Identifier getOverlayId() { return ID; }

        @Override
        public Component getDisplayName() { return Component.translatable("hud.wereworld.module.pinned_stats"); }

        @Override
        public UiRect getDefaultBounds(int sw, int sh) {
            return UiRect.of(8, 84, 126, 46);
        }

        @Override
        public boolean isOverlayVisible() {
            Minecraft mc = Minecraft.getInstance();
            return Config.VITAL_HUD_ENABLED.get()
                    && Config.HUD_SHOW_PINNED_STATS.get()
                    && !mc.gui.hud.isHidden()
                    && mc.player != null
                    && mc.gameMode != null
                    && mc.gameMode.canHurtPlayer();
        }

        @Override
        public void renderOverlay(GuiGraphicsExtractor g, DeltaTracker dt) {
            renderStats(g, Minecraft.getInstance().font, Minecraft.getInstance().player);
        }

        @Override
        public void renderPreview(GuiGraphicsExtractor g, DeltaTracker dt) {
            renderStats(g, Minecraft.getInstance().font, Minecraft.getInstance().player);
        }

        private void renderStats(GuiGraphicsExtractor g, Font font, Player player) {
            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            GothicUiHelper.drawGothicBadge(g, b.x(), b.y(), b.width(), b.height(), resolveLycanHudAccent(), 235);
            String[] keys = {Config.PINNED_STAT_1.get(), Config.PINNED_STAT_2.get(), Config.PINNED_STAT_3.get()};
            for (int i = 0; i < 3; i++) {
                int ry = b.y() + 5 + i * 13;
                int col = RpgPlayerHudOverlay.getStatColor(keys[i]);
                GothicUiHelper.drawDiamondPip(g, b.x() + 9.0F, ry + 4.0F, 2.1F, col, GothicUiHelper.CORNER_HIGHLIGHT);
                String label = RpgPlayerHudOverlay.getStatShortLabel(keys[i]);
                String val = RpgPlayerHudOverlay.getStatFormattedValue(keys[i], player);
                g.text(font, label, b.x() + 15, ry, 0xFFD6CEC8, true);
                int vw = font.width(val);
                g.text(font, val, b.right() - 6 - vw, ry, col, true);
            }
        }
    }

    // =========================================================================
    // 4. INDICADORES DE COMBATE Y BUFFS DE COMIDA
    // =========================================================================
    private static final class CombatStatusOverlay implements IConfigurableHudOverlay {
        private static final Identifier ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_combat_status");

        @Override
        public Identifier getOverlayId() { return ID; }

        @Override
        public Component getDisplayName() { return Component.translatable("hud.wereworld.module.combat"); }

        @Override
        public UiRect getDefaultBounds(int sw, int sh) {
            return UiRect.of(Math.max(8, (sw - 144) / 2), Math.max(8, sh - 96), 144, 52);
        }

        @Override
        public boolean isOverlayVisible() {
            Minecraft mc = Minecraft.getInstance();
            return Config.VITAL_HUD_ENABLED.get()
                    && Config.HUD_SHOW_COMBAT.get()
                    && !mc.gui.hud.isHidden()
                    && mc.player != null
                    && mc.gameMode != null
                    && mc.gameMode.canHurtPlayer();
        }

        @Override
        public void renderOverlay(GuiGraphicsExtractor g, DeltaTracker dt) {
            renderCombat(g, Minecraft.getInstance().font, false);
        }

        @Override
        public void renderPreview(GuiGraphicsExtractor g, DeltaTracker dt) {
            renderCombat(g, Minecraft.getInstance().font, true);
        }

        private void renderCombat(GuiGraphicsExtractor g, Font font, boolean preview) {
            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            int cx = b.centerX();
            int y = b.y() + 36;

            double vPts = preview ? 320.0 : ClientRpgStatsData.vengeancePts;
            if (vPts > 0.05) {
                double pts = Math.min(500.0, vPts);
                float ratio = (float) (pts / 500.0);
                boolean ready = pts >= 500.0;
                int fillCol = ready ? UiAnimator.lerpColor(0xFFFF9800, 0xFFFDE047, UiAnimator.pulse01(2.2F)) : 0xFFE65100;
                int bx = cx - 60;
                GothicUiHelper.drawSlantedMeter(g, bx, y, 120, 12, 4.0F, ratio, ratio, fillCol, 0xCC160B05, ready ? 0xFFFFD54F : 0xFF7C2D12);
                String txt = ready
                        ? "⚔ Contraataque: ¡LISTO!"
                        : String.format(Locale.ROOT, "⚔ Venganza: %.0f/500", pts);
                g.centeredText(font, txt, cx, y + 2, ready ? 0xFFFFF59D : 0xFFFFFFFF);
                y -= 14;
            }

            if (ClientCorruptEssenceData.active) {
                y = drawChip(g, font, cx, y, "⚡ Esencia Corrupta 1:6", 0xFFDC2626, 0xFFFECACA);
            }
            if (ClientRpgStatsData.overwhelmPrep) {
                y = drawChip(g, font, cx, y, "✦ Abrumar · 100% Perf.", 0xFFFACC15, 0xFFFDE047);
            } else if (ClientRpgStatsData.pierceLockSecs > 0) {
                y = drawChip(g, font, cx, y, "✖ Perf. 0 · " + ClientRpgStatsData.pierceLockSecs + "s", 0xFF94A3B8, 0xFFE2E8F0);
            }
            if (ClientRpgStatsData.snatchSecs > 0) {
                y = drawChip(g, font, cx, y, "✦ Robo Stats · " + ClientRpgStatsData.snatchSecs + "s", 0xFFA855F7, 0xFFE9D5FF);
            }
            if (preview || (ClientRpgStatsData.foodBuffSecs > 0 && !ClientRpgStatsData.foodBuffLabel.isEmpty())) {
                int secsTotal = preview ? 95 : ClientRpgStatsData.foodBuffSecs;
                String baseLbl = preview ? "🍖 Festín Alpha" : ClientRpgStatsData.foodBuffLabel;
                int mins = secsTotal / 60;
                int secs = secsTotal % 60;
                String dur = mins > 0 ? String.format(Locale.ROOT, "%d:%02d", mins, secs) : (secs + "s");
                int rgb = preview ? 0x22C55E : (ClientRpgStatsData.foodBuffColor & 0x00FFFFFF);
                drawChip(g, font, cx, y, baseLbl + " · " + dur, 0xFF000000 | rgb, 0xFFF8FAFC);
            }
        }

        private int drawChip(GuiGraphicsExtractor g, Font font, int centerX, int y, String txt, int accent, int textCol) {
            int w = font.width(txt) + 16;
            int x = centerX - w / 2;
            GothicUiHelper.drawGothicBadge(g, x, y, w, 13, accent, 230);
            g.centeredText(font, txt, centerX + 1, y + 3, textCol);
            return y - 15;
        }
    }

    // =========================================================================
    // 5. DURABILIDAD DE EQUIPO
    // =========================================================================
    private static final class DurabilityOverlay implements IConfigurableHudOverlay {
        private static final Identifier ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_durability");

        @Override
        public Identifier getOverlayId() { return ID; }

        @Override
        public Component getDisplayName() { return Component.translatable("hud.wereworld.module.durability"); }

        @Override
        public UiRect getDefaultBounds(int sw, int sh) {
            return UiRect.of(8, Math.max(8, sh - 108), 80, 96);
        }

        @Override
        public boolean isOverlayVisible() {
            Minecraft mc = Minecraft.getInstance();
            return Config.VITAL_HUD_ENABLED.get()
                    && Config.HUD_SHOW_DURABILITY.get()
                    && !mc.gui.hud.isHidden()
                    && mc.player != null
                    && mc.gameMode != null
                    && mc.gameMode.canHurtPlayer();
        }

        @Override
        public void renderOverlay(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            DURABILITY_SCRATCH.clear();
            for (EquipmentSlot s : DURABILITY_SLOTS) {
                ItemStack st = mc.player.getItemBySlot(s);
                if (!st.isEmpty() && st.isDamageableItem() && st.getMaxDamage() > 0) {
                    DURABILITY_SCRATCH.add(st);
                }
            }
            if (DURABILITY_SCRATCH.isEmpty()) return;

            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            int x = b.x();
            int startY = b.y();
            for (int i = 0; i < DURABILITY_SCRATCH.size(); i++) {
                ItemStack st = DURABILITY_SCRATCH.get(i);
                int max = st.getMaxDamage();
                int rem = Math.max(0, max - st.getDamageValue());
                float ratio = Math.clamp((float) rem / max, 0.0F, 1.0F);
                int y = startY + i * 18;
                int acc = ratio > 0.5F ? 0xFF22C55E : (ratio > 0.2F ? 0xFFFACC15 : 0xFFEF4444);

                GothicUiHelper.drawGothicBadge(g, x, y, 78, 17, acc, 220);
                g.item(st, x + 4, y + 1);
                g.text(mc.font, rem + "/" + max, x + 22, y + 2, ratio > 0.5F ? 0xFFE7DFD8 : (ratio > 0.2F ? 0xFFFDE047 : 0xFFFCA5A5), true);
                GothicUiHelper.drawSlantedMeter(g, x + 22, y + 12, 50, 3, 1.5F, ratio, ratio, acc, 0xFF1A141F, 0x88575055);
            }
        }

        @Override
        public void renderPreview(GuiGraphicsExtractor g, DeltaTracker dt) {
            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            GothicUiHelper.drawGothicBadge(g, b.x(), b.y(), 78, 22, 0xFF22C55E, 220);
            g.text(Minecraft.getInstance().font, "⚒ Equipo 100%", b.x() + 8, b.y() + 6, 0xFFE2E8F0, true);
        }
    }

    // =========================================================================
    // 6. OLFATO FERAL / RADAR DE BESTIA
    // =========================================================================
    private static final class FeralSenseOverlay implements IConfigurableHudOverlay {
        private static final Identifier ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_feral_sense");

        @Override
        public Identifier getOverlayId() { return ID; }

        @Override
        public Component getDisplayName() { return Component.translatable("hud.wereworld.module.feral_sense"); }

        @Override
        public UiRect getDefaultBounds(int sw, int sh) {
            return UiRect.of(8, 136, 196, 22);
        }

        @Override
        public boolean isOverlayVisible() {
            Minecraft mc = Minecraft.getInstance();
            return !"OFF".equalsIgnoreCase(Config.HUNTER_BANNER_MODE.get())
                    && !mc.gui.hud.isHidden()
                    && mc.player != null
                    && ClientLycanthropyData.isLycanthrope
                    && ClientLycanthropyData.isTransformed;
        }

        @Override
        public void renderOverlay(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            if (mc.level != null) {
                long gt = mc.level.getGameTime();
                if (gt - lastPreyScanTick >= 20L || gt < lastPreyScanTick) {
                    lastPreyScanTick = gt;
                    cachedPreyCount = mc.level.getEntitiesOfClass(Mob.class, mc.player.getBoundingBox().inflate(200.0), Mob::isAlive).size();
                }
            }
            renderBanner(g, mc.font, cachedPreyCount, mc.player);
        }

        @Override
        public void renderPreview(GuiGraphicsExtractor g, DeltaTracker dt) {
            renderBanner(g, Minecraft.getInstance().font, 14, null);
        }

        private void renderBanner(GuiGraphicsExtractor g, Font font, int preyCount, Player player) {
            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            int frameCol = ClientLycanthropyData.isAlpha ? GothicUiHelper.LYCAN_ALPHA_ACCENT : GothicUiHelper.LYCAN_BLOOD_ACCENT;
            GothicUiHelper.drawGothicBadge(g, b.x(), b.y(), b.width(), 20, frameCol, 235);

            // Anillo radar animado en el costado izquierdo
            float rcx = b.x() + 14.0F;
            float rcy = b.y() + 10.0F;
            float sweepAngle = (UiAnimator.timeSeconds() * 210.0F) % 360.0F;
            UiShapes.fillArcRing(g, rcx, rcy, 4.5F, 7.0F, 0.0F, 360.0F, 16, 0x55241A29, 0x55241A29);
            UiShapes.fillArcRing(g, rcx, rcy, 4.5F, 7.0F, sweepAngle, 95.0F, 10, frameCol, 0xFFF59E0B);

            Component txt = Component.translatable("hud.wereworld.feral_smell", preyCount);
            g.text(font, txt, b.x() + 26, b.y() + 6, 0xFFF5ECE6, true);

            if (player != null && (player.hasEffect(ModMobEffects.SILVER_POISON) || player.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION))) {
                GothicUiHelper.drawDiamondPip(g, b.right() - 10.0F, b.y() + 10.0F, 3.0F, 0xFFEF4444, 0xFFFFFFFF);
            }
        }
    }

    // =========================================================================
    // 7. PLACA DE OBJETIVO EN COMBATE / LICÁNTROPO
    // =========================================================================
    private static final class TargetPlateOverlay implements IConfigurableHudOverlay {
        private static final Identifier ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_target_plate");

        @Override
        public Identifier getOverlayId() { return ID; }

        @Override
        public Component getDisplayName() { return Component.translatable("hud.wereworld.module.target_plate"); }

        @Override
        public UiRect getDefaultBounds(int sw, int sh) {
            return UiRect.of(Math.max(8, (sw - 156) / 2), Math.max(44, (sh / 2) - 56), 156, 34);
        }

        @Override
        public boolean isOverlayVisible() {
            Minecraft mc = Minecraft.getInstance();
            return !mc.gui.hud.isHidden() && mc.player != null && ClientLycanthropyData.isTransformed
                    && findLookedAtEntity(mc, 24.0) != null;
        }

        @Override
        public void renderOverlay(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            LivingEntity target = findLookedAtEntity(mc, 24.0);
            if (target == null || mc.player == null) return;

            float hp = Math.max(0.0F, target.getHealth());
            float maxHp = Math.max(1.0F, target.getMaxHealth());
            float ratio = Math.clamp(hp / maxHp, 0.0F, 1.0F);
            if (!target.getUUID().equals(lastTargetUuid)) {
                lastTargetUuid = target.getUUID();
                TARGET_HP_TRAIL.snap(ratio);
            } else {
                TARGET_HP_TRAIL.setTarget(ratio);
            }
            int dist = Math.round(target.distanceTo(mc.player));
            renderPlate(g, mc.font, target.getDisplayName(), hp, maxHp, ratio, TARGET_HP_TRAIL.update(), dist);
        }

        @Override
        public void renderPreview(GuiGraphicsExtractor g, DeltaTracker dt) {
            renderPlate(g, Minecraft.getInstance().font, Component.literal("Licántropo Alfa"), 142.0F, 200.0F, 0.71F, 0.85F, 12);
        }

        private void renderPlate(GuiGraphicsExtractor g, Font font, Component name, float hp, float maxHp, float ratio, float ghost, int distM) {
            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            int accent = ClientLycanthropyData.isAlpha ? GothicUiHelper.LYCAN_ALPHA_ACCENT : GothicUiHelper.LYCAN_BLOOD_ACCENT;
            UiShapes.fillChamferedPanel(g, b.x(), b.y(), b.width(), b.height(), 5.0F, 0xEE120D16, 0xF6060508, accent);

            String distStr = distM + "m";
            g.text(font, name, b.x() + 8, b.y() + 5, 0xFFF5ECE6, true);
            g.text(font, distStr, b.right() - 8 - font.width(distStr), b.y() + 5, 0xFFA39E9B, true);

            int barCol = ratio > 0.5F ? 0xFFB91C1C : (ratio > 0.25F ? 0xFFD97706 : 0xFFEF4444);
            GothicUiHelper.drawSlantedMeter(g, b.x() + 8, b.y() + 16, b.width() - 16, 7, 3.0F, ratio, ghost, barCol, 0xDC08060A, 0xFF6E686B);

            String hpTxt = String.format(Locale.ROOT, "%.1f / %.1f ♥", hp, maxHp);
            g.centeredText(font, hpTxt, b.centerX(), b.y() + 24, 0xFFE7DFD8);
        }

        private LivingEntity findLookedAtEntity(Minecraft mc, double range) {
            if (mc.crosshairPickEntity instanceof LivingEntity living && living.isAlive() && !(living instanceof ArmorStand)) {
                return living;
            }
            var cam = mc.getCameraEntity();
            if (cam == null) return null;
            Vec3 eye = cam.getEyePosition(1.0F);
            Vec3 look = cam.getViewVector(1.0F);
            Vec3 end = eye.add(look.scale(range));
            AABB box = cam.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(cam, eye, end, box,
                    e -> !e.isSpectator() && e.isPickable() && e instanceof LivingEntity l && l.isAlive() && !(l instanceof ArmorStand),
                    range * range);
            return (hit != null && hit.getEntity() instanceof LivingEntity living) ? living : null;
        }
    }

    // =========================================================================
    // 8. ALERTAS ANIMADAS DE ESTADO
    // =========================================================================
    private static final class StatusAlertsOverlay implements IConfigurableHudOverlay {
        private static final Identifier ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "hud_alerts");

        @Override
        public Identifier getOverlayId() { return ID; }

        @Override
        public Component getDisplayName() { return Component.translatable("hud.wereworld.module.alerts"); }

        @Override
        public UiRect getDefaultBounds(int sw, int sh) {
            return UiRect.of(Math.max(8, sw - 168), Math.max(8, sh / 2 - 44), 160, 88);
        }

        @Override
        public boolean isOverlayVisible() {
            return !Minecraft.getInstance().gui.hud.isHidden() && !RpgPlayerHudOverlay.getStatusAlerts().isEmpty();
        }

        @Override
        public void renderOverlay(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            var alerts = RpgPlayerHudOverlay.getStatusAlerts();
            if (alerts.isEmpty()) return;
            long now = System.currentTimeMillis();
            alerts.removeIf(a -> a.expiresAtMs() <= now);

            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            int idx = 0;
            for (var alert : alerts) {
                long rem = alert.expiresAtMs() - now;
                int alpha = rem < 400L ? Math.max(30, (int) (255 * (rem / 400.0))) : 230;
                int rgb = alert.colorRgb() & 0x00FFFFFF;
                int w = mc.font.width(alert.label()) + 18;
                int x = Math.max(4, b.right() - w);
                int y = b.y() + idx * 17;
                GothicUiHelper.drawGothicBadge(g, x, y, w, 14, rgb, alpha);
                g.text(mc.font, alert.label(), x + 8, y + 3, (alpha << 24) | 0xF8FAFC, true);
                idx++;
            }
        }

        @Override
        public void renderPreview(GuiGraphicsExtractor g, DeltaTracker dt) {
            UiRect b = getDefaultBounds(g.guiWidth(), g.guiHeight());
            GothicUiHelper.drawGothicBadge(g, b.x() + 18, b.y() + 8, 134, 15, 0xFFA855F7, 225);
            g.text(Minecraft.getInstance().font, "✦ Alerta RPG", b.x() + 26, b.y() + 11, 0xFFF8FAFC, true);
        }
    }
}
