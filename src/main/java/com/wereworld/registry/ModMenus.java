package com.wereworld.registry;

import com.wereworld.WereWorld;
import com.wereworld.menu.FoundryMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, WereWorld.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<FoundryMenu>> FOUNDRY_MENU =
            MENUS.register("foundry_menu", () -> IMenuTypeExtension.create(FoundryMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.ExtractionTableMenu>> EXTRACTION_TABLE_MENU =
            MENUS.register("extraction_table_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.ExtractionTableMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.LycanthropeMenu>> LYCANTHROPE_MENU =
            MENUS.register("lycanthrope_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.LycanthropeMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.FoodProcessingMenu>> FOOD_PROCESSING_MENU =
            MENUS.register("food_processing_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.FoodProcessingMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.FermentationBarrelMenu>> FERMENTATION_BARREL_MENU =
            MENUS.register("fermentation_barrel_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.FermentationBarrelMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.BreadOvenMenu>> BREAD_OVEN_MENU =
            MENUS.register("bread_oven_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.BreadOvenMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.CookingPotMenu>> COOKING_POT_MENU =
            MENUS.register("cooking_pot_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.CookingPotMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.LargeGlassJarMenu>> LARGE_GLASS_JAR_MENU =
            MENUS.register("large_glass_jar_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.LargeGlassJarMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.BeverageBarrelMenu>> BEVERAGE_BARREL_MENU =
            MENUS.register("beverage_barrel_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.BeverageBarrelMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.RpgGearMenu>> RPG_GEAR_MENU =
            MENUS.register("rpg_gear_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.RpgGearMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.RpgSkillTreeMenu>> RPG_SKILL_TREE_MENU =
            MENUS.register("rpg_skill_tree_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.RpgSkillTreeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<com.wereworld.menu.HuntingBagMenu>> HUNTING_BAG_MENU =
            MENUS.register("hunting_bag_menu", () -> IMenuTypeExtension.create(com.wereworld.menu.HuntingBagMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
