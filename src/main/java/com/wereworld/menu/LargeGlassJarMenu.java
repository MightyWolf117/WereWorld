package com.wereworld.menu;

import com.wereworld.block.LargeGlassJarBlock;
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
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

public class LargeGlassJarMenu extends AbstractContainerMenu {
    public static final int SLOT_WATER = 0;
    public static final int SLOT_FOOD = 1;
    public static final int SLOT_OUTPUT = 2;

    private final Container container;
    private final ContainerData data;

    public LargeGlassJarMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(3), new SimpleContainerData(4));
    }

    public LargeGlassJarMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.LARGE_GLASS_JAR_MENU.get(), containerId);
        checkContainerSize(container, 3);
        checkContainerDataCount(data, 4);

        this.container = container;
        this.data = data;

        // Slots del Frasco de Cristal Grande (GUI 220x176)
        this.addSlot(new Slot(container, SLOT_WATER, 38, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isWaterContainer(stack);
            }
        });
        this.addSlot(new Slot(container, SLOT_FOOD, 98, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return LargeGlassJarBlock.isCultureFood(stack);
            }
        });
        this.addSlot(new Slot(container, SLOT_OUTPUT, 162, 44) {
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

    public static boolean isWaterContainer(ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET)) return true;
        if (stack.is(Items.POTION)) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            return contents != null && contents.is(Potions.WATER);
        }
        return false;
    }

    public int getStage() { return this.data.get(0); } // 0=EMPTY, 1=WATER, 2=CULTURE, 3=READY
    public int getTimer() { return this.data.get(1); } // 0..1200
    public int getEnvBonus() { return this.data.get(2); } // 0..500 (0%..50%)
    public int getChancePercent() { return Math.min(100, (this.data.get(2) * 100) / 1000 + 1); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            result = current.copy();
            if (index < 3) {
                if (!this.moveItemStackTo(current, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (isWaterContainer(current)) {
                    if (!this.moveItemStackTo(current, SLOT_WATER, SLOT_WATER + 1, false)) return ItemStack.EMPTY;
                } else if (LargeGlassJarBlock.isCultureFood(current)) {
                    if (!this.moveItemStackTo(current, SLOT_FOOD, SLOT_FOOD + 1, false)) return ItemStack.EMPTY;
                } else if (index < 30) {
                    if (!this.moveItemStackTo(current, 30, 39, false)) return ItemStack.EMPTY;
                } else if (!this.moveItemStackTo(current, 3, 30, false)) {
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
