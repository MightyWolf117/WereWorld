package com.wereworld.client.renderer;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.wereworld.client.model.WerewolfGeoModel;
import com.wereworld.entity.WerewolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.Nullable;

/**
 * Renderizador GeckoLib 5 para WerewolfEntity.
 */
public class WerewolfRenderer extends GeoEntityRenderer<WerewolfEntity, LivingEntityRenderState> {

    public WerewolfRenderer(EntityRendererProvider.Context context) {
        super(context, new WerewolfGeoModel());
        this.shadowRadius = 1.1F;
    }

    @Override
    public void addRenderData(WerewolfEntity entity, @Nullable Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
        GeoRenderState geoState = (GeoRenderState) renderState;
        geoState.addGeckolibData(WerewolfGeoModel.TICKET_FESTIVE, entity.isFestive());
        geoState.addGeckolibData(WerewolfGeoModel.TICKET_BIOME_VARIANT, entity.getBiomeVariant().ordinal());
        geoState.addGeckolibData(WerewolfGeoModel.TICKET_DANCING, entity.isDancing()
                || com.wereworld.network.SyncDancePayload.isEntityDancingClient(entity.getId(), entity.level().getGameTime()));
        geoState.addGeckolibData(WerewolfGeoModel.TICKET_EATING, entity.isEatingFood());
        geoState.addGeckolibData(WerewolfGeoModel.TICKET_SLEEPING, entity.isSleeping());
        geoState.addGeckolibData(WerewolfGeoModel.TICKET_SWIMMING, entity.isSwimming() || (entity.isInWater() && !entity.onGround()));
        geoState.addGeckolibData(WerewolfGeoModel.TICKET_SPRINTING, entity.isAggressive() || entity.isSprinting());
    }
}
