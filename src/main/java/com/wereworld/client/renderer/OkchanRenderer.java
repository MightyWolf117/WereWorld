package com.wereworld.client.renderer;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.wereworld.WereWorld;
import com.wereworld.entity.OkchanEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderizador GeckoLib 5 para Okchan, el Alfa Verdadero (esmoquin con adornos de armadura).
 */
public class OkchanRenderer extends GeoEntityRenderer<OkchanEntity, LivingEntityRenderState> {

    public OkchanRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<OkchanEntity>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "okchan"))
                .withAltModel(Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf"))
                .withAltAnimations(Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf")));
        this.withScale(1.32F);
        this.shadowRadius = 1.4F;
    }
}
