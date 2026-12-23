package com.wereworld.registry;

import java.util.function.Function;
import java.util.function.UnaryOperator;

import com.wereworld.WereWorld;
import com.wereworld.block.FoundryBlock;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WeightedPressurePlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(WereWorld.MODID);

    // ==========================================
    // CARBÓN VEGETAL
    // ==========================================
    public static final DeferredBlock<Block> CHARCOAL_BLOCK = BLOCKS.registerBlock("charcoal_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_BLACK)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.STONE));

    // ==========================================
    // BLOQUE DE SLIME SINTÉTICO (4 BOLAS DE SLIME)
    // ==========================================
    public static final DeferredBlock<net.minecraft.world.level.block.SlimeBlock> SYNTHETIC_SLIME_BLOCK = registerBlockWithItem("synthetic_slime_block",
            net.minecraft.world.level.block.SlimeBlock::new,
            props -> props
                    .mapColor(MapColor.GRASS)
                    .friction(0.8F)
                    .sound(SoundType.SLIME_BLOCK)
                    .noOcclusion());

    // ==========================================
    // BLOQUE DE ALMACENAMIENTO DE CAÑA DE AZÚCAR
    // ==========================================
    public static final DeferredBlock<Block> SUGAR_CANE_BLOCK = registerBlockWithItem("sugar_cane_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.PLANT)
                    .strength(0.5F)
                    .sound(SoundType.BAMBOO)
                    .ignitedByLava());

    static {
        ModItems.ITEMS.registerItem("charcoal_block", props -> new BlockItem(
                CHARCOAL_BLOCK.get(),
                props.useBlockDescriptionPrefix().cookingFuel(
                        net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders.COOKING_TIME_COAL_BLOCK)));
    }

    // ==========================================
    // FAMILIA DE LA PLATA (SILVER)
    // ==========================================
    public static final DeferredBlock<Block> SILVER_ORE = registerBlockWithItem("silver_ore",
            Block::new,
            props -> props
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.STONE));

    public static final DeferredBlock<Block> DEEPSLATE_SILVER_ORE = registerBlockWithItem("deepslate_silver_ore",
            Block::new,
            props -> props
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(4.5F, 3.0F)
                    .sound(SoundType.DEEPSLATE));

    public static final DeferredBlock<Block> RAW_SILVER_BLOCK = registerBlockWithItem("raw_silver_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.RAW_IRON)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.STONE));

    public static final DeferredBlock<Block> SILVER_BLOCK = registerBlockWithItem("silver_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL));

    // ==========================================
    // FAMILIA DEL PLOMO (LEAD)
    // ==========================================
    public static final DeferredBlock<Block> LEAD_ORE = registerBlockWithItem("lead_ore",
            Block::new,
            props -> props
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.STONE));

    public static final DeferredBlock<Block> DEEPSLATE_LEAD_ORE = registerBlockWithItem("deepslate_lead_ore",
            Block::new,
            props -> props
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(4.5F, 3.0F)
                    .sound(SoundType.DEEPSLATE));

    public static final DeferredBlock<Block> RAW_LEAD_BLOCK = registerBlockWithItem("raw_lead_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.STONE));

    public static final DeferredBlock<Block> LEAD_BLOCK = registerBlockWithItem("lead_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL));

    // ==========================================
    // FAMILIA DEL AZUFRE (SULFUR)
    // ==========================================
    public static final DeferredBlock<Block> SULFUR_ORE = registerBlockWithItem("sulfur_ore",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_YELLOW)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.STONE));

    public static final DeferredBlock<Block> SULFUR_BLOCK = registerBlockWithItem("sulfur_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_YELLOW)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.STONE));

    // ==========================================
    // FAMILIA DEL ACERO (STEEL) - Anti-Explosión
    // ==========================================
    public static final DeferredBlock<Block> STEEL_BLOCK = registerBlockWithItem("steel_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredBlock<IronBarsBlock> STEEL_BARS = registerBlockWithItem("steel_bars",
            IronBarsBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion());

    public static final DeferredBlock<DoorBlock> STEEL_DOOR = registerDoorBlock("steel_door",
            props -> new DoorBlock(BlockSetType.IRON, props),
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion());

    public static final DeferredBlock<TrapDoorBlock> STEEL_TRAPDOOR = registerBlockWithItem("steel_trapdoor",
            props -> new TrapDoorBlock(BlockSetType.IRON, props),
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion());

    public static final DeferredBlock<WeightedPressurePlateBlock> STEEL_PRESSURE_PLATE = registerBlockWithItem("steel_pressure_plate",
            props -> new WeightedPressurePlateBlock(150, BlockSetType.IRON, props),
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .noCollision()
                    .strength(5.0F, 1200.0F)
                    .sound(SoundType.METAL));

    public static final DeferredBlock<LanternBlock> STEEL_LANTERN = registerBlockWithItem("steel_lantern",
            LanternBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F, 1200.0F)
                    .sound(SoundType.LANTERN)
                    .lightLevel(state -> 15)
                    .noOcclusion());

    // ==========================================
    // FAMILIA DE LA GALENA (PRECURSOR DE WOLFITA)
    // ==========================================
    public static final DeferredBlock<Block> GALENA_BLOCK = registerBlockWithItem("galena_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_GRAY)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 8.0F)
                    .sound(SoundType.METAL));

    // ==========================================
    // FAMILIA DE LA WOLFITA (METAL MÍTICO)
    // ==========================================
    public static final DeferredBlock<Block> WOLFITE_BLOCK = registerBlockWithItem("wolfite_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_RED)
                    .requiresCorrectToolForDrops()
                    .strength(6.0F, 1200.0F)
                    .sound(SoundType.NETHERITE_BLOCK));

    public static final DeferredBlock<Block> TRUE_WOLFITE_BLOCK = registerBlockWithItem("true_wolfite_block",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(12.0F, 3600000.0F)
                    .lightLevel(state -> 7)
                    .sound(SoundType.NETHERITE_BLOCK));

    // ==========================================
    // ESTACIONES DE TRABAJO (WORKSTATIONS)
    // ==========================================
    public static final DeferredBlock<FoundryBlock> FOUNDRY = registerBlockWithItem("foundry",
            FoundryBlock::new,
            props -> props
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 8.0F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(FoundryBlock.LIT) ? 13 : 0));

    public static final DeferredBlock<com.wereworld.block.ExtractionTableBlock> EXTRACTION_TABLE = registerBlockWithItem("extraction_table",
            com.wereworld.block.ExtractionTableBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion());

    public static final DeferredBlock<com.wereworld.block.FoodProcessingTableBlock> FOOD_PROCESSING_TABLE = registerBlockWithItem("food_processing_table",
            com.wereworld.block.FoodProcessingTableBlock::new,
            props -> props
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 8.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion());

    public static final DeferredBlock<com.wereworld.block.RiceCropBlock> RICE_CROP = BLOCKS.registerBlock("rice_crop",
            com.wereworld.block.RiceCropBlock::new,
            props -> props
                    .mapColor(MapColor.WATER)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP));

    public static final DeferredBlock<com.wereworld.block.WolfsbaneBlock> WOLFSBANE = BLOCKS.registerBlock("wolfsbane",
            com.wereworld.block.WolfsbaneBlock::new,
            props -> props
                    .mapColor(MapColor.PLANT)
                    .noCollision()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ));

    public static final DeferredBlock<com.wereworld.block.LargeGlassJarBlock> LARGE_GLASS_JAR = BLOCKS.registerBlock("large_glass_jar",
            com.wereworld.block.LargeGlassJarBlock::new,
            props -> props
                    .mapColor(MapColor.NONE)
                    .noOcclusion()
                    .strength(0.3F, 0.3F)
                    .sound(SoundType.GLASS));

    public static final DeferredBlock<com.wereworld.block.FermentationBarrelBlock> FERMENTATION_BARREL = registerBlockWithItem("fermentation_barrel",
            com.wereworld.block.FermentationBarrelBlock::new,
            props -> props
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion());

    public static final DeferredBlock<com.wereworld.block.BreadOvenBlock> BREAD_OVEN = registerBlockWithItem("bread_oven",
            com.wereworld.block.BreadOvenBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_RED)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F, 4.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(com.wereworld.block.BreadOvenBlock.LIT) ? 13 : 0));

    public static final DeferredBlock<com.wereworld.block.CookingPotBlock> COOKING_POT = registerBlockWithItem("cooking_pot",
            com.wereworld.block.CookingPotBlock::new,
            props -> props
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 3.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion());

    public static final DeferredBlock<com.wereworld.block.BeverageBarrelBlock> BEVERAGE_BARREL = registerBlockWithItem("beverage_barrel",
            com.wereworld.block.BeverageBarrelBlock::new,
            props -> props
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion());

    // ==========================================
    // FAMILIA DE MADERA: PINO OSCURO (DARK PINE)
    // ==========================================
    public static final DeferredBlock<Block> DARK_PINE_PLANKS = registerBlockWithItem("dark_pine_planks",
            Block::new,
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> DARK_PINE_LOG = registerBlockWithItem("dark_pine_log",
            net.minecraft.world.level.block.RotatedPillarBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> STRIPPED_DARK_PINE_LOG = registerBlockWithItem("stripped_dark_pine_log",
            net.minecraft.world.level.block.RotatedPillarBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> DARK_PINE_WOOD = registerBlockWithItem("dark_pine_wood",
            net.minecraft.world.level.block.RotatedPillarBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> STRIPPED_DARK_PINE_WOOD = registerBlockWithItem("stripped_dark_pine_wood",
            net.minecraft.world.level.block.RotatedPillarBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.LeavesBlock> DARK_PINE_LEAVES = registerCompostableBlockWithItem("dark_pine_leaves",
            props -> new net.minecraft.world.level.block.LeavesBlock(net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer.noAmbientSound(), props),
            props -> props
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noOcclusion(),
            ContextIntProviders.COMPOSTABLE_LOW);

    public static final DeferredBlock<net.minecraft.world.level.block.SaplingBlock> DARK_PINE_SAPLING = registerCompostableBlockWithItem("dark_pine_sapling",
            props -> new net.minecraft.world.level.block.SaplingBlock(net.minecraft.world.level.block.grower.TreeGrower.SPRUCE, props),
            props -> props
                    .mapColor(MapColor.PLANT)
                    .noCollision()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.GRASS),
            ContextIntProviders.COMPOSTABLE_LOW);

    public static final DeferredBlock<net.minecraft.world.level.block.StairBlock> DARK_PINE_STAIRS = registerBlockWithItem("dark_pine_stairs",
            props -> new net.minecraft.world.level.block.StairBlock(DARK_PINE_PLANKS.get().defaultBlockState(), props),
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> DARK_PINE_SLAB = registerBlockWithItem("dark_pine_slab",
            net.minecraft.world.level.block.SlabBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.FenceBlock> DARK_PINE_FENCE = registerBlockWithItem("dark_pine_fence",
            net.minecraft.world.level.block.FenceBlock::new,
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.FenceGateBlock> DARK_PINE_FENCE_GATE = registerBlockWithItem("dark_pine_fence_gate",
            props -> new net.minecraft.world.level.block.FenceGateBlock(ModWoodTypes.DARK_PINE, props),
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<DoorBlock> DARK_PINE_DOOR = registerDoorBlock("dark_pine_door",
            props -> new DoorBlock(ModWoodTypes.DARK_PINE_SET_TYPE, props),
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion());

    public static final DeferredBlock<TrapDoorBlock> DARK_PINE_TRAPDOOR = registerBlockWithItem("dark_pine_trapdoor",
            props -> new TrapDoorBlock(ModWoodTypes.DARK_PINE_SET_TYPE, props),
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion());

    public static final DeferredBlock<net.minecraft.world.level.block.PressurePlateBlock> DARK_PINE_PRESSURE_PLATE = registerBlockWithItem("dark_pine_pressure_plate",
            props -> new net.minecraft.world.level.block.PressurePlateBlock(ModWoodTypes.DARK_PINE_SET_TYPE, props),
            props -> props
                    .mapColor(MapColor.COLOR_BROWN)
                    .noCollision()
                    .strength(0.5F)
                    .sound(SoundType.WOOD));

    public static final DeferredBlock<net.minecraft.world.level.block.ButtonBlock> DARK_PINE_BUTTON = registerBlockWithItem("dark_pine_button",
            props -> new net.minecraft.world.level.block.ButtonBlock(ModWoodTypes.DARK_PINE_SET_TYPE, 30, props),
            props -> props
                    .noCollision()
                    .strength(0.5F)
                    .sound(SoundType.WOOD));

    private static <T extends Block> DeferredBlock<T> registerBlockWithItem(
            String name,
            Function<BlockBehaviour.Properties, T> blockFactory,
            UnaryOperator<BlockBehaviour.Properties> propertiesModifier) {
        DeferredBlock<T> block = BLOCKS.registerBlock(name, blockFactory, propertiesModifier);
        ModItems.ITEMS.registerItem(name, props -> new BlockItem(block.get(), props.useBlockDescriptionPrefix()));
        return block;
    }

    private static <T extends Block> DeferredBlock<T> registerCompostableBlockWithItem(
            String name,
            Function<BlockBehaviour.Properties, T> blockFactory,
            UnaryOperator<BlockBehaviour.Properties> propertiesModifier,
            ResourceKey<ContextIntProvider> compostLevel) {
        DeferredBlock<T> block = BLOCKS.registerBlock(name, blockFactory, propertiesModifier);
        ModItems.ITEMS.registerItem(name, props -> new BlockItem(block.get(), props.useBlockDescriptionPrefix().compostable(compostLevel)));
        return block;
    }

    private static DeferredBlock<DoorBlock> registerDoorBlock(
            String name,
            Function<BlockBehaviour.Properties, DoorBlock> blockFactory,
            UnaryOperator<BlockBehaviour.Properties> propertiesModifier) {
        DeferredBlock<DoorBlock> block = BLOCKS.registerBlock(name, blockFactory, propertiesModifier);
        ModItems.ITEMS.registerItem(name, props -> new DoubleHighBlockItem(block.get(), props.useBlockDescriptionPrefix()));
        return block;
    }

    public static final DeferredBlock<Block> ENCHANTED_SILVER_BLOCK = registerBlockWithItem("enchanted_silver_block",
            Block::new, props -> props.strength(5.0F, 6.0F).requiresCorrectToolForDrops().lightLevel(s -> 7));

    public static final java.util.Map<String, DeferredBlock<Block>> ENCHANTED_MINERAL_BLOCKS = new java.util.LinkedHashMap<>();

    static {
        String[] extraBlockIds = {
                "iron", "gold", "copper", "steel", "diamond", "emerald",
                "wolfite", "true_wolfite", "lead", "netherite", "golden_magic_infusion"
        };
        for (String id : extraBlockIds) {
            ENCHANTED_MINERAL_BLOCKS.put(id, registerBlockWithItem("enchanted_" + id + "_block",
                    Block::new, props -> props.strength(5.0F, 6.0F).requiresCorrectToolForDrops().lightLevel(s -> 7)));
        }
    }

    public static final DeferredBlock<com.wereworld.block.LodgedGreatswordBlock> LODGED_GREATSWORD = BLOCKS.registerBlock("lodged_greatsword",
            com.wereworld.block.LodgedGreatswordBlock::new,
            props -> props.strength(-1.0F, 3600000.0F).noOcclusion());

    public static final DeferredBlock<com.wereworld.block.LodgedCursedAxeBlock> LODGED_CURSED_AXE = BLOCKS.registerBlock("lodged_cursed_axe",
            com.wereworld.block.LodgedCursedAxeBlock::new,
            props -> props.strength(-1.0F, 3600000.0F).noOcclusion());

    public static final DeferredBlock<com.wereworld.block.LunarPortalBlock> LUNAR_PORTAL = BLOCKS.registerBlock("lunar_portal",
            com.wereworld.block.LunarPortalBlock::new,
            props -> props.strength(-1.0F, 3600000.0F).noCollision().noOcclusion().lightLevel(s -> 13));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
