package com.wereworld.integration.jei;

import com.wereworld.WereWorld;
import com.wereworld.client.ContainerXpClientHandler;
import com.wereworld.client.gui.BeverageBarrelScreen;
import com.wereworld.client.gui.BreadOvenScreen;
import com.wereworld.client.gui.CookingPotScreen;
import com.wereworld.client.gui.ExtractionTableScreen;
import com.wereworld.client.gui.FermentationBarrelScreen;
import com.wereworld.client.gui.FoodProcessingScreen;
import com.wereworld.client.gui.FoundryScreen;
import com.wereworld.client.gui.LargeGlassJarScreen;
import com.wereworld.integration.jei.category.BeverageBarrelCategory;
import com.wereworld.integration.jei.category.BreadOvenCategory;
import com.wereworld.integration.jei.category.CookingPotCategory;
import com.wereworld.integration.jei.category.ExtractionTableCategory;
import com.wereworld.integration.jei.category.FermentationBarrelCategory;
import com.wereworld.integration.jei.category.FoodProcessingCategory;
import com.wereworld.integration.jei.category.FoundryCategory;
import com.wereworld.integration.jei.category.LargeGlassJarCategory;
import com.wereworld.integration.jei.category.WorldInfusionCategory;
import com.wereworld.menu.BeverageBarrelMenu;
import com.wereworld.menu.BreadOvenMenu;
import com.wereworld.menu.CookingPotMenu;
import com.wereworld.menu.FermentationBarrelMenu;
import com.wereworld.menu.FoodProcessingMenu;
import com.wereworld.menu.FoundryMenu;
import com.wereworld.menu.LargeGlassJarMenu;
import com.wereworld.recipe.DeepWoundsSmithingRecipe;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMenus;
import com.wereworld.registry.ModPotions;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/**
 * Plugin principal de integración total de WereWorld con Just Enough Items (JEI
 * 31.x / MC 26.3).
 */
@JeiPlugin
public class WereWorldJeiPlugin implements IModPlugin {

