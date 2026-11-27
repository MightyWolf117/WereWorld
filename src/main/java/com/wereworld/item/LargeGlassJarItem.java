package com.wereworld.item;

import com.wereworld.block.LargeGlassJarBlock;
import com.wereworld.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class LargeGlassJarItem extends BlockItem {
    public LargeGlassJarItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hitResult.getBlockPos();
            FluidState fluidState = level.getFluidState(pos);

            // Al interactuar con agua fuente, se llena con agua y se puede colocar
            if (fluidState.is(FluidTags.WATER) && fluidState.isSource()) {
                BlockPos targetPos = pos.above();
                if (level.getBlockState(targetPos).canBeReplaced()) {
                    if (!level.isClientSide()) {
                        level.setBlock(targetPos, ModBlocks.LARGE_GLASS_JAR.get().defaultBlockState()
                                .setValue(LargeGlassJarBlock.STAGE, LargeGlassJarBlock.JarStage.WATER), 3);
                        level.playSound(null, targetPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                        if (!player.isCreative()) {
                            itemstack.shrink(1);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.use(level, player, hand);
    }
}
