package com.wereworld.block;

import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class WolfsbaneBlock extends FlowerBlock implements BonemealableBlock {
    public WolfsbaneBlock(BlockBehaviour.Properties properties) {
        super(ModMobEffects.WOLFSBANE_STEW_EFFECT, 2.0F, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        // Sembrable en cualquier sustrato vegetal (pasto, tierra, podzol, micelio, lodo, musgo, etc.) sin requerir azadón
        return state.is(BlockTags.SUPPORTS_VEGETATION) || state.is(BlockTags.DIRT);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        return belowState.is(BlockTags.DIRT) || belowState.is(BlockTags.SUPPORTS_VEGETATION) || super.canSurvive(state, level, pos);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        for (int i = 0; i < 6; i++) {
            BlockPos target = pos.offset(
                    random.nextIntBetweenInclusive(-2, 2),
                    random.nextIntBetweenInclusive(-1, 1),
                    random.nextIntBetweenInclusive(-2, 2));
            if (level.isEmptyBlock(target) && this.canSurvive(state, level, target)) {
                level.setBlock(target, ModBlocks.WOLFSBANE.get().defaultBlockState(), 3);
            }
        }
    }
}
