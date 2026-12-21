package com.wereworld.item;

import java.util.Map;

import com.wereworld.WereWorld;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class ModArmorMaterials {
    public static final ResourceKey<EquipmentAsset> SILVER_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "silver"));
    public static final ResourceKey<EquipmentAsset> BLESSED_SILVER_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "blessed_silver"));
    public static final ResourceKey<EquipmentAsset> STEEL_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "steel"));
    public static final ResourceKey<EquipmentAsset> WOLFITE_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "wolfite"));
    public static final ResourceKey<EquipmentAsset> TRUE_WOLFITE_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "true_wolfite"));
    public static final ResourceKey<EquipmentAsset> WEREWOLF_LIGHT_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf_light"));
    public static final ResourceKey<EquipmentAsset> ICE_PHASE0_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "ice_phase0"));
    public static final ResourceKey<EquipmentAsset> INFERNAL_GUARDIAN_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "infernal_guardian"));
    public static final ResourceKey<EquipmentAsset> LUPINE_SAMURAI_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(WereWorld.MODID, "lupine_samurai"));

    public static final TagKey<Item> SILVER_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/silver"));
    public static final TagKey<Item> STEEL_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/steel"));
    public static final TagKey<Item> WOLFITE_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/wolfite"));
    public static final TagKey<Item> TRUE_WOLFITE_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/true_wolfite"));
    public static final TagKey<Item> WEREWOLF_LIGHT_REPAIR = ItemTags.create(Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf_leather_repair"));

    private static Map<ArmorType, Integer> makeDefense(int boots, int leggings, int chestplate, int helmet, int body) {
        return Map.of(
                ArmorType.BOOTS, boots,
                ArmorType.LEGGINGS, leggings,
                ArmorType.CHESTPLATE, chestplate,
                ArmorType.HELMET, helmet,
                ArmorType.BODY, body
        );
    }

    public static final ArmorMaterial SILVER = new ArmorMaterial(
            12,
            makeDefense(2, 5, 6, 2, 9),
            25,
            SoundEvents.ARMOR_EQUIP_GOLD,
            1.0F,
            0.0F,
            SILVER_REPAIR,
            SILVER_ASSET
    );

    public static final ArmorMaterial BLESSED_SILVER = new ArmorMaterial(
            24,
            makeDefense(3, 6, 7, 3, 12),
            28,
            SoundEvents.ARMOR_EQUIP_GOLD,
            2.0F,
            0.05F,
            SILVER_REPAIR,
            BLESSED_SILVER_ASSET
    );

    public static final ArmorMaterial STEEL = new ArmorMaterial(
            16,
            makeDefense(2, 5, 7, 2, 10),
            10,
            SoundEvents.ARMOR_EQUIP_IRON,
            1.0F,
            0.0F,
            STEEL_REPAIR,
            STEEL_ASSET
    );

    public static final ArmorMaterial WOLFITE = new ArmorMaterial(
            44,
            makeDefense(3, 6, 8, 3, 19),
            25,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            3.0F,
            0.1F,
            WOLFITE_REPAIR,
            WOLFITE_ASSET
    );

    public static final ArmorMaterial TRUE_WOLFITE = new ArmorMaterial(
            111, // 3x la durabilidad de la Netherita (37 * 3)
            makeDefense(4, 8, 10, 4, 24),
            28,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            4.5F,
            0.2F,
            TRUE_WOLFITE_REPAIR,
            TRUE_WOLFITE_ASSET
    );

    public static final ArmorMaterial WEREWOLF_LIGHT = new ArmorMaterial(
            15,
            makeDefense(1, 3, 5, 2, 7), // Misma armadura plana que la armadura de Oro (11 total)
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            WEREWOLF_LIGHT_REPAIR,
            WEREWOLF_LIGHT_ASSET
    );

    public static final ArmorMaterial ICE_PHASE0 = new ArmorMaterial(
            36,
            makeDefense(3, 6, 8, 3, 18),
            18,
            SoundEvents.ARMOR_EQUIP_DIAMOND,
            2.0F,
            0.05F,
            WEREWOLF_LIGHT_REPAIR,
            ICE_PHASE0_ASSET
    );

    public static final ArmorMaterial INFERNAL_GUARDIAN = new ArmorMaterial(
            42,
            makeDefense(4, 7, 9, 4, 22),
            20,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            3.0F,
            0.15F,
            WOLFITE_REPAIR,
            INFERNAL_GUARDIAN_ASSET
    );

    public static final ArmorMaterial LUPINE_SAMURAI = new ArmorMaterial(
            48,
            makeDefense(4, 8, 9, 4, 24),
            24,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            3.5F,
            0.15F,
            TRUE_WOLFITE_REPAIR,
            LUPINE_SAMURAI_ASSET
    );
}
