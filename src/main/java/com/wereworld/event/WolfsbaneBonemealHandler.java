package com.wereworld.event;

import com.wereworld.WereWorld;
import com.wereworld.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;

/**
 * Permite que el polvo de hueso sobre césped/tierra en zonas verdes haga brotar Wolfsbane.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class WolfsbaneBonemealHandler {

    @SubscribeEvent
    public static void onBonemeal(BonemealEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = event.getState();
        if (!state.is(Blocks.GRASS_BLOCK) && !state.is(BlockTags.DIRT)) {
            return;
        }

        // Verificar que sea una zona verde (evita desiertos/océanos/nether)
        var biome = level.getBiome(pos);
        if (biome.is(Biomes.DESERT) || biome.is(Biomes.BADLANDS) || biome.is(Biomes.ERODED_BADLANDS)) {
            return;
        }

        var rand = level.getRandom();
        BlockState wolfsbane = ModBlocks.WOLFSBANE.get().defaultBlockState();
        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(rand.nextIntBetweenInclusive(-3, 3), 1, rand.nextIntBetweenInclusive(-3, 3));
            BlockPos below = target.below();
            BlockState belowState = level.getBlockState(below);
            if (level.isEmptyBlock(target)
                    && (belowState.is(Blocks.GRASS_BLOCK) || belowState.is(BlockTags.DIRT))
                    && rand.nextFloat() < 0.28F) {
                level.setBlock(target, wolfsbane, 3);
            }
        }
    }
}
