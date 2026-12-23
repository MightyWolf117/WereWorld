package com.wereworld.menu;

import com.wereworld.block.entity.BreadOvenBlockEntity;
import com.wereworld.registry.ModMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BreadOvenMenu extends AbstractContainerMenu {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_OUTPUT = 2;

    private final Container container;
    private final ContainerData data;

    public BreadOvenMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(3), new SimpleContainerData(4));
    }

    public BreadOvenMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.BREAD_OVEN_MENU.get(), containerId);
        checkContainerSize(container, 3);
        checkContainerDataCount(data, 4);

        this.container = container;
        this.data = data;

        // Slots del Horno de Pan
        this.addSlot(new Slot(container, SLOT_INPUT, 66, 45));
        this.addSlot(new Slot(container, SLOT_FUEL, 66, 83));
        this.addSlot(new Slot(container, SLOT_OUTPUT, 140, 64) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                if (player instanceof ServerPlayer sp
                        && BreadOvenMenu.this.container instanceof BreadOvenBlockEntity oven) {
                    oven.awardStoredExperience(sp);
                }
            }
        });

        // Inventario del Jugador (3 filas x 9 cols)
        int invStartX = 35;
        int invStartY = 125;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, invStartX + col * 18, invStartY + row * 18));
            }
        }

        // Hotbar (1 fila x 9 cols)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, invStartX + col * 18, 188));
        }

        this.addDataSlots(data);
    }

    public boolean isLit() {
        return this.data.get(0) > 0;
    }

    public int getBurnProgress() {
        int duration = this.data.get(1);
        if (duration == 0) duration = 200;
        return (this.data.get(0) * 13) / duration;
    }

    public int getCookProgress() {
        int progress = this.data.get(2);
        int total = this.data.get(3);
        if (total == 0) total = 200;
        return (progress * 24) / total;
    }

    public Container getContainer() {
        return this.container;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            itemstack = current.copy();

            if (index == SLOT_OUTPUT) {
                if (!this.moveItemStackTo(current, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(current, itemstack);
            } else if (index < 3) {
                if (!this.moveItemStackTo(current, 3, 39, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Del inventario al horno
                if (BreadOvenBlockEntity.getFuelBurnDuration(current) > 0) {
                    if (!this.moveItemStackTo(current, SLOT_FUEL, SLOT_FUEL + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    if (!this.moveItemStackTo(current, SLOT_INPUT, SLOT_INPUT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (current.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (current.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, current);
        }

        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }
}
