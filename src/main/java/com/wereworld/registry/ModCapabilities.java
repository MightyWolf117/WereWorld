package com.wereworld.registry;

import com.wereworld.WereWorld;
import com.wereworld.block.FoundryBlock;
import com.wereworld.block.entity.FoundryBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

/**
 * Registra capacidades NeoForge ({@link Capabilities.Item#BLOCK}) para las 8 estaciones de trabajo,
 * incluyendo ambas mitades (LEFT y RIGHT) de la Fundidora apuntando al controlador maestro.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public final class ModCapabilities {

    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Fundidora 2x1: tanto LEFT como RIGHT exponen el WorldlyContainerWrapper maestro
        event.registerBlock(Capabilities.Item.BLOCK, (level, pos, state, be, side) -> {
            BlockPos masterPos = FoundryBlock.getMasterPos(state, pos);
            if (level.getBlockEntity(masterPos) instanceof FoundryBlockEntity foundry) {
                return new WorldlyContainerWrapper(foundry, side);
            }
            return null;
        }, ModBlocks.FOUNDRY.get());

        registerWorldly(event, ModBlockEntities.BREAD_OVEN.get());
        registerWorldly(event, ModBlockEntities.EXTRACTION_TABLE.get());
        registerWorldly(event, ModBlockEntities.FOOD_PROCESSING_TABLE.get());
        registerWorldly(event, ModBlockEntities.FERMENTATION_BARREL.get());
        registerWorldly(event, ModBlockEntities.BEVERAGE_BARREL.get());
        registerWorldly(event, ModBlockEntities.COOKING_POT.get());
        registerWorldly(event, ModBlockEntities.LARGE_GLASS_JAR.get());
    }

    private static <T extends BlockEntity & WorldlyContainer> void registerWorldly(
            RegisterCapabilitiesEvent event,
            BlockEntityType<T> type
    ) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, type, WorldlyContainerWrapper::new);
    }
}
