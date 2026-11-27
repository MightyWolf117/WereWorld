package com.wereworld.block;

import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class RiceCropBlock extends CropBlock implements SimpleWaterloggedBlock {
    public static final int MAX_AGE = 5;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_5;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape[] SHAPES = new VoxelShape[] {
        Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 14.0),
        Block.box(2.0, 0.0, 2.0, 14.0, 7.0, 14.0),
        Block.box(1.0, 0.0, 1.0, 15.0, 11.0, 15.0),
        Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    };

    public RiceCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(WATERLOGGED, true));
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[this.getAge(state)];
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        // Solo puede crecer sobre bloques de Lodo (Mud)
        return state.is(Blocks.MUD);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        FluidState fluidState = level.getFluidState(pos);

        // Requiere bloque de Lodo debajo y agua fuente en la posición del cultivo
        return belowState.is(Blocks.MUD) && fluidState.is(FluidTags.WATER) && fluidState.isSource();
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        BlockState belowState = context.getLevel().getBlockState(context.getClickedPos().below());

        if (fluidState.is(FluidTags.WATER) && fluidState.isSource() && belowState.is(Blocks.MUD)) {
            return this.defaultBlockState().setValue(AGE, 0).setValue(WATERLOGGED, true);
        }
        return null;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess ticks,
            BlockPos pos,
            Direction directionToNeighbour,
            BlockPos neighbourPos,
            BlockState neighbourState,
            RandomSource random
    ) {
        if (!state.canSurvive(level, pos)) {
            // Si el lodo o agua es retirado, revierte a agua fuente
            return Blocks.WATER.defaultBlockState();
        }
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack itemStack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (this.isMaxAge(state)) {
            if (itemStack.is(ItemTags.HOES)) {
                // Cosecha manual asistida por azada: Desgrana directamente a arroz limpio y gasta 1 uso
                if (!level.isClientSide()) {
                    net.minecraft.world.entity.EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND;
                    itemStack.hurtAndBreak(1, player, slot);
                    popResource(level, pos, new ItemStack(ModItems.RICE.get(), 1));
                    popResource(level, pos, new ItemStack(ModItems.RICE_SEEDS.get(), 1 + level.getRandom().nextInt(2)));
                    level.setBlock(pos, state.setValue(AGE, 0), 2);
                    level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            } else {
                // Cosecha manual estándar con la mano u otro objeto: Otorga arroz cosechado en planta
                if (!level.isClientSide()) {
                    popResource(level, pos, new ItemStack(ModItems.HARVESTED_RICE.get(), 1 + level.getRandom().nextInt(2)));
                    popResource(level, pos, new ItemStack(ModItems.RICE_SEEDS.get(), 1 + level.getRandom().nextInt(2)));
                    level.setBlock(pos, state.setValue(AGE, 0), 2);
                    level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (this.isMaxAge(state)) {
            if (!level.isClientSide()) {
                popResource(level, pos, new ItemStack(ModItems.HARVESTED_RICE.get(), 1 + level.getRandom().nextInt(2)));
                popResource(level, pos, new ItemStack(ModItems.RICE_SEEDS.get(), 1 + level.getRandom().nextInt(2)));
                level.setBlock(pos, state.setValue(AGE, 0), 2);
                level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.RICE_SEEDS.get();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, WATERLOGGED);
    }
}
