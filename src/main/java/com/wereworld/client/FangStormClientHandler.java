package com.wereworld.client;

import com.wereworld.WereWorld;
import com.wereworld.client.gui.FangStormFilterScreen;
import com.wereworld.network.OpenFangStormFilterPayload.TargetEntry;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

import java.util.List;

@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class FangStormClientHandler {

    private static boolean active = false;
    private static int ticksRemaining = 0;
    private static float baseYaw = 0.0F;
    private static CameraType savedCamera = null;

    public static boolean isActive() {
        return active;
    }

    public static void openFilterScreen(List<TargetEntry> entries) {
        Minecraft.getInstance().gui.setScreen(new FangStormFilterScreen(entries));
    }

    public static void setCinematic(boolean enable, int durationTicks, double cx, double cy, double cz, float yaw) {
        Minecraft mc = Minecraft.getInstance();
        if (enable) {
            if (!active && mc.options != null) {
                savedCamera = mc.options.getCameraType();
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
            active = true;
            ticksRemaining = durationTicks;
            baseYaw = yaw;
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
                setCinematic(false, 0, 0, 0, 0, 0);
            }
        }
    }

    @SubscribeEvent
    public static void onCameraDistance(CalculateDetachedCameraDistanceEvent event) {
        if (active) {
            // A ~48° de inclinación, distancia 13.5 eleva la cámara ~10 bloques mirando hacia la cabeza del jugador
            event.setDistance(13.5F);
        }
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!active) return;
        // 90° respecto al plano de la espalda del jugador, mirando hacia abajo a su cabeza
        event.setYaw(baseYaw + 90.0F);
        event.setPitch(48.0F);
    }
}
