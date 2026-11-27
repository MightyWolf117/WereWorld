package com.wereworld.registry;

import com.wereworld.WereWorld;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public class ModBiomes {
    public static final ResourceKey<Biome> DARK_PINE_FOREST = ResourceKey.create(
            Registries.BIOME,
            Identifier.fromNamespaceAndPath(WereWorld.MODID, "dark_pine_forest"));
}
