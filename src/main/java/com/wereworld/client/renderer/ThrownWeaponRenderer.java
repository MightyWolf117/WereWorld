package com.wereworld.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Renderizador direccional para proyectiles de armas (Espadas Largas y Hacha Maldita):
 * Orienta el arma según la dirección real de lanzamiento (horizontal, arriba o abajo)
 * con giro dinámico y escala de 2 bloques.
 */
public class ThrownWeaponRenderer<T extends ThrowableItemProjectile>
        extends EntityRenderer<T, ThrownWeaponRenderer.WeaponProjectileRenderState> {

    public static class WeaponProjectileRenderState extends ThrownItemRenderState {
        public float yRot;
        public float xRot;
    }

    private final ItemModelResolver itemModelResolver;

    public ThrownWeaponRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public WeaponProjectileRenderState createRenderState() {
        return new WeaponProjectileRenderState();
    }

    @Override
    public void extractRenderState(T entity, WeaponProjectileRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        this.itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.FIXED, entity);
        state.yRot = entity.getYRot(partialTick);
        state.xRot = entity.getXRot(partialTick);
    }

    @Override
    public void submit(WeaponProjectileRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        if (state.item.isEmpty()) return;
        poseStack.pushPose();
        poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, state.xRot - (state.ageInTicks * 28.0F));
        poseStack.scale(2.0F, 2.0F, 2.0F);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }
}
