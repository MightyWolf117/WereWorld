package com.wereworld.menu;

import com.wereworld.block.entity.FermentationBarrelBlockEntity;
import com.wereworld.registry.ModMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class FermentationBarrelMenu extends AbstractContainerMenu {
    public static final int SLOT_WATER = 0;
    public static final int SLOT_CARB = 1;
    public static final int SLOT_YEAST = 2;
    public static final int SLOT_OUTPUT = 3;

    private final Container container;
    private final ContainerData data;

    public FermentationBarrelMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(4), new SimpleContainerData(5));
    }

    public FermentationBarrelMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.FERMENTATION_BARREL_MENU.get(), containerId);
        checkContainerSize(container, 4);
        checkContainerDataCount(data, 5);

        this.container = container;
        this.data = data;

        // Slots del Barril
        this.addSlot(new Slot(container, SLOT_WATER, 46, 55) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return LargeGlassJarMenu.isWaterContainer(stack);
            }
        });
        this.addSlot(new Slot(container, SLOT_CARB, 82, 55) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return FermentationBarrelBlockEntity.isCarbohydrate(stack);
            }
        });
        this.addSlot(new Slot(container, SLOT_YEAST, 118, 55) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return FermentationBarrelBlockEntity.isYeastItem(stack);
            }
        });
        this.addSlot(new Slot(container, SLOT_OUTPUT, 184, 55) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Inventario del Jugador (3 filas x 9 cols)
        int invStartX = 38;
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

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0 && this.container instanceof FermentationBarrelBlockEntity barrel) {
            barrel.toggleMode();
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    public int getProgress() {
        return this.data.get(0);
    }

    public int getMaxProgress() {
        return this.data.get(1);
    }

    public int getHeatStatus() {
        return this.data.get(2);
    }

    public int getMode() {
        return this.data.get(3);
    }

    public int getWaterLevel() {
        return this.data.get(4);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            itemstack = current.copy();

            if (index == SLOT_OUTPUT) {
                if (!this.moveItemStackTo(current, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(current, itemstack);
            } else if (index < 4) {
                if (!this.moveItemStackTo(current, 4, 40, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Del inventario al barril
                if (LargeGlassJarMenu.isWaterContainer(current)) {
                    if (!this.moveItemStackTo(current, SLOT_WATER, SLOT_WATER + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (FermentationBarrelBlockEntity.isYeastItem(current)) {
                    if (!this.moveItemStackTo(current, SLOT_YEAST, SLOT_YEAST + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (FermentationBarrelBlockEntity.isCarbohydrate(current)) {
                    if (!this.moveItemStackTo(current, SLOT_CARB, SLOT_CARB + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < 31) {
                    if (!this.moveItemStackTo(current, 31, 40, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(current, 4, 31, false)) {
                    return ItemStack.EMPTY;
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
