package com.wereworld.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wereworld.WereWorld;
import com.wereworld.client.ModModelLayers;
import com.wereworld.client.model.CerberusModel;
import com.wereworld.entity.CerberusBossEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class CerberusRenderer extends MobRenderer<CerberusBossEntity, CerberusRenderState, CerberusModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/cerberus.png");

    public CerberusRenderer(EntityRendererProvider.Context context) {
        super(context, new CerberusModel(context.bakeLayer(ModModelLayers.CERBERUS)), 1.6F);
    }

    @Override
    public CerberusRenderState createRenderState() {
        return new CerberusRenderState();
    }

    @Override
    public void extractRenderState(CerberusBossEntity entity, CerberusRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isAggressive = entity.isAggressive();
        state.attackTime = entity.getSwingAnimation(partialTick);
    }

    @Override
    protected void scale(CerberusRenderState state, PoseStack poseStack) {
        poseStack.scale(1.45F, 1.45F, 1.45F);
    }

    @Override
    public Identifier getTextureLocation(CerberusRenderState state) {
        return TEXTURE;
    }
}
