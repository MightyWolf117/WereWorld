package com.wereworld.client.renderer;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.wereworld.WereWorld;
import com.wereworld.entity.TrueWerewolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Renderizador GeckoLib 5 para TrueWerewolfEntity (Comerciantes y Guardias de la Nación de los Lobos).
 */
public class TrueWerewolfRenderer extends GeoEntityRenderer<TrueWerewolfEntity, LivingEntityRenderState> {

    private static final DataTicket<Boolean> TICKET_GUARD = DataTicket.create("wereworld_tw_guard", Boolean.class);
    private static final Identifier TEX_TRADER = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/true_werewolf.png");
    private static final Identifier TEX_GUARD = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/true_werewolf_guard.png");

    public TrueWerewolfRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<TrueWerewolfEntity>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf")) {
            @Override
            public Identifier getTextureResource(GeoRenderState renderState) {
                return renderState.getOrDefaultGeckolibData(TICKET_GUARD, false) ? TEX_GUARD : TEX_TRADER;
            }
        });
        this.shadowRadius = 1.0F;
    }

    @Override
    public void addRenderData(TrueWerewolfEntity entity, @Nullable Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
        ((GeoRenderState) renderState).addGeckolibData(TICKET_GUARD, entity.isGuard());
    }
}
