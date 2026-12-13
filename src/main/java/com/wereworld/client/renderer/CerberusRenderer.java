package com.wereworld.client.renderer;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.wereworld.WereWorld;
import com.wereworld.entity.CerberusBossEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderizador GeckoLib 5 para CerberusBossEntity (3 cabezas, escala 1.45x).
 */
public class CerberusRenderer extends GeoEntityRenderer<CerberusBossEntity, LivingEntityRenderState> {

    public CerberusRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<CerberusBossEntity>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "cerberus_boss"))
                .withAltTexture(Identifier.fromNamespaceAndPath(WereWorld.MODID, "cerberus")));
        this.withScale(1.45F);
        this.shadowRadius = 1.6F;
    }
}
