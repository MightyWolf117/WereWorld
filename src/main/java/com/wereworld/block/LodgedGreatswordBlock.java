package com.wereworld.block;

import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Espada Larga clavada en el suelo/pared tras ser lanzada:
 * - Actúa como bloque sólido sobre el cual los jugadores pueden pararse.
 * - Solo un jugador en forma licántropa puede recogerla por el mango.
 */
public class LodgedGreatswordBlock extends Block {

    public static final BooleanProperty INFERNAL = BooleanProperty.create("infernal");
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);

    public LodgedGreatswordBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(INFERNAL, false)
                .setValue(FACING, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INFERNAL, FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!LycanthropyManager.isLycanthrope(player) || !LycanthropyManager.isTransformed(player)) {
            player.sendSystemMessage(Component.translatable("message.wereworld.greatsword_werewolf_only"));
            return InteractionResult.FAIL;
        }
        ItemStack blade = new ItemStack(state.getValue(INFERNAL)
                ? ModItems.INFERNAL_PREDATOR_BLADE.get()
                : ModItems.LUPINE_GREATSWORD.get());
        if (!player.getInventory().add(blade)) {
            if (level instanceof net.minecraft.server.level.ServerLevel sl) {
                player.spawnAtLocation(sl, blade);
            }
        }
        level.removeBlock(pos, false);
        return InteractionResult.CONSUME;
    }
}
