package com.wereworld.registry;

import com.wereworld.WereWorld;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WereWorld.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WEREWORLD_TAB =
            CREATIVE_MODE_TABS.register("wereworld_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.wereworld"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> ModItems.STEEL_INGOT.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        // Libro Guía de WereWorld
                        output.accept(ModItems.GUIDE_BOOK.get());

                        // Carbón Vegetal y Almacenamiento
                        output.accept(ModBlocks.CHARCOAL_BLOCK.get());
                        output.accept(ModBlocks.SUGAR_CANE_BLOCK.get());

                        // Familia de la Plata
                        output.accept(ModBlocks.SILVER_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_SILVER_ORE.get());
                        output.accept(ModBlocks.RAW_SILVER_BLOCK.get());
                        output.accept(ModBlocks.SILVER_BLOCK.get());

                        output.accept(ModItems.RAW_SILVER.get());
                        output.accept(ModItems.SILVER_INGOT.get());
                        output.accept(ModItems.SILVER_NUGGET.get());
                        output.accept(ModItems.SILVER_SWORD.get());
                        output.accept(ModItems.SILVER_SHOVEL.get());
                        output.accept(ModItems.SILVER_PICKAXE.get());
                        output.accept(ModItems.SILVER_AXE.get());
                        output.accept(ModItems.SILVER_HOE.get());
                        output.accept(ModItems.SILVER_KNIFE.get());
                        output.accept(ModItems.SILVER_HELMET.get());
                        output.accept(ModItems.SILVER_CHESTPLATE.get());
                        output.accept(ModItems.SILVER_LEGGINGS.get());
                        output.accept(ModItems.SILVER_BOOTS.get());
                        output.accept(ModItems.BLESSED_SILVER_HELMET.get());
                        output.accept(ModItems.BLESSED_SILVER_CHESTPLATE.get());
                        output.accept(ModItems.BLESSED_SILVER_LEGGINGS.get());
                        output.accept(ModItems.BLESSED_SILVER_BOOTS.get());

                        // Familia del Plomo
                        output.accept(ModBlocks.LEAD_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_LEAD_ORE.get());
                        output.accept(ModBlocks.RAW_LEAD_BLOCK.get());
                        output.accept(ModBlocks.LEAD_BLOCK.get());

                        output.accept(ModItems.RAW_LEAD.get());
                        output.accept(ModItems.LEAD_INGOT.get());
                        output.accept(ModItems.LEAD_NUGGET.get());

                        // Familia del Azufre
                        output.accept(ModBlocks.SULFUR_ORE.get());
                        output.accept(ModBlocks.SULFUR_BLOCK.get());
                        output.accept(ModItems.SULFUR_DUST.get());

                        // Familia del Acero (Bloques de construcción y metales)
                        output.accept(ModBlocks.STEEL_BLOCK.get());
                        output.accept(ModBlocks.STEEL_BARS.get());
                        output.accept(ModBlocks.STEEL_DOOR.get());
                        output.accept(ModBlocks.STEEL_TRAPDOOR.get());
                        output.accept(ModBlocks.STEEL_PRESSURE_PLATE.get());
                        output.accept(ModBlocks.STEEL_LANTERN.get());

                        output.accept(ModItems.STEEL_INGOT.get());
                        output.accept(ModItems.STEEL_NUGGET.get());
                        output.accept(ModItems.STEEL_SWORD.get());
                        output.accept(ModItems.STEEL_SHOVEL.get());
                        output.accept(ModItems.STEEL_PICKAXE.get());
                        output.accept(ModItems.STEEL_AXE.get());
                        output.accept(ModItems.STEEL_HOE.get());
                        output.accept(ModItems.STEEL_KNIFE.get());
                        output.accept(ModItems.STEEL_HELMET.get());
                        output.accept(ModItems.STEEL_CHESTPLATE.get());
                        output.accept(ModItems.STEEL_LEGGINGS.get());
                        output.accept(ModItems.STEEL_BOOTS.get());

                        // Familia de la Galena (Precursor de Wolfita)
                        output.accept(ModBlocks.GALENA_BLOCK.get());
                        output.accept(ModItems.GALENA_INGOT.get());
                        output.accept(ModItems.GALENA_SWORD.get());
                        output.accept(ModItems.GALENA_SHOVEL.get());
                        output.accept(ModItems.GALENA_PICKAXE.get());
                        output.accept(ModItems.GALENA_AXE.get());
                        output.accept(ModItems.GALENA_HOE.get());
                        output.accept(ModItems.GALENA_KNIFE.get());

                        // Familia de la Wolfita (Metal Mítico)
                        output.accept(ModBlocks.WOLFITE_BLOCK.get());
                        output.accept(ModItems.WOLFITE_INGOT.get());
                        output.accept(ModItems.WOLFITE_NUGGET.get());
                        output.accept(ModItems.WOLFITE_UPGRADE_SMITHING_TEMPLATE.get());
                        output.accept(ModItems.WOLFITE_SWORD.get());
                        output.accept(ModItems.WOLFITE_SHOVEL.get());
                        output.accept(ModItems.WOLFITE_PICKAXE.get());
                        output.accept(ModItems.WOLFITE_AXE.get());
                        output.accept(ModItems.WOLFITE_HOE.get());
                        output.accept(ModItems.WOLFITE_KNIFE.get());
                        output.accept(ModItems.WOLFITE_HELMET.get());
                        output.accept(ModItems.WOLFITE_CHESTPLATE.get());
                        output.accept(ModItems.WOLFITE_LEGGINGS.get());
                        output.accept(ModItems.WOLFITE_BOOTS.get());

                        // Familia de la Wolfita Verdadera (Épica Indestructible)
                        output.accept(ModItems.CONCENTRATED_GOLD.get());
                        output.accept(ModItems.ENERGY_IMBUED_APPLE.get());
                        output.accept(ModItems.ARCANE_ENERGY_FRAGMENT.get());
                        output.accept(ModBlocks.TRUE_WOLFITE_BLOCK.get());
                        output.accept(ModItems.TRUE_WOLFITE_INGOT.get());
                        output.accept(ModItems.TRUE_WOLFITE_SWORD.get());
                        output.accept(ModItems.TRUE_WOLFITE_SHOVEL.get());
                        output.accept(ModItems.TRUE_WOLFITE_PICKAXE.get());
                        output.accept(ModItems.TRUE_WOLFITE_AXE.get());
                        output.accept(ModItems.TRUE_WOLFITE_HOE.get());
                        output.accept(ModItems.TRUE_WOLFITE_KNIFE.get());
                        output.accept(ModItems.TRUE_WOLFITE_HELMET.get());
                        output.accept(ModItems.TRUE_WOLFITE_CHESTPLATE.get());
                        output.accept(ModItems.TRUE_WOLFITE_LEGGINGS.get());
                        output.accept(ModItems.TRUE_WOLFITE_BOOTS.get());

                        // Estaciones de Trabajo
                        output.accept(ModBlocks.FOUNDRY.get());
                        output.accept(ModBlocks.EXTRACTION_TABLE.get());
                        output.accept(ModBlocks.FOOD_PROCESSING_TABLE.get());
                        output.accept(ModBlocks.FERMENTATION_BARREL.get());
                        output.accept(ModBlocks.BREAD_OVEN.get());
                        output.accept(ModBlocks.COOKING_POT.get());
                        output.accept(ModBlocks.BEVERAGE_BARREL.get());

                        // Agricultura y Alimentos (Cultivos y Procesado)
                        output.accept(ModItems.RICE_SEEDS.get());
                        output.accept(ModItems.HARVESTED_RICE.get());
                        output.accept(ModItems.RICE.get());
                        output.accept(ModItems.COOKED_RICE_BOWL.get());
                        output.accept(ModItems.ROASTED_COCOA_BEANS.get());
                        output.accept(ModItems.COCOA_PASTE.get());
                        output.accept(ModItems.WHEAT_FLOUR.get());
                        output.accept(ModItems.FRIED_EGG.get());

                        // Panadería Artesanal y Bollos
                        output.accept(ModItems.RAW_DENSE_BREAD_ROLL.get());
                        output.accept(ModItems.DENSE_BREAD_ROLL.get());
                        output.accept(ModItems.RAW_MILK_BREAD_ROLL.get());
                        output.accept(ModItems.MILK_BREAD_ROLL.get());
                        output.accept(ModItems.RAW_TASTY_BREAD_ROLL.get());
                        output.accept(ModItems.TASTY_BREAD_ROLL.get());
                        output.accept(ModItems.ARTISAN_BREAD.get());
                        output.accept(ModItems.RAW_SATIATING_BREAD_ROLL.get());
                        output.accept(ModItems.SATIATING_BREAD.get());
                        output.accept(ModItems.RAW_SWEET_BREAD_ROLL.get());
                        output.accept(ModItems.SWEET_BREAD_ROLL.get());

                        // Chocolatería
                        output.accept(ModItems.RAW_CHOCOLATE.get());
                        output.accept(ModItems.CHOCOLATE.get());

                        // Licores, Bebidas y Elixires Míticos
                        output.accept(ModItems.MEAD_BOTTLE.get());
                        output.accept(ModItems.PURE_LIQUOR_BOTTLE.get());
                        output.accept(ModItems.DISTILLED_SPIRIT_BOTTLE.get());
                        output.accept(ModItems.ANTISEPTIC_ALCOHOL.get());
                        output.accept(ModItems.FRUIT_LIQUOR_BOTTLE.get());
                        output.accept(ModItems.CANINE_CHANNELING_ELIXIR.get());
                        output.accept(ModItems.BURNING_PURIFICATION_ALCOHOL.get());
                        output.accept(ModItems.LUNAR_GODDESS_CONNECTION.get());

                        // Sistema de Levadura y Fermentación
                        output.accept(ModItems.LARGE_GLASS_JAR.get());
                        output.accept(ModItems.WILD_YEAST.get());
                        output.accept(ModItems.YEAST_CULTURE.get());
                        output.accept(ModItems.FRESH_YEAST.get());
                        output.accept(ModItems.BREWER_YEAST.get());
                        output.accept(ModItems.BURNED_BIOMASS.get());

                        // Ingredientes y Materiales de Licantropía
                        output.accept(ModItems.WOLFSBANE.get());
                        output.accept(ModItems.WEREWOLF_MEAT.get());
                        output.accept(ModItems.COOKED_WEREWOLF_MEAT.get());
                        output.accept(ModItems.ALPHA_WEREWOLF_MEAT.get());
                        output.accept(ModItems.COOKED_ALPHA_WEREWOLF_MEAT.get());
                        output.accept(ModItems.WEREWOLF_REMAINS.get());
                        output.accept(ModItems.WEREWOLF_LEATHER.get());
                        output.accept(ModItems.WEREWOLF_LIGHT_HELMET.get());
                        output.accept(ModItems.WEREWOLF_LIGHT_CHESTPLATE.get());
                        output.accept(ModItems.WEREWOLF_LIGHT_LEGGINGS.get());
                        output.accept(ModItems.WEREWOLF_LIGHT_BOOTS.get());
                        output.accept(ModItems.WEREWOLF_BLOOD_VIAL.get());

                        // Pociones Alquímicas de la Mesa de Extracción
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.LYCANTHROPY_RESISTANCE));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.LONG_LYCANTHROPY_RESISTANCE));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.STRONG_LYCANTHROPY_RESISTANCE));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.ULTRA_LYCANTHROPY_RESISTANCE));

                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.SILVER_POISON));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.LONG_SILVER_POISON));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.STRONG_SILVER_POISON));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.ULTRA_SILVER_POISON));

                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.CANINE_CAMOUFLAGE));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.LONG_CANINE_CAMOUFLAGE));

                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.ENHANCED_LUCK));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.LONG_ENHANCED_LUCK));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.STRONG_ENHANCED_LUCK));

                        // Poción de Infección de Licantropía (Normal y Rápida para pruebas)
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.LYCANTHROPY_INFECTION));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.SPLASH_POTION, ModPotions.LYCANTHROPY_INFECTION));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, ModPotions.QUICK_LYCANTHROPY_INFECTION));
                        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.SPLASH_POTION, ModPotions.QUICK_LYCANTHROPY_INFECTION));

                        // Huevos Generadores (Licántropos)
                        output.accept(ModItems.WEREWOLF_SPAWN_EGG.get());
                        output.accept(ModItems.ALPHA_WEREWOLF_SPAWN_EGG.get());
                        output.accept(ModItems.HUNTER_SPAWN_EGG.get());
                        output.accept(ModItems.NYXAR_BOSS_SPAWN_EGG.get());
                        output.accept(ModItems.DRUID_WEREWOLF_SPAWN_EGG.get());
                        output.accept(ModItems.CERBERUS_BOSS_SPAWN_EGG.get());
                        output.accept(ModItems.CERBERUS_HEART.get());
                        output.accept(ModItems.WOLFITE_UPGRADE_TEMPLATE.get());
                        output.accept(ModBlocks.ENCHANTED_SILVER_BLOCK.get());
                        ModBlocks.ENCHANTED_MINERAL_BLOCKS.values().forEach(holder -> output.accept(holder.get()));
                        output.accept(ModItems.PRIMORDIAL_WOLF_FANG.get());
                        output.accept(ModItems.LUPINE_GREATSWORD.get());
                        output.accept(ModItems.INFERNAL_PREDATOR_BLADE.get());
                        output.accept(ModItems.SILVER_BOW.get());
                        output.accept(ModItems.ASCENDED_HUNTER_BOW.get());
                        output.accept(ModItems.CURSED_WARRIOR_AXE.get());

                        // v2.1 Bolsa de Caza, Guadaña y Garras Blindadas
                        output.accept(ModItems.HUNTING_BAG.get());
                        output.accept(ModItems.HARVESTER_SCYTHE.get());
                        output.accept(ModItems.SILVER_ARMORED_CLAWS.get());
                        output.accept(ModItems.STEEL_ARMORED_CLAWS.get());
                        output.accept(ModItems.GALENA_ARMORED_CLAWS.get());
                        output.accept(ModItems.WOLFITE_ARMORED_CLAWS.get());
                        output.accept(ModItems.TRUE_WOLFITE_ARMORED_CLAWS.get());

                        // v2.1 Armaduras de Bestia
                        output.accept(ModItems.ICE_PHASE0_HELMET.get());
                        output.accept(ModItems.ICE_PHASE0_CHESTPLATE.get());
                        output.accept(ModItems.ICE_PHASE0_LEGGINGS.get());
                        output.accept(ModItems.ICE_PHASE0_BOOTS.get());
                        output.accept(ModItems.INFERNAL_GUARDIAN_HELMET.get());
                        output.accept(ModItems.INFERNAL_GUARDIAN_CHESTPLATE.get());
                        output.accept(ModItems.INFERNAL_GUARDIAN_LEGGINGS.get());
                        output.accept(ModItems.INFERNAL_GUARDIAN_BOOTS.get());
                        output.accept(ModItems.LUPINE_SAMURAI_HELMET.get());
                        output.accept(ModItems.LUPINE_SAMURAI_CHESTPLATE.get());
                        output.accept(ModItems.LUPINE_SAMURAI_LEGGINGS.get());
                        output.accept(ModItems.LUPINE_SAMURAI_BOOTS.get());

                        // v2.1.1 Comidas Especiales de Buffs RPG
                        output.accept(ModItems.ALPHA_FEAST_STEW.get());
                        output.accept(ModItems.LUNAR_ROOT_TART.get());
                        output.accept(ModItems.ARMORED_MARROW_BROTH.get());

                        // Familia de Madera Pino Oscuro (Dark Pine)
                        output.accept(ModBlocks.DARK_PINE_LOG.get());
                        output.accept(ModBlocks.STRIPPED_DARK_PINE_LOG.get());
                        output.accept(ModBlocks.DARK_PINE_WOOD.get());
                        output.accept(ModBlocks.STRIPPED_DARK_PINE_WOOD.get());
                        output.accept(ModBlocks.DARK_PINE_LEAVES.get());
                        output.accept(ModBlocks.DARK_PINE_SAPLING.get());
                        output.accept(ModBlocks.DARK_PINE_PLANKS.get());
                        output.accept(ModBlocks.DARK_PINE_STAIRS.get());
                        output.accept(ModBlocks.DARK_PINE_SLAB.get());
                        output.accept(ModBlocks.DARK_PINE_FENCE.get());
                        output.accept(ModBlocks.DARK_PINE_FENCE_GATE.get());
                        output.accept(ModBlocks.DARK_PINE_DOOR.get());
                        output.accept(ModBlocks.DARK_PINE_TRAPDOOR.get());
                        output.accept(ModBlocks.DARK_PINE_PRESSURE_PLATE.get());
                        output.accept(ModBlocks.DARK_PINE_BUTTON.get());

                        // Minerales Encantados y Accesorios RPG
                        ModItems.ENCHANTED_MINERALS.values().forEach(holder -> output.accept(holder.get()));
                        ModItems.RPG_ACCESSORIES.values().forEach(holder -> output.accept(holder.get()));
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
