package com.wereworld.block.entity;

import com.wereworld.block.LargeGlassJarBlock;
import com.wereworld.block.RiceCropBlock;
import com.wereworld.menu.LargeGlassJarMenu;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class LargeGlassJarBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    private static final int[] SLOTS_UP = {LargeGlassJarMenu.SLOT_FOOD};
    private static final int[] SLOTS_SIDE = {LargeGlassJarMenu.SLOT_WATER};
    private static final int[] SLOTS_DOWN = {LargeGlassJarMenu.SLOT_WATER, LargeGlassJarMenu.SLOT_OUTPUT};
    public static final int CHECK_INTERVAL = 1200; // 1 minuto (60 segundos = 1200 ticks)

    private final NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
    private int timer = 0;
    private int cachedBonus = 0;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            LargeGlassJarBlock.JarStage st = getBlockState().getValue(LargeGlassJarBlock.STAGE);
            return switch (index) {
                case 0 -> st.ordinal();
                case 1 -> LargeGlassJarBlockEntity.this.timer;
                case 2 -> LargeGlassJarBlockEntity.this.cachedBonus;
                case 3 -> st == LargeGlassJarBlock.JarStage.READY ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 1) LargeGlassJarBlockEntity.this.timer = value;
            if (index == 2) LargeGlassJarBlockEntity.this.cachedBonus = value;
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public LargeGlassJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LARGE_GLASS_JAR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LargeGlassJarBlockEntity entity) {
        LargeGlassJarBlock.JarStage stage = state.getValue(LargeGlassJarBlock.STAGE);

        // Procesar entradas/salida desde la GUI del Frasco
        stage = entity.processMenuSlots(level, pos, state, stage);
        state = level.getBlockState(pos);

        // Actualizar bonificación ambiental periódicamente (cada 40 ticks) para mostrarla en la GUI
        if (level.getGameTime() % 40 == 0) {
            entity.cachedBonus = computeEnvBonus(level, pos);
        }

        if (stage != LargeGlassJarBlock.JarStage.CULTURE) {
            entity.timer = 0;
            return;
        }

        entity.timer++;
        if (entity.timer >= CHECK_INTERVAL) {
            entity.timer = 0;

            int roll = level.getRandom().nextInt(1000) + 1;
            int bonus = computeEnvBonus(level, pos);
            entity.cachedBonus = bonus;

            if (roll + bonus >= 1000) {
                // Éxito: La levadura salvaje ha colonizado el frasco
                level.setBlock(pos, state.setValue(LargeGlassJarBlock.STAGE, LargeGlassJarBlock.JarStage.READY), 3);
                ItemStack out = entity.items.get(LargeGlassJarMenu.SLOT_OUTPUT);
                if (out.isEmpty()) {
                    entity.items.set(LargeGlassJarMenu.SLOT_OUTPUT, new ItemStack(ModItems.WILD_YEAST.get(), 1));
                } else if (out.is(ModItems.WILD_YEAST.get()) && out.getCount() < out.getMaxStackSize()) {
                    out.grow(1);
                }
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.2F);

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
                            12, 0.25, 0.25, 0.25, 0.05);
                }
            }
            entity.setChanged();
        }
    }

    private LargeGlassJarBlock.JarStage processMenuSlots(Level level, BlockPos pos, BlockState state, LargeGlassJarBlock.JarStage stage) {
        // 1. Slot Agua: EMPTY -> WATER
        ItemStack waterStack = this.items.get(LargeGlassJarMenu.SLOT_WATER);
        if (stage == LargeGlassJarBlock.JarStage.EMPTY && !waterStack.isEmpty()) {
            if (waterStack.is(Items.WATER_BUCKET)) {
                this.items.set(LargeGlassJarMenu.SLOT_WATER, new ItemStack(Items.BUCKET));
                stage = LargeGlassJarBlock.JarStage.WATER;
                level.setBlock(pos, state.setValue(LargeGlassJarBlock.STAGE, stage), 3);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                this.setChanged();
            } else if (waterStack.is(Items.POTION)) {
                PotionContents contents = waterStack.get(DataComponents.POTION_CONTENTS);
                if (contents != null && contents.is(Potions.WATER)) {
                    this.items.set(LargeGlassJarMenu.SLOT_WATER, new ItemStack(Items.GLASS_BOTTLE));
                    stage = LargeGlassJarBlock.JarStage.WATER;
                    level.setBlock(pos, state.setValue(LargeGlassJarBlock.STAGE, stage), 3);
                    level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                    this.setChanged();
                }
            }
        }

        // 2. Slot Alimento: WATER -> CULTURE
        ItemStack foodStack = this.items.get(LargeGlassJarMenu.SLOT_FOOD);
        if (stage == LargeGlassJarBlock.JarStage.WATER && LargeGlassJarBlock.isCultureFood(foodStack)) {
            foodStack.shrink(1);
            stage = LargeGlassJarBlock.JarStage.CULTURE;
            level.setBlock(pos, level.getBlockState(pos).setValue(LargeGlassJarBlock.STAGE, stage), 3);
            level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.8F, 1.2F);
            this.setChanged();
        }

        // 3. Si el jugador recogió la levadura del slot de salida cuando estaba READY -> volver a EMPTY
        if (stage == LargeGlassJarBlock.JarStage.READY && this.items.get(LargeGlassJarMenu.SLOT_OUTPUT).isEmpty()) {
            stage = LargeGlassJarBlock.JarStage.EMPTY;
            level.setBlock(pos, level.getBlockState(pos).setValue(LargeGlassJarBlock.STAGE, stage), 3);
            this.setChanged();
        }

        return stage;
    }

    private static int computeEnvBonus(Level level, BlockPos pos) {
        int bonus = 0;
        Holder<Biome> biome = level.getBiome(pos);
        if (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_JUNGLE)) {
            bonus += 50;
        }
        int nearbyFactors = 0;
        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-5, -2, -5), pos.offset(5, 2, 5))) {
            BlockState bs = level.getBlockState(target);
            if (bs.is(BlockTags.CROPS) || bs.getBlock() instanceof RiceCropBlock) {
                nearbyFactors += 50;
            } else if (bs.is(Blocks.BEEHIVE) || bs.is(Blocks.BEE_NEST)) {
                nearbyFactors += 50;
            }
        }
        return Math.min(500, bonus + nearbyFactors);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.wereworld.large_glass_jar");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new LargeGlassJarMenu(containerId, playerInventory, this, this.dataAccess);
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
        if (slot == LargeGlassJarMenu.SLOT_WATER) return LargeGlassJarMenu.isWaterContainer(stack);
        if (slot == LargeGlassJarMenu.SLOT_FOOD) return LargeGlassJarBlock.isCultureFood(stack);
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
        if (slot == LargeGlassJarMenu.SLOT_OUTPUT) return true;
        return slot == LargeGlassJarMenu.SLOT_WATER && (stack.is(Items.BUCKET) || stack.is(Items.GLASS_BOTTLE));
    }

    @Override public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }
    @Override public void clearContent() { this.items.clear(); }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("Timer", this.timer);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.timer = input.getIntOr("Timer", 0);
    }
}
