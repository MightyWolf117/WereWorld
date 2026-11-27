package com.wereworld.item;

import com.wereworld.block.RiceCropBlock;
import com.wereworld.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;

public class RiceSeedsItem extends BlockItem {
    public RiceSeedsItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockPos placePos = clickedPos.above();

        // 1. Siembra apuntando directamente al bloque de lodo sumergido
        if (level.getBlockState(clickedPos).is(Blocks.MUD)) {
            FluidState fluid = level.getFluidState(placePos);
            if (fluid.is(FluidTags.WATER) && fluid.isSource() && level.getBlockState(placePos).is(Blocks.WATER)) {
                if (!level.isClientSide()) {
                    level.setBlock(placePos, ModBlocks.RICE_CROP.get().defaultBlockState()
                            .setValue(RiceCropBlock.AGE, 0)
                            .setValue(RiceCropBlock.WATERLOGGED, true), 3);
                    level.playSound(null, placePos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
                    if (!context.getPlayer().isCreative()) {
                        context.getItemInHand().shrink(1);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        // 2. Siembra apuntando a la superficie del agua que cubre un bloque de lodo
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        BlockPos waterPos = hitResult.getBlockPos();
        FluidState fluid = level.getFluidState(waterPos);

        if (fluid.is(FluidTags.WATER) && fluid.isSource() && level.getBlockState(waterPos.below()).is(Blocks.MUD)) {
            if (level.getBlockState(waterPos).is(Blocks.WATER)) {
                if (!level.isClientSide()) {
                    level.setBlock(waterPos, ModBlocks.RICE_CROP.get().defaultBlockState()
                            .setValue(RiceCropBlock.AGE, 0)
                            .setValue(RiceCropBlock.WATERLOGGED, true), 3);
                    level.playSound(null, waterPos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
                    ItemStack held = player.getItemInHand(hand);
                    if (!player.isCreative()) {
                        held.shrink(1);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
