package com.wereworld.client.renderer;

import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.wereworld.WereWorld;
import com.wereworld.entity.NyxarBossEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderizador GeckoLib 5 para NyxarBossEntity (escala colosal 1.85x y animaciones de jefe).
 */
public class NyxarBossRenderer extends GeoEntityRenderer<NyxarBossEntity, LivingEntityRenderState> {

    public NyxarBossRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<NyxarBossEntity>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "nyxar_boss"))
                .withAltModel(Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf")));
        this.withScale(1.85F);
        this.shadowRadius = 2.0F;
    }
}
