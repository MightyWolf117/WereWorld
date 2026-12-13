package com.wereworld.client.renderer;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderizador GeckoLib 5 para AlphaWerewolfEntity (escala x1.5 y textura alpha_werewolf).
 */
public class AlphaWerewolfRenderer extends GeoEntityRenderer<AlphaWerewolfEntity, LivingEntityRenderState> {

    public AlphaWerewolfRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<AlphaWerewolfEntity>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "alpha_werewolf"))
                .withAltModel(Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf"))
                .withAltAnimations(Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf")));
        this.withScale(1.5F);
        this.shadowRadius = 1.6F;
    }
}
