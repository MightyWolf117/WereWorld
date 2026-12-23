package com.wereworld.block.entity;

import com.wereworld.menu.FoodProcessingMenu;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class FoodProcessingTableBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int TOTAL_SLOTS = 2;

    private static final int[] SLOTS_IN = {SLOT_INPUT};
    private static final int[] SLOTS_OUT = {SLOT_OUTPUT};

    public static final int PROCESS_TIME = 30; // 1.5 segundos de procesado

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private int progress = 0;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> FoodProcessingTableBlockEntity.this.progress;
                case 1 -> PROCESS_TIME;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                FoodProcessingTableBlockEntity.this.progress = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public FoodProcessingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOOD_PROCESSING_TABLE.get(), pos, state);
    }

    private static @Nullable ItemStack getProcessingResult(ItemStack input) {
        if (input.isEmpty()) {
            return null;
        }
        var fdRicePanicle = net.minecraft.tags.TagKey.create(
                net.minecraft.core.registries.Registries.ITEM,
                net.minecraft.resources.Identifier.parse("c:crops/rice"));
        if (input.is(ModItems.HARVESTED_RICE.get()) || input.is(fdRicePanicle)) {
            return new ItemStack(ModItems.RICE.get(), 3);
        }
        if (input.is(ModItems.ROASTED_COCOA_BEANS.get())) {
            return new ItemStack(ModItems.COCOA_PASTE.get(), 1);
        }
        if (input.is(net.minecraft.world.item.Items.WHEAT)) {
            return new ItemStack(ModItems.WHEAT_FLOUR.get(), 2);
        }
        return null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FoodProcessingTableBlockEntity entity) {
        ItemStack input = entity.items.get(SLOT_INPUT);
        ItemStack output = entity.items.get(SLOT_OUTPUT);

        ItemStack recipeResult = getProcessingResult(input);
        if (recipeResult != null) {
            boolean canOutput = output.isEmpty() || (ItemStack.isSameItemSameComponents(output, recipeResult)
                    && output.getCount() + recipeResult.getCount() <= output.getMaxStackSize());
            if (canOutput) {
                entity.progress++;
                if (entity.progress >= PROCESS_TIME) {
                    entity.progress = 0;
                    input.shrink(1);
                    if (output.isEmpty()) {
                        entity.items.set(SLOT_OUTPUT, recipeResult.copy());
                    } else {
                        output.grow(recipeResult.getCount());
                    }
                    level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.8F, 1.2F);
                    entity.setChanged();
                }
                return;
            }
        }

        if (entity.progress != 0) {
            entity.progress = 0;
            entity.setChanged();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("Progress", this.progress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.progress = input.getIntOr("Progress", 0);
    }

    @Override
    public int getContainerSize() {
        return TOTAL_SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) this.setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize(stack)) {
            stack.setCount(this.getMaxStackSize(stack));
        }
        this.setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_INPUT && getProcessingResult(stack) != null;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? SLOTS_OUT : SLOTS_IN;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && slot == SLOT_OUTPUT;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.wereworld.food_processing_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FoodProcessingMenu(containerId, playerInventory, this, this.dataAccess);
    }
}
