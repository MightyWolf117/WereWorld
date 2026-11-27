package com.wereworld.registry;

import com.wereworld.WereWorld;
import com.wereworld.block.entity.FoundryBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WereWorld.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoundryBlockEntity>> FOUNDRY =
            BLOCK_ENTITIES.register("foundry", () ->
                    new BlockEntityType<>(FoundryBlockEntity::new, ModBlocks.FOUNDRY.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.wereworld.block.entity.ExtractionTableBlockEntity>> EXTRACTION_TABLE =
            BLOCK_ENTITIES.register("extraction_table", () ->
                    new BlockEntityType<>(com.wereworld.block.entity.ExtractionTableBlockEntity::new, ModBlocks.EXTRACTION_TABLE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.wereworld.block.entity.FoodProcessingTableBlockEntity>> FOOD_PROCESSING_TABLE =
            BLOCK_ENTITIES.register("food_processing_table", () ->
                    new BlockEntityType<>(com.wereworld.block.entity.FoodProcessingTableBlockEntity::new, ModBlocks.FOOD_PROCESSING_TABLE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.wereworld.block.entity.LargeGlassJarBlockEntity>> LARGE_GLASS_JAR =
            BLOCK_ENTITIES.register("large_glass_jar", () ->
                    new BlockEntityType<>(com.wereworld.block.entity.LargeGlassJarBlockEntity::new, ModBlocks.LARGE_GLASS_JAR.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.wereworld.block.entity.FermentationBarrelBlockEntity>> FERMENTATION_BARREL =
            BLOCK_ENTITIES.register("fermentation_barrel", () ->
                    new BlockEntityType<>(com.wereworld.block.entity.FermentationBarrelBlockEntity::new, ModBlocks.FERMENTATION_BARREL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.wereworld.block.entity.BreadOvenBlockEntity>> BREAD_OVEN =
            BLOCK_ENTITIES.register("bread_oven", () ->
                    new BlockEntityType<>(com.wereworld.block.entity.BreadOvenBlockEntity::new, ModBlocks.BREAD_OVEN.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.wereworld.block.entity.CookingPotBlockEntity>> COOKING_POT =
            BLOCK_ENTITIES.register("cooking_pot", () ->
                    new BlockEntityType<>(com.wereworld.block.entity.CookingPotBlockEntity::new, ModBlocks.COOKING_POT.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.wereworld.block.entity.BeverageBarrelBlockEntity>> BEVERAGE_BARREL =
            BLOCK_ENTITIES.register("beverage_barrel", () ->
                    new BlockEntityType<>(com.wereworld.block.entity.BeverageBarrelBlockEntity::new, ModBlocks.BEVERAGE_BARREL.get()));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
