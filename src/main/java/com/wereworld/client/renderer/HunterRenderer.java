package com.wereworld.client.renderer;

import com.geckolib.cache.model.GeoBone;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.builtin.BlockAndItemGeoLayer;
import com.geckolib.renderer.layer.builtin.ItemArmorGeoLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wereworld.WereWorld;
import com.wereworld.entity.HunterEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Renderizador GeckoLib 5 para HunterEntity con soporte de armadura y armas en ambas manos.
 */
public class HunterRenderer<T extends HunterEntity> extends GeoEntityRenderer<T, LivingEntityRenderState> {

    private static final com.geckolib.constant.dataticket.DataTicket<Integer> TICKET_VARIANT =
            com.geckolib.constant.dataticket.DataTicket.create("wereworld_hunter_variant", Integer.class);
    private static final Identifier TEX_HUNTER = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/hunter.png");
    private static final Identifier TEX_ARCHER = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/hunter_archer.png");
    private static final Identifier TEX_LEADER = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/hunter_leader.png");

    private static final List<ItemArmorGeoLayer.RenderData> ARMOR_BONES = List.of(
            ItemArmorGeoLayer.RenderData.head("head"),
            ItemArmorGeoLayer.RenderData.body("body"),
            ItemArmorGeoLayer.RenderData.rightArm("right_arm"),
            ItemArmorGeoLayer.RenderData.leftArm("left_arm"),
            ItemArmorGeoLayer.RenderData.rightLeg("right_leg"),
            ItemArmorGeoLayer.RenderData.leftLeg("left_leg"),
            ItemArmorGeoLayer.RenderData.rightFoot("right_leg"),
            ItemArmorGeoLayer.RenderData.leftFoot("left_leg")
    );

    @SuppressWarnings({"unchecked", "rawtypes"})
    public HunterRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<T>(Identifier.fromNamespaceAndPath(WereWorld.MODID, "hunter")) {
            @Override
            public Identifier getTextureResource(GeoRenderState renderState) {
                int v = renderState.getOrDefaultGeckolibData(TICKET_VARIANT, 0);
                return switch (v) {
                    case 1 -> TEX_ARCHER;
                    case 2 -> TEX_LEADER;
                    default -> TEX_HUNTER;
                };
            }
        });
        this.shadowRadius = 0.5F;

        GeoRenderer<T, Void, GeoRenderState> rawRenderer =
                (GeoRenderer<T, Void, GeoRenderState>) (Object) this;

        this.renderLayers.addLayer((GeoRenderLayer) new ItemArmorGeoLayer(rawRenderer, context) {
            @Override
            protected List<RenderData> getRelevantBones(RenderPassInfo renderPassInfo) {
                return ARMOR_BONES;
            }
        });
        BlockAndItemGeoLayer<T, Void, GeoRenderState> handLayer =
                new BlockAndItemGeoLayer<>(context, rawRenderer) {
                    @Override
                    public void addRenderData(T animatable, @Nullable Void relatedObject, GeoRenderState renderState, float partialTick) {
                        renderState.addGeckolibData(CONTENTS, getRelevantBones(animatable, relatedObject, renderState, partialTick));
                    }

                    @Override
                    protected void submitItemStackRender(PoseStack poseStack, GeoBone bone, ItemStackRenderState stackState,
                                                         ItemDisplayContext displayContext, GeoRenderState renderState,
                                                         SubmitNodeCollector renderTasks, int packedLight) {
                        poseStack.pushPose();
                        poseStack.translate(0.0F, -0.58F, -0.06F);
                        poseStack.rotateDegrees(Axis.XP, -90.0F);
                        poseStack.rotateDegrees(Axis.YP, 180.0F);
                        super.submitItemStackRender(poseStack, bone, stackState, displayContext, renderState, renderTasks, packedLight);
                        poseStack.popPose();
                    }

                    @Override
                    protected List<RenderData> getRelevantBones(T animatable, @Nullable Void relatedObject, GeoRenderState renderState, float partialTick) {
                        ItemStackRenderState mainState = new ItemStackRenderState();
                        this.itemModelResolver.updateForLiving(mainState, animatable.getMainHandItem(),
                                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, animatable);
                        ItemStackRenderState offState = new ItemStackRenderState();
                        this.itemModelResolver.updateForLiving(offState, animatable.getOffhandItem(),
                                ItemDisplayContext.THIRD_PERSON_LEFT_HAND, animatable);
                        return List.of(
                                RenderData.item("right_arm", ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, mainState),
                                RenderData.item("left_arm", ItemDisplayContext.THIRD_PERSON_LEFT_HAND, offState)
                        );
                    }
                };
        this.renderLayers.addLayer((GeoRenderLayer) handLayer);
    }

    @Override
    public void addRenderData(T entity, @Nullable Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
        int variant = (entity instanceof com.wereworld.entity.HunterArcherEntity) ? 1
                : ((entity instanceof com.wereworld.entity.HunterLeaderEntity) ? 2 : 0);
        ((GeoRenderState) renderState).addGeckolibData(TICKET_VARIANT, variant);
    }
}
