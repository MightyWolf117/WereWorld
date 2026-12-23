package com.wereworld.block.entity;

import java.util.ArrayList;
import java.util.List;

import com.wereworld.block.CookingPotBlock;
import com.wereworld.item.CookedRiceBowlItem;
import com.wereworld.menu.CookingPotMenu;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class CookingPotBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    private static final int[] SLOTS_UP = {CookingPotMenu.SLOT_RICE, CookingPotMenu.SLOT_EXTRA};
    private static final int[] SLOTS_SIDE = {CookingPotMenu.SLOT_WATER, CookingPotMenu.SLOT_BOWL};
    private static final int[] SLOTS_DOWN = {CookingPotMenu.SLOT_WATER, CookingPotMenu.SLOT_OUTPUT};
    public static final int COOK_TIME = 1200; // 1 minuto exacto (1200 ticks)

    private final NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);

    private boolean hasWater = false;
    private int riceCount = 0; // 0..6
    private int cookingProgress = 0; // 0..1200
    private int portionsReady = 0; // 0..6
    private boolean campfireLit = false;

    private int extraNutrition = 0;
    private float extraSaturation = 0.0F;
    private final List<String> extraIngredients = new ArrayList<>();

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> CookingPotBlockEntity.this.hasWater ? 1 : 0;
                case 1 -> CookingPotBlockEntity.this.riceCount;
                case 2 -> CookingPotBlockEntity.this.cookingProgress;
                case 3 -> CookingPotBlockEntity.this.portionsReady;
                case 4 -> CookingPotBlockEntity.this.extraIngredients.size();
                case 5 -> CookingPotBlockEntity.this.campfireLit ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> CookingPotBlockEntity.this.hasWater = value != 0;
                case 1 -> CookingPotBlockEntity.this.riceCount = value;
                case 2 -> CookingPotBlockEntity.this.cookingProgress = value;
                case 3 -> CookingPotBlockEntity.this.portionsReady = value;
                case 5 -> CookingPotBlockEntity.this.campfireLit = value != 0;
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public CookingPotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COOKING_POT.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CookingPotBlockEntity entity) {
        BlockState below = level.getBlockState(pos.below());
        boolean isCampfireLit = (below.is(Blocks.CAMPFIRE) || below.is(Blocks.SOUL_CAMPFIRE))
                && below.getValue(CampfireBlock.LIT);
        entity.campfireLit = isCampfireLit;

        // Procesar entradas de los slots de la GUI automáticamente
        entity.processMenuSlots(level, pos);

        boolean isCooking = entity.hasWater && entity.riceCount >= 6 && entity.portionsReady == 0 && isCampfireLit;

        if (isCooking) {
            entity.cookingProgress++;

            if (entity.cookingProgress >= COOK_TIME) {
                entity.cookingProgress = 0;
                entity.portionsReady = 6;
                entity.hasWater = false;
                entity.riceCount = 0;

                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.2F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                            15, 0.25, 0.25, 0.25, 0.05);
                }
            }

            if (!state.getValue(CookingPotBlock.COOKING)) {
                level.setBlock(pos, state.setValue(CookingPotBlock.COOKING, true), 3);
            }
            entity.setChanged();
        } else {
            if (entity.cookingProgress != 0) {
                entity.cookingProgress = 0;
                entity.setChanged();
            }
            if (state.getValue(CookingPotBlock.COOKING)) {
                level.setBlock(pos, state.setValue(CookingPotBlock.COOKING, false), 3);
                entity.setChanged();
            }
        }
    }

    private void processMenuSlots(Level level, BlockPos pos) {
        boolean changed = false;

        // 1. Slot 0: Cubo de agua -> llenar olla y devolver cubo vacío
        ItemStack waterStack = this.items.get(CookingPotMenu.SLOT_WATER);
        if (!this.hasWater && this.portionsReady == 0 && waterStack.is(Items.WATER_BUCKET)) {
            this.hasWater = true;
            this.items.set(CookingPotMenu.SLOT_WATER, new ItemStack(Items.BUCKET));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
            changed = true;
        }

        // 2. Slot 1: Arroz (WereWorld o tag c:crops/rice de Farmer's Delight) -> absorber hasta 6 unidades
        ItemStack riceStack = this.items.get(CookingPotMenu.SLOT_RICE);
        var riceTag = net.minecraft.tags.TagKey.create(
                net.minecraft.core.registries.Registries.ITEM,
                net.minecraft.resources.Identifier.parse("c:crops/rice"));
        boolean isRiceItem = riceStack.is(ModItems.RICE.get()) || riceStack.is(riceTag);
        if (this.hasWater && this.riceCount < 6 && this.portionsReady == 0 && isRiceItem) {
            int needed = 6 - this.riceCount;
            int take = Math.min(needed, riceStack.getCount());
            if (take > 0) {
                this.riceCount += take;
                riceStack.shrink(take);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 1.2F);
                changed = true;
            }
        }

        // 3. Slot 2: Ingredientes extra (hasta 3)
        ItemStack extraStack = this.items.get(CookingPotMenu.SLOT_EXTRA);
        if (this.hasWater && this.riceCount >= 6 && this.portionsReady == 0
                && this.extraIngredients.size() < 3
                && !extraStack.isEmpty() && extraStack.has(DataComponents.FOOD) && !extraStack.is(ModItems.RICE.get())) {
            FoodProperties food = extraStack.get(DataComponents.FOOD);
            if (food != null) {
                this.extraNutrition += food.nutrition();
                this.extraSaturation += food.saturation();
            }
            this.extraIngredients.add(extraStack.getHoverName().getString());
            extraStack.shrink(1);
            level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.7F, 1.2F);
            changed = true;
        }

        // 4. Slot 3 (Cuenco) -> Slot 4 (Salida de porción lista)
        ItemStack bowlStack = this.items.get(CookingPotMenu.SLOT_BOWL);
        ItemStack outStack = this.items.get(CookingPotMenu.SLOT_OUTPUT);
        if (this.portionsReady > 0 && bowlStack.is(Items.BOWL) && outStack.isEmpty()) {
            int portionNut = this.extraNutrition / 6;
            float portionSat = this.extraSaturation / 6.0F;
            ItemStack portion = CookedRiceBowlItem.createPortion(portionNut, portionSat, this.extraIngredients);
            this.items.set(CookingPotMenu.SLOT_OUTPUT, portion);
            bowlStack.shrink(1);
            this.portionsReady--;
            if (this.portionsReady == 0) {
                this.extraNutrition = 0;
                this.extraSaturation = 0.0F;
                this.extraIngredients.clear();
            }
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.0F);
            changed = true;
        }

        if (changed) {
            this.setChanged();
        }
    }

    public InteractionResult handleInteraction(Player player, InteractionHand hand, ItemStack itemStack) {
        Level lvl = this.level;
        if (lvl == null) return InteractionResult.PASS;

        // 1. Servir porción de arroz cocinado con cuenco vacío
        if (this.portionsReady > 0 && itemStack.is(Items.BOWL)) {
            if (!lvl.isClientSide()) {
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                int portionNut = this.extraNutrition / 6;
                float portionSat = this.extraSaturation / 6.0F;
                ItemStack portion = CookedRiceBowlItem.createPortion(portionNut, portionSat, this.extraIngredients);

                if (itemStack.isEmpty()) {
                    player.setItemInHand(hand, portion);
                } else if (!player.getInventory().add(portion)) {
                    net.minecraft.world.Containers.dropItemStack(lvl, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, portion);
                }
                this.portionsReady--;
                lvl.playSound(null, this.worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (this.portionsReady == 0) {
                    this.extraNutrition = 0;
                    this.extraSaturation = 0.0F;
                    this.extraIngredients.clear();
                }
                this.setChanged();
            }
            return InteractionResult.SUCCESS;
        }

        // 2. Llenar con agua
        if (!this.hasWater && this.portionsReady == 0 && itemStack.is(Items.WATER_BUCKET)) {
            if (!lvl.isClientSide()) {
                this.hasWater = true;
                if (!player.isCreative()) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                lvl.playSound(null, this.worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                this.setChanged();
            }
            return InteractionResult.SUCCESS;
        }

        // 3. Añadir Arroz
        if (this.hasWater && this.riceCount < 6 && this.portionsReady == 0 && itemStack.is(ModItems.RICE.get())) {
            if (!lvl.isClientSide()) {
                this.riceCount++;
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                lvl.playSound(null, this.worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1.0F, 1.2F);
                this.setChanged();
            }
            return InteractionResult.SUCCESS;
        }

        // 4. Añadir ingrediente adicional
        if (this.hasWater && this.riceCount >= 6 && this.portionsReady == 0
                && this.extraIngredients.size() < 3 && itemStack.has(DataComponents.FOOD)) {
            if (!lvl.isClientSide()) {
                FoodProperties food = itemStack.get(DataComponents.FOOD);
                if (food != null) {
                    this.extraNutrition += food.nutrition();
                    this.extraSaturation += food.saturation();
                }
                this.extraIngredients.add(itemStack.getHoverName().getString());
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                lvl.playSound(null, this.worldPosition, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.8F, 1.2F);
                this.setChanged();
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.wereworld.cooking_pot");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CookingPotMenu(containerId, playerInventory, this, this.dataAccess);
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
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        return switch (slot) {
            case CookingPotMenu.SLOT_WATER -> stack.is(Items.WATER_BUCKET);
            case CookingPotMenu.SLOT_RICE -> stack.is(ModItems.RICE.get());
            case CookingPotMenu.SLOT_EXTRA -> stack.has(DataComponents.FOOD) && !stack.is(ModItems.RICE.get());
            case CookingPotMenu.SLOT_BOWL -> stack.is(Items.BOWL);
            default -> false;
        };
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) return SLOTS_DOWN;
        if (side == Direction.UP) return SLOTS_UP;
        return SLOTS_SIDE;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (side != Direction.DOWN) return false;
        if (slot == CookingPotMenu.SLOT_OUTPUT) return true;
        return slot == CookingPotMenu.SLOT_WATER && stack.is(Items.BUCKET);
    }

    @Override public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }
    @Override public void clearContent() { this.items.clear(); }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putBoolean("HasWater", this.hasWater);
        output.putInt("RiceCount", this.riceCount);
        output.putInt("CookingProgress", this.cookingProgress);
        output.putInt("PortionsReady", this.portionsReady);
        output.putInt("ExtraNutrition", this.extraNutrition);
        output.putFloat("ExtraSaturation", this.extraSaturation);

        output.putInt("ExtraCount", this.extraIngredients.size());
        for (int i = 0; i < this.extraIngredients.size(); i++) {
            output.putString("Extra" + i, this.extraIngredients.get(i));
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.hasWater = input.getBooleanOr("HasWater", false);
        this.riceCount = input.getIntOr("RiceCount", 0);
        this.cookingProgress = input.getIntOr("CookingProgress", 0);
        this.portionsReady = input.getIntOr("PortionsReady", 0);
        this.extraNutrition = input.getIntOr("ExtraNutrition", 0);
        this.extraSaturation = input.getFloatOr("ExtraSaturation", 0.0F);

        this.extraIngredients.clear();
        int count = input.getIntOr("ExtraCount", 0);
        for (int i = 0; i < count; i++) {
            String ing = input.getStringOr("Extra" + i, "");
            if (!ing.isEmpty()) {
                this.extraIngredients.add(ing);
            }
        }
    }
}
