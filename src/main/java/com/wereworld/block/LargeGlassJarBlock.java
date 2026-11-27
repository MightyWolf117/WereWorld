package com.wereworld.block;

import com.wereworld.block.entity.LargeGlassJarBlockEntity;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class LargeGlassJarBlock extends BaseEntityBlock {
    public enum JarStage implements StringRepresentable {
        EMPTY("empty"),
        WATER("water"),
        CULTURE("culture"),
        READY("ready");

        private final String name;
        JarStage(String name) { this.name = name; }
        @Override public String getSerializedName() { return this.name; }
    }

    public static final EnumProperty<JarStage> STAGE = EnumProperty.create("stage", JarStage.class);
    protected static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

    public LargeGlassJarBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, JarStage.EMPTY));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeGlassJarBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? null : createTickerHelper(blockEntityType, ModBlockEntities.LARGE_GLASS_JAR.get(), LargeGlassJarBlockEntity::serverTick);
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
        if (!player.isShiftKeyDown()) {
            if (level.getBlockEntity(pos) instanceof LargeGlassJarBlockEntity jar) {
                if (!level.isClientSide()) {
                    player.openMenu(jar);
                }
                return InteractionResult.SUCCESS;
            }
        }

        JarStage stage = state.getValue(STAGE);

        // 1. Estado Vacío: Llenar con agua (Shift+Clic)
        if (stage == JarStage.EMPTY) {
            if (itemStack.is(Items.WATER_BUCKET)) {
                if (!level.isClientSide()) {
                    if (!player.isCreative()) {
                        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                    }
                    level.setBlock(pos, state.setValue(STAGE, JarStage.WATER), 3);
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            }
            if (itemStack.is(Items.POTION)) {
                PotionContents contents = itemStack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
                if (contents != null && contents.is(Potions.WATER)) {
                    if (!level.isClientSide()) {
                        if (!player.isCreative()) {
                            itemStack.shrink(1);
                            if (itemStack.isEmpty()) {
                                player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
                            } else {
                                player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
                            }
                        }
                        level.setBlock(pos, state.setValue(STAGE, JarStage.WATER), 3);
                        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }

        // 2. Estado Con Agua: Añadir alimento para iniciar cultivo de masa cruda (Shift+Clic)
        if (stage == JarStage.WATER) {
            if (isCultureFood(itemStack)) {
                if (!level.isClientSide()) {
                    if (!player.isCreative()) {
                        itemStack.shrink(1);
                    }
                    level.setBlock(pos, state.setValue(STAGE, JarStage.CULTURE), 3);
                    level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.8F, 1.2F);
                }
                return InteractionResult.SUCCESS;
            }
        }

        // 3. Estado Ready: Extraer Levadura Salvaje (Shift+Clic)
        if (stage == JarStage.READY) {
            if (!level.isClientSide()) {
                if (level.getBlockEntity(pos) instanceof LargeGlassJarBlockEntity jar) {
                    jar.setItem(com.wereworld.menu.LargeGlassJarMenu.SLOT_OUTPUT, ItemStack.EMPTY);
                }
                popResource(level, pos, new ItemStack(ModItems.WILD_YEAST.get(), 1));
                level.setBlock(pos, state.setValue(STAGE, JarStage.EMPTY), 3);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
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
        if (level.getBlockEntity(pos) instanceof LargeGlassJarBlockEntity jar) {
            if (!level.isClientSide()) {
                player.openMenu(jar);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof LargeGlassJarBlockEntity jar) {
            Containers.dropContents(level, pos, jar);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    public static boolean isCultureFood(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item == Items.APPLE || item == Items.SWEET_BERRIES || item == Items.GLOW_BERRIES
                || item == Items.MELON_SLICE || item == Items.WHEAT || item == Items.WHEAT_SEEDS
                || item == Items.PUMPKIN_SEEDS || item == Items.MELON_SEEDS || item == Items.BEETROOT_SEEDS
                || item == Items.CARROT || item == Items.POTATO || item == Items.BEETROOT
                || item == Items.SUGAR || item == Items.BREAD
                || item == ModItems.RICE.get() || item == ModItems.HARVESTED_RICE.get();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }
}
