package com.wereworld.block;

import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class WolfsbaneBlock extends FlowerBlock {
    public WolfsbaneBlock(BlockBehaviour.Properties properties) {
        super(ModMobEffects.WOLFSBANE_STEW_EFFECT, 2.0F, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        // Sembrable en cualquier sustrato vegetal (pasto, tierra, podzol, micelio, lodo, musgo, etc.) sin requerir azadón
        return state.is(BlockTags.SUPPORTS_VEGETATION) || state.is(BlockTags.DIRT);
    }

    @Override
    protected boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        return belowState.is(BlockTags.DIRT) || belowState.is(BlockTags.SUPPORTS_VEGETATION) || super.canSurvive(state, level, pos);
    }
}
