package com.wereworld.item;

import com.wereworld.WereWorld;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ModToolMaterials {
    public static final TagKey<Item> SILVER_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/silver"));
    public static final ToolMaterial SILVER = new ToolMaterial(
            BlockTags.INCORRECT_FOR_GOLD_TOOL,
            64,
            12.0F,
            1.5F,
            22,
            SILVER_REPAIR
    );

    public static final TagKey<Item> STEEL_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/steel"));
    public static final ToolMaterial STEEL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
            780,
            8.0F,
            3.0F,
            10,
            STEEL_REPAIR
    );

    public static final TagKey<Item> GALENA_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/galena"));
    public static final ToolMaterial GALENA = new ToolMaterial(
            BlockTags.INCORRECT_FOR_STONE_TOOL,
            131,
            4.0F,
            1.0F,
            5,
            GALENA_REPAIR
    );

    public static final TagKey<Item> WOLFITE_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/wolfite"));
    public static final ToolMaterial WOLFITE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            2437,
            9.0F,
            4.0F,
            22,
            WOLFITE_REPAIR
    );

    public static final TagKey<Item> TRUE_WOLFITE_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/true_wolfite"));
    public static final ToolMaterial TRUE_WOLFITE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            6093, // 3x la durabilidad de la Netherita (2031 * 3)
            11.0F,
            6.0F,
            28,
            TRUE_WOLFITE_REPAIR
    );
}
