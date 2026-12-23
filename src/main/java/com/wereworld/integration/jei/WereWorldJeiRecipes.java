package com.wereworld.integration.jei;

import com.wereworld.WereWorld;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModPotions;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Records y generadores de todas las recetas personalizadas de WereWorld para JEI.
 */
public final class WereWorldJeiRecipes {

    private WereWorldJeiRecipes() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(WereWorld.MODID, path);
    }

    public static ItemStack potion(Holder<Potion> holder) {
        return PotionContents.createItemStack(Items.POTION, holder);
    }

    public static ItemStack splashPotion(Holder<Potion> holder) {
        ItemStack splash = PotionContents.createItemStack(Items.SPLASH_POTION, holder);
        PotionContents contents = splash.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
        if (contents != null) {
            List<MobEffectInstance> penalized = new ArrayList<>();
            for (MobEffectInstance inst : contents.getAllEffects()) {
                int dur = Math.max(1, (int) (inst.getDuration() * 0.60F));
                penalized.add(new MobEffectInstance(inst.getEffect(), dur, inst.getAmplifier(),
                        inst.isAmbient(), inst.isVisible(), inst.showIcon()));
            }
            splash.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS,
                    new PotionContents(contents.potion(), contents.customColor(), penalized, Optional.empty()));
        }
        return splash;
    }

    public static ItemStack lingeringPotion(Holder<Potion> holder) {
        return PotionContents.createItemStack(Items.LINGERING_POTION, holder);
    }

    // =========================================================================
    // 1. FUNDIDORA (Foundry)
    // =========================================================================
    public record FoundryJeiRecipe(
            Identifier id,
            List<List<ItemStack>> inputs,
            ItemStack output,
            int cookTimeTicks,
            float experience,
            @Nullable Component note
    ) {}

    public static List<ItemStack> foundryFuels() {
        return List.of(
                new ItemStack(Items.COAL),
                new ItemStack(Items.CHARCOAL),
                new ItemStack(ModItems.BURNED_BIOMASS.get()),
                new ItemStack(Blocks.COAL_BLOCK),
                new ItemStack(ModBlocks.CHARCOAL_BLOCK.get()),
                new ItemStack(Items.BLAZE_ROD),
                new ItemStack(Items.LAVA_BUCKET)
        );
    }

    public static List<FoundryJeiRecipe> getFoundryRecipes() {
        List<FoundryJeiRecipe> list = new ArrayList<>();
        Component rawBonusNote = Component.translatable("jei.wereworld.foundry.raw_bonus");

        // Aleaciones
        list.add(new FoundryJeiRecipe(
                id("/foundry/steel_ingot"),
                List.of(
                        List.of(new ItemStack(Items.IRON_INGOT, 8)),
                        List.of(new ItemStack(Blocks.COAL_BLOCK), new ItemStack(ModBlocks.CHARCOAL_BLOCK.get()))
                ),
                new ItemStack(ModItems.STEEL_INGOT.get(), 1),
                200, 2.0F, Component.translatable("jei.wereworld.foundry.alloy")));

        list.add(new FoundryJeiRecipe(
                id("/foundry/galena_ingot"),
                List.of(
                        List.of(new ItemStack(ModItems.STEEL_INGOT.get(), 2)),
                        List.of(new ItemStack(ModItems.LEAD_INGOT.get(), 1)),
                        List.of(new ItemStack(ModItems.SULFUR_DUST.get(), 5))
                ),
                new ItemStack(ModItems.GALENA_INGOT.get(), 1),
                200, 3.5F, Component.translatable("jei.wereworld.foundry.alloy")));

        list.add(new FoundryJeiRecipe(
                id("/foundry/concentrated_gold"),
                List.of(
                        List.of(new ItemStack(Blocks.GOLD_BLOCK, 8)),
                        List.of(new ItemStack(Items.GOLDEN_APPLE, 64)),
                        List.of(new ItemStack(Items.GOLDEN_CARROT, 64))
                ),
                new ItemStack(ModItems.CONCENTRATED_GOLD.get(), 1),
                200, 5.0F, Component.translatable("jei.wereworld.foundry.alloy")));

        // Azufre refinado
        list.add(new FoundryJeiRecipe(
                id("/foundry/sulfur_dust"),
                List.of(List.of(new ItemStack(ModBlocks.SULFUR_ORE.get(), 1))),
                new ItemStack(ModItems.SULFUR_DUST.get(), 2),
                80, 0.5F, Component.translatable("jei.wereworld.foundry.fast")));

        // Bloques crudos -> Bloques metálicos (80 ticks, 6.3 XP)
        list.add(new FoundryJeiRecipe(id("/foundry/raw_iron_block"),
                List.of(List.of(new ItemStack(Blocks.RAW_IRON_BLOCK))), new ItemStack(Blocks.IRON_BLOCK),
                80, 6.3F, Component.translatable("jei.wereworld.foundry.fast")));
        list.add(new FoundryJeiRecipe(id("/foundry/raw_gold_block"),
                List.of(List.of(new ItemStack(Blocks.RAW_GOLD_BLOCK))), new ItemStack(Blocks.GOLD_BLOCK),
                80, 6.3F, Component.translatable("jei.wereworld.foundry.fast")));
        list.add(new FoundryJeiRecipe(id("/foundry/raw_copper_block"),
                List.of(List.of(new ItemStack(Blocks.RAW_COPPER_BLOCK))),
                new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("copper_block"))),
                80, 6.3F, Component.translatable("jei.wereworld.foundry.fast")));
        list.add(new FoundryJeiRecipe(id("/foundry/raw_silver_block"),
                List.of(List.of(new ItemStack(ModBlocks.RAW_SILVER_BLOCK.get()))), new ItemStack(ModBlocks.SILVER_BLOCK.get()),
                80, 6.3F, Component.translatable("jei.wereworld.foundry.fast")));
        list.add(new FoundryJeiRecipe(id("/foundry/raw_lead_block"),
                List.of(List.of(new ItemStack(ModBlocks.RAW_LEAD_BLOCK.get()))), new ItemStack(ModBlocks.LEAD_BLOCK.get()),
                80, 6.3F, Component.translatable("jei.wereworld.foundry.fast")));

        // Minerales brutos con bono aleatorio 1-3x
        list.add(new FoundryJeiRecipe(id("/foundry/raw_silver"),
                List.of(List.of(new ItemStack(ModItems.RAW_SILVER.get()))), new ItemStack(ModItems.SILVER_INGOT.get()),
                80, 0.8F, rawBonusNote));
        list.add(new FoundryJeiRecipe(id("/foundry/raw_lead"),
                List.of(List.of(new ItemStack(ModItems.RAW_LEAD.get()))), new ItemStack(ModItems.LEAD_INGOT.get()),
                80, 0.8F, rawBonusNote));
        list.add(new FoundryJeiRecipe(id("/foundry/raw_iron"),
                List.of(List.of(new ItemStack(Items.RAW_IRON))), new ItemStack(Items.IRON_INGOT),
                80, 0.7F, rawBonusNote));
        list.add(new FoundryJeiRecipe(id("/foundry/raw_gold"),
                List.of(List.of(new ItemStack(Items.RAW_GOLD))), new ItemStack(Items.GOLD_INGOT),
                80, 1.0F, rawBonusNote));
        list.add(new FoundryJeiRecipe(id("/foundry/raw_copper"),
                List.of(List.of(new ItemStack(Items.RAW_COPPER))), new ItemStack(Items.COPPER_INGOT),
                80, 0.7F, rawBonusNote));

        return list;
    }

    // =========================================================================
    // 2. MESA DE EXTRACCIÓN (Extraction Table)
    // =========================================================================
    public record ExtractionJeiRecipe(
            Identifier id,
            List<ItemStack> reagent,
            ItemStack bottleIn,
            @Nullable ItemStack extraIn,
            ItemStack output,
            int sulfurCost,
            @Nullable Component note
    ) {}

    public static List<ExtractionJeiRecipe> getExtractionRecipes() {
        List<ExtractionJeiRecipe> list = new ArrayList<>();
        ItemStack awkward = potion(Potions.AWKWARD);
        ItemStack water = potion(Potions.WATER);
        Component splashNote = Component.translatable("jei.wereworld.extraction.splash_note");
        Component lingeringNote = Component.translatable("jei.wereworld.extraction.lingering_note");

        // Recetas base
        list.add(new ExtractionJeiRecipe(id("/extraction/werewolf_blood_vial"),
                List.of(new ItemStack(ModItems.ALPHA_WEREWOLF_MEAT.get())), awkward, null,
                new ItemStack(ModItems.WEREWOLF_BLOOD_VIAL.get()), 3, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/lycanthropy_resistance"),
                List.of(new ItemStack(ModItems.WOLFSBANE.get())), awkward, null,
                potion(ModPotions.LYCANTHROPY_RESISTANCE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/silver_poison"),
                List.of(new ItemStack(ModItems.SILVER_INGOT.get())), awkward, null,
                potion(ModPotions.SILVER_POISON), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/canine_camouflage"),
                List.of(new ItemStack(ModItems.WEREWOLF_REMAINS.get())), awkward, null,
                potion(ModPotions.CANINE_CAMOUFLAGE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/lycanthropy_infection"),
                List.of(new ItemStack(ModItems.WEREWOLF_MEAT.get())), awkward, null,
                potion(ModPotions.LYCANTHROPY_INFECTION), 2, null));

        // Prisa Minera (2 pasos y directa)
        list.add(new ExtractionJeiRecipe(id("/extraction/sugar_infusion"),
                List.of(new ItemStack(Items.SUGAR, 64)), water, null,
                potion(ModPotions.SUGAR_INFUSION), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/mining_haste_step2"),
                List.of(new ItemStack(Items.HONEY_BLOCK)), potion(ModPotions.SUGAR_INFUSION), null,
                potion(ModPotions.MINING_HASTE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/mining_haste_direct"),
                List.of(new ItemStack(Items.SUGAR, 64)), water, new ItemStack(Items.HONEY_BLOCK),
                potion(ModPotions.MINING_HASTE), 1, Component.translatable("jei.wereworld.extraction.direct_note")));

        // Suerte Mejorada (Infusión Azucarada + Pan Dulce cocinado)
        list.add(new ExtractionJeiRecipe(id("/extraction/enhanced_luck"),
                List.of(new ItemStack(ModItems.SWEET_BREAD_ROLL.get())), potion(ModPotions.SUGAR_INFUSION), null,
                potion(ModPotions.ENHANCED_LUCK), 1, null));

        // Modificador Glowstone
        list.add(new ExtractionJeiRecipe(id("/extraction/strong_lycan_res"),
                List.of(new ItemStack(Items.GLOWSTONE_DUST)), potion(ModPotions.LYCANTHROPY_RESISTANCE), null,
                potion(ModPotions.STRONG_LYCANTHROPY_RESISTANCE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/ultra_lycan_res"),
                List.of(new ItemStack(Items.GLOWSTONE_DUST)), potion(ModPotions.STRONG_LYCANTHROPY_RESISTANCE), null,
                potion(ModPotions.ULTRA_LYCANTHROPY_RESISTANCE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/strong_silver_poison"),
                List.of(new ItemStack(Items.GLOWSTONE_DUST)), potion(ModPotions.SILVER_POISON), null,
                potion(ModPotions.STRONG_SILVER_POISON), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/ultra_silver_poison"),
                List.of(new ItemStack(Items.GLOWSTONE_DUST)), potion(ModPotions.STRONG_SILVER_POISON), null,
                potion(ModPotions.ULTRA_SILVER_POISON), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/strong_mining_haste"),
                List.of(new ItemStack(Items.GLOWSTONE_DUST)), potion(ModPotions.MINING_HASTE), null,
                potion(ModPotions.STRONG_MINING_HASTE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/strong_enhanced_luck"),
                List.of(new ItemStack(Items.GLOWSTONE_DUST)), potion(ModPotions.ENHANCED_LUCK), null,
                potion(ModPotions.STRONG_ENHANCED_LUCK), 1, null));

        // Modificador Redstone
        list.add(new ExtractionJeiRecipe(id("/extraction/long_lycan_res"),
                List.of(new ItemStack(Items.REDSTONE)), potion(ModPotions.LYCANTHROPY_RESISTANCE), null,
                potion(ModPotions.LONG_LYCANTHROPY_RESISTANCE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/long_silver_poison"),
                List.of(new ItemStack(Items.REDSTONE)), potion(ModPotions.SILVER_POISON), null,
                potion(ModPotions.LONG_SILVER_POISON), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/long_canine_camo"),
                List.of(new ItemStack(Items.REDSTONE)), potion(ModPotions.CANINE_CAMOUFLAGE), null,
                potion(ModPotions.LONG_CANINE_CAMOUFLAGE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/long_mining_haste"),
                List.of(new ItemStack(Items.REDSTONE)), potion(ModPotions.MINING_HASTE), null,
                potion(ModPotions.LONG_MINING_HASTE), 1, null));
        list.add(new ExtractionJeiRecipe(id("/extraction/long_enhanced_luck"),
                List.of(new ItemStack(Items.REDSTONE)), potion(ModPotions.ENHANCED_LUCK), null,
                potion(ModPotions.LONG_ENHANCED_LUCK), 1, null));

        // Modificador Pólvora (Splash)
        list.add(new ExtractionJeiRecipe(id("/extraction/splash_lycan_res"),
                List.of(new ItemStack(Items.GUNPOWDER)), potion(ModPotions.LYCANTHROPY_RESISTANCE), null,
                splashPotion(ModPotions.LYCANTHROPY_RESISTANCE), 1, splashNote));
        list.add(new ExtractionJeiRecipe(id("/extraction/splash_silver_poison"),
                List.of(new ItemStack(Items.GUNPOWDER)), potion(ModPotions.SILVER_POISON), null,
                splashPotion(ModPotions.SILVER_POISON), 1, splashNote));
        list.add(new ExtractionJeiRecipe(id("/extraction/splash_canine_camo"),
                List.of(new ItemStack(Items.GUNPOWDER)), potion(ModPotions.CANINE_CAMOUFLAGE), null,
                splashPotion(ModPotions.CANINE_CAMOUFLAGE), 1, splashNote));
        list.add(new ExtractionJeiRecipe(id("/extraction/splash_lycan_inf"),
                List.of(new ItemStack(Items.GUNPOWDER)), potion(ModPotions.LYCANTHROPY_INFECTION), null,
                splashPotion(ModPotions.LYCANTHROPY_INFECTION), 1, splashNote));
        list.add(new ExtractionJeiRecipe(id("/extraction/splash_mining_haste"),
                List.of(new ItemStack(Items.GUNPOWDER)), potion(ModPotions.MINING_HASTE), null,
                splashPotion(ModPotions.MINING_HASTE), 1, splashNote));
        list.add(new ExtractionJeiRecipe(id("/extraction/splash_enhanced_luck"),
                List.of(new ItemStack(Items.GUNPOWDER)), potion(ModPotions.ENHANCED_LUCK), null,
                splashPotion(ModPotions.ENHANCED_LUCK), 1, splashNote));

        // Modificador Aliento de Dragón (Lingering)
        list.add(new ExtractionJeiRecipe(id("/extraction/lingering_lycan_res"),
                List.of(new ItemStack(Items.DRAGON_BREATH)), splashPotion(ModPotions.LYCANTHROPY_RESISTANCE), null,
                lingeringPotion(ModPotions.LYCANTHROPY_RESISTANCE), 1, lingeringNote));
        list.add(new ExtractionJeiRecipe(id("/extraction/lingering_silver_poison"),
                List.of(new ItemStack(Items.DRAGON_BREATH)), splashPotion(ModPotions.SILVER_POISON), null,
                lingeringPotion(ModPotions.SILVER_POISON), 1, lingeringNote));
        list.add(new ExtractionJeiRecipe(id("/extraction/lingering_canine_camo"),
                List.of(new ItemStack(Items.DRAGON_BREATH)), splashPotion(ModPotions.CANINE_CAMOUFLAGE), null,
                lingeringPotion(ModPotions.CANINE_CAMOUFLAGE), 1, lingeringNote));
        list.add(new ExtractionJeiRecipe(id("/extraction/lingering_enhanced_luck"),
                List.of(new ItemStack(Items.DRAGON_BREATH)), splashPotion(ModPotions.ENHANCED_LUCK), null,
                lingeringPotion(ModPotions.ENHANCED_LUCK), 1, lingeringNote));

        return list;
    }

    // =========================================================================
    // 3. MESA DE PROCESADO DE ALIMENTOS (Food Processing)
    // =========================================================================
    public record FoodProcessingJeiRecipe(Identifier id, List<ItemStack> inputs, ItemStack output) {}

    public static List<FoodProcessingJeiRecipe> getFoodProcessingRecipes() {
        return List.of(
                new FoodProcessingJeiRecipe(id("/food_processing/rice"),
                        List.of(new ItemStack(ModItems.HARVESTED_RICE.get())),
                        new ItemStack(ModItems.RICE.get(), 3)),
                new FoodProcessingJeiRecipe(id("/food_processing/cocoa_paste"),
                        List.of(new ItemStack(ModItems.ROASTED_COCOA_BEANS.get())),
                        new ItemStack(ModItems.COCOA_PASTE.get(), 1)),
                new FoodProcessingJeiRecipe(id("/food_processing/wheat_flour"),
                        List.of(new ItemStack(Items.WHEAT)),
                        new ItemStack(ModItems.WHEAT_FLOUR.get(), 2))
        );
    }

    // =========================================================================
    // 4. FRASCO DE CRISTAL GRANDE (Large Glass Jar)
    // =========================================================================
    public record LargeGlassJarJeiRecipe(
            Identifier id,
            List<ItemStack> waterInputs,
            List<ItemStack> cultureFoods,
            ItemStack output
    ) {}

    public static List<LargeGlassJarJeiRecipe> getLargeGlassJarRecipes() {
        List<ItemStack> waters = List.of(new ItemStack(Items.WATER_BUCKET), potion(Potions.WATER));
        List<ItemStack> foods = List.of(
                new ItemStack(Items.APPLE), new ItemStack(Items.SWEET_BERRIES), new ItemStack(Items.GLOW_BERRIES),
                new ItemStack(Items.MELON_SLICE), new ItemStack(Items.WHEAT), new ItemStack(Items.WHEAT_SEEDS),
                new ItemStack(Items.PUMPKIN_SEEDS), new ItemStack(Items.MELON_SEEDS), new ItemStack(Items.BEETROOT_SEEDS),
                new ItemStack(Items.CARROT), new ItemStack(Items.POTATO), new ItemStack(Items.BEETROOT),
                new ItemStack(Items.SUGAR), new ItemStack(Items.BREAD),
                new ItemStack(ModItems.RICE.get()), new ItemStack(ModItems.HARVESTED_RICE.get())
        );
        return List.of(new LargeGlassJarJeiRecipe(
                id("/jar/wild_yeast"), waters, foods, new ItemStack(ModItems.WILD_YEAST.get(), 1)));
    }

    // =========================================================================
    // 5. BARRIL DE FERMENTACIÓN (Fermentation Barrel)
    // =========================================================================
    public record FermentationJeiRecipe(
            Identifier id,
            List<ItemStack> waterInputs,
            List<ItemStack> carbs,
            List<ItemStack> yeastIn,
            ItemStack output,
            Component modeLabel,
            Component heatLabel
    ) {}

    public static List<FermentationJeiRecipe> getFermentationRecipes() {
        List<ItemStack> waters = List.of(new ItemStack(Items.WATER_BUCKET), potion(Potions.WATER));
        List<ItemStack> carbs = List.of(
                new ItemStack(Items.WHEAT), new ItemStack(Items.SUGAR), new ItemStack(Items.POTATO),
                new ItemStack(Items.BAKED_POTATO), new ItemStack(Items.APPLE), new ItemStack(Items.SWEET_BERRIES),
                new ItemStack(Items.MELON_SLICE), new ItemStack(Items.CARROT), new ItemStack(Items.BEETROOT),
                new ItemStack(Items.BREAD), new ItemStack(ModItems.RICE.get()), new ItemStack(ModItems.HARVESTED_RICE.get())
        );
        Component optHeat = Component.translatable("jei.wereworld.fermentation.heat_optimal");
        Component overHeat = Component.translatable("jei.wereworld.fermentation.heat_overheated");

        return List.of(
                new FermentationJeiRecipe(id("/fermentation/yeast_culture"), waters, carbs,
                        List.of(new ItemStack(ModItems.WILD_YEAST.get()), new ItemStack(ModItems.YEAST_CULTURE.get())),
                        new ItemStack(ModItems.YEAST_CULTURE.get(), 1),
                        Component.translatable("jei.wereworld.fermentation.mode_oxygen"), optHeat),
                new FermentationJeiRecipe(id("/fermentation/fresh_yeast"), waters, carbs,
                        List.of(new ItemStack(ModItems.WILD_YEAST.get()), new ItemStack(ModItems.YEAST_CULTURE.get())),
                        new ItemStack(ModItems.FRESH_YEAST.get(), 1),
                        Component.translatable("jei.wereworld.fermentation.mode_ferment1"), optHeat),
                new FermentationJeiRecipe(id("/fermentation/brewer_yeast"), waters, carbs,
                        List.of(new ItemStack(ModItems.FRESH_YEAST.get())),
                        new ItemStack(ModItems.BREWER_YEAST.get(), 1),
                        Component.translatable("jei.wereworld.fermentation.mode_ferment2"), optHeat),
                new FermentationJeiRecipe(id("/fermentation/burned_biomass"), waters, carbs,
                        List.of(new ItemStack(ModItems.WILD_YEAST.get()), new ItemStack(ModItems.YEAST_CULTURE.get()),
                                new ItemStack(ModItems.FRESH_YEAST.get()), new ItemStack(ModItems.BREWER_YEAST.get())),
                        new ItemStack(ModItems.BURNED_BIOMASS.get(), 1),
                        Component.translatable("jei.wereworld.fermentation.mode_burned"), overHeat)
        );
    }

    // =========================================================================
    // 6. BARRIL DE BEBIDAS (Beverage Barrel)
    // =========================================================================
    public record BeverageBarrelJeiRecipe(
            Identifier id,
            ItemStack water,
            ItemStack baseIngredient,
            ItemStack yeast,
            ItemStack bottleIn,
            ItemStack output
    ) {}

    public static List<BeverageBarrelJeiRecipe> getBeverageBarrelRecipes() {
        return List.of(
                new BeverageBarrelJeiRecipe(id("/beverage/mead"),
                        new ItemStack(Items.WATER_BUCKET),
                        new ItemStack(Items.HONEY_BOTTLE),
                        new ItemStack(ModItems.BREWER_YEAST.get()),
                        new ItemStack(Items.GLASS_BOTTLE, 3),
                        new ItemStack(ModItems.MEAD_BOTTLE.get(), 3)),
                new BeverageBarrelJeiRecipe(id("/beverage/pure_liquor"),
                        new ItemStack(Items.WATER_BUCKET),
                        new ItemStack(Items.SUGAR),
                        new ItemStack(ModItems.BREWER_YEAST.get()),
                        new ItemStack(Items.GLASS_BOTTLE, 3),
                        new ItemStack(ModItems.PURE_LIQUOR_BOTTLE.get(), 3))
        );
    }

    // =========================================================================
    // 7. HORNO DE PAN (Bread Oven)
    // =========================================================================
    public record BreadOvenJeiRecipe(Identifier id, ItemStack input, ItemStack output, int cookTimeTicks) {}

    public static List<ItemStack> breadOvenFuels() {
        return List.of(
                new ItemStack(Items.COAL),
                new ItemStack(Items.CHARCOAL),
                new ItemStack(ModItems.BURNED_BIOMASS.get()),
                new ItemStack(Blocks.COAL_BLOCK),
                new ItemStack(ModBlocks.CHARCOAL_BLOCK.get()),
                new ItemStack(Items.BLAZE_ROD),
                new ItemStack(Blocks.OAK_PLANKS),
                new ItemStack(Items.STICK)
        );
    }

    public static List<BreadOvenJeiRecipe> getBreadOvenRecipes() {
        return List.of(
                new BreadOvenJeiRecipe(id("/bread_oven/bread"),
                        new ItemStack(Items.WHEAT), new ItemStack(Items.BREAD, 2), 200),
                new BreadOvenJeiRecipe(id("/bread_oven/dense_bread_roll"),
                        new ItemStack(ModItems.RAW_DENSE_BREAD_ROLL.get()), new ItemStack(ModItems.DENSE_BREAD_ROLL.get(), 2), 200),
                new BreadOvenJeiRecipe(id("/bread_oven/milk_bread_roll"),
                        new ItemStack(ModItems.RAW_MILK_BREAD_ROLL.get()), new ItemStack(ModItems.MILK_BREAD_ROLL.get(), 2), 200),
                new BreadOvenJeiRecipe(id("/bread_oven/tasty_bread_roll"),
                        new ItemStack(ModItems.RAW_TASTY_BREAD_ROLL.get()), new ItemStack(ModItems.TASTY_BREAD_ROLL.get(), 2), 200),
                new BreadOvenJeiRecipe(id("/bread_oven/sweet_bread_roll"),
                        new ItemStack(ModItems.RAW_SWEET_BREAD_ROLL.get()), new ItemStack(ModItems.SWEET_BREAD_ROLL.get(), 2), 200),
                new BreadOvenJeiRecipe(id("/bread_oven/satiating_bread"),
                        new ItemStack(ModItems.RAW_SATIATING_BREAD_ROLL.get()), new ItemStack(ModItems.SATIATING_BREAD.get(), 2), 200),
                new BreadOvenJeiRecipe(id("/bread_oven/baked_potato"),
                        new ItemStack(Items.POTATO), new ItemStack(Items.BAKED_POTATO, 2), 200)
        );
    }

    // =========================================================================
    // 8. OLLA DE COCCIÓN (Cooking Pot)
    // =========================================================================
    public record CookingPotJeiRecipe(
            Identifier id,
            ItemStack water,
            ItemStack rice,
            List<ItemStack> optionalExtras,
            ItemStack bowls,
            ItemStack output
    ) {}

    public static List<CookingPotJeiRecipe> getCookingPotRecipes() {
        List<ItemStack> extras = List.of(
                new ItemStack(Items.COOKED_BEEF),
                new ItemStack(Items.CARROT),
                new ItemStack(Items.POTATO),
                new ItemStack(ModItems.FRIED_EGG.get()),
                new ItemStack(ModItems.COOKED_WEREWOLF_MEAT.get())
        );
        return List.of(new CookingPotJeiRecipe(
                id("/cooking_pot/cooked_rice_bowl"),
                new ItemStack(Items.WATER_BUCKET),
                new ItemStack(ModItems.RICE.get(), 6),
                extras,
                new ItemStack(Items.BOWL, 6),
                new ItemStack(ModItems.COOKED_RICE_BOWL.get(), 6)
        ));
    }

    // =========================================================================
    // 9. INFUSIÓN DE MUNDO Y ENCANTAMIENTO DE MINERALES (World Infusion)
    // =========================================================================
    public record WorldInfusionJeiRecipe(
            Identifier id,
            ItemStack input,
            List<ItemStack> catalystBlocks,
            ItemStack output,
            Component requirementText
    ) {}

    public static List<WorldInfusionJeiRecipe> getWorldInfusionRecipes() {
        List<WorldInfusionJeiRecipe> list = new ArrayList<>();
        List<ItemStack> table = List.of(new ItemStack(Blocks.ENCHANTING_TABLE));
        Component cost10 = Component.translatable("jei.wereworld.world_infusion.xp_cost", 10);

        record MinPair(String id, Item base) {}
        List<MinPair> minerals = List.of(
                new MinPair("iron", Items.IRON_INGOT),
                new MinPair("gold", Items.GOLD_INGOT),
                new MinPair("copper", net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("copper_block"))),
                new MinPair("steel", ModItems.STEEL_INGOT.get()),
                new MinPair("diamond", Items.DIAMOND),
                new MinPair("emerald", Items.EMERALD),
                new MinPair("wolfite", ModItems.WOLFITE_INGOT.get()),
                new MinPair("true_wolfite", ModItems.TRUE_WOLFITE_INGOT.get()),
                new MinPair("silver", ModItems.SILVER_INGOT.get()),
                new MinPair("lead", ModItems.LEAD_INGOT.get()),
                new MinPair("netherite", Items.NETHERITE_INGOT),
                new MinPair("golden_magic_infusion", ModItems.CONCENTRATED_GOLD.get())
        );
        for (MinPair mp : minerals) {
            var holder = ModItems.ENCHANTED_MINERALS.get(mp.id());
            if (holder != null) {
                list.add(new WorldInfusionJeiRecipe(
                        id("/world_infusion/enchanted_" + mp.id()),
                        new ItemStack(mp.base()),
                        table,
                        new ItemStack(holder.get()),
                        cost10
                ));
            }
        }

        // Botella de XP (Pasiva Magia Espiritual)
        list.add(new WorldInfusionJeiRecipe(
                id("/world_infusion/xp_bottle"),
                new ItemStack(Items.GLASS_BOTTLE),
                table,
                new ItemStack(Items.EXPERIENCE_BOTTLE),
                Component.translatable("jei.wereworld.world_infusion.spirit_magic")
        ));

        // Condensación fría: Licor destilado -> Alcohol antiséptico
        list.add(new WorldInfusionJeiRecipe(
                id("/world_infusion/antiseptic_alcohol"),
                new ItemStack(ModItems.DISTILLED_SPIRIT_BOTTLE.get()),
                List.of(new ItemStack(Blocks.ICE), new ItemStack(Blocks.PACKED_ICE),
                        new ItemStack(Blocks.BLUE_ICE), new ItemStack(Blocks.SNOW_BLOCK)),
                new ItemStack(ModItems.ANTISEPTIC_ALCOHOL.get()),
                Component.translatable("jei.wereworld.world_infusion.cold_condense")
        ));

        return list;
    }
}