        public static final Identifier PLUGIN_UID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "jei_plugin");

        @Override
        public Identifier getPluginUid() {
                return PLUGIN_UID;
        }

        @Override
        public void registerExtraIngredients(IExtraIngredientRegistration registration) {
                List<ItemStack> extraPotions = List.of(
                                WereWorldJeiRecipes.potion(ModPotions.SUGAR_INFUSION),
                                WereWorldJeiRecipes.potion(ModPotions.MINING_HASTE),
                                WereWorldJeiRecipes.potion(ModPotions.LONG_MINING_HASTE),
                                WereWorldJeiRecipes.potion(ModPotions.STRONG_MINING_HASTE),
                                WereWorldJeiRecipes.potion(ModPotions.ENHANCED_LUCK),
                                WereWorldJeiRecipes.potion(ModPotions.LONG_ENHANCED_LUCK),
                                WereWorldJeiRecipes.potion(ModPotions.STRONG_ENHANCED_LUCK),
                                WereWorldJeiRecipes.splashPotion(ModPotions.LYCANTHROPY_RESISTANCE),
                                WereWorldJeiRecipes.splashPotion(ModPotions.SILVER_POISON),
                                WereWorldJeiRecipes.splashPotion(ModPotions.CANINE_CAMOUFLAGE),
                                WereWorldJeiRecipes.splashPotion(ModPotions.LYCANTHROPY_INFECTION),
                                WereWorldJeiRecipes.splashPotion(ModPotions.MINING_HASTE),
                                WereWorldJeiRecipes.splashPotion(ModPotions.ENHANCED_LUCK),
                                WereWorldJeiRecipes.lingeringPotion(ModPotions.LYCANTHROPY_RESISTANCE),
                                WereWorldJeiRecipes.lingeringPotion(ModPotions.SILVER_POISON),
                                WereWorldJeiRecipes.lingeringPotion(ModPotions.CANINE_CAMOUFLAGE),
                                WereWorldJeiRecipes.lingeringPotion(ModPotions.ENHANCED_LUCK));
                registration.addExtraItemStacks(extraPotions);
        }

        @Override
        public void registerCategories(IRecipeCategoryRegistration registration) {
                IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
                registration.addRecipeCategories(
                                new FoundryCategory(guiHelper),
                                new ExtractionTableCategory(guiHelper),
                                new FoodProcessingCategory(guiHelper),
                                new LargeGlassJarCategory(guiHelper),
                                new FermentationBarrelCategory(guiHelper),
                                new BeverageBarrelCategory(guiHelper),
                                new BreadOvenCategory(guiHelper),
                                new CookingPotCategory(guiHelper),
                                new WorldInfusionCategory(guiHelper));
        }

        @Override
        public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
                registration.getSmithingCategory()
                                .addExtension(DeepWoundsSmithingRecipe.class, new DeepWoundsSmithingExtension());
        }

        @Override
        public void registerRecipes(IRecipeRegistration registration) {
                registration.addRecipes(FoundryCategory.TYPE, WereWorldJeiRecipes.getFoundryRecipes());
                registration.addRecipes(ExtractionTableCategory.TYPE, WereWorldJeiRecipes.getExtractionRecipes());
                registration.addRecipes(FoodProcessingCategory.TYPE, WereWorldJeiRecipes.getFoodProcessingRecipes());
                registration.addRecipes(LargeGlassJarCategory.TYPE, WereWorldJeiRecipes.getLargeGlassJarRecipes());
                registration.addRecipes(FermentationBarrelCategory.TYPE, WereWorldJeiRecipes.getFermentationRecipes());
                registration.addRecipes(BeverageBarrelCategory.TYPE, WereWorldJeiRecipes.getBeverageBarrelRecipes());
                registration.addRecipes(BreadOvenCategory.TYPE, WereWorldJeiRecipes.getBreadOvenRecipes());
                registration.addRecipes(CookingPotCategory.TYPE, WereWorldJeiRecipes.getCookingPotRecipes());
                registration.addRecipes(WorldInfusionCategory.TYPE, WereWorldJeiRecipes.getWorldInfusionRecipes());

                // Reparación en Yunque del Colmillo Primordial con Vial de Sangre de Licántropo
                ItemStack damagedFang = new ItemStack(ModItems.PRIMORDIAL_WOLF_FANG.get());
                int maxDmg = damagedFang.getMaxDamage();
                if (maxDmg > 0) {
                        int startDmg = Math.min(maxDmg - 1, Math.max(1, maxDmg / 2));
                        damagedFang.setDamageValue(startDmg);
                        ItemStack repairedFang = damagedFang.copy();
                        repairedFang.setDamageValue(Math.max(0, startDmg - 250));
                        registration.addRecipes(RecipeTypes.ANVIL, List.of(
                                        registration.getVanillaRecipeFactory().createAnvilRecipe(
                                                        damagedFang,
                                                        List.of(new ItemStack(ModItems.WEREWOLF_BLOOD_VIAL.get())),
                                                        List.of(repairedFang),
                                                        Identifier.fromNamespaceAndPath(WereWorld.MODID,
                                                                        "/anvil/repair_primordial_wolf_fang"))));
                }

                registerAcquisitionInfo(registration);
        }

        private static void registerAcquisitionInfo(IRecipeRegistration registration) {
                // Menas y minerales brutos
                registration.addItemStackInfo(
                                List.of(new ItemStack(ModBlocks.SILVER_ORE.get()),
                                                new ItemStack(ModBlocks.DEEPSLATE_SILVER_ORE.get()),
                                                new ItemStack(ModItems.RAW_SILVER.get())),
                                Component.translatable("jei.wereworld.info.silver_ore"));
                registration.addItemStackInfo(
                                List.of(new ItemStack(ModBlocks.LEAD_ORE.get()),
                                                new ItemStack(ModBlocks.DEEPSLATE_LEAD_ORE.get()),
                                                new ItemStack(ModItems.RAW_LEAD.get())),
                                Component.translatable("jei.wereworld.info.lead_ore"));
                registration.addIngredientInfo(ModBlocks.SULFUR_ORE.get(),
                                Component.translatable("jei.wereworld.info.sulfur_ore"));

                // Flora, cultivos y madera
                registration.addIngredientInfo(ModItems.WOLFSBANE.get(),
                                Component.translatable("jei.wereworld.info.wolfsbane"));
                registration.addItemStackInfo(
                                List.of(new ItemStack(ModItems.RICE_SEEDS.get()),
                                                new ItemStack(ModItems.HARVESTED_RICE.get())),
                                Component.translatable("jei.wereworld.info.rice"));
                registration.addItemStackInfo(
                                List.of(new ItemStack(ModBlocks.DARK_PINE_LOG.get()),
                                                new ItemStack(ModBlocks.STRIPPED_DARK_PINE_LOG.get()),
                                                new ItemStack(ModBlocks.DARK_PINE_LEAVES.get()),
                                                new ItemStack(ModBlocks.DARK_PINE_SAPLING.get())),
                                Component.translatable("jei.wereworld.info.dark_pine"));

                // Drops de licántropos, cazadores y jefes
                registration.addItemStackInfo(
                                List.of(new ItemStack(ModItems.WEREWOLF_MEAT.get()),
                                                new ItemStack(ModItems.WEREWOLF_REMAINS.get())),
                                Component.translatable("jei.wereworld.info.werewolf_drops"));
                registration.addIngredientInfo(ModItems.ALPHA_WEREWOLF_MEAT.get(),
                                Component.translatable("jei.wereworld.info.alpha_werewolf_meat"));
                registration.addIngredientInfo(ModItems.ARCANE_ENERGY_FRAGMENT.get(),
                                Component.translatable("jei.wereworld.info.arcane_energy_fragment"));
                registration.addIngredientInfo(ModItems.CERBERUS_HEART.get(),
                                Component.translatable("jei.wereworld.info.cerberus_heart"));
                registration.addIngredientInfo(ModItems.DRUID_STAFF.get(),
                                Component.translatable("jei.wereworld.info.druid_staff"));
                registration.addIngredientInfo(ModItems.WOLFITE_UPGRADE_TEMPLATE.get(),
                                Component.translatable("jei.wereworld.info.wolfite_upgrade_template"));

                // Armadura de Plata Bendita
                registration.addItemStackInfo(
                                List.of(new ItemStack(ModItems.BLESSED_SILVER_HELMET.get()),
                                                new ItemStack(ModItems.BLESSED_SILVER_CHESTPLATE.get()),
                                                new ItemStack(ModItems.BLESSED_SILVER_LEGGINGS.get()),
                                                new ItemStack(ModItems.BLESSED_SILVER_BOOTS.get())),
                                Component.translatable("jei.wereworld.info.blessed_silver_armor"));

                // Notas de objetos y bloques especiales
                registration.addIngredientInfo(ModItems.ASCENDED_HUNTER_BOW.get(),
                                Component.translatable("jei.wereworld.info.ascended_hunter_bow"));
                registration.addItemStackInfo(
                                List.of(new ItemStack(ModBlocks.LODGED_GREATSWORD.get()),
                                                new ItemStack(ModBlocks.LODGED_CURSED_AXE.get())),
                                Component.translatable("jei.wereworld.info.lodged_weapons"));
                registration.addIngredientInfo(ModBlocks.LUNAR_PORTAL.get(),
                                Component.translatable("jei.wereworld.info.lunar_portal"));

                // Huevos generadores
                registration.addItemStackInfo(
                                List.of(new ItemStack(ModItems.WEREWOLF_SPAWN_EGG.get()),
                                                new ItemStack(ModItems.ALPHA_WEREWOLF_SPAWN_EGG.get()),
                                                new ItemStack(ModItems.HUNTER_SPAWN_EGG.get()),
                                                new ItemStack(ModItems.NYXAR_BOSS_SPAWN_EGG.get()),
                                                new ItemStack(ModItems.DRUID_WEREWOLF_SPAWN_EGG.get()),
                                                new ItemStack(ModItems.CERBERUS_BOSS_SPAWN_EGG.get())),
                                Component.translatable("jei.wereworld.info.spawn_eggs"));
        }

        @Override
        public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
                registration.addCraftingStation(FoundryCategory.TYPE, ModBlocks.FOUNDRY.get());
                registration.addCraftingStation(RecipeTypes.SMELTING, ModBlocks.FOUNDRY.get());

                registration.addCraftingStation(ExtractionTableCategory.TYPE, ModBlocks.EXTRACTION_TABLE.get());
                registration.addCraftingStation(FoodProcessingCategory.TYPE, ModBlocks.FOOD_PROCESSING_TABLE.get());
                registration.addCraftingStation(LargeGlassJarCategory.TYPE, ModBlocks.LARGE_GLASS_JAR.get());
                registration.addCraftingStation(FermentationBarrelCategory.TYPE, ModBlocks.FERMENTATION_BARREL.get());
                registration.addCraftingStation(BeverageBarrelCategory.TYPE, ModBlocks.BEVERAGE_BARREL.get());

                registration.addCraftingStation(BreadOvenCategory.TYPE, ModBlocks.BREAD_OVEN.get());
                registration.addCraftingStation(RecipeTypes.SMELTING, ModBlocks.BREAD_OVEN.get());

                registration.addCraftingStation(CookingPotCategory.TYPE, ModBlocks.COOKING_POT.get());
                registration.addCraftingStation(CookingPotCategory.TYPE, Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE);

                registration.addCraftingStation(WorldInfusionCategory.TYPE,
                                Blocks.ENCHANTING_TABLE, Blocks.ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE,
                                Blocks.SNOW_BLOCK);
        }

        @Override
        public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
                registration.addRecipeTransferHandler(FoundryMenu.class, ModMenus.FOUNDRY_MENU.get(),
                                FoundryCategory.TYPE, 3, 3, 8, 36);
                registration.addRecipeTransferHandler(FoodProcessingMenu.class, ModMenus.FOOD_PROCESSING_MENU.get(),
                                FoodProcessingCategory.TYPE, 0, 1, 2, 36);
                registration.addRecipeTransferHandler(BreadOvenMenu.class, ModMenus.BREAD_OVEN_MENU.get(),
                                BreadOvenCategory.TYPE, 0, 1, 3, 36);
                registration.addRecipeTransferHandler(FermentationBarrelMenu.class,
                                ModMenus.FERMENTATION_BARREL_MENU.get(),
                                FermentationBarrelCategory.TYPE, 0, 3, 4, 36);
                registration.addRecipeTransferHandler(BeverageBarrelMenu.class, ModMenus.BEVERAGE_BARREL_MENU.get(),
                                BeverageBarrelCategory.TYPE, 0, 4, 5, 36);
                registration.addRecipeTransferHandler(CookingPotMenu.class, ModMenus.COOKING_POT_MENU.get(),
                                CookingPotCategory.TYPE, 0, 4, 5, 36);
                registration.addRecipeTransferHandler(LargeGlassJarMenu.class, ModMenus.LARGE_GLASS_JAR_MENU.get(),
                                LargeGlassJarCategory.TYPE, 0, 2, 3, 36);
        }

        @Override
        public void registerGuiHandlers(IGuiHandlerRegistration registration) {
                registration.addRecipeClickArea(FoundryScreen.class, 108, 41, 38, 12, FoundryCategory.TYPE,
                                RecipeTypes.SMELTING);
                registration.addRecipeClickArea(ExtractionTableScreen.class, 102, 18, 10, 28,
                                ExtractionTableCategory.TYPE);
                registration.addRecipeClickArea(FoodProcessingScreen.class, 77, 37, 35, 12,
                                FoodProcessingCategory.TYPE);
                registration.addRecipeClickArea(FermentationBarrelScreen.class, 139, 57, 39, 12,
                                FermentationBarrelCategory.TYPE);
                registration.addRecipeClickArea(BeverageBarrelScreen.class, 14, 65, 192, 10,
                                BeverageBarrelCategory.TYPE);
                registration.addRecipeClickArea(BreadOvenScreen.class, 89, 66, 44, 10, BreadOvenCategory.TYPE,
                                RecipeTypes.SMELTING);
                registration.addRecipeClickArea(CookingPotScreen.class, 14, 65, 192, 10, CookingPotCategory.TYPE);
                registration.addRecipeClickArea(LargeGlassJarScreen.class, 14, 65, 192, 10, LargeGlassJarCategory.TYPE);

                // Evita que la lista de ítems de JEI se superponga al panel lateral de XP
                // acumulada
                IGuiContainerHandler<AbstractContainerScreen<?>> xpPanelExclusion = new IGuiContainerHandler<>() {
                        @Override
                        public List<Rect2i> getGuiExtraAreas(AbstractContainerScreen<?> screen) {
                                int[] pos = ContainerXpClientHandler.getPanelBounds(screen);
                                return List.of(new Rect2i(
                                                pos[0] - 2,
                                                pos[1] - 2,
                                                ContainerXpClientHandler.PANEL_W + 4,
                                                ContainerXpClientHandler.PANEL_H + 4));
                        }
                };
                registration.addGenericGuiContainerHandler(AbstractFurnaceScreen.class, xpPanelExclusion);
                registration.addGenericGuiContainerHandler(HopperScreen.class, xpPanelExclusion);
                registration.addGenericGuiContainerHandler(FoundryScreen.class, xpPanelExclusion);
                registration.addGenericGuiContainerHandler(BreadOvenScreen.class, xpPanelExclusion);
        }
}
