package com.wereworld.block;

import javax.annotation.Nullable;

import com.wereworld.block.entity.FoundryBlockEntity;
import com.wereworld.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

public class FoundryBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<FoundryPart> PART = EnumProperty.create("part", FoundryPart.class);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public FoundryBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, FoundryPart.LEFT)
                .setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, LIT);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos pos = context.getClickedPos();
        BlockPos rightPos = pos.relative(facing.getClockWise());
        Level level = context.getLevel();

        if (rightPos.getY() < level.getMaxY() && level.getBlockState(rightPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(rightPos)) {
            return this.defaultBlockState().setValue(FACING, facing).setValue(PART, FoundryPart.LEFT).setValue(LIT, false);
        }
        return null;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (state.getValue(PART) == FoundryPart.LEFT) {
            return new FoundryBlockEntity(pos, state);
        }
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || state.getValue(PART) != FoundryPart.LEFT) {
            return null;
        }
        return type == ModBlockEntities.FOUNDRY.get()
                ? (lvl, pos, st, be) -> FoundryBlockEntity.serverTick(lvl, pos, st, (FoundryBlockEntity) be)
                : null;
    }

    public static BlockPos getMasterPos(BlockState state, BlockPos pos) {
        FoundryPart part = state.getValue(PART);
        if (part == FoundryPart.LEFT) {
            return pos;
        }
        return pos.relative(state.getValue(FACING).getCounterClockWise());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockPos masterPos = getMasterPos(state, pos);

            BlockEntity be = level.getBlockEntity(masterPos);
            if (be instanceof FoundryBlockEntity foundry) {
                player.openMenu(foundry, masterPos);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && state.getValue(PART) == FoundryPart.LEFT) {
            Direction facing = state.getValue(FACING);
            BlockPos rightPos = pos.relative(facing.getClockWise());
            level.setBlock(rightPos, state.setValue(PART, FoundryPart.RIGHT), 3);

            // Manejo inicial de agua al ser colocado
            handleWaterInteraction(level, pos);
            handleWaterInteraction(level, rightPos);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        FoundryPart part = state.getValue(PART);
        Direction facing = state.getValue(FACING);
        Direction otherDir = (part == FoundryPart.LEFT) ? facing.getClockWise() : facing.getCounterClockWise();

        // Si la otra mitad del bloque se rompe o es destruida, remover esta mitad para evitar mitades huérfanas
        if (direction == otherDir) {
            if (!neighborState.is(this) || neighborState.getValue(PART) == part || neighborState.getValue(FACING) != facing) {
                return Blocks.AIR.defaultBlockState();
            }
        }

        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean isMoving) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, isMoving);
        if (!level.isClientSide()) {
            handleWaterInteraction(level, pos);
        }
    }

    public static void handleWaterInteraction(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos adjPos = pos.relative(dir);
            FluidState fs = level.getFluidState(adjPos);
            if (fs.is(FluidTags.WATER)) {
                if (!fs.isSource()) {
                    // 1. Evaporación de corrientes de agua que tocan la fundidora (estilo Nether)
                    level.setBlock(adjPos, Blocks.AIR.defaultBlockState(), 3);
                    level.playSound(null, adjPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
                    if (level instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.LARGE_SMOKE, adjPos.getX() + 0.5, adjPos.getY() + 0.5, adjPos.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.05);
                    }
                } else {
                    // 2. Si un bloque fuente de agua la cubre por alguna cara, generar columna de burbujas (estilo Magma)
                    if (dir == Direction.UP || level.getBlockState(adjPos.above()).is(Blocks.WATER)) {
                        BubbleColumnBlock.updateColumn(Blocks.MAGMA_BLOCK, level, adjPos, level.getBlockState(adjPos));
                    }
                }
            }
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            FoundryPart part = state.getValue(PART);
            Direction facing = state.getValue(FACING);
            BlockPos otherPos = (part == FoundryPart.LEFT)
                    ? pos.relative(facing.getClockWise())
                    : pos.relative(facing.getCounterClockWise());
            BlockState otherState = level.getBlockState(otherPos);

            // Soltar inventario una sola vez si se destruye la parte maestra
            BlockPos masterPos = (part == FoundryPart.LEFT) ? pos : otherPos;
            BlockEntity be = level.getBlockEntity(masterPos);
            if (be instanceof FoundryBlockEntity foundry && !player.isCreative()) {
                Containers.dropContents(level, masterPos, foundry);
                if (level instanceof ServerLevel serverLevel) {
                    foundry.dropStoredExperience(serverLevel, masterPos);
                }
                foundry.clearContent();
            }

            if (otherState.is(this) && otherState.getValue(PART) != part) {
                if (player.isCreative()) {
                    level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), 35);
                    level.levelEvent(player, 2001, otherPos, Block.getId(otherState));
                } else if (part == FoundryPart.RIGHT) {
                    level.destroyBlock(otherPos, true, player);
                } else {
                    level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), 35);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        FoundryPart part = state.getValue(PART);
        Direction facing = state.getValue(FACING);

        // 1. Columnas de burbujas en fuentes de agua que toquen cualquier cara
        for (Direction dir : Direction.values()) {
            BlockPos adjPos = pos.relative(dir);
            FluidState fs = level.getFluidState(adjPos);
            if (fs.is(FluidTags.WATER) && fs.isSource()) {
                double bx = adjPos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
                double by = adjPos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
                double bz = adjPos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
                level.addParticle(ParticleTypes.BUBBLE_POP, bx, by, bz, 0.0, 0.04, 0.0);
                if (random.nextDouble() < 0.25) {
                    level.addParticle(ParticleTypes.CURRENT_DOWN, bx, by, bz, 0.0, -0.05, 0.0);
                }
                if (random.nextDouble() < 0.05) {
                    level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.BLOCKS, 0.5F, 1.0F, false);
                }
            }
        }

        // 2. Humo y fuego de combustión
        if (part == FoundryPart.LEFT) {
            // Humo constante de la chimenea superior
            double topX = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            double topY = pos.getY() + 1.05;
            double topZ = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            level.addParticle(ParticleTypes.SMOKE, topX, topY, topZ, 0.0, 0.04, 0.0);

            // Cuando tiene combustible (LIT=true), la boca se enciende
            if (state.getValue(LIT)) {
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, topX, topY, topZ, 0.0, 0.08, 0.0);

                double mouthX = pos.getX() + 0.5;
                double mouthY = pos.getY() + 0.35;
                double mouthZ = pos.getZ() + 0.5;
                double offset = 0.52;
                double spread = (random.nextDouble() - 0.5) * 0.25;

                switch (facing) {
                    case NORTH -> {
                        level.addParticle(ParticleTypes.SMOKE, mouthX + spread, mouthY, mouthZ - offset, 0.0, 0.01, -0.01);
                        level.addParticle(ParticleTypes.FLAME, mouthX + spread, mouthY, mouthZ - offset, 0.0, 0.01, -0.01);
                    }
                    case SOUTH -> {
                        level.addParticle(ParticleTypes.SMOKE, mouthX + spread, mouthY, mouthZ + offset, 0.0, 0.01, 0.01);
                        level.addParticle(ParticleTypes.FLAME, mouthX + spread, mouthY, mouthZ + offset, 0.0, 0.01, 0.01);
                    }
                    case WEST -> {
                        level.addParticle(ParticleTypes.SMOKE, mouthX - offset, mouthY, mouthZ + spread, -0.01, 0.01, 0.0);
                        level.addParticle(ParticleTypes.FLAME, mouthX - offset, mouthY, mouthZ + spread, -0.01, 0.01, 0.0);
                    }
                    case EAST -> {
                        level.addParticle(ParticleTypes.SMOKE, mouthX + offset, mouthY, mouthZ + spread, 0.01, 0.01, 0.0);
                        level.addParticle(ParticleTypes.FLAME, mouthX + offset, mouthY, mouthZ + spread, 0.01, 0.01, 0.0);
                    }
                    default -> {}
                }

                if (random.nextDouble() < 0.1) {
                    level.playLocalSound(
                            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS,
                            1.0F, 1.0F, false
                    );
                }
            }
        } else {
            // Parte DERECHA (Tanque de fluido / válvulas)
            if (random.nextDouble() < 0.25) {
                double topX = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
                double topY = pos.getY() + 1.02;
                double topZ = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
                level.addParticle(ParticleTypes.SMOKE, topX, topY, topZ, 0.0, 0.02, 0.0);
            }
        }
    }
}
