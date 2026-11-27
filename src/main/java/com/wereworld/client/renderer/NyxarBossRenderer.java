package com.wereworld.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wereworld.WereWorld;
import com.wereworld.client.ModModelLayers;
import com.wereworld.client.model.WerewolfModel;
import com.wereworld.entity.NyxarBossEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class NyxarBossRenderer extends MobRenderer<NyxarBossEntity, WerewolfRenderState, WerewolfModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/nyxar_boss.png");

    public NyxarBossRenderer(EntityRendererProvider.Context context) {
        super(context, new WerewolfModel(context.bakeLayer(ModModelLayers.NYXAR_BOSS)), 2.0F);
    }

    @Override
    public WerewolfRenderState createRenderState() {
        return new WerewolfRenderState();
    }

    @Override
    public void extractRenderState(NyxarBossEntity entity, WerewolfRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isAggressive = entity.isAggressive();
        state.isEating = entity.isEatingFood();
        state.eatTicks = state.isEating ? (entity.tickCount + partialTick) : 0.0F;
        state.isFeralSprint = !state.isEating && (entity.isAggressive() || entity.isSprinting() || state.walkAnimationSpeed > 0.55F);
        state.attackTime = entity.getSwingAnimation(partialTick);
        state.hurtProgress = entity.hurtTime > 0 ? Math.max(0.0F, (entity.hurtTime - partialTick) / 10.0F) : 0.0F;
        state.isOnGround = entity.onGround();
        state.verticalVelocity = (float) entity.getDeltaMovement().y;
    }

    @Override
    protected void scale(WerewolfRenderState state, PoseStack poseStack) {
        // Escala colosal de Jefe (1.85x) con skin roja maldita
        poseStack.scale(1.85F, 1.85F, 1.85F);
    }

    @Override
    public Identifier getTextureLocation(WerewolfRenderState state) {
        return TEXTURE;
    }
}
