package com.wereworld.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wereworld.client.model.WerewolfModel;
import com.wereworld.entity.DruidWerewolfEntity;
import com.wereworld.entity.WerewolfBiomeVariant;
import com.wereworld.registry.ModItems;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Renderizador del Licántropo Druida:
 * - Usa la skin correspondiente al bioma donde aparece.
 * - Sostiene un báculo mágico en la mano derecha con animación de lanzamiento.
 */
public class DruidWerewolfRenderer extends MobRenderer<DruidWerewolfEntity, WerewolfRenderState, WerewolfModel> {

    public DruidWerewolfRenderer(EntityRendererProvider.Context context) {
        super(context, new WerewolfModel(context.bakeLayer(com.wereworld.client.ModModelLayers.WEREWOLF)), 1.0F);
        this.addLayer(new RenderLayer<WerewolfRenderState, WerewolfModel>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, WerewolfRenderState state, float yRot, float xRot) {
                if (!state.heldStaffState.isEmpty()) {
                    poseStack.pushPose();
                    this.getParentModel().translateToHand(HumanoidArm.RIGHT, poseStack);
                    poseStack.rotateDegrees(Axis.XP, -90.0F);
                    poseStack.rotateDegrees(Axis.YP, 180.0F);
                    poseStack.translate(1.0F / 16.0F, 0.12F, -0.35F);
                    poseStack.scale(1.6F, 1.6F, 1.6F);
                    state.heldStaffState.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
                    poseStack.popPose();
                }
            }
        });
    }

    @Override
    public WerewolfRenderState createRenderState() {
        return new WerewolfRenderState();
    }

    @Override
    public void extractRenderState(DruidWerewolfEntity entity, WerewolfRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isAggressive = false;
        state.isEating = entity.isEatingFood();
        state.eatTicks = state.isEating ? (entity.tickCount + partialTick) : 0.0F;
        state.isFeralSprint = false;
        state.attackTime = 0.0F;
        state.hurtProgress = entity.hurtTime > 0 ? Math.max(0.0F, (entity.hurtTime - partialTick) / 10.0F) : 0.0F;
        state.isOnGround = entity.onGround();
        state.verticalVelocity = (float) entity.getDeltaMovement().y;
        state.biomeVariant = entity.getBiomeVariant().ordinal();
        state.isSwimming = entity.isSwimming() || (entity.isInWater() && !entity.onGround());
        state.isSleeping = entity.isSleeping();
        state.isDancing = entity.isDancing();
        state.isDruid = true;
        state.isDruidCasting = entity.isCasting();
        this.itemModelResolver.updateForLiving(state.heldStaffState, new ItemStack(ModItems.DRUID_STAFF.get()),
                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
    }

    @Override
    public Identifier getTextureLocation(WerewolfRenderState state) {
        return WerewolfBiomeVariant.byOrdinal(state.biomeVariant).getTexture();
    }
}
