package com.wereworld.client.renderer;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.builtin.BlockAndItemGeoLayer;
import com.wereworld.WereWorld;
import com.wereworld.client.model.WerewolfGeoModel;
import com.wereworld.entity.DruidWerewolfEntity;
import com.wereworld.entity.WerewolfBiomeVariant;
import com.wereworld.registry.ModItems;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Renderizador GeckoLib 5 del Licántropo Druida:
 * - Usa la skin correspondiente al bioma donde aparece.
 * - Sostiene el báculo mágico en el hueso right_hand.
 */
public class DruidWerewolfRenderer extends GeoEntityRenderer<DruidWerewolfEntity, LivingEntityRenderState> {

    @SuppressWarnings({"unchecked", "rawtypes"})
    public DruidWerewolfRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<DruidWerewolfEntity>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf")) {
            @Override
            public Identifier getTextureResource(GeoRenderState renderState) {
                int ordinal = renderState.getOrDefaultGeckolibData(WerewolfGeoModel.TICKET_BIOME_VARIANT, 0);
                return WerewolfBiomeVariant.byOrdinal(ordinal).getTexture();
            }
        });
        this.shadowRadius = 1.0F;
        GeoRenderer<DruidWerewolfEntity, Void, GeoRenderState> rawRenderer =
                (GeoRenderer<DruidWerewolfEntity, Void, GeoRenderState>) (Object) this;
        BlockAndItemGeoLayer<DruidWerewolfEntity, Void, GeoRenderState> staffLayer =
                new BlockAndItemGeoLayer<>(context, rawRenderer) {
                    @Override
                    public void addRenderData(DruidWerewolfEntity animatable, @Nullable Void relatedObject, GeoRenderState renderState, float partialTick) {
                        renderState.addGeckolibData(CONTENTS, getRelevantBones(animatable, relatedObject, renderState, partialTick));
                    }

                    @Override
                    protected void submitItemStackRender(com.mojang.blaze3d.vertex.PoseStack poseStack,
                                                         com.geckolib.cache.model.GeoBone bone,
                                                         ItemStackRenderState stackState,
                                                         ItemDisplayContext displayContext,
                                                         GeoRenderState renderState,
                                                         net.minecraft.client.renderer.SubmitNodeCollector renderTasks,
                                                         int packedLight) {
                        poseStack.pushPose();
                        poseStack.translate(0.0F, -0.36F, -0.14F);
                        poseStack.rotateDegrees(com.mojang.math.Axis.XP, -90.0F);
                        poseStack.rotateDegrees(com.mojang.math.Axis.YP, 180.0F);
                        poseStack.scale(1.6F, 1.6F, 1.6F);
                        super.submitItemStackRender(poseStack, bone, stackState, displayContext, renderState, renderTasks, packedLight);
                        poseStack.popPose();
                    }

                    @Override
                    protected List<RenderData> getRelevantBones(DruidWerewolfEntity animatable, @Nullable Void relatedObject, GeoRenderState renderState, float partialTick) {
                        ItemStackRenderState staffState = new ItemStackRenderState();
                        this.itemModelResolver.updateForLiving(staffState, new ItemStack(ModItems.DRUID_STAFF.get()),
                                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, animatable);
                        return List.of(RenderData.item("right_hand", ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, staffState));
                    }
                };
        this.renderLayers.addLayer((GeoRenderLayer) staffLayer);
    }

    @Override
    public void addRenderData(DruidWerewolfEntity entity, @Nullable Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
        ((GeoRenderState) renderState).addGeckolibData(WerewolfGeoModel.TICKET_BIOME_VARIANT, entity.getBiomeVariant().ordinal());
    }
}
