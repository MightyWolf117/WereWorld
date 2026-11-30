package com.wereworld.menu;

import com.wereworld.block.entity.ExtractionTableBlockEntity;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMenus;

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

public class ExtractionTableMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public ExtractionTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(ExtractionTableBlockEntity.TOTAL_SLOTS), new SimpleContainerData(4));
    }

    public ExtractionTableMenu(int containerId, Inventory playerInventory, net.minecraft.network.RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(ExtractionTableBlockEntity.TOTAL_SLOTS), new SimpleContainerData(4));
    }

    public ExtractionTableMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.EXTRACTION_TABLE_MENU.get(), containerId);
        checkContainerSize(container, ExtractionTableBlockEntity.TOTAL_SLOTS);
        checkContainerDataCount(data, 4);
        this.container = container;
        this.data = data;

        // Slot 0: Combustible (Polvo de Azufre)
        this.addSlot(new Slot(container, ExtractionTableBlockEntity.SLOT_FUEL, 17, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.SULFUR_DUST.get());
            }
        });

        // Slot 1: Ingrediente Alquímico Superior
        this.addSlot(new Slot(container, ExtractionTableBlockEntity.SLOT_INGREDIENT, 79, 17));

        // Slots 2, 3, 4: Botellas de Poción Inferiores
        this.addSlot(new PotionSlot(container, ExtractionTableBlockEntity.SLOT_BOTTLE_1, 56, 51));
        this.addSlot(new PotionSlot(container, ExtractionTableBlockEntity.SLOT_BOTTLE_2, 79, 58));
        this.addSlot(new PotionSlot(container, ExtractionTableBlockEntity.SLOT_BOTTLE_3, 102, 51));

        this.addDataSlots(data);

        // Inventario del Jugador (3 filas de 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Hotbar del Jugador (9 slots)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public int getFuel() {
        return this.data.get(0);
    }

    public int getMaxFuel() {
        return this.data.get(1);
    }

    public int getProgress() {
        return this.data.get(2);
    }

    public int getTotalProgress() {
        return this.data.get(3);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            itemstack = current.copy();

            if (index < ExtractionTableBlockEntity.TOTAL_SLOTS) {
                // De la mesa al inventario del jugador
                if (!this.moveItemStackTo(current, ExtractionTableBlockEntity.TOTAL_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Del inventario a la mesa
                if (current.is(ModItems.SULFUR_DUST.get())) {
                    if (!this.moveItemStackTo(current, ExtractionTableBlockEntity.SLOT_FUEL, ExtractionTableBlockEntity.SLOT_FUEL + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (isPotionOrBottle(current)) {
                    if (!this.moveItemStackTo(current, ExtractionTableBlockEntity.SLOT_BOTTLE_1, ExtractionTableBlockEntity.SLOT_BOTTLE_3 + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    if (!this.moveItemStackTo(current, ExtractionTableBlockEntity.SLOT_INGREDIENT, ExtractionTableBlockEntity.SLOT_INGREDIENT + 1, false)) {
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

    private static boolean isPotionOrBottle(ItemStack stack) {
        return stack.is(Items.POTION)
                || stack.is(Items.SPLASH_POTION)
                || stack.is(Items.LINGERING_POTION)
                || stack.is(Items.GLASS_BOTTLE)
                || stack.is(Items.HONEY_BLOCK)
                || stack.is(Items.SUGAR);
    }

    static class PotionSlot extends Slot {
        public PotionSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return isPotionOrBottle(stack);
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return (stack.is(Items.SUGAR) || stack.is(Items.HONEY_BLOCK)) ? 64 : 1;
        }
    }
}
