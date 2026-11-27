package com.wereworld.item;

import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class DistilledSpiritBottleItem extends Item {
    public DistilledSpiritBottleItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        BlockState state = level.getBlockState(pos);

        boolean isIceOrSnow = state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE) || state.is(Blocks.FROSTED_ICE)
                || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.POWDER_SNOW);

        boolean isColdBiome = level.getBiome(pos).value().getBaseTemperature() <= 0.15F
                || level.getBiome(pos).value().shouldSnow(level, pos);

        if (isIceOrSnow || isColdBiome) {
            if (!level.isClientSide() && player != null) {
                ItemStack stack = context.getItemInHand();
                if (!player.isCreative()) {
                    stack.shrink(1);
                }

                ItemStack antiseptic = new ItemStack(ModItems.ANTISEPTIC_ALCOHOL.get());
                if (stack.isEmpty()) {
                    player.setItemInHand(context.getHand(), antiseptic);
                } else if (!player.getInventory().add(antiseptic)) {
                    net.minecraft.world.Containers.dropItemStack(level, player.getX(), player.getY() + 0.5,
                            player.getZ(), antiseptic);
                }

                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.9F, 1.6F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20,
                            0.3, 0.3, 0.3, 0.05);
                }
                player.sendSystemMessage(Component.translatable("message.wereworld.spirit_condensed"));
            }
            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        BlockPos pos = player.blockPosition();
        boolean isColdBiome = level.getBiome(pos).value().getBaseTemperature() <= 0.15F
                || level.getBiome(pos).value().shouldSnow(level, pos);

        if (isColdBiome) {
            if (!level.isClientSide()) {
                ItemStack stack = player.getItemInHand(hand);
                if (!player.isCreative()) {
                    stack.shrink(1);
                }

                ItemStack antiseptic = new ItemStack(ModItems.ANTISEPTIC_ALCOHOL.get());
                if (stack.isEmpty()) {
                    player.setItemInHand(hand, antiseptic);
                } else if (!player.getInventory().add(antiseptic)) {
                    net.minecraft.world.Containers.dropItemStack(level, player.getX(), player.getY() + 0.5,
                            player.getZ(), antiseptic);
                }

                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.9F, 1.6F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0, player.getZ(), 20,
                            0.3, 0.5, 0.3, 0.05);
                }
                player.sendSystemMessage(Component.translatable("message.wereworld.spirit_condensed"));
            }
            return InteractionResult.SUCCESS;
        }

        return super.use(level, player, hand);
    }
}
