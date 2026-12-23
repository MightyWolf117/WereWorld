package com.wereworld.block.entity;

import com.wereworld.block.BreadOvenBlock;
import com.wereworld.menu.BreadOvenMenu;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class BreadOvenBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    private static final int[] SLOTS_UP = {0};
    private static final int[] SLOTS_SIDE = {1};
    private static final int[] SLOTS_DOWN = {2};
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int TOTAL_SLOTS = 3;

    public static final int COOK_TIME = 200; // 10 segundos

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private int litTime = 0;
    private int litDuration = 0;
    private int cookingProgress = 0;
    private float storedExperience = 0.0F;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> BreadOvenBlockEntity.this.litTime;
                case 1 -> BreadOvenBlockEntity.this.litDuration;
                case 2 -> BreadOvenBlockEntity.this.cookingProgress;
                case 3 -> COOK_TIME;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> BreadOvenBlockEntity.this.litTime = value;
                case 1 -> BreadOvenBlockEntity.this.litDuration = value;
                case 2 -> BreadOvenBlockEntity.this.cookingProgress = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public BreadOvenBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BREAD_OVEN.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BreadOvenBlockEntity entity) {
        boolean wasLit = entity.isLit();
        boolean changed = false;

        // 1. Reducción de tiempo de combustible
        if (entity.isLit()) {
            entity.litTime--;

            // Efecto térmico ambiental: Elimina la congelación de entidades en radio de 4 bloques
            if (entity.litTime % 10 == 0) {
                AABB warmthRadius = new AABB(pos).inflate(4.0);
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, warmthRadius)) {
                    if (target.getTicksFrozen() > 0) {
                        target.setTicksFrozen(0);
                    }
                }
            }
        }

        ItemStack input = entity.items.get(SLOT_INPUT);
        ItemStack fuel = entity.items.get(SLOT_FUEL);
        ItemStack output = entity.items.get(SLOT_OUTPUT);

        // 2. Comprobar si hay una receta válida para cocinar
        ItemStack recipeOutput = entity.getRecipeResult(level, input);
        boolean canCook = recipeOutput != null && entity.canOutput(output, recipeOutput);

        // 3. Encender combustible si está apagado pero hay trabajo
        if (!entity.isLit() && canCook && !fuel.isEmpty()) {
            int burn = getFuelBurnDuration(fuel);
            if (burn > 0) {
                entity.litTime = burn;
                entity.litDuration = burn;
                fuel.shrink(1);
                changed = true;
            }
        }

        // 4. Proceso de horneado
        if (entity.isLit() && canCook) {
            entity.cookingProgress++;
            if (entity.cookingProgress >= COOK_TIME) {
                entity.cookingProgress = 0;
                input.shrink(1);

                if (output.isEmpty()) {
                    entity.items.set(SLOT_OUTPUT, recipeOutput.copy());
                } else {
                    output.grow(recipeOutput.getCount());
                }
                entity.storedExperience += entity.getRecipeExperience(level, input);

                level.playSound(null, pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.8F, 1.0F);
                changed = true;
            }
        } else {
            if (entity.cookingProgress != 0) {
                entity.cookingProgress = 0;
                changed = true;
            }
        }

        // 5. Actualizar estado de bloque LIT si cambió
        if (wasLit != entity.isLit()) {
            changed = true;
            level.setBlock(pos, state.setValue(BreadOvenBlock.LIT, entity.isLit()), 3);
        }

        if (changed) {
            entity.setChanged();
        }
    }

    public boolean isLit() {
        return this.litTime > 0;
    }

    private @Nullable ItemStack getRecipeResult(Level level, ItemStack input) {
        if (input.isEmpty()) return null;

        // Receta especial directa: Trigo crudo en horno de pan -> 2 Panes (x2)
        if (input.is(Items.WHEAT)) {
            return new ItemStack(Items.BREAD, 2);
        }

        // Búsqueda en recetas de fundición / horneado vanilla
        if (level instanceof ServerLevel serverLevel) {
            SingleRecipeInput recipeInput = new SingleRecipeInput(input);
            RecipeHolder<SmeltingRecipe> match = serverLevel.recipeAccess()
                    .getRecipeFor(RecipeType.SMELTING, recipeInput, serverLevel)
                    .orElse(null);

            if (match != null) {
                ItemStack baseResult = match.value().assemble(recipeInput);
                if (isBakeryProduct(baseResult) || isBakeryProduct(input)) {
                    // Multiplicador x2 para todas las recetas de panadería y masas
                    ItemStack doubleResult = baseResult.copy();
                    doubleResult.setCount(Math.min(doubleResult.getMaxStackSize(), baseResult.getCount() * 2));
                    return doubleResult;
                }
                return baseResult;
            }
        }

        return null;
    }

    public static boolean isBakeryProduct(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item == Items.BREAD || item == Items.COOKIE
                || item == Items.PUMPKIN_PIE || item == Items.CAKE
                || item == Items.BAKED_POTATO || item == Items.WHEAT
                || stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)
                || item.getDescriptionId().contains("bread")
                || item.getDescriptionId().contains("roll")
                || item.getDescriptionId().contains("cookie")
                || item.getDescriptionId().contains("pie")
                || item.getDescriptionId().contains("pastry")
                || item.getDescriptionId().contains("dough");
    }

    private boolean canOutput(ItemStack currentOut, ItemStack result) {
        if (currentOut.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(currentOut, result)
                && currentOut.getCount() + result.getCount() <= currentOut.getMaxStackSize();
    }

    public static int getFuelBurnDuration(ItemStack fuel) {
        if (fuel.is(Items.COAL) || fuel.is(Items.CHARCOAL) || fuel.is(ModItems.BURNED_BIOMASS.get())) {
            return 1600;
        }
        if (fuel.is(Blocks.COAL_BLOCK.asItem()) || fuel.is(ModBlocks.CHARCOAL_BLOCK.get().asItem())) {
            return 16000;
        }
        if (fuel.is(Items.BLAZE_ROD)) {
            return 2400;
        }
        if (fuel.is(ItemTags.PLANKS) || fuel.is(ItemTags.LOGS)) {
            return 300;
        }
        if (fuel.is(Items.STICK)) {
            return 100;
        }
        return 0;
    }

    private float getRecipeExperience(Level level, ItemStack input) {
        if (input.is(Items.WHEAT)) return 0.35F;
        if (level instanceof ServerLevel serverLevel) {
            SingleRecipeInput recipeInput = new SingleRecipeInput(input);
            var match = serverLevel.recipeAccess().getRecipeFor(RecipeType.SMELTING, recipeInput, serverLevel);
            if (match.isPresent()) {
                return Math.max(0.0F, match.get().value().experience());
            }
        }
        return 0.0F;
    }

    public float getStoredExperience() {
        return this.storedExperience;
    }

    public void awardStoredExperience(ServerPlayer player) {
        if (this.storedExperience <= 0.0F) return;
        if (player.level() instanceof ServerLevel sl) {
            dropExperienceAt(sl, player.position());
        }
    }

    public void dropStoredExperience(ServerLevel sl, BlockPos pos) {
        if (this.storedExperience <= 0.0F) return;
        dropExperienceAt(sl, Vec3.atCenterOf(pos));
    }

    private void dropExperienceAt(ServerLevel sl, Vec3 pos) {
        int xp = Mth.floor(this.storedExperience);
        float frac = Mth.frac(this.storedExperience);
        if (frac > 0.0F && sl.getRandom().nextFloat() < frac) {
            xp++;
        }
        if (xp > 0) {
            ExperienceOrb.award(sl, pos, xp);
        }
        this.storedExperience = 0.0F;
        this.setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.wereworld.bread_oven");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BreadOvenMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("LitTime", this.litTime);
        output.putInt("LitDuration", this.litDuration);
        output.putInt("CookingProgress", this.cookingProgress);
        output.putFloat("StoredExperience", this.storedExperience);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.litTime = input.getIntOr("LitTime", 0);
        this.litDuration = input.getIntOr("LitDuration", 0);
        this.cookingProgress = input.getIntOr("CookingProgress", 0);
        this.storedExperience = input.getFloatOr("StoredExperience", 0.0F);
    }

    @Override
    public int getContainerSize() {
        return TOTAL_SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : this.items) {
            if (!s.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack res = ContainerHelper.removeItem(this.items, slot, amount);
        if (!res.isEmpty()) this.setChanged();
        return res;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize(stack)) {
            stack.setCount(this.getMaxStackSize(stack));
        }
        this.setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (slot == SLOT_FUEL) return getFuelBurnDuration(stack) > 0;
        if (slot == SLOT_INPUT) {
            if (this.level != null) return getRecipeResult(this.level, stack) != null;
            return isBakeryProduct(stack);
        }
        return false;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) return SLOTS_DOWN;
        if (side == Direction.UP) return SLOTS_UP;
        return SLOTS_SIDE;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        if (side == Direction.DOWN) return false;
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && slot == SLOT_OUTPUT;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }
}
