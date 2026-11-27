package com.wereworld.block.entity;

import com.wereworld.block.BeverageBarrelBlock;
import com.wereworld.menu.BeverageBarrelMenu;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class BeverageBarrelBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int FERMENTATION_TIME = 1200; // 1 minuto (1200 ticks)

    private final NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);

    private boolean hasWater = false;
    private String ingredientType = ""; // "honey" o "sugar"
    private boolean hasYeast = false;
    private int progress = 0;
    private int portionsReady = 0; // 0..3
    private String readyProduct = ""; // "mead" o "pure_liquor"

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> BeverageBarrelBlockEntity.this.hasWater ? 1 : 0;
                case 1 -> "honey".equals(BeverageBarrelBlockEntity.this.ingredientType) ? 1
                        : ("sugar".equals(BeverageBarrelBlockEntity.this.ingredientType) ? 2 : 0);
                case 2 -> BeverageBarrelBlockEntity.this.hasYeast ? 1 : 0;
                case 3 -> BeverageBarrelBlockEntity.this.progress;
                case 4 -> BeverageBarrelBlockEntity.this.portionsReady;
                case 5 -> "mead".equals(BeverageBarrelBlockEntity.this.readyProduct) ? 1
                        : ("pure_liquor".equals(BeverageBarrelBlockEntity.this.readyProduct) ? 2 : 0);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> BeverageBarrelBlockEntity.this.hasWater = value != 0;
                case 1 -> BeverageBarrelBlockEntity.this.ingredientType = (value == 1 ? "honey" : (value == 2 ? "sugar" : ""));
                case 2 -> BeverageBarrelBlockEntity.this.hasYeast = value != 0;
                case 3 -> BeverageBarrelBlockEntity.this.progress = value;
                case 4 -> BeverageBarrelBlockEntity.this.portionsReady = value;
                case 5 -> BeverageBarrelBlockEntity.this.readyProduct = (value == 1 ? "mead" : (value == 2 ? "pure_liquor" : ""));
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public BeverageBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BEVERAGE_BARREL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BeverageBarrelBlockEntity entity) {
        entity.processMenuSlots(level, pos);

        boolean canFerment = entity.hasWater && !entity.ingredientType.isEmpty() && entity.hasYeast && entity.portionsReady == 0;

        if (canFerment) {
            entity.progress++;

            if (entity.progress >= FERMENTATION_TIME) {
                entity.progress = 0;
                entity.portionsReady = 3;
                entity.readyProduct = entity.ingredientType.equals("honey") ? "mead" : "pure_liquor";
                entity.hasWater = false;
                entity.ingredientType = "";
                entity.hasYeast = false;

                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                            12, 0.3, 0.3, 0.3, 0.05);
                }
            }

            if (!state.getValue(BeverageBarrelBlock.WORKING)) {
                level.setBlock(pos, state.setValue(BeverageBarrelBlock.WORKING, true), 3);
            }
            entity.setChanged();
        } else {
            if (entity.progress != 0 && entity.portionsReady == 0) {
                entity.progress = 0;
                entity.setChanged();
            }
            if (state.getValue(BeverageBarrelBlock.WORKING)) {
                level.setBlock(pos, state.setValue(BeverageBarrelBlock.WORKING, false), 3);
                entity.setChanged();
            }
        }
    }

    private void processMenuSlots(Level level, BlockPos pos) {
        boolean changed = false;

        // 1. Slot 0: Cubo de Agua
        ItemStack waterStack = this.items.get(BeverageBarrelMenu.SLOT_WATER);
        if (!this.hasWater && this.portionsReady == 0 && waterStack.is(Items.WATER_BUCKET)) {
            this.hasWater = true;
            this.items.set(BeverageBarrelMenu.SLOT_WATER, new ItemStack(Items.BUCKET));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
            changed = true;
        }

        // 2. Slot 1: Ingrediente Base (Botella de Miel o Azúcar)
        ItemStack baseStack = this.items.get(BeverageBarrelMenu.SLOT_BASE);
        if (this.hasWater && this.ingredientType.isEmpty() && this.portionsReady == 0) {
            if (baseStack.is(Items.HONEY_BOTTLE)) {
                this.ingredientType = "honey";
                this.items.set(BeverageBarrelMenu.SLOT_BASE, new ItemStack(Items.GLASS_BOTTLE));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                changed = true;
            } else if (baseStack.is(Items.SUGAR)) {
                this.ingredientType = "sugar";
                baseStack.shrink(1);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.0F);
                changed = true;
            }
        }

        // 3. Slot 2: Levadura para Licor
        ItemStack yeastStack = this.items.get(BeverageBarrelMenu.SLOT_YEAST);
        if (this.hasWater && !this.ingredientType.isEmpty() && !this.hasYeast && this.portionsReady == 0
                && yeastStack.is(ModItems.BREWER_YEAST.get())) {
            this.hasYeast = true;
            yeastStack.shrink(1);
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8F, 1.2F);
            changed = true;
        }

        // 4. Slot 3 (Botella vacía) -> Slot 4 (Salida embotellada)
        ItemStack bottleStack = this.items.get(BeverageBarrelMenu.SLOT_BOTTLE);
        ItemStack outStack = this.items.get(BeverageBarrelMenu.SLOT_OUTPUT);
        if (this.portionsReady > 0 && bottleStack.is(Items.GLASS_BOTTLE)) {
            ItemStack drink = this.readyProduct.equals("mead")
                    ? new ItemStack(ModItems.MEAD_BOTTLE.get())
                    : new ItemStack(ModItems.PURE_LIQUOR_BOTTLE.get());
            if (outStack.isEmpty()) {
                this.items.set(BeverageBarrelMenu.SLOT_OUTPUT, drink);
                bottleStack.shrink(1);
                this.portionsReady--;
                if (this.portionsReady == 0) this.readyProduct = "";
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.1F);
                changed = true;
            } else if (ItemStack.isSameItemSameComponents(outStack, drink) && outStack.getCount() < outStack.getMaxStackSize()) {
                outStack.grow(1);
                bottleStack.shrink(1);
                this.portionsReady--;
                if (this.portionsReady == 0) this.readyProduct = "";
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.1F);
                changed = true;
            }
        }

        if (changed) {
            this.setChanged();
        }
    }

    public InteractionResult handleInteraction(Player player, InteractionHand hand, ItemStack itemStack) {
        Level lvl = this.level;
        if (lvl == null) return InteractionResult.PASS;

        // 1. Extraer bebida con botellas de cristal vacías
        if (this.portionsReady > 0 && itemStack.is(Items.GLASS_BOTTLE)) {
            if (!lvl.isClientSide()) {
                if (!player.isCreative()) itemStack.shrink(1);
                ItemStack drinkStack = this.readyProduct.equals("mead")
                        ? new ItemStack(ModItems.MEAD_BOTTLE.get())
                        : new ItemStack(ModItems.PURE_LIQUOR_BOTTLE.get());
                if (itemStack.isEmpty()) {
                    player.setItemInHand(hand, drinkStack);
                } else if (!player.getInventory().add(drinkStack)) {
                    Containers.dropItemStack(lvl, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.8, this.worldPosition.getZ() + 0.5, drinkStack);
                }
                this.portionsReady--;
                lvl.playSound(null, this.worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.1F);
                if (this.portionsReady == 0) this.readyProduct = "";
                this.setChanged();
            }
            return InteractionResult.SUCCESS;
        }

        // 2. Añadir agua
        if (!this.hasWater && itemStack.is(Items.WATER_BUCKET)) {
            if (!lvl.isClientSide()) {
                this.hasWater = true;
                if (!player.isCreative()) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                lvl.playSound(null, this.worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                this.setChanged();
            }
            return InteractionResult.SUCCESS;
        }

        // 3. Añadir ingrediente base
        if (this.hasWater && this.ingredientType.isEmpty()) {
            if (itemStack.is(Items.HONEY_BOTTLE)) {
                if (!lvl.isClientSide()) {
                    this.ingredientType = "honey";
                    if (!player.isCreative()) player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
                    lvl.playSound(null, this.worldPosition, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.setChanged();
                }
                return InteractionResult.SUCCESS;
            } else if (itemStack.is(Items.SUGAR)) {
                if (!lvl.isClientSide()) {
                    this.ingredientType = "sugar";
                    if (!player.isCreative()) itemStack.shrink(1);
                    lvl.playSound(null, this.worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.setChanged();
                }
                return InteractionResult.SUCCESS;
            }
        }

        // 4. Inocular Levadura para Licor
        if (this.hasWater && !this.ingredientType.isEmpty() && !this.hasYeast && itemStack.is(ModItems.BREWER_YEAST.get())) {
            if (!lvl.isClientSide()) {
                this.hasYeast = true;
                if (!player.isCreative()) itemStack.shrink(1);
                lvl.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.2F);
                this.setChanged();
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.wereworld.beverage_barrel");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BeverageBarrelMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override public int getContainerSize() { return this.items.size(); }
    @Override public boolean isEmpty() {
        for (ItemStack stack : this.items) if (!stack.isEmpty()) return false;
        return true;
    }
    @Override public ItemStack getItem(int slot) { return this.items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) this.setChanged();
        return removed;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(this.items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        this.setChanged();
    }
    @Override public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }
    @Override public void clearContent() { this.items.clear(); }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putBoolean("HasWater", this.hasWater);
        output.putString("IngredientType", this.ingredientType);
        output.putBoolean("HasYeast", this.hasYeast);
        output.putInt("Progress", this.progress);
        output.putInt("PortionsReady", this.portionsReady);
        output.putString("ReadyProduct", this.readyProduct);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.hasWater = input.getBooleanOr("HasWater", false);
        this.ingredientType = input.getStringOr("IngredientType", "");
        this.hasYeast = input.getBooleanOr("HasYeast", false);
        this.progress = input.getIntOr("Progress", 0);
        this.portionsReady = input.getIntOr("PortionsReady", 0);
        this.readyProduct = input.getStringOr("ReadyProduct", "");
    }
}
