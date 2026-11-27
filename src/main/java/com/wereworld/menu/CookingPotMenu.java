package com.wereworld.menu;

import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMenus;

import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.Items;

public class CookingPotMenu extends AbstractContainerMenu {
    public static final int SLOT_WATER = 0;
    public static final int SLOT_RICE = 1;
    public static final int SLOT_EXTRA = 2;
    public static final int SLOT_BOWL = 3;
    public static final int SLOT_OUTPUT = 4;

    private final Container container;
    private final ContainerData data;

    public CookingPotMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(5), new SimpleContainerData(6));
    }

    public CookingPotMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.COOKING_POT_MENU.get(), containerId);
        checkContainerSize(container, 5);
        checkContainerDataCount(data, 6);

        this.container = container;
        this.data = data;

        // Slots de la Olla de Cocina (GUI 220x176)
        this.addSlot(new Slot(container, SLOT_WATER, 24, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.WATER_BUCKET);
            }
        });
        this.addSlot(new Slot(container, SLOT_RICE, 62, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.RICE.get());
            }
        });
        this.addSlot(new Slot(container, SLOT_EXTRA, 100, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.has(DataComponents.FOOD) && !stack.is(ModItems.RICE.get());
            }
        });
        this.addSlot(new Slot(container, SLOT_BOWL, 142, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.BOWL);
            }
        });
        this.addSlot(new Slot(container, SLOT_OUTPUT, 180, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Inventario del jugador centrado en 220px (x = 30)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 30 + col * 18, 94 + row * 18));
            }
        }
        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 30 + col * 18, 152));
        }

        this.addDataSlots(data);
    }

    public boolean hasWater() { return this.data.get(0) != 0; }
    public int getRiceCount() { return this.data.get(1); }
    public int getCookingProgress() { return this.data.get(2); }
    public int getPortionsReady() { return this.data.get(3); }
    public int getExtraCount() { return this.data.get(4); }
    public boolean isCampfireLit() { return this.data.get(5) != 0; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            result = current.copy();
            if (index < 5) {
                if (!this.moveItemStackTo(current, 5, 41, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (current.is(Items.WATER_BUCKET)) {
                    if (!this.moveItemStackTo(current, SLOT_WATER, SLOT_WATER + 1, false)) return ItemStack.EMPTY;
                } else if (current.is(ModItems.RICE.get())) {
                    if (!this.moveItemStackTo(current, SLOT_RICE, SLOT_RICE + 1, false)) return ItemStack.EMPTY;
                } else if (current.is(Items.BOWL)) {
                    if (!this.moveItemStackTo(current, SLOT_BOWL, SLOT_BOWL + 1, false)) return ItemStack.EMPTY;
                } else if (current.has(DataComponents.FOOD)) {
                    if (!this.moveItemStackTo(current, SLOT_EXTRA, SLOT_EXTRA + 1, false)) return ItemStack.EMPTY;
                } else if (index < 32) {
                    if (!this.moveItemStackTo(current, 32, 41, false)) return ItemStack.EMPTY;
                } else if (!this.moveItemStackTo(current, 5, 32, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (current.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }
}
