package com.wereworld.block.entity;

import com.wereworld.block.FermentationBarrelBlock;
import com.wereworld.block.FoundryBlock;
import com.wereworld.menu.FermentationBarrelMenu;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class FermentationBarrelBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int SLOT_WATER = 0;
    public static final int SLOT_CARB = 1;
    public static final int SLOT_YEAST_INPUT = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int TOTAL_SLOTS = 4;

    private static final int[] SLOTS_UP = {SLOT_WATER, SLOT_CARB, SLOT_YEAST_INPUT};
    private static final int[] SLOTS_SIDE = {SLOT_WATER, SLOT_CARB, SLOT_YEAST_INPUT};
    private static final int[] SLOTS_DOWN = {SLOT_WATER, SLOT_OUTPUT};

    public static final int MAX_PROGRESS = 200; // 10 segundos por ciclo (200 ticks)

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private int progress = 0;
    private int heatStatus = 0; // 0: Frío, 1: Óptimo, 2: Sobrecalentado (< 3 bloques)
    private int mode = 0; // 0: Oxigenación (multiplicación), 1: Fermentación (alcohol/gas)
    private int waterLevel = 0; // 0 a 3 cargas

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> FermentationBarrelBlockEntity.this.progress;
                case 1 -> MAX_PROGRESS;
                case 2 -> FermentationBarrelBlockEntity.this.heatStatus;
                case 3 -> FermentationBarrelBlockEntity.this.mode;
                case 4 -> FermentationBarrelBlockEntity.this.waterLevel;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> FermentationBarrelBlockEntity.this.progress = value;
                case 2 -> FermentationBarrelBlockEntity.this.heatStatus = value;
                case 3 -> FermentationBarrelBlockEntity.this.mode = value;
                case 4 -> FermentationBarrelBlockEntity.this.waterLevel = value;
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public FermentationBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTATION_BARREL.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FermentationBarrelBlockEntity entity) {
        // 1. Detección Térmica de fuentes de calor en radio 5 (cada 20 ticks escalonado por posición)
        if ((level.getGameTime() + Math.abs(pos.hashCode())) % 20 == 0) {
            entity.updateHeatStatus(level, pos);
        }

        // 2. Carga de Agua desde el slot 0 (solo consume envases individuales)
        ItemStack waterSlot = entity.items.get(SLOT_WATER);
        if (entity.waterLevel < 3 && !waterSlot.isEmpty() && waterSlot.getCount() == 1) {
            if (waterSlot.is(Items.WATER_BUCKET)) {
                entity.waterLevel = 3;
                entity.items.set(SLOT_WATER, new ItemStack(Items.BUCKET));
                entity.setChanged();
            } else if (waterSlot.is(Items.POTION)) {
                PotionContents contents = waterSlot.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
                if (contents != null && contents.is(Potions.WATER)) {
                    entity.waterLevel = Math.min(3, entity.waterLevel + 1);
                    entity.items.set(SLOT_WATER, new ItemStack(Items.GLASS_BOTTLE));
                    entity.setChanged();
                }
            }
        }

        // 3. Mecánica de Sobrecalentamiento (< 3 bloques de una fuente de calor)
        if (entity.heatStatus == 2) {
            ItemStack yeastIn = entity.items.get(SLOT_YEAST_INPUT);
            if (!yeastIn.isEmpty() && isYeastItem(yeastIn)) {
                // Se quema la levadura por calor excesivo directo
                yeastIn.shrink(1);
                ItemStack carb = entity.items.get(SLOT_CARB);
                if (!carb.isEmpty()) {
                    carb.shrink(1);
                }
                entity.waterLevel = Math.max(0, entity.waterLevel - 1);
                entity.progress = 0;

                // Genera Biomasa Quemada en la salida
                ItemStack out = entity.items.get(SLOT_OUTPUT);
                if (out.isEmpty()) {
                    entity.items.set(SLOT_OUTPUT, new ItemStack(ModItems.BURNED_BIOMASS.get(), 1));
                } else if (out.is(ModItems.BURNED_BIOMASS.get()) && out.getCount() < out.getMaxStackSize()) {
                    out.grow(1);
                }

                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                            pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                            8, 0.2, 0.2, 0.2, 0.05);
                }
                entity.setChanged();
            }
            return;
        }

        // 4. Si la temperatura es óptima (heatStatus == 1): Procesa según Modo
        if (entity.heatStatus == 1 && entity.waterLevel > 0) {
            ItemStack carb = entity.items.get(SLOT_CARB);
            ItemStack yeastIn = entity.items.get(SLOT_YEAST_INPUT);
            ItemStack output = entity.items.get(SLOT_OUTPUT);

            if (isCarbohydrate(carb) && !yeastIn.isEmpty()) {
                ItemStack targetResult = entity.determineCycleOutput(yeastIn);

                if (targetResult != null && entity.canOutput(output, targetResult)) {
                    entity.progress++;

                    // Efectos de fermentación / oxigenación activa
                    if (entity.progress % 40 == 0 && level instanceof ServerLevel serverLevel) {
                        if (entity.mode == 0) {
                            // Oxigenación: vapor sutil
                            serverLevel.sendParticles(ParticleTypes.CLOUD,
                                    pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                                    2, 0.1, 0.1, 0.1, 0.01);
                        } else {
                            // Fermentación: burbujas de alcohol y gas
                            serverLevel.sendParticles(ParticleTypes.BUBBLE_POP,
                                    pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                                    4, 0.15, 0.15, 0.15, 0.02);
                        }
                    }

                    if (entity.progress >= MAX_PROGRESS) {
                        entity.progress = 0;
                        entity.waterLevel--;
                        carb.shrink(1);

                        // En modo Fermentación o al generar licor, consume inóculo
                        if (entity.mode == 1) {
                            yeastIn.shrink(1);
                        } else {
                            // En modo Oxigenación (aeróbico): solo 33% probabilidad de gastar inóculo
                            if (level.getRandom().nextInt(3) == 0) {
                                yeastIn.shrink(1);
                            }
                        }

                        // Coloca resultado en casilla de fermentación / salida
                        if (output.isEmpty()) {
                            entity.items.set(SLOT_OUTPUT, targetResult.copy());
                        } else {
                            output.grow(targetResult.getCount());
                        }

                        level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.9F, 1.1F);
                        entity.setChanged();
                    }
                    return;
                }
            }
        }

        if (entity.progress != 0) {
            entity.progress = 0;
            entity.setChanged();
        }
    }

    private void updateHeatStatus(Level level, BlockPos pos) {
        double minDistance = Double.MAX_VALUE;

        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-5, -2, -5), pos.offset(5, 2, 5))) {
            BlockState bs = level.getBlockState(target);
            boolean isHeatSource = false;

            if (bs.is(Blocks.FIRE) || bs.is(Blocks.SOUL_FIRE) || bs.is(Blocks.LAVA)
                    || bs.is(Blocks.MAGMA_BLOCK) || bs.is(Blocks.TORCH) || bs.is(Blocks.WALL_TORCH)
                    || bs.is(Blocks.SOUL_TORCH) || bs.is(Blocks.SOUL_WALL_TORCH)) {
                isHeatSource = true;
            } else if (bs.is(Blocks.CAMPFIRE) || bs.is(Blocks.SOUL_CAMPFIRE)) {
                isHeatSource = bs.getValue(CampfireBlock.LIT);
            } else if (bs.getBlock() instanceof FoundryBlock) {
                isHeatSource = bs.getValue(FoundryBlock.LIT);
            } else if (bs.getBlock() instanceof AbstractFurnaceBlock) {
                isHeatSource = bs.getValue(AbstractFurnaceBlock.LIT);
            } else if (bs.getBlock() instanceof com.wereworld.block.BreadOvenBlock) {
                isHeatSource = bs.getValue(com.wereworld.block.BreadOvenBlock.LIT);
            }

            if (isHeatSource) {
                double dist = Math.sqrt(pos.distSqr(target));
                if (dist < minDistance) {
                    minDistance = dist;
                }
            }
        }

        if (minDistance < 3.0) {
            this.heatStatus = 2; // ¡Sobrecalentado! Menos de 3 bloques
        } else if (minDistance <= 5.5) {
            this.heatStatus = 1; // Temperatura Óptima (3 a 5 bloques)
        } else {
            this.heatStatus = 0; // Demasiado frío (> 5 bloques o sin fuente)
        }
    }

    private @Nullable ItemStack determineCycleOutput(ItemStack yeastIn) {
        if (this.mode == 0) {
            // Modo Oxigenación: Genera Cultivo de Levadura (multiplicación biológica)
            if (yeastIn.is(ModItems.WILD_YEAST.get()) || yeastIn.is(ModItems.YEAST_CULTURE.get())) {
                return new ItemStack(ModItems.YEAST_CULTURE.get(), 1);
            }
        } else {
            // Modo Fermentación:
            // Ciclo 1: Con Levadura Salvaje o Cultivo -> Levadura Fresca (panadería)
            if (yeastIn.is(ModItems.WILD_YEAST.get()) || yeastIn.is(ModItems.YEAST_CULTURE.get())) {
                return new ItemStack(ModItems.FRESH_YEAST.get(), 1);
            }
            // Ciclo 2: Con Levadura Fresca en inóculo -> Levadura para Licor (bebidas)
            if (yeastIn.is(ModItems.FRESH_YEAST.get())) {
                return new ItemStack(ModItems.BREWER_YEAST.get(), 1);
            }
        }
        return null;
    }

    private boolean canOutput(ItemStack currentOut, ItemStack result) {
        if (currentOut.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(currentOut, result)
                && currentOut.getCount() + result.getCount() <= currentOut.getMaxStackSize();
    }

    public static boolean isCarbohydrate(ItemStack stack) {
        if (stack.isEmpty()) return false;
        // Rechazar carnes, pescados, huevos y derivados animales
        if (stack.is(ItemTags.MEAT) || stack.is(ItemTags.FISHES)) return false;
        Item item = stack.getItem();
        if (item == Items.EGG || item == Items.CHICKEN || item == Items.COOKED_CHICKEN
                || item == Items.BEEF || item == Items.COOKED_BEEF
                || item == Items.PORKCHOP || item == Items.COOKED_PORKCHOP
                || item == Items.MUTTON || item == Items.COOKED_MUTTON
                || item == Items.RABBIT || item == Items.COOKED_RABBIT
                || item == Items.LEATHER || item == Items.FEATHER
                || item == ModItems.ALPHA_WEREWOLF_MEAT.get()
                || item == ModItems.WEREWOLF_REMAINS.get()) {
            return false;
        }

        // Aceptar carbohidratos, granos, azúcares, tubérculos y frutas
        return stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)
                || item == Items.WHEAT || item == Items.SUGAR
                || item == Items.POTATO || item == Items.BAKED_POTATO
                || item == Items.APPLE || item == Items.SWEET_BERRIES
                || item == Items.MELON_SLICE || item == Items.CARROT
                || item == Items.BEETROOT || item == Items.BREAD
                || item == ModItems.RICE.get() || item == ModItems.HARVESTED_RICE.get();
    }

    public static boolean isYeastItem(ItemStack stack) {
        return stack.is(ModItems.WILD_YEAST.get()) || stack.is(ModItems.YEAST_CULTURE.get())
                || stack.is(ModItems.FRESH_YEAST.get()) || stack.is(ModItems.BREWER_YEAST.get());
    }

    public void toggleMode() {
        this.mode = this.mode == 0 ? 1 : 0;
        this.progress = 0;
        if (this.level != null) {
            BlockState state = this.getBlockState();
            if (state.hasProperty(FermentationBarrelBlock.OPEN)) {
                this.level.setBlock(this.worldPosition, state.setValue(FermentationBarrelBlock.OPEN, this.mode == 0), 3);
            }
        }
        this.setChanged();
    }

    public ContainerData getDataAccess() {
        return this.dataAccess;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.wereworld.fermentation_barrel");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FermentationBarrelMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("Progress", this.progress);
        output.putInt("HeatStatus", this.heatStatus);
        output.putInt("Mode", this.mode);
        output.putInt("WaterLevel", this.waterLevel);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.progress = input.getIntOr("Progress", 0);
        this.heatStatus = input.getIntOr("HeatStatus", 0);
        this.mode = input.getIntOr("Mode", 0);
        this.waterLevel = input.getIntOr("WaterLevel", 0);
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
        if (slot == SLOT_WATER) return com.wereworld.menu.LargeGlassJarMenu.isWaterContainer(stack);
        if (slot == SLOT_CARB) return isCarbohydrate(stack);
        if (slot == SLOT_YEAST_INPUT) return isYeastItem(stack);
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
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (side != Direction.DOWN) return false;
        if (slot == SLOT_OUTPUT) return true;
        return slot == SLOT_WATER && (stack.is(Items.BUCKET) || stack.is(Items.GLASS_BOTTLE));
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
