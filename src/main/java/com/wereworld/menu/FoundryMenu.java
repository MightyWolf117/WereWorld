package com.wereworld.menu;

import com.wereworld.block.entity.FoundryBlockEntity;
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
import net.minecraft.world.item.Items;

public class FoundryMenu extends AbstractContainerMenu {
    public static final int SOLID_FUEL_SLOT = 0;
    public static final int FLUID_IN_SLOT = 1;
    public static final int FLUID_OUT_SLOT = 2;
    public static final int INPUT_1_SLOT = 3;
    public static final int INPUT_2_SLOT = 4;
    public static final int INPUT_3_SLOT = 5;
    public static final int OUTPUT_1_SLOT = 6;
    public static final int OUTPUT_2_SLOT = 7;
    public static final int CONTAINER_SIZE = 8;

    private final Container container;
    private final ContainerData data;

    // Client constructor (invoked via IContainerFactory / network)
    public FoundryMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(CONTAINER_SIZE), new SimpleContainerData(6));
    }

    // Server constructor
    public FoundryMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.FOUNDRY_MENU.get(), containerId);
        checkContainerSize(container, CONTAINER_SIZE);
        checkContainerDataCount(data, 6);
        this.container = container;
        this.data = data;

        container.startOpen(playerInventory.player);

        // ==========================================
        // ÁREA 1: COMBUSTIBLE
        // ==========================================
        this.addSlot(new Slot(container, SOLID_FUEL_SLOT, 59, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return FoundryBlockEntity.isSolidFuel(stack);
            }
        });
        this.addSlot(new Slot(container, FLUID_IN_SLOT, 37, 22) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.LAVA_BUCKET);
            }
        });
        this.addSlot(new Slot(container, FLUID_OUT_SLOT, 37, 56) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // ==========================================
        // ÁREA 2: TOLVA DE COMPONENTES (INPUTS)
        // ==========================================
        this.addSlot(new Slot(container, INPUT_1_SLOT, 87, 22));
        this.addSlot(new Slot(container, INPUT_2_SLOT, 87, 40));
        this.addSlot(new Slot(container, INPUT_3_SLOT, 87, 58));

        // ==========================================
        // ÁREA 4: ALMACENAMIENTO DE SALIDA (OUTPUTS)
        // ==========================================
        this.addSlot(new Slot(container, OUTPUT_1_SLOT, 151, 39) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                if (player instanceof ServerPlayer serverPlayer
                        && FoundryMenu.this.container instanceof FoundryBlockEntity foundry) {
                    foundry.awardStoredExperience(serverPlayer);
                }
            }
        });
        this.addSlot(new Slot(container, OUTPUT_2_SLOT, 181, 39) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                if (player instanceof ServerPlayer serverPlayer
                        && FoundryMenu.this.container instanceof FoundryBlockEntity foundry) {
                    foundry.awardStoredExperience(serverPlayer);
                }
            }
        });

        // ==========================================
        // INVENTARIO DEL JUGADOR (3 filas x 9)
        // ==========================================
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 27 + col * 18, 97 + row * 18));
            }
        }

        // ==========================================
        // HOTBAR DEL JUGADOR (1 fila x 9)
        // ==========================================
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 27 + col * 18, 155));
        }

        this.addDataSlots(data);
    }

    public boolean isLit() {
        return this.data.get(0) > 0;
    }

    public int getBurnProgress() {
        int litTime = this.data.get(0);
        int litDuration = this.data.get(1);
        if (litDuration <= 0) {
            litDuration = 200;
        }
        return Math.min(14, litTime * 14 / litDuration);
    }

    public int getCookProgress() {
        int progress = this.data.get(2);
        int total = this.data.get(3);
        if (total <= 0) {
            total = 200;
        }
        return Math.min(24, progress * 24 / total);
    }

    public int getFluidProgress() {
        int amount = this.data.get(4);
        int capacity = this.data.get(5);
        if (capacity <= 0) {
            capacity = 4000;
        }
        return Math.min(54, amount * 54 / capacity);
    }

    public int getFluidAmount() {
        return this.data.get(4);
    }

    public int getFluidCapacity() {
        return this.data.get(5);
    }

    public Container getContainer() {
        return this.container;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            itemstack = slotStack.copy();

            // Si es un slot de salida (OUTPUT 1, OUTPUT 2, FLUID OUT)
            if (index == OUTPUT_1_SLOT || index == OUTPUT_2_SLOT || index == FLUID_OUT_SLOT) {
                if (!this.moveItemStackTo(slotStack, 8, 44, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(slotStack, itemstack);
            } else if (index < 8) {
                // Si es un slot del contenedor, mover al inventario del jugador
                if (!this.moveItemStackTo(slotStack, 8, 44, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Viene del inventario del jugador
                if (slotStack.is(Items.LAVA_BUCKET)) {
                    if (!this.moveItemStackTo(slotStack, FLUID_IN_SLOT, FLUID_IN_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (FoundryBlockEntity.isSolidFuel(slotStack)) {
                    if (!this.moveItemStackTo(slotStack, SOLID_FUEL_SLOT, SOLID_FUEL_SLOT + 1, false)
                            && !this.moveItemStackTo(slotStack, INPUT_1_SLOT, INPUT_3_SLOT + 1, false)) {
                        if (index >= 8 && index < 35) {
                            if (!this.moveItemStackTo(slotStack, 35, 44, false)) {
                                return ItemStack.EMPTY;
                            }
                        } else if (index >= 35 && index < 44 && !this.moveItemStackTo(slotStack, 8, 35, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                } else if (!this.moveItemStackTo(slotStack, INPUT_1_SLOT, INPUT_3_SLOT + 1, false)) {
                    if (index >= 8 && index < 35) {
                        if (!this.moveItemStackTo(slotStack, 35, 44, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (index >= 35 && index < 44 && !this.moveItemStackTo(slotStack, 8, 35, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
        }

        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}
