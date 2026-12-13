package com.wereworld.client.model;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.wereworld.WereWorld;
import com.wereworld.entity.WerewolfBiomeVariant;
import com.wereworld.entity.WerewolfEntity;
import net.minecraft.resources.Identifier;

/**
 * Modelo GeckoLib 5 para WerewolfEntity con soporte de variantes de bioma y gorro festivo.
 */
public class WerewolfGeoModel extends DefaultedEntityGeoModel<WerewolfEntity> {

    private static final Identifier FESTIVE_TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf_festive.png");
    private static final Identifier FESTIVE_MODEL = Identifier.fromNamespaceAndPath(WereWorld.MODID, "entity/werewolf_festive");

    public static final DataTicket<Boolean> TICKET_FESTIVE = DataTicket.create("wereworld_festive", Boolean.class);
    public static final DataTicket<Integer> TICKET_BIOME_VARIANT = DataTicket.create("wereworld_biome_variant", Integer.class);
    public static final DataTicket<Boolean> TICKET_DANCING = DataTicket.create("wereworld_dancing", Boolean.class);
    public static final DataTicket<Boolean> TICKET_EATING = DataTicket.create("wereworld_eating", Boolean.class);
    public static final DataTicket<Boolean> TICKET_SLEEPING = DataTicket.create("wereworld_sleeping", Boolean.class);
    public static final DataTicket<Boolean> TICKET_SWIMMING = DataTicket.create("wereworld_swimming", Boolean.class);
    public static final DataTicket<Boolean> TICKET_SPRINTING = DataTicket.create("wereworld_sprinting", Boolean.class);

    public WerewolfGeoModel() {
        super(Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf"));
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        if (renderState.getOrDefaultGeckolibData(TICKET_FESTIVE, false)) {
            return FESTIVE_MODEL;
        }
        return super.getModelResource(renderState);
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        if (renderState.getOrDefaultGeckolibData(TICKET_FESTIVE, false)) {
            return FESTIVE_TEXTURE;
        }
        int ordinal = renderState.getOrDefaultGeckolibData(TICKET_BIOME_VARIANT, 0);
        return WerewolfBiomeVariant.byOrdinal(ordinal).getTexture();
    }
}
