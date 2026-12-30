package com.wereworld.menu;

import com.wereworld.item.EnchantedMineralItem;
import com.wereworld.item.RpgAccessoryItem;
import com.wereworld.registry.ModDataComponents;
import com.wereworld.registry.ModDataComponents.AccessoryData;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMenus;
import com.wereworld.rpg.RpgStatsManager;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Menú de Equipamiento Especial RPG:
 * - Slots 0..5: Guantes, Collar, Pendientes, Cinturón, Hombreras, Guardabrazos.
 * - Slot 6: Accesorio a modificar (engarce / infusión con Wolfita Verdadera).
 * - Slot 7: Mineral Encantado o Lingote de Wolfita Verdadera.
 */
public class RpgGearMenu extends AbstractContainerMenu {
    public static final int GEAR_COUNT = 6;
    public static final int SLOT_WORK_ACC = 6;
    public static final int SLOT_WORK_MAT = 7;

    private final Container gearContainer;
    private final SimpleContainer workContainer = new SimpleContainer(2);

    public RpgGearMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(GEAR_COUNT));
    }

    public RpgGearMenu(int containerId, Inventory playerInventory, Container gearContainer) {
        super(ModMenus.RPG_GEAR_MENU.get(), containerId);
        checkContainerSize(gearContainer, GEAR_COUNT);
        this.gearContainer = gearContainer;

        // 6 slots de accesorios (2 columnas x 3 filas a la izquierda en GUI 256x186)
        var slotTypes = RpgAccessoryItem.SlotType.values();
        for (int i = 0; i < GEAR_COUNT; i++) {
            final RpgAccessoryItem.SlotType expected = slotTypes[i];
            int sx = (i < 3) ? 14 : 86;
            int sy = 24 + (i % 3) * 24;
            this.addSlot(new Slot(gearContainer, i, sx, sy) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getItem() instanceof RpgAccessoryItem acc && acc.getSlotType() == expected;
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }

        // Estación de Engarce / Infusión (a la derecha)
        this.addSlot(new Slot(this.workContainer, 0, 170, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof RpgAccessoryItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addSlot(new Slot(this.workContainer, 1, 214, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof EnchantedMineralItem || stack.is(ModItems.TRUE_WOLFITE_INGOT.get());
            }
        });

        // Inventario del jugador centrado en 256px (x = 48)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 48 + col * 18, 104 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 48 + col * 18, 162));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0) {
            ItemStack accStack = this.workContainer.getItem(0);
            ItemStack matStack = this.workContainer.getItem(1);
            if (accStack.isEmpty() || matStack.isEmpty() || !(accStack.getItem() instanceof RpgAccessoryItem)) {
                return false;
            }

            AccessoryData data = accStack.getOrDefault(ModDataComponents.ACCESSORY_DATA.get(), AccessoryData.EMPTY);
            boolean modified = false;

            if (matStack.is(ModItems.TRUE_WOLFITE_INGOT.get()) && !data.pureWolfite()) {
                accStack.set(ModDataComponents.ACCESSORY_DATA.get(), data.withPureWolfite());
                if (!player.isCreative()) matStack.shrink(1);
                modified = true;
            } else if (matStack.getItem() instanceof EnchantedMineralItem mineral && data.sockets().size() < 5) {
                accStack.set(ModDataComponents.ACCESSORY_DATA.get(), data.withAddedSocket(mineral.getMineralId()));
                if (!player.isCreative()) matStack.shrink(1);
                modified = true;
            }

            if (modified && !player.level().isClientSide()) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.9F, 1.1F);
                this.broadcastChanges();
            }
            return modified;
        }
        return super.clickMenuButton(player, id);
    }

    public ItemStack getWorkAccessory() {
        return this.workContainer.getItem(0);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.clearContainer(player, this.workContainer);
        if (player instanceof ServerPlayer sp) {
            RpgStatsManager.recalculateAndApply(sp);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            result = current.copy();
            if (index < 8) {
                if (!this.moveItemStackTo(current, 8, 44, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (current.getItem() instanceof RpgAccessoryItem acc) {
                    int targetSlot = acc.getSlotType().index;
                    if (!this.moveItemStackTo(current, targetSlot, targetSlot + 1, false)) {
                        if (!this.moveItemStackTo(current, SLOT_WORK_ACC, SLOT_WORK_ACC + 1, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                } else if (current.getItem() instanceof EnchantedMineralItem || current.is(ModItems.TRUE_WOLFITE_INGOT.get())) {
                    if (!this.moveItemStackTo(current, SLOT_WORK_MAT, SLOT_WORK_MAT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < 35) {
                    if (!this.moveItemStackTo(current, 35, 44, false)) return ItemStack.EMPTY;
                } else if (!this.moveItemStackTo(current, 8, 35, false)) {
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
        return this.gearContainer.stillValid(player);
    }
}
