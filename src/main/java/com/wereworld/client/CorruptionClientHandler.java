package com.wereworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wereworld.WereWorld;
import com.wereworld.client.gui.GothicUiHelper;
import com.wereworld.client.model.WerewolfModel;
import com.wereworld.client.renderer.WerewolfRenderState;
import com.wereworld.registry.ModSounds;
import com.wereworld.worldgen.ModDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Efectos visuales y sonoros de cliente para las 6 Etapas de Corrupción:
 * - Etapa 1: Ruidos fantasma alrededor del jugador.
 * - Etapa 2: Alucinaciones visuales de modelos 3D (sin cambiar hitbox).
 * - Etapa 3: FOV -40%, bordes oscuros y contorno rojo.
 * - Etapa 5: Postura a 4 patas + HUD de contador QTE (máx 30 pulsaciones, ventana 5s).
 * - Etapa 6: Indicador de Bestia Arcano + Vida Usable máxima.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class CorruptionClientHandler {

    private static final double HALLUCINATION_RADIUS_SQR = 14.0 * 14.0;
    private static final int MAX_HALLUCINATED_MOBS = 8;

    private static final Identifier TEX_CREEPER = Identifier.withDefaultNamespace("textures/entity/creeper/creeper.png");
    private static final Identifier TEX_SKELETON = Identifier.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
    private static final Identifier TEX_ZOMBIE = Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png");
    private static final Identifier TEX_WEREWOLF = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf.png");

    private static CreeperModel creeperModel;
    private static SkeletonModel<SkeletonRenderState> skeletonModel;
    private static ZombieModel<ZombieRenderState> zombieModel;
    private static WerewolfModel werewolfModel;

    private static final CreeperRenderState[] CREEPER_STATES = new CreeperRenderState[MAX_HALLUCINATED_MOBS];
    private static final SkeletonRenderState[] SKELETON_STATES = new SkeletonRenderState[MAX_HALLUCINATED_MOBS];
    private static final ZombieRenderState[] ZOMBIE_STATES = new ZombieRenderState[MAX_HALLUCINATED_MOBS];
    private static final WerewolfRenderState[] WEREWOLF_STATES = new WerewolfRenderState[MAX_HALLUCINATED_MOBS];

    static {
        for (int i = 0; i < MAX_HALLUCINATED_MOBS; i++) {
            CREEPER_STATES[i] = new CreeperRenderState();
            SKELETON_STATES[i] = new SkeletonRenderState();
            ZOMBIE_STATES[i] = new ZombieRenderState();
            WEREWOLF_STATES[i] = new WerewolfRenderState();
        }
    }

    private static final List<LivingEntity> NEARBY_HALLUCINATION_MOBS = new ArrayList<>(MAX_HALLUCINATED_MOBS);

    private static void ensureModelsBaked(Minecraft mc) {
        if (creeperModel != null) return;
        var models = mc.getEntityModels();
        creeperModel = new CreeperModel(models.bakeLayer(ModelLayers.CREEPER));
        skeletonModel = new SkeletonModel<>(models.bakeLayer(ModelLayers.SKELETON));
        zombieModel = new ZombieModel<>(models.bakeLayer(ModelLayers.ZOMBIE));
        werewolfModel = new WerewolfModel(models.bakeLayer(ModModelLayers.WEREWOLF));
    }

    private static void copySharedState(LivingEntityRenderState src, LivingEntityRenderState dst) {
        dst.ageInTicks = src.ageInTicks;
        dst.walkAnimationPos = src.walkAnimationPos;
        dst.walkAnimationSpeed = src.walkAnimationSpeed;
        dst.yRot = src.yRot;
        dst.xRot = src.xRot;
        dst.bodyRot = src.bodyRot;
        dst.lightCoords = src.lightCoords;
        dst.outlineColor = src.outlineColor;
        dst.hasRedOverlay = src.hasRedOverlay;
        dst.pose = src.pose;
        dst.deathTime = src.deathTime;
        dst.scale = 1.0F;
    }

    @SubscribeEvent
    public static void onRenderLivingHallucination(RenderLivingEvent.Pre<?, ?, ?> event) {
        if (ClientCorruptionData.stage < 2) return;
        var state = event.getRenderState();
        if (state == null || state instanceof AvatarRenderState) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        double pdx = state.x - mc.player.getX();
        double pdy = state.y - mc.player.getY();
        double pdz = state.z - mc.player.getZ();
        double distToPlayerSqr = pdx * pdx + pdy * pdy + pdz * pdz;

        // Etapa 3+: Contorno rojo brillante solo en entidades en inmediaciones (<= 24 bloques)
        if (ClientCorruptionData.stage >= 3 && distToPlayerSqr <= 576.0) {
            state.outlineColor = 0xFFFF1A1A;
        }

        // Etapa 2+: Alucinación 3D únicamente sobre los mobs más cercanos en las inmediaciones (máx 8 en <=14m)
        if (distToPlayerSqr > HALLUCINATION_RADIUS_SQR + 4.0 || NEARBY_HALLUCINATION_MOBS.isEmpty()) return;

        int slotIdx = -1;
        LivingEntity living = null;
        double bestDist = 0.25;
        float pt = event.getPartialTick();
        for (int i = 0; i < NEARBY_HALLUCINATION_MOBS.size(); i++) {
            LivingEntity le = NEARBY_HALLUCINATION_MOBS.get(i);
            if (!le.isAlive()) continue;
            double d2 = le.getPosition(pt).distanceToSqr(state.x, state.y, state.z);
            if (d2 < bestDist) {
                bestDist = d2;
                living = le;
                slotIdx = i;
            }
        }
        if (living == null || slotIdx < 0) return;

        ensureModelsBaked(mc);
        event.setCanceled(true);

        PoseStack poseStack = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        int bucket = Math.floorMod((clientTicks / 60) + living.getId(), 4);

        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, 180.0F - state.bodyRot);
        if (state.deathTime > 0.0F) {
            float deathFall = Mth.sqrt((state.deathTime - 1.0F) / 20.0F * 1.6F);
            if (deathFall > 1.0F) deathFall = 1.0F;
            poseStack.rotateDegrees(Axis.ZP, deathFall * 90.0F);
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        switch (bucket) {
            case 0 -> {
                CreeperRenderState cs = CREEPER_STATES[slotIdx];
                copySharedState(state, cs);
                cs.swelling = 0.0F;
                cs.isPowered = false;
                creeperModel.setupAnim(cs);
                collector.submitModel(creeperModel, cs, poseStack, creeperModel.renderType(TEX_CREEPER),
                        state.lightCoords, overlayCoords, -1, null, state.outlineColor);
            }
            case 1 -> {
                SkeletonRenderState ss = SKELETON_STATES[slotIdx];
                copySharedState(state, ss);
                ss.isAggressive = false;
                ss.isHoldingBow = false;
                ss.isShaking = false;
                skeletonModel.setupAnim(ss);
                collector.submitModel(skeletonModel, ss, poseStack, skeletonModel.renderType(TEX_SKELETON),
                        state.lightCoords, overlayCoords, -1, null, state.outlineColor);
            }
            case 2 -> {
                ZombieRenderState zs = ZOMBIE_STATES[slotIdx];
                copySharedState(state, zs);
                zs.isAggressive = false;
                zs.isConverting = false;
                zombieModel.setupAnim(zs);
                collector.submitModel(zombieModel, zs, poseStack, zombieModel.renderType(TEX_ZOMBIE),
                        state.lightCoords, overlayCoords, -1, null, state.outlineColor);
            }
            default -> {
                WerewolfRenderState ws = WEREWOLF_STATES[slotIdx];
                copySharedState(state, ws);
                ws.isEating = false;
                ws.isCrouching = (state.pose == net.minecraft.world.entity.Pose.CROUCHING);
                ws.eatTicks = 0.0F;
                ws.attackTime = 0.0F;
                ws.hurtProgress = 0.0F;
                ws.isFeralSprint = false;
                ws.isBrutalSprint = false;
                ws.isAggressive = false;
                ws.isSwimming = false;
                ws.isSleeping = false;
                ws.isDancing = false;
                werewolfModel.setupAnim(ws);
                collector.submitModel(werewolfModel, ws, poseStack, werewolfModel.renderType(TEX_WEREWOLF),
                        state.lightCoords, overlayCoords, -1, null, state.outlineColor);
            }
        }
        poseStack.popPose();
    }

    private static SoundEvent pickPhantomSound(Minecraft mc) {
        return switch (mc.player.getRandom().nextInt(6)) {
            case 0 -> ModSounds.WEREWOLF_VIOLENT_GROWL.get();
            case 1 -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace("entity.sheep.ambient"));
            case 2 -> SoundEvents.VILLAGER_AMBIENT;
            case 3 -> SoundEvents.ZOMBIE_AMBIENT;
            case 4 -> SoundEvents.SKELETON_AMBIENT;
            default -> SoundEvents.CREEPER_PRIMED;
        };
    }

    private static int clientTicks = 0;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            NEARBY_HALLUCINATION_MOBS.clear();
            return;
        }
        clientTicks++;

        // Etapa 2+: Cachear hasta 8 mobs más cercanos dentro de 14 bloques cada 4 ticks (evita O(N^2) por frame)
        if (ClientCorruptionData.stage >= 2) {
            if (clientTicks % 4 == 0) {
                NEARBY_HALLUCINATION_MOBS.clear();
                for (var e : mc.level.entitiesForRendering()) {
                    if (e instanceof LivingEntity le && !(le instanceof Player) && le.isAlive()
                            && le.distanceToSqr(mc.player) <= HALLUCINATION_RADIUS_SQR) {
                        NEARBY_HALLUCINATION_MOBS.add(le);
                    }
                }
                if (NEARBY_HALLUCINATION_MOBS.size() > MAX_HALLUCINATED_MOBS) {
                    NEARBY_HALLUCINATION_MOBS.sort(Comparator.comparingDouble(le -> le.distanceToSqr(mc.player)));
                    NEARBY_HALLUCINATION_MOBS.subList(MAX_HALLUCINATED_MOBS, NEARBY_HALLUCINATION_MOBS.size()).clear();
                }
            }
        } else if (!NEARBY_HALLUCINATION_MOBS.isEmpty()) {
            NEARBY_HALLUCINATION_MOBS.clear();
        }

        // Etapa 1+: Ruidos fantasma aleatorios alrededor del jugador
        if (ClientCorruptionData.stage >= 1 && clientTicks % 90 == 0 && mc.player.getRandom().nextFloat() < 0.65F) {
            SoundEvent snd = pickPhantomSound(mc);
            double dx = (mc.player.getRandom().nextDouble() - 0.5) * 14.0;
            double dz = (mc.player.getRandom().nextDouble() - 0.5) * 14.0;
            mc.level.playLocalSound(mc.player.getX() + dx, mc.player.getY(), mc.player.getZ() + dz,
                    snd, SoundSource.AMBIENT, 0.75F, 0.85F + mc.player.getRandom().nextFloat() * 0.3F, false);
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (ClientCorruptionData.stage >= 3) {
            event.setFOV(event.getFOV() * 0.60F); // Reduce FOV en 40%
        }
    }

    @SubscribeEvent
    public static void onRenderCorruptionOverlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;

        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        GuiGraphicsExtractor g = event.getGuiGraphics();
        Font font = mc.font;

        // Etapa 3+: Oscurecimiento de bordes (viñeta carmesí oscura)
        if (ClientCorruptionData.stage >= 3) {
            int alpha = Math.min(180, 75 + ClientCorruptionData.stage * 18);
            int col = (alpha << 24) | 0x001A050A;
            g.fill(0, 0, w, 16, col);
            g.fill(0, h - 16, w, h, col);
            g.fill(0, 16, 16, h - 16, col);
            g.fill(w - 16, 16, w, h - 16, col);
        }

        boolean inLunar = mc.level != null && mc.level.dimension().equals(ModDimensions.LUNAR_DEPTHS_LEVEL);
        if (inLunar || ClientCorruptionData.corruption > 0.1 || ClientCorruptionData.arcaneBeast) {
            int stageIdx = Math.clamp(ClientCorruptionData.stage, 0, 6);
            String stageName = net.minecraft.network.chat.Component.translatable("hud.wereworld.corruption_stage.name." + stageIdx).getString();
            String txt = ClientCorruptionData.arcaneBeast
                    ? String.format(Locale.ROOT, "✦ BESTIA ARCANA (%s) · HP Usable: %.0f%%", stageName, ClientCorruptionData.usableHpPct)
                    : String.format(Locale.ROOT, "Corrupción: %.1f%% · Etapa %d/6 (%s)", ClientCorruptionData.corruption, stageIdx, stageName);
            int accent = ClientCorruptionData.arcaneBeast ? 0xFFA855F7
                    : (stageIdx >= 3 ? 0xFFDC143C : 0xFFE11D48);
            int bw = font.width(txt) + 14;
            int bx = (w - bw) / 2;
            int by = 6;
            GothicUiHelper.drawGothicBadge(g, bx, by, bw, 13, accent, 225);
            g.text(font, txt, bx + 7, by + 3, 0xFFF8FAFC, true);

            // Descripción de la etapa activa justo debajo del indicador principal
            String desc = net.minecraft.network.chat.Component.translatable("hud.wereworld.corruption_stage.desc." + stageIdx).getString();
            int dw = font.width(desc) + 14;
            int dx = (w - dw) / 2;
            int dy = by + 15;
            GothicUiHelper.drawGothicBadge(g, dx, dy, dw, 12, accent, 200);
            g.text(font, desc, dx + 7, dy + 2, 0xFFE2E8F0, true);
        }

        // Etapa 5: Contador QTE en pantalla
        if (ClientCorruptionData.qteActive) {
            double secs = ClientCorruptionData.qteTicksLeft / 20.0;
            String qteLine = String.format(Locale.ROOT, "¡PRESIONA [V] TRANSFORMAR! %d / %d (%.1fs)",
                    ClientCorruptionData.qteProgress, ClientCorruptionData.qteTarget, secs);
            int qw = font.width(qteLine) + 18;
            int qx = (w - qw) / 2;
            int qy = h / 2 - 68;
            GothicUiHelper.drawGothicBadge(g, qx, qy, qw, 16, 0xFFEF4444, 240);
            g.text(font, qteLine, qx + 9, qy + 4, 0xFFFACC15, true);
        }
    }
}
