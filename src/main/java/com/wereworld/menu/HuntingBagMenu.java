package com.wereworld.menu;

import com.wereworld.item.HuntingBagItem;
import com.wereworld.registry.ModMenus;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Menú de la Bolsa de Caza (15 slots exclusivos para drops de mobs).
 */
public class HuntingBagMenu extends AbstractContainerMenu {

    public static final int BAG_SLOTS = 15;
    private final SimpleContainer bagContainer;
    private final int bagSlotIndex;

    public HuntingBagMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(id, playerInv, buf.readInt());
    }

    public HuntingBagMenu(int id, Inventory playerInv, int bagSlotIndex) {
        super(ModMenus.HUNTING_BAG_MENU.get(), id);
        this.bagSlotIndex = bagSlotIndex;
        this.bagContainer = new SimpleContainer(BAG_SLOTS);

        ItemStack bagStack = getBagStack(playerInv);
        if (!bagStack.isEmpty()) {
            ItemContainerContents contents = bagStack.get(DataComponents.CONTAINER);
            if (contents != null) {
                NonNullList<ItemStack> items = NonNullList.withSize(BAG_SLOTS, ItemStack.EMPTY);
                contents.copyInto(items);
                for (int i = 0; i < BAG_SLOTS; i++) {
                    bagContainer.setItem(i, items.get(i));
                }
            }
        }

        // 3 filas x 5 columnas (15 slots)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 5; col++) {
                this.addSlot(new Slot(bagContainer, col + row * 5, 44 + col * 18, 18 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return HuntingBagItem.isValidMobDrop(stack);
                    }
                });
            }
        }

        // Inventario del jugador
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            final int slotIdx = col;
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142) {
                @Override
                public boolean mayPickup(Player player) {
                    return slotIdx != bagSlotIndex;
                }
            });
        }
    }

    private ItemStack getBagStack(Inventory inv) {
        return (bagSlotIndex >= 0 && bagSlotIndex < inv.getContainerSize()) ? inv.getItem(bagSlotIndex) : ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) {
            ItemStack bagStack = getBagStack(player.getInventory());
            if (!bagStack.isEmpty() && bagStack.getItem() instanceof HuntingBagItem) {
                NonNullList<ItemStack> items = NonNullList.withSize(BAG_SLOTS, ItemStack.EMPTY);
                for (int i = 0; i < BAG_SLOTS; i++) {
                    items.set(i, bagContainer.getItem(i));
                }
                bagStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index < BAG_SLOTS) {
                if (!this.moveItemStackTo(stack, BAG_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!HuntingBagItem.isValidMobDrop(stack) || !this.moveItemStackTo(stack, 0, BAG_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return getBagStack(player.getInventory()).getItem() instanceof HuntingBagItem;
    }
}
