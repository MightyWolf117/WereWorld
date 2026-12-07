package com.wereworld.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wereworld.WereWorld;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * Controlador de cliente para la cinemática de evolución a Alfa:
 * - Fuerza cámara en 3.ª persona y la aleja a 20 bloques.
 * - Renderiza rayos de luz emanando desde el jugador durante la transformación.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class AlphaCinematicClientHandler {

    private static boolean active = false;
    private static int ticksRemaining = 0;
    private static CameraType savedCamera = null;
    private static final Identifier BEAM_TEX = Identifier.withDefaultNamespace("textures/entity/beacon_beam.png");

    public static boolean isActive() {
        return active;
    }

    public static void setCinematic(boolean enable, int durationTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (enable) {
            if (!active && mc.options != null) {
                savedCamera = mc.options.getCameraType();
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
            active = true;
            ticksRemaining = durationTicks;
        } else {
            active = false;
            ticksRemaining = 0;
            if (savedCamera != null && mc.options != null) {
                mc.options.setCameraType(savedCamera);
                savedCamera = null;
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null && mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
        if (ticksRemaining > 0) {
            ticksRemaining--;
            if (ticksRemaining <= 0) {
                setCinematic(false, 0);
            }
        }
    }

    @SubscribeEvent
    public static void onCameraDistance(CalculateDetachedCameraDistanceEvent event) {
        if (active) {
            event.setDistance(20.0F);
        }
    }

    public static void submitLightBeams(PoseStack poseStack, SubmitNodeCollector collector, float ageInTicks, int lightCoords) {
        if (!active) return;
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.5F, 0.0F);
        poseStack.rotateDegrees(Axis.YP, ageInTicks * 4.5F);
        // 4 haces luminosos en cruz emanando hacia arriba y los lados
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, i * 90.0F);
            poseStack.rotateDegrees(Axis.ZP, 28.0F);
            poseStack.scale(0.35F, 8.0F, 0.35F);
            var rt = RenderTypes.beaconBeam(BEAM_TEX, true);
            collector.submitCustomGeometry(poseStack, rt, (pose, vc) -> {
                var m = pose.pose();
                int r = 210, g = 140, b = 255, a = 150;
                vc.addVertex(m, -0.5F, 0.0F, 0.0F).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0, 0, 1);
                vc.addVertex(m,  0.5F, 0.0F, 0.0F).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0, 0, 1);
                vc.addVertex(m,  0.5F, 1.0F, 0.0F).setColor(r, g, b, 0).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0, 0, 1);
                vc.addVertex(m, -0.5F, 1.0F, 0.0F).setColor(r, g, b, 0).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0, 0, 1);
            });
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
