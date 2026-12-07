package com.wereworld.client;

import com.wereworld.WereWorld;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public class ModModelLayers {
    public static final ModelLayerLocation WEREWOLF =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf"), "main");
    public static final ModelLayerLocation ALPHA_WEREWOLF =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(WereWorld.MODID, "alpha_werewolf"), "main");
    public static final ModelLayerLocation PLAYER_ALPHA_WEREWOLF =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(WereWorld.MODID, "player_alpha_werewolf"), "main");
    public static final ModelLayerLocation NYXAR_BOSS =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(WereWorld.MODID, "nyxar_boss"), "main");
    public static final ModelLayerLocation CERBERUS =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(WereWorld.MODID, "cerberus"), "main");
}
