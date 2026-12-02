package com.wereworld.entity;

import com.wereworld.WereWorld;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/**
 * 9 variantes visuales de licántropo por bioma, siguiendo las variantes vanilla de lobo.
 */
public enum WerewolfBiomeVariant {
    PALE("pale"),
    WOODS("woods"),
    ASHEN("ashen"),
    BLACK("black"),
    CHESTNUT("chestnut"),
    RUSTY("rusty"),
    SPOTTED("spotted"),
    STRIPED("striped"),
    SNOWY("snowy");

    private final String id;
    private final Identifier texture;

    WerewolfBiomeVariant(String id) {
        this.id = id;
        this.texture = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf_" + id + ".png");
    }

    public String getId() {
        return id;
    }

    public Identifier getTexture() {
        return texture;
    }

    public static WerewolfBiomeVariant byOrdinal(int ord) {
        WerewolfBiomeVariant[] values = values();
        return values[Math.clamp(ord, 0, values.length - 1)];
    }

    public static WerewolfBiomeVariant fromBiome(Holder<Biome> biome) {
        if (biome.is(Biomes.FOREST) || biome.is(Biomes.FLOWER_FOREST) || biome.is(Biomes.BIRCH_FOREST)
                || biome.is(Biomes.OLD_GROWTH_BIRCH_FOREST) || biome.is(Biomes.DARK_FOREST)
                || biome.is(Biomes.PALE_GARDEN)) {
            return WOODS;
        }
        if (biome.is(Biomes.SNOWY_TAIGA)) {
            return ASHEN;
        }
        if (biome.is(Biomes.OLD_GROWTH_PINE_TAIGA)) {
            return BLACK;
        }
        if (biome.is(Biomes.OLD_GROWTH_SPRUCE_TAIGA)) {
            return CHESTNUT;
        }
        if (biome.is(Biomes.JUNGLE) || biome.is(Biomes.SPARSE_JUNGLE) || biome.is(Biomes.BAMBOO_JUNGLE)) {
            return RUSTY;
        }
        if (biome.is(Biomes.SAVANNA) || biome.is(Biomes.SAVANNA_PLATEAU) || biome.is(Biomes.WINDSWEPT_SAVANNA)) {
            return SPOTTED;
        }
        if (biome.is(Biomes.BADLANDS) || biome.is(Biomes.WOODED_BADLANDS) || biome.is(Biomes.ERODED_BADLANDS)) {
            return STRIPED;
        }
        if (biome.is(Biomes.GROVE) || biome.is(Biomes.SNOWY_PLAINS) || biome.is(Biomes.ICE_SPIKES)
                || biome.is(Biomes.SNOWY_SLOPES) || biome.is(Biomes.FROZEN_PEAKS) || biome.is(Biomes.JAGGED_PEAKS)) {
            return SNOWY;
        }
        return PALE;
    }
}
