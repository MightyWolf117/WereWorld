package com.wereworld.menu;

import com.wereworld.registry.ModItems;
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
import net.minecraft.world.item.Items;

public class BeverageBarrelMenu extends AbstractContainerMenu {
    public static final int SLOT_WATER = 0;
    public static final int SLOT_BASE = 1;
    public static final int SLOT_YEAST = 2;
    public static final int SLOT_BOTTLE = 3;
    public static final int SLOT_OUTPUT = 4;

    private final Container container;
    private final ContainerData data;

    public BeverageBarrelMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(5), new SimpleContainerData(6));
    }

    public BeverageBarrelMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.BEVERAGE_BARREL_MENU.get(), containerId);
        checkContainerSize(container, 5);
        checkContainerDataCount(data, 6);

        this.container = container;
        this.data = data;

        // Slots del Barril de Bebidas (GUI 220x176)
        this.addSlot(new Slot(container, SLOT_WATER, 24, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return LargeGlassJarMenu.isWaterContainer(stack);
            }
        });
        this.addSlot(new Slot(container, SLOT_BASE, 62, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.HONEY_BOTTLE) || stack.is(Items.SUGAR);
            }
        });
        this.addSlot(new Slot(container, SLOT_YEAST, 100, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.BREWER_YEAST.get());
            }
        });
        this.addSlot(new Slot(container, SLOT_BOTTLE, 142, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.GLASS_BOTTLE);
            }
        });
        this.addSlot(new Slot(container, SLOT_OUTPUT, 180, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Inventario del jugador centrado en 220px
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

    public int getWaterLevel() { return this.data.get(0); } // 0..3 cargas
    public boolean hasWater() { return this.data.get(0) >= 3; }
    public int getIngredientCode() { return this.data.get(1); } // 0=ninguno, 1=miel, 2=azúcar
    public boolean hasYeast() { return this.data.get(2) != 0; }
    public int getProgress() { return this.data.get(3); }
    public int getPortionsReady() { return this.data.get(4); }
    public int getReadyProductCode() { return this.data.get(5); } // 0=ninguno, 1=hidromiel, 2=licor_puro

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
                if (LargeGlassJarMenu.isWaterContainer(current)) {
                    if (!this.moveItemStackTo(current, SLOT_WATER, SLOT_WATER + 1, false)) return ItemStack.EMPTY;
                } else if (current.is(Items.HONEY_BOTTLE) || current.is(Items.SUGAR)) {
                    if (!this.moveItemStackTo(current, SLOT_BASE, SLOT_BASE + 1, false)) return ItemStack.EMPTY;
                } else if (current.is(ModItems.BREWER_YEAST.get())) {
                    if (!this.moveItemStackTo(current, SLOT_YEAST, SLOT_YEAST + 1, false)) return ItemStack.EMPTY;
                } else if (current.is(Items.GLASS_BOTTLE)) {
                    if (!this.moveItemStackTo(current, SLOT_BOTTLE, SLOT_BOTTLE + 1, false)) return ItemStack.EMPTY;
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
