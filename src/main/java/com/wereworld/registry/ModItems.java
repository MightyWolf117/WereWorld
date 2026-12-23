package com.wereworld.registry;

import com.wereworld.WereWorld;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WereWorld.MODID);

    // ==========================================
    // ITEMS DE PLATA (SILVER)
    // ==========================================
    public static final DeferredItem<Item> RAW_SILVER = ITEMS.registerSimpleItem("raw_silver");
    public static final DeferredItem<Item> SILVER_INGOT = ITEMS.registerSimpleItem("silver_ingot");
    public static final DeferredItem<Item> SILVER_NUGGET = ITEMS.registerSimpleItem("silver_nugget");

    // ==========================================
    // ITEMS DE PLOMO (LEAD)
    // ==========================================
    public static final DeferredItem<Item> RAW_LEAD = ITEMS.registerSimpleItem("raw_lead");
    public static final DeferredItem<Item> LEAD_INGOT = ITEMS.registerSimpleItem("lead_ingot");
    public static final DeferredItem<Item> LEAD_NUGGET = ITEMS.registerSimpleItem("lead_nugget");

    // ==========================================
    // ITEMS DE AZUFRE (SULFUR)
    // ==========================================
    public static final DeferredItem<Item> SULFUR_DUST = ITEMS.registerSimpleItem("sulfur_dust");

    // ==========================================
    // ITEMS DE ACERO (STEEL)
    // ==========================================
    public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerSimpleItem("steel_ingot");
    public static final DeferredItem<Item> STEEL_NUGGET = ITEMS.registerSimpleItem("steel_nugget");

    // ==========================================
    // FAMILIA DE LA GALENA (PRECURSOR DE WOLFITA)
    // ==========================================
    public static final DeferredItem<Item> GALENA_INGOT = ITEMS.registerSimpleItem("galena_ingot");

    // ==========================================
    // FAMILIA DE LA WOLFITA (METAL MÍTICO)
    // ==========================================
    public static final DeferredItem<Item> WOLFITE_INGOT = ITEMS.registerItem("wolfite_ingot",
            props -> new Item(props.rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_NUGGET = ITEMS.registerItem("wolfite_nugget",
            props -> new Item(props.rarity(net.minecraft.world.item.Rarity.RARE)));

    // ==========================================
    // HERRAMIENTAS DE PLATA (SILVER TOOLS)
    // ==========================================
    public static final DeferredItem<Item> SILVER_SWORD = ITEMS.registerItem("silver_sword",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.SILVER, 3.0F, -2.4F)));
    public static final DeferredItem<Item> SILVER_SHOVEL = ITEMS.registerItem("silver_shovel",
            props -> new Item(props.shovel(com.wereworld.item.ModToolMaterials.SILVER, 1.5F, -3.0F)));
    public static final DeferredItem<Item> SILVER_PICKAXE = ITEMS.registerItem("silver_pickaxe",
            props -> new Item(props.pickaxe(com.wereworld.item.ModToolMaterials.SILVER, 1.0F, -2.8F)));
    public static final DeferredItem<Item> SILVER_AXE = ITEMS.registerItem("silver_axe",
            props -> new Item(props.axe(com.wereworld.item.ModToolMaterials.SILVER, 6.0F, -3.0F)));
    public static final DeferredItem<Item> SILVER_HOE = ITEMS.registerItem("silver_hoe",
            props -> new Item(props.hoe(com.wereworld.item.ModToolMaterials.SILVER, -3.0F, 0.0F)));
    public static final DeferredItem<Item> SILVER_KNIFE = ITEMS.registerItem("silver_knife",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.SILVER, 1.0F, -1.8F)));

    // ==========================================
    // ARMADURA DE PLATA (SILVER ARMOR)
    // ==========================================
    public static final DeferredItem<Item> SILVER_HELMET = ITEMS.registerItem("silver_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.SILVER, net.minecraft.world.item.equipment.ArmorType.HELMET)));
    public static final DeferredItem<Item> SILVER_CHESTPLATE = ITEMS.registerItem("silver_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.SILVER, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> SILVER_LEGGINGS = ITEMS.registerItem("silver_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.SILVER, net.minecraft.world.item.equipment.ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> SILVER_BOOTS = ITEMS.registerItem("silver_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.SILVER, net.minecraft.world.item.equipment.ArmorType.BOOTS)));

    // Armadura de Plata Bendita (Orden de los Cazadores - reduce corrupción 80%)
    public static final DeferredItem<Item> BLESSED_SILVER_HELMET = ITEMS.registerItem("blessed_silver_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.BLESSED_SILVER, net.minecraft.world.item.equipment.ArmorType.HELMET).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> BLESSED_SILVER_CHESTPLATE = ITEMS.registerItem("blessed_silver_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.BLESSED_SILVER, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> BLESSED_SILVER_LEGGINGS = ITEMS.registerItem("blessed_silver_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.BLESSED_SILVER, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> BLESSED_SILVER_BOOTS = ITEMS.registerItem("blessed_silver_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.BLESSED_SILVER, net.minecraft.world.item.equipment.ArmorType.BOOTS).rarity(net.minecraft.world.item.Rarity.RARE)));

    // ==========================================
    // HERRAMIENTAS DE ACERO (STEEL TOOLS)
    // ==========================================
    public static final DeferredItem<Item> STEEL_SWORD = ITEMS.registerItem("steel_sword",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.STEEL, 3.0F, -2.4F)));
    public static final DeferredItem<Item> STEEL_SHOVEL = ITEMS.registerItem("steel_shovel",
            props -> new Item(props.shovel(com.wereworld.item.ModToolMaterials.STEEL, 1.5F, -3.0F)));
    public static final DeferredItem<Item> STEEL_PICKAXE = ITEMS.registerItem("steel_pickaxe",
            props -> new Item(props.pickaxe(com.wereworld.item.ModToolMaterials.STEEL, 1.0F, -2.8F)));
    public static final DeferredItem<Item> STEEL_AXE = ITEMS.registerItem("steel_axe",
            props -> new Item(props.axe(com.wereworld.item.ModToolMaterials.STEEL, 5.0F, -3.0F)));
    public static final DeferredItem<Item> STEEL_HOE = ITEMS.registerItem("steel_hoe",
            props -> new Item(props.hoe(com.wereworld.item.ModToolMaterials.STEEL, -3.0F, 0.0F)));
    public static final DeferredItem<Item> STEEL_KNIFE = ITEMS.registerItem("steel_knife",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.STEEL, 1.0F, -1.8F)));

    // ==========================================
    // ARMADURA DE ACERO (STEEL ARMOR)
    // ==========================================
    public static final DeferredItem<Item> STEEL_HELMET = ITEMS.registerItem("steel_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.STEEL, net.minecraft.world.item.equipment.ArmorType.HELMET)));
    public static final DeferredItem<Item> STEEL_CHESTPLATE = ITEMS.registerItem("steel_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.STEEL, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE)));
    public static final DeferredItem<Item> STEEL_LEGGINGS = ITEMS.registerItem("steel_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.STEEL, net.minecraft.world.item.equipment.ArmorType.LEGGINGS)));
    public static final DeferredItem<Item> STEEL_BOOTS = ITEMS.registerItem("steel_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.STEEL, net.minecraft.world.item.equipment.ArmorType.BOOTS)));

    // ==========================================
    // HERRAMIENTAS DE GALENA (GALENA TOOLS)
    // ==========================================
    public static final DeferredItem<Item> GALENA_SWORD = ITEMS.registerItem("galena_sword",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.GALENA, 3.0F, -2.4F)));
    public static final DeferredItem<Item> GALENA_SHOVEL = ITEMS.registerItem("galena_shovel",
            props -> new Item(props.shovel(com.wereworld.item.ModToolMaterials.GALENA, 1.5F, -3.0F)));
    public static final DeferredItem<Item> GALENA_PICKAXE = ITEMS.registerItem("galena_pickaxe",
            props -> new Item(props.pickaxe(com.wereworld.item.ModToolMaterials.GALENA, 1.0F, -2.8F)));
    public static final DeferredItem<Item> GALENA_AXE = ITEMS.registerItem("galena_axe",
            props -> new Item(props.axe(com.wereworld.item.ModToolMaterials.GALENA, 7.0F, -3.2F)));
    public static final DeferredItem<Item> GALENA_HOE = ITEMS.registerItem("galena_hoe",
            props -> new Item(props.hoe(com.wereworld.item.ModToolMaterials.GALENA, -1.0F, -2.0F)));
    public static final DeferredItem<Item> GALENA_KNIFE = ITEMS.registerItem("galena_knife",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.GALENA, 1.0F, -1.8F)));

    // ==========================================
    // HERRAMIENTAS DE WOLFITA (WOLFITE TOOLS)
    // ==========================================
    public static final DeferredItem<Item> WOLFITE_SWORD = ITEMS.registerItem("wolfite_sword",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.WOLFITE, 3.0F, -2.4F).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_SHOVEL = ITEMS.registerItem("wolfite_shovel",
            props -> new Item(props.shovel(com.wereworld.item.ModToolMaterials.WOLFITE, 1.5F, -3.0F).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_PICKAXE = ITEMS.registerItem("wolfite_pickaxe",
            props -> new Item(props.pickaxe(com.wereworld.item.ModToolMaterials.WOLFITE, 1.0F, -2.8F).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_AXE = ITEMS.registerItem("wolfite_axe",
            props -> new Item(props.axe(com.wereworld.item.ModToolMaterials.WOLFITE, 5.0F, -3.0F).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_HOE = ITEMS.registerItem("wolfite_hoe",
            props -> new Item(props.hoe(com.wereworld.item.ModToolMaterials.WOLFITE, -4.0F, 0.0F).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_KNIFE = ITEMS.registerItem("wolfite_knife",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.WOLFITE, 1.0F, -1.8F).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));

    // ==========================================
    // ARMADURA DE WOLFITA (WOLFITE ARMOR)
    // ==========================================
    public static final DeferredItem<Item> WOLFITE_HELMET = ITEMS.registerItem("wolfite_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.WOLFITE, net.minecraft.world.item.equipment.ArmorType.HELMET).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_CHESTPLATE = ITEMS.registerItem("wolfite_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.WOLFITE, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_LEGGINGS = ITEMS.registerItem("wolfite_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.WOLFITE, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_BOOTS = ITEMS.registerItem("wolfite_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.WOLFITE, net.minecraft.world.item.equipment.ArmorType.BOOTS).fireResistant().rarity(net.minecraft.world.item.Rarity.RARE)));

    // ==========================================
    // PLANTILLA DE MEJORA DE WOLFITA (SMITHING TEMPLATE)
    // ==========================================
    public static final DeferredItem<Item> WOLFITE_UPGRADE_SMITHING_TEMPLATE = ITEMS.registerItem("wolfite_upgrade_smithing_template",
            props -> new Item(props.rarity(net.minecraft.world.item.Rarity.RARE)));

    // ==========================================
    // FRAGMENTO DE ENERGÍA ARCANA Y WOLFITA VERDADERA (INDESTRUCTIBLE)
    // ==========================================
    public static final DeferredItem<Item> ARCANE_ENERGY_FRAGMENT = ITEMS.registerItem("arcane_energy_fragment",
            props -> new Item(props.fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> CONCENTRATED_GOLD = ITEMS.registerItem("concentrated_gold",
            props -> new Item(props.fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)
                    .component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final DeferredItem<Item> ENERGY_IMBUED_APPLE = ITEMS.registerItem("energy_imbued_apple",
            props -> new Item(props.rarity(net.minecraft.world.item.Rarity.EPIC)
                    .component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final DeferredItem<Item> TRUE_WOLFITE_INGOT = ITEMS.registerItem("true_wolfite_ingot",
            props -> new Item(props.fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final DeferredItem<Item> TRUE_WOLFITE_SWORD = ITEMS.registerItem("true_wolfite_sword",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 5.0F, -2.2F).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> TRUE_WOLFITE_SHOVEL = ITEMS.registerItem("true_wolfite_shovel",
            props -> new Item(props.shovel(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 2.0F, -3.0F).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> TRUE_WOLFITE_PICKAXE = ITEMS.registerItem("true_wolfite_pickaxe",
            props -> new Item(props.pickaxe(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 2.0F, -2.8F).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> TRUE_WOLFITE_AXE = ITEMS.registerItem("true_wolfite_axe",
            props -> new Item(props.axe(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 7.0F, -2.9F).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> TRUE_WOLFITE_HOE = ITEMS.registerItem("true_wolfite_hoe",
            props -> new Item(props.hoe(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, -4.0F, 0.0F).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> TRUE_WOLFITE_KNIFE = ITEMS.registerItem("true_wolfite_knife",
            props -> new Item(props.sword(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 2.5F, -1.6F).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final DeferredItem<Item> TRUE_WOLFITE_HELMET = ITEMS.registerItem("true_wolfite_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.TRUE_WOLFITE, net.minecraft.world.item.equipment.ArmorType.HELMET).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> TRUE_WOLFITE_CHESTPLATE = ITEMS.registerItem("true_wolfite_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.TRUE_WOLFITE, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> TRUE_WOLFITE_LEGGINGS = ITEMS.registerItem("true_wolfite_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.TRUE_WOLFITE, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> TRUE_WOLFITE_BOOTS = ITEMS.registerItem("true_wolfite_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.TRUE_WOLFITE, net.minecraft.world.item.equipment.ArmorType.BOOTS).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));

    // ==========================================
    // INGREDIENTES ALQUÍMICOS Y LICANTROPÍA
    // ==========================================
    public static final DeferredItem<Item> WOLFSBANE = ITEMS.registerItem("wolfsbane",
            props -> new com.wereworld.item.WolfsbaneItem(ModBlocks.WOLFSBANE.get(), props
                    .compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
                    .food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(1)
                    .saturationModifier(0.1F)
                    .alwaysEdible()
                    .build())));
    public static final DeferredItem<Item> ALPHA_WEREWOLF_MEAT = ITEMS.registerItem("alpha_werewolf_meat",
            props -> new com.wereworld.item.WerewolfMeatItem(props.rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WEREWOLF_MEAT = ITEMS.registerItem("werewolf_meat",
            com.wereworld.item.WerewolfMeatItem::new);
    public static final DeferredItem<Item> COOKED_ALPHA_WEREWOLF_MEAT = ITEMS.registerItem("cooked_alpha_werewolf_meat",
            props -> new com.wereworld.item.WerewolfMeatItem(props.rarity(net.minecraft.world.item.Rarity.RARE), true, true));
    public static final DeferredItem<Item> COOKED_WEREWOLF_MEAT = ITEMS.registerItem("cooked_werewolf_meat",
            props -> new com.wereworld.item.WerewolfMeatItem(props, true, false));
    public static final DeferredItem<Item> WEREWOLF_REMAINS = ITEMS.registerSimpleItem("werewolf_remains");
    public static final DeferredItem<Item> WEREWOLF_LEATHER = ITEMS.registerSimpleItem("werewolf_leather");
    public static final DeferredItem<Item> WEREWOLF_BLOOD_VIAL = ITEMS.registerItem("werewolf_blood_vial",
            props -> new Item(props.stacksTo(16).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));

    // ==========================================
    // BLINDAJE LIGERO DE LICÁNTROPO (EQUIPABLE EN FORMA LICÁNTROPA)
    // ==========================================
    public static final DeferredItem<Item> WEREWOLF_LIGHT_HELMET = ITEMS.registerItem("werewolf_light_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.WEREWOLF_LIGHT, net.minecraft.world.item.equipment.ArmorType.HELMET).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<Item> WEREWOLF_LIGHT_CHESTPLATE = ITEMS.registerItem("werewolf_light_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.WEREWOLF_LIGHT, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<Item> WEREWOLF_LIGHT_LEGGINGS = ITEMS.registerItem("werewolf_light_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.WEREWOLF_LIGHT, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<Item> WEREWOLF_LIGHT_BOOTS = ITEMS.registerItem("werewolf_light_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.WEREWOLF_LIGHT, net.minecraft.world.item.equipment.ArmorType.BOOTS).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));

    // ==========================================
    // SPAWN EGGS DE LICÁNTROPOS
    // ==========================================
    public static final DeferredItem<Item> WEREWOLF_SPAWN_EGG = ITEMS.registerItem("werewolf_spawn_egg",
            props -> new net.minecraft.world.item.SpawnEggItem(props.spawnEgg(ModEntities.WEREWOLF.get()).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<Item> ALPHA_WEREWOLF_SPAWN_EGG = ITEMS.registerItem("alpha_werewolf_spawn_egg",
            props -> new net.minecraft.world.item.SpawnEggItem(props.spawnEgg(ModEntities.ALPHA_WEREWOLF.get()).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> HUNTER_SPAWN_EGG = ITEMS.registerItem("hunter_spawn_egg",
            props -> new net.minecraft.world.item.SpawnEggItem(props.spawnEgg(ModEntities.HUNTER.get()).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<Item> NYXAR_BOSS_SPAWN_EGG = ITEMS.registerItem("nyxar_boss_spawn_egg",
            props -> new net.minecraft.world.item.SpawnEggItem(props.spawnEgg(ModEntities.NYXAR_BOSS.get()).rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> DRUID_WEREWOLF_SPAWN_EGG = ITEMS.registerItem("druid_werewolf_spawn_egg",
            props -> new net.minecraft.world.item.SpawnEggItem(props.spawnEgg(ModEntities.DRUID_WEREWOLF.get()).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> CERBERUS_BOSS_SPAWN_EGG = ITEMS.registerItem("cerberus_boss_spawn_egg",
            props -> new net.minecraft.world.item.SpawnEggItem(props.spawnEgg(ModEntities.CERBERUS_BOSS.get()).rarity(net.minecraft.world.item.Rarity.EPIC)));

    // ==========================================
    // v2.0 ARMAS TEMÁTICAS Y COMPONENTES DE CERBERO
    // ==========================================
    public static final DeferredItem<Item> CERBERUS_HEART = ITEMS.registerItem("cerberus_heart",
            props -> new Item(props.fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> WOLFITE_UPGRADE_TEMPLATE = ITEMS.registerItem("wolfite_upgrade_template",
            props -> new Item(props.rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> DRUID_STAFF = ITEMS.registerItem("druid_staff",
            props -> new Item(props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));

    public static final DeferredItem<Item> PRIMORDIAL_WOLF_FANG = ITEMS.registerItem("primordial_wolf_fang",
            props -> new com.wereworld.item.weapons.PrimordialWolfFangItem(
                    props.sword(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 4.0F, -1.8F)
                            .rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final DeferredItem<Item> LUPINE_GREATSWORD = ITEMS.registerItem("lupine_greatsword",
            props -> new com.wereworld.item.weapons.LupineGreatswordItem(
                    props.sword(com.wereworld.item.ModToolMaterials.STEEL, 6.0F, -2.6F)
                            .rarity(net.minecraft.world.item.Rarity.RARE)));

    public static final DeferredItem<Item> INFERNAL_PREDATOR_BLADE = ITEMS.registerItem("infernal_predator_blade",
            props -> new com.wereworld.item.weapons.InfernalPredatorBladeItem(
                    props.sword(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 8.0F, -2.4F)
                            .fireResistant()
                            .rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final DeferredItem<Item> SILVER_BOW = ITEMS.registerItem("silver_bow",
            props -> new com.wereworld.item.weapons.AscendedHunterBowItem(
                    props.durability(650).enchantable(15).rarity(net.minecraft.world.item.Rarity.UNCOMMON), false));

    public static final DeferredItem<Item> ASCENDED_HUNTER_BOW = ITEMS.registerItem("ascended_hunter_bow",
            props -> new com.wereworld.item.weapons.AscendedHunterBowItem(
                    props.durability(1200).enchantable(22).rarity(net.minecraft.world.item.Rarity.EPIC), true));

    public static final DeferredItem<Item> CURSED_WARRIOR_AXE = ITEMS.registerItem("cursed_warrior_axe",
            props -> new com.wereworld.item.weapons.CursedWarriorAxeItem(
                    props.axe(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 9.0F, -2.9F)
                            .fireResistant()
                            .rarity(net.minecraft.world.item.Rarity.EPIC)));

    // ==========================================
    // v2.1 BOLSA DE CAZA, GUADAÑA Y GARRAS BLINDADAS
    // ==========================================
    public static final DeferredItem<Item> HUNTING_BAG = ITEMS.registerItem("hunting_bag",
            props -> new com.wereworld.item.HuntingBagItem(props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));

    public static final DeferredItem<Item> HARVESTER_SCYTHE = ITEMS.registerItem("harvester_scythe",
            props -> new com.wereworld.item.weapons.HarvesterScytheItem(
                    props.sword(com.wereworld.item.ModToolMaterials.WOLFITE, 7.0F, -2.5F)
                            .rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final DeferredItem<Item> SILVER_ARMORED_CLAWS = ITEMS.registerItem("silver_armored_claws",
            props -> new com.wereworld.item.weapons.ArmoredClawsItem(
                    props.sword(com.wereworld.item.ModToolMaterials.SILVER, 3.5F, -1.6F)
                            .rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<Item> STEEL_ARMORED_CLAWS = ITEMS.registerItem("steel_armored_claws",
            props -> new com.wereworld.item.weapons.ArmoredClawsItem(
                    props.sword(com.wereworld.item.ModToolMaterials.STEEL, 4.0F, -1.5F)
                            .rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<Item> GALENA_ARMORED_CLAWS = ITEMS.registerItem("galena_armored_claws",
            props -> new com.wereworld.item.weapons.ArmoredClawsItem(
                    props.sword(com.wereworld.item.ModToolMaterials.GALENA, 4.5F, -1.5F)
                            .rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> WOLFITE_ARMORED_CLAWS = ITEMS.registerItem("wolfite_armored_claws",
            props -> new com.wereworld.item.weapons.ArmoredClawsItem(
                    props.sword(com.wereworld.item.ModToolMaterials.WOLFITE, 5.5F, -1.4F)
                            .rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> TRUE_WOLFITE_ARMORED_CLAWS = ITEMS.registerItem("true_wolfite_armored_claws",
            props -> new com.wereworld.item.weapons.ArmoredClawsItem(
                    props.sword(com.wereworld.item.ModToolMaterials.TRUE_WOLFITE, 7.0F, -1.3F)
                            .fireResistant()
                            .rarity(net.minecraft.world.item.Rarity.EPIC)));

    // ==========================================
    // v2.1 ARMADURAS DE BESTIA (EQUIPABLES Y VISIBLES EN FORMA LICÁNTROPA)
    // ==========================================
    public static final DeferredItem<Item> ICE_PHASE0_HELMET = ITEMS.registerItem("ice_phase0_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.ICE_PHASE0, net.minecraft.world.item.equipment.ArmorType.HELMET).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> ICE_PHASE0_CHESTPLATE = ITEMS.registerItem("ice_phase0_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.ICE_PHASE0, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> ICE_PHASE0_LEGGINGS = ITEMS.registerItem("ice_phase0_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.ICE_PHASE0, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> ICE_PHASE0_BOOTS = ITEMS.registerItem("ice_phase0_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.ICE_PHASE0, net.minecraft.world.item.equipment.ArmorType.BOOTS).rarity(net.minecraft.world.item.Rarity.RARE)));

    public static final DeferredItem<Item> INFERNAL_GUARDIAN_HELMET = ITEMS.registerItem("infernal_guardian_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.INFERNAL_GUARDIAN, net.minecraft.world.item.equipment.ArmorType.HELMET).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> INFERNAL_GUARDIAN_CHESTPLATE = ITEMS.registerItem("infernal_guardian_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.INFERNAL_GUARDIAN, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> INFERNAL_GUARDIAN_LEGGINGS = ITEMS.registerItem("infernal_guardian_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.INFERNAL_GUARDIAN, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> INFERNAL_GUARDIAN_BOOTS = ITEMS.registerItem("infernal_guardian_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.INFERNAL_GUARDIAN, net.minecraft.world.item.equipment.ArmorType.BOOTS).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final DeferredItem<Item> LUPINE_SAMURAI_HELMET = ITEMS.registerItem("lupine_samurai_helmet",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.LUPINE_SAMURAI, net.minecraft.world.item.equipment.ArmorType.HELMET).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> LUPINE_SAMURAI_CHESTPLATE = ITEMS.registerItem("lupine_samurai_chestplate",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.LUPINE_SAMURAI, net.minecraft.world.item.equipment.ArmorType.CHESTPLATE).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> LUPINE_SAMURAI_LEGGINGS = ITEMS.registerItem("lupine_samurai_leggings",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.LUPINE_SAMURAI, net.minecraft.world.item.equipment.ArmorType.LEGGINGS).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredItem<Item> LUPINE_SAMURAI_BOOTS = ITEMS.registerItem("lupine_samurai_boots",
            props -> new Item(props.humanoidArmor(com.wereworld.item.ModArmorMaterials.LUPINE_SAMURAI, net.minecraft.world.item.equipment.ArmorType.BOOTS).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));

    // ==========================================
    // AGRICULTURA Y ALIMENTOS (CULTIVOS)
    // ==========================================
    public static final DeferredItem<Item> RICE_SEEDS = ITEMS.registerItem("rice_seeds",
            props -> new com.wereworld.item.RiceSeedsItem(ModBlocks.RICE_CROP.get(), props.compostable(ContextIntProviders.COMPOSTABLE_LOW)));
    public static final DeferredItem<Item> HARVESTED_RICE = ITEMS.registerItem("harvested_rice",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static final DeferredItem<Item> RICE = ITEMS.registerItem("rice",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static final DeferredItem<Item> ROASTED_COCOA_BEANS = ITEMS.registerItem("roasted_cocoa_beans",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static final DeferredItem<Item> COCOA_PASTE = ITEMS.registerItem("cocoa_paste",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static final DeferredItem<Item> WHEAT_FLOUR = ITEMS.registerItem("wheat_flour",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));

    // ==========================================
    // SISTEMA DE LEVADURA Y FERMENTACIÓN
    // ==========================================
    public static final DeferredItem<Item> LARGE_GLASS_JAR = ITEMS.registerItem("large_glass_jar",
            props -> new com.wereworld.item.LargeGlassJarItem(ModBlocks.LARGE_GLASS_JAR.get(), props));
    public static final DeferredItem<Item> WILD_YEAST = ITEMS.registerItem("wild_yeast",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_LOW)));
    public static final DeferredItem<Item> YEAST_CULTURE = ITEMS.registerItem("yeast_culture",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_LOW)));
    public static final DeferredItem<Item> FRESH_YEAST = ITEMS.registerItem("fresh_yeast",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_LOW)));
    public static final DeferredItem<Item> BREWER_YEAST = ITEMS.registerItem("brewer_yeast",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_LOW)));
    public static final DeferredItem<Item> BURNED_BIOMASS = ITEMS.registerItem("burned_biomass",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_LOW)));

    // ==========================================
    // PREPARACIONES Y PLATOS DE COCINA
    // ==========================================
    public static final DeferredItem<Item> FRIED_EGG = ITEMS.registerItem("fried_egg",
            props -> new Item(props.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(5).saturationModifier(1.2F).build())));
    public static final DeferredItem<Item> COOKED_RICE_BOWL = ITEMS.registerItem("cooked_rice_bowl",
            com.wereworld.item.CookedRiceBowlItem::new);

    public static final DeferredItem<Item> RAW_DENSE_BREAD_ROLL = ITEMS.registerSimpleItem("raw_dense_bread_roll");
    public static final DeferredItem<Item> DENSE_BREAD_ROLL = ITEMS.registerItem("dense_bread_roll",
            props -> new com.wereworld.item.DenseBreadRollItem(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)));

    public static final DeferredItem<Item> RAW_MILK_BREAD_ROLL = ITEMS.registerSimpleItem("raw_milk_bread_roll");
    public static final DeferredItem<Item> MILK_BREAD_ROLL = ITEMS.registerItem("milk_bread_roll",
            props -> new com.wereworld.item.MilkBreadRollItem(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)));

    public static final DeferredItem<Item> RAW_TASTY_BREAD_ROLL = ITEMS.registerSimpleItem("raw_tasty_bread_roll");
    public static final DeferredItem<Item> TASTY_BREAD_ROLL = ITEMS.registerItem("tasty_bread_roll",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(9).saturationModifier(1.0F).build())));

    // ==========================================
    // v2.1.1 COMIDAS ESPECIALES DE BUFFS RPG
    // ==========================================
    public static final DeferredItem<Item> ALPHA_FEAST_STEW = ITEMS.registerItem("alpha_feast_stew",
            props -> new Item(props.stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE)
                    .usingConvertsTo(net.minecraft.world.item.Items.BOWL)
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(12).saturationModifier(1.2F).alwaysEdible().build())));
    public static final DeferredItem<Item> LUNAR_ROOT_TART = ITEMS.registerItem("lunar_root_tart",
            props -> new Item(props.stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE)
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(10).saturationModifier(1.1F).alwaysEdible().build())));
    public static final DeferredItem<Item> ARMORED_MARROW_BROTH = ITEMS.registerItem("armored_marrow_broth",
            props -> new Item(props.stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE)
                    .usingConvertsTo(net.minecraft.world.item.Items.BOWL)
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(11).saturationModifier(1.2F).alwaysEdible().build())));

    public static final DeferredItem<Item> ARTISAN_BREAD = ITEMS.registerItem("artisan_bread",
            props -> new com.wereworld.item.ArtisanBreadItem(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)));

    public static final DeferredItem<Item> RAW_SATIATING_BREAD_ROLL = ITEMS.registerSimpleItem("raw_satiating_bread_roll");
    public static final DeferredItem<Item> SATIATING_BREAD = ITEMS.registerItem("satiating_bread",
            props -> new Item(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(18).saturationModifier(1.0F).build())));

    public static final DeferredItem<Item> RAW_SWEET_BREAD_ROLL = ITEMS.registerSimpleItem("raw_sweet_bread_roll");
    public static final DeferredItem<Item> SWEET_BREAD_ROLL = ITEMS.registerItem("sweet_bread_roll",
            props -> new com.wereworld.item.SweetBreadRollItem(props.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)));

    public static final DeferredItem<Item> RAW_CHOCOLATE = ITEMS.registerSimpleItem("raw_chocolate");
    public static final DeferredItem<Item> CHOCOLATE = ITEMS.registerItem("chocolate",
            com.wereworld.item.ChocolateItem::new);

    // ==========================================
    // LICORES, BEBIDAS Y ELIXIRES MÍTICOS
    // ==========================================
    public static final DeferredItem<Item> MEAD_BOTTLE = ITEMS.registerItem("mead_bottle",
            com.wereworld.item.MeadBottleItem::new);

    public static final DeferredItem<Item> PURE_LIQUOR_BOTTLE = ITEMS.registerItem("pure_liquor_bottle",
            com.wereworld.item.PureLiquorBottleItem::new);

    public static final DeferredItem<Item> DISTILLED_SPIRIT_BOTTLE = ITEMS.registerItem("distilled_spirit_bottle",
            com.wereworld.item.DistilledSpiritBottleItem::new);

    public static final DeferredItem<Item> ANTISEPTIC_ALCOHOL = ITEMS.registerItem("antiseptic_alcohol",
            com.wereworld.item.AntisepticAlcoholItem::new);

    public static final DeferredItem<Item> FRUIT_LIQUOR_BOTTLE = ITEMS.registerItem("fruit_liquor_bottle",
            com.wereworld.item.FruitLiquorBottleItem::new);

    public static final DeferredItem<Item> CANINE_CHANNELING_ELIXIR = ITEMS.registerItem("canine_channeling_elixir",
            props -> new com.wereworld.item.CanineChannelingElixirItem(props.rarity(net.minecraft.world.item.Rarity.RARE)));

    public static final DeferredItem<Item> BURNING_PURIFICATION_ALCOHOL = ITEMS.registerItem("burning_purification_alcohol",
            props -> new com.wereworld.item.BurningPurificationAlcoholItem(props.rarity(net.minecraft.world.item.Rarity.RARE)));

    public static final DeferredItem<Item> LUNAR_GODDESS_CONNECTION = ITEMS.registerItem("lunar_goddess_connection",
            props -> new com.wereworld.item.LunarGoddessConnectionItem(props.rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final DeferredItem<Item> GUIDE_BOOK = ITEMS.registerItem("guide_book",
            props -> new com.wereworld.item.GuideBookItem(props.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));

    // ==========================================
    // MINERALES ENCANTADOS (12) & ACCESORIOS RPG (36)
    // ==========================================
    public static final java.util.Map<String, DeferredItem<Item>> ENCHANTED_MINERALS = new java.util.LinkedHashMap<>();
    public static final java.util.Map<String, DeferredItem<Item>> RPG_ACCESSORIES = new java.util.LinkedHashMap<>();

    static {
        String[] mineralIds = {
                "iron", "gold", "copper", "steel", "diamond", "emerald",
                "wolfite", "true_wolfite", "silver", "lead", "netherite", "golden_magic_infusion"
        };
        for (String id : mineralIds) {
            ENCHANTED_MINERALS.put(id, ITEMS.registerItem("enchanted_" + id,
                    props -> new com.wereworld.item.EnchantedMineralItem(id, props)));
        }

        for (var tier : com.wereworld.item.RpgAccessoryItem.Tier.values()) {
            for (var slot : com.wereworld.item.RpgAccessoryItem.SlotType.values()) {
                String regName = tier.id + "_" + slot.id;
                RPG_ACCESSORIES.put(regName, ITEMS.registerItem(regName, props -> {
                    var p = props.durability(tier.maxDurability).enchantable(tier.enchantValue);
                    if (tier == com.wereworld.item.RpgAccessoryItem.Tier.TRUE_WOLFITE) {
                        p = p.fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC);
                    } else if (tier == com.wereworld.item.RpgAccessoryItem.Tier.WOLFITE || tier == com.wereworld.item.RpgAccessoryItem.Tier.NETHERITE) {
                        p = p.fireResistant().rarity(net.minecraft.world.item.Rarity.RARE);
                    } else if (tier == com.wereworld.item.RpgAccessoryItem.Tier.DIAMOND) {
                        p = p.rarity(net.minecraft.world.item.Rarity.UNCOMMON);
                    }
                    return new com.wereworld.item.RpgAccessoryItem(slot, tier, p);
                }));
            }
        }
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
