package com.wereworld.performance;

import com.wereworld.Config;
import com.wereworld.WereWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * Optimizador de renderizado en cliente para mobs lejanos (> 60 bloques):
 * - Elimina sombras proyectadas (shadowRadius = 0).
 * - Congela animaciones de extremidades y respiración para renderizar a la mínima calidad posible.
 */
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class MobRenderPerformanceHandler {

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?, ?> event) {
        if (!Config.MOB_OPTIMIZATION_ENABLED.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        LivingEntityRenderState state = event.getRenderState();
        if (state == null || state instanceof AvatarRenderState) return;

        int maxDist = Config.MOB_HIBERNATION_DISTANCE.get();
        double maxDistSqr = (double) maxDist * (double) maxDist;

        double dx = state.x - mc.player.getX();
        double dy = state.y - mc.player.getY();
        double dz = state.z - mc.player.getZ();
        double distSqr = dx * dx + dy * dy + dz * dz;

        if (distSqr > maxDistSqr) {
            state.shadowRadius = 0.0F;
            state.walkAnimationSpeed = 0.0F;
            state.walkAnimationPos = 0.0F;
            state.ageInTicks = 0.0F;
            state.outlineColor = 0;
        }
    }
}
