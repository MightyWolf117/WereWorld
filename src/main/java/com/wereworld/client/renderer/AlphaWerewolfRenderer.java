package com.wereworld.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wereworld.WereWorld;
import com.wereworld.client.model.WerewolfModel;
import com.wereworld.entity.AlphaWerewolfEntity;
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

public class AlphaWerewolfRenderer extends MobRenderer<AlphaWerewolfEntity, WerewolfRenderState, WerewolfModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/alpha_werewolf.png");

    public AlphaWerewolfRenderer(EntityRendererProvider.Context context) {
        super(context, new WerewolfModel(context.bakeLayer(com.wereworld.client.ModModelLayers.ALPHA_WEREWOLF)), 1.6F);
        this.addLayer(new RenderLayer<WerewolfRenderState, WerewolfModel>(this) {
            @Override
            public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, WerewolfRenderState state, float yRot, float xRot) {
                if (state.isEating && !state.heldFoodState.isEmpty()) {
                    poseStack.pushPose();
                    this.getParentModel().translateToHand(HumanoidArm.RIGHT, poseStack);
                    poseStack.rotateDegrees(Axis.XP, -90.0F);
                    poseStack.rotateDegrees(Axis.YP, 180.0F);
                    poseStack.translate(3.2F / 16.0F, 0.16F, -0.18F);
                    state.heldFoodState.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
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
    public void extractRenderState(AlphaWerewolfEntity entity, WerewolfRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isAggressive = entity.isAggressive();
        state.isEating = entity.isEatingFood();
        state.eatTicks = state.isEating ? (entity.tickCount + partialTick) : 0.0F;
        if (state.isEating) {
            ItemStack food = entity.getMainHandItem().isEmpty() ? new ItemStack(ModItems.ALPHA_WEREWOLF_MEAT.get()) : entity.getMainHandItem();
            this.itemModelResolver.updateForLiving(state.heldFoodState, food, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
        } else {
            state.heldFoodState.clear();
        }
        state.isFeralSprint = !state.isEating && (entity.isAggressive() || entity.isSprinting() || state.walkAnimationSpeed > 0.55F);
        state.attackTime = entity.getSwingAnimation(partialTick);
        state.hurtProgress = entity.hurtTime > 0 ? Math.max(0.0F, (entity.hurtTime - partialTick) / 10.0F) : 0.0F;
        state.isOnGround = entity.onGround();
        state.verticalVelocity = (float) entity.getDeltaMovement().y;
    }

    @Override
    protected void scale(WerewolfRenderState state, PoseStack poseStack) {
        // Mide un 50% más que el licántropo común (escala x1.5)
        poseStack.scale(1.5F, 1.5F, 1.5F);
    }

    @Override
    public Identifier getTextureLocation(WerewolfRenderState state) {
        return TEXTURE;
    }
}
