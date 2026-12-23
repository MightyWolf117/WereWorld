package com.wereworld.block.entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.wereworld.block.FoundryBlock;
import com.wereworld.block.FoundryPart;
import com.wereworld.menu.FoundryMenu;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.MenuProvider;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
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

public class FoundryBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    private static final int[] SLOTS_UP = {3, 4, 5};
    private static final int[] SLOTS_SIDE = {0, 1};
    private static final int[] SLOTS_DOWN = {2, 6, 7};
    public static final int SOLID_FUEL_SLOT = 0;
    public static final int FLUID_IN_SLOT = 1;
    public static final int FLUID_OUT_SLOT = 2;
    public static final int INPUT_1_SLOT = 3;
    public static final int INPUT_2_SLOT = 4;
    public static final int INPUT_3_SLOT = 5;
    public static final int OUTPUT_1_SLOT = 6;
    public static final int OUTPUT_2_SLOT = 7;
    public static final int TOTAL_SLOTS = 8;

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);

    private int litTime;
    private int litDuration;
    private int cookingProgress;
    private int cookingTotalTime = 200;
    private int fluidAmount;
    private final int fluidCapacity = 4000;
    private float storedExperience;

    private final Map<UUID, Integer> standingPlayers = new HashMap<>();
    private int heatTickCounter = 0;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> FoundryBlockEntity.this.litTime;
                case 1 -> FoundryBlockEntity.this.litDuration;
                case 2 -> FoundryBlockEntity.this.cookingProgress;
                case 3 -> FoundryBlockEntity.this.cookingTotalTime;
                case 4 -> FoundryBlockEntity.this.fluidAmount;
                case 5 -> FoundryBlockEntity.this.fluidCapacity;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> FoundryBlockEntity.this.litTime = value;
                case 1 -> FoundryBlockEntity.this.litDuration = value;
                case 2 -> FoundryBlockEntity.this.cookingProgress = value;
                case 3 -> FoundryBlockEntity.this.cookingTotalTime = value;
                case 4 -> FoundryBlockEntity.this.fluidAmount = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public FoundryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOUNDRY.get(), pos, state);
    }

    public boolean isLit() {
        return this.litTime > 0;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FoundryBlockEntity entity) {
        boolean wasLit = entity.isLit();
        boolean changed = false;

        if (entity.litTime > 0) {
            entity.litTime--;
        }

        // 1. Manejo de fluidos (Cargar cubetas de lava en el tanque de combustible)
        ItemStack fluidIn = entity.items.get(FLUID_IN_SLOT);
        if (!fluidIn.isEmpty() && fluidIn.is(Items.LAVA_BUCKET) && entity.fluidAmount <= entity.fluidCapacity - 1000) {
            ItemStack fluidOut = entity.items.get(FLUID_OUT_SLOT);
            if (fluidOut.isEmpty() || (fluidOut.is(Items.BUCKET) && fluidOut.getCount() < fluidOut.getMaxStackSize())) {
                entity.fluidAmount += 1000;
                fluidIn.shrink(1);
                if (fluidOut.isEmpty()) {
                    entity.items.set(FLUID_OUT_SLOT, new ItemStack(Items.BUCKET));
                } else {
                    fluidOut.grow(1);
                }
                changed = true;
            }
        }

        // 2. Comprobar si hay una receta válida esperando fundición
        FoundryRecipeMatch match = entity.checkRecipe(level);

        if (match != null && entity.canOutput(match.result)) {
            if (entity.cookingTotalTime != match.cookTime) {
                entity.cookingTotalTime = match.cookTime;
            }
            // Si está apagado, intentar encender con combustible líquido o sólido
            if (!entity.isLit()) {
                if (entity.fluidAmount > 0) {
                    // Equivalencia vanilla de lava: 1,000 mB (1 cubeta) = 20,000 ticks (20 ticks por cada 1 mB)
                    int consumedMb = Math.min(10, entity.fluidAmount);
                    int burnTicks = consumedMb * 20;
                    entity.fluidAmount -= consumedMb;
                    entity.litTime = burnTicks;
                    entity.litDuration = burnTicks;
                    changed = true;
                } else {
                    ItemStack solidFuel = entity.items.get(SOLID_FUEL_SLOT);
                    if (!solidFuel.isEmpty()) {
                        int burn = getFuelBurnDuration(solidFuel);
                        if (burn > 0) {
                            entity.litTime = burn;
                            entity.litDuration = burn;
                            solidFuel.shrink(1);
                            changed = true;
                        }
                    }
                }
            }

            // Si está encendido, avanzar el progreso de fabricación
            if (entity.isLit()) {
                entity.cookingProgress++;
                if (entity.cookingProgress >= entity.cookingTotalTime) {
                    entity.cookingProgress = 0;
                    entity.craftRecipe(level, match);
                    changed = true;
                }
            } else {
                if (entity.cookingProgress > 0) {
                    entity.cookingProgress = Math.max(0, entity.cookingProgress - 2);
                }
            }
        } else {
            entity.cookingProgress = 0;
        }

        // Actualizar el estado LIT del bloque en el mundo
        if (wasLit != entity.isLit()) {
            changed = true;
            BlockState newState = state.setValue(FoundryBlock.LIT, entity.isLit());
            level.setBlock(pos, newState, 3);

            // Sincronizar también la mitad DERECHA
            if (state.getValue(FoundryBlock.PART) == FoundryPart.LEFT) {
                Direction facing = state.getValue(FoundryBlock.FACING);
                BlockPos rightPos = pos.relative(facing.getClockWise());
                BlockState rightState = level.getBlockState(rightPos);
                if (rightState.is(ModBlocks.FOUNDRY.get())) {
                    level.setBlock(rightPos, rightState.setValue(FoundryBlock.LIT, entity.isLit()), 3);
                }
            }
        }

        Direction facing = state.getValue(FoundryBlock.FACING);
        BlockPos rightPos = pos.relative(facing.getClockWise());

        // Comportamiento 1: Comprobación reactiva continua de agua en ambas mitades
        FoundryBlock.handleWaterInteraction(level, pos);
        FoundryBlock.handleWaterInteraction(level, rightPos);

        // Comportamiento 2: Si el jugador se para por más de 15 segundos (300 ticks)
        // encima, adquiere quemadura durante 8 segundos
        double minX = Math.min(pos.getX(), rightPos.getX());
        double maxX = Math.max(pos.getX(), rightPos.getX()) + 1.0;
        double minY = pos.getY() + 0.95;
        double maxY = pos.getY() + 1.25;
        double minZ = Math.min(pos.getZ(), rightPos.getZ());
        double maxZ = Math.max(pos.getZ(), rightPos.getZ()) + 1.0;
        AABB topBox = new AABB(minX, minY, minZ, maxX, maxY, maxZ);

        var playersOnTop = level.getEntitiesOfClass(Player.class, topBox);
        Set<UUID> currentStandingUuids = new HashSet<>();

        for (Player player : playersOnTop) {
            if (player.isCreative() || player.isSpectator()) {
                continue;
            }
            UUID uuid = player.getUUID();
            currentStandingUuids.add(uuid);
            int ticks = entity.standingPlayers.getOrDefault(uuid, 0) + 1;
            entity.standingPlayers.put(uuid, ticks);

            // 15 segundos = 300 ticks
            if (ticks >= 300) {
                player.igniteForSeconds(8.0F);
                if (level instanceof ServerLevel sl) {
                    player.hurtServer(sl, level.damageSources().hotFloor(), 1.0F);
                }
                if (level.getRandom().nextFloat() < 0.2F) {
                    level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_BURN, SoundSource.PLAYERS, 0.8F,
                            1.0F);
                }
            } else if (ticks % 20 == 0 && level instanceof ServerLevel sl) {
                // Alerta de calor progresivo
                sl.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 0.1, player.getZ(), 4, 0.1, 0.05,
                        0.1, 0.01);
            }
        }

        // Limpiar jugadores que ya no estén encima
        entity.standingPlayers.keySet().removeIf(uuid -> !currentStandingUuids.contains(uuid));

        // Comportamiento 3: Quema bloques inflamables a 3 bloques en cualquier
        // dirección
        entity.heatTickCounter++;
        if (entity.heatTickCounter >= 10) {
            entity.heatTickCounter = 0;
            burnFlammableSurroundings(level, pos, rightPos);
        }

        if (changed) {
            entity.setChanged();
        }
    }

    private static void burnFlammableSurroundings(Level level, BlockPos leftPos, BlockPos rightPos) {
        BlockPos center = level.getRandom().nextBoolean() ? leftPos : rightPos;
        int dx = level.getRandom().nextInt(7) - 3; // [-3, 3]
        int dy = level.getRandom().nextInt(7) - 3; // [-3, 3]
        int dz = level.getRandom().nextInt(7) - 3; // [-3, 3]
        BlockPos targetPos = center.offset(dx, dy, dz);

        BlockState targetState = level.getBlockState(targetPos);
        if (isFlammableBlock(level, targetPos, targetState)) {
            if (targetState.is(BlockTags.LEAVES) || targetState.is(BlockTags.WOOL_CARPETS)) {
                level.setBlock(targetPos, Blocks.FIRE.defaultBlockState(), 3);
                level.playSound(null, targetPos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.5F, 1.0F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FLAME, targetPos.getX() + 0.5, targetPos.getY() + 0.5,
                            targetPos.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.02);
                }
                return;
            }

            for (Direction dir : Direction.values()) {
                BlockPos firePos = targetPos.relative(dir);
                if (level.getBlockState(firePos).isAir()) {
                    level.setBlock(firePos, Blocks.FIRE.defaultBlockState(), 3);
                    level.playSound(null, firePos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4F, 1.0F);
                    if (level instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.FLAME, firePos.getX() + 0.5, firePos.getY() + 0.5,
                                firePos.getZ() + 0.5, 5, 0.1, 0.1, 0.1, 0.02);
                    }
                    break;
                }
            }
        }
    }

    private static boolean isFlammableBlock(Level level, BlockPos pos, BlockState state) {
        if (state.isAir() || state.is(ModBlocks.FOUNDRY.get())) {
            return false;
        }
        if (state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS) || state.is(BlockTags.LEAVES)
                || state.is(BlockTags.WOOL) || state.is(BlockTags.WOOL_CARPETS)
                || state.is(BlockTags.WOODEN_DOORS) || state.is(BlockTags.WOODEN_STAIRS)
                || state.is(BlockTags.WOODEN_SLABS) || state.is(BlockTags.WOODEN_FENCES)
                || state.is(BlockTags.WOODEN_PRESSURE_PLATES) || state.is(BlockTags.WOODEN_TRAPDOORS)
                || state.is(BlockTags.WOODEN_BUTTONS)) {
            return true;
        }
        for (Direction dir : Direction.values()) {
            if (state.isFlammable(level, pos, dir)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSolidFuel(ItemStack fuel) {
        return !fuel.isEmpty() && !fuel.is(Items.LAVA_BUCKET) && getFuelBurnDuration(fuel) > 0;
    }

    private static int getFuelBurnDuration(ItemStack fuel) {
        if (fuel.is(Items.COAL) || fuel.is(Items.CHARCOAL) || fuel.is(ModItems.BURNED_BIOMASS.get())) {
            return 1600; // 80s
        }
        if (fuel.is(Blocks.COAL_BLOCK.asItem()) || fuel.is(ModBlocks.CHARCOAL_BLOCK.get().asItem())) {
            return 16000; // 800s
        }
        if (fuel.is(Items.BLAZE_ROD)) {
            return 2400; // 120s
        }
        return 0;
    }

    private boolean canOutput(ItemStack result) {
        if (result.isEmpty())
            return false;
        for (int i = OUTPUT_1_SLOT; i <= OUTPUT_2_SLOT; i++) {
            ItemStack out = this.items.get(i);
            if (out.isEmpty())
                return true;
            if (ItemStack.isSameItemSameComponents(out, result)
                    && out.getCount() + result.getCount() <= out.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    private static final TagKey<Item> C_RAW_MATERIALS =
            ItemTags.create(Identifier.fromNamespaceAndPath("c", "raw_materials"));

    private void craftRecipe(Level level, FoundryRecipeMatch match) {
        // Consumir insumos según la receta
        match.consume(this.items);

        // Añadir resultado a las ranuras de salida (con bono de 1-3 para minerales brutos)
        ItemStack res = match.result.copy();
        int baseCount = Math.max(1, res.getCount());
        if (match.isRawOreBonus) {
            int bonusCount = 1 + level.getRandom().nextInt(3); // 1, 2 o 3 unidades por mineral bruto
            res.setCount(Math.min(res.getMaxStackSize(), bonusCount));
        }

        int producedCount = res.getCount();
        int remaining = producedCount;
        for (int i = OUTPUT_1_SLOT; i <= OUTPUT_2_SLOT; i++) {
            ItemStack out = this.items.get(i);
            if (out.isEmpty()) {
                this.items.set(i, res);
                remaining = 0;
                break;
            } else if (ItemStack.isSameItemSameComponents(out, res)) {
                int add = Math.min(res.getCount(), out.getMaxStackSize() - out.getCount());
                out.grow(add);
                res.shrink(add);
                remaining = res.getCount();
                if (res.isEmpty()) {
                    remaining = 0;
                    break;
                }
            }
        }

        int insertedCount = Math.max(0, producedCount - remaining);
        if (insertedCount > 0 && match.experience > 0.0F) {
            float xpGain = match.isRawOreBonus
                    ? match.experience * ((float) insertedCount / (float) baseCount)
                    : match.experience;
            this.storedExperience += xpGain;
        }
    }

    public float getStoredExperience() {
        return this.storedExperience;
    }

    public void awardStoredExperience(ServerPlayer player) {
        if (this.storedExperience <= 0.0F) {
            return;
        }
        if (player.level() instanceof ServerLevel serverLevel) {
            dropExperienceAt(serverLevel, player.position());
        }
    }

    public void dropStoredExperience(ServerLevel serverLevel, BlockPos pos) {
        if (this.storedExperience <= 0.0F) {
            return;
        }
        dropExperienceAt(serverLevel, Vec3.atCenterOf(pos));
    }

    private void dropExperienceAt(ServerLevel serverLevel, Vec3 pos) {
        int xpToAward = Mth.floor(this.storedExperience);
        float frac = Mth.frac(this.storedExperience);
        if (frac > 0.0F && serverLevel.getRandom().nextFloat() < frac) {
            xpToAward++;
        }
        if (xpToAward > 0) {
            ExperienceOrb.award(serverLevel, pos, xpToAward);
        }
        this.storedExperience = 0.0F;
        this.setChanged();
    }

    private record FoundryRecipeMatch(
            ItemStack result,
            int cookTime,
            boolean isRawOreBonus,
            float experience,
            java.util.function.Consumer<NonNullList<ItemStack>> consumer) {
        FoundryRecipeMatch(ItemStack result, float experience, java.util.function.Consumer<NonNullList<ItemStack>> consumer) {
            this(result, 200, false, experience, consumer);
        }

        void consume(NonNullList<ItemStack> list) {
            consumer.accept(list);
        }
    }

    private FoundryRecipeMatch checkRecipe(Level level) {
        ItemStack in1 = this.items.get(INPUT_1_SLOT);
        ItemStack in2 = this.items.get(INPUT_2_SLOT);

        // Receta 1: Acero (8 Lingotes de Hierro + 1 Bloque de Carbón / Carbón Vegetal)
        // -> 1 Lingote de Acero
        if (containsItem(in1, Items.IRON_INGOT, 8) && (containsItem(in2, Blocks.COAL_BLOCK.asItem(), 1)
                || containsItem(in2, ModBlocks.CHARCOAL_BLOCK.get().asItem(), 1))) {
            return new FoundryRecipeMatch(new ItemStack(ModItems.STEEL_INGOT.get(), 1), 2.0F, list -> {
                list.get(INPUT_1_SLOT).shrink(8);
                list.get(INPUT_2_SLOT).shrink(1);
            });
        }
        if (containsItem(in2, Items.IRON_INGOT, 8) && (containsItem(in1, Blocks.COAL_BLOCK.asItem(), 1)
                || containsItem(in1, ModBlocks.CHARCOAL_BLOCK.get().asItem(), 1))) {
            return new FoundryRecipeMatch(new ItemStack(ModItems.STEEL_INGOT.get(), 1), 2.0F, list -> {
                list.get(INPUT_2_SLOT).shrink(8);
                list.get(INPUT_1_SLOT).shrink(1);
            });
        }

        // Receta 2: Lingote de Galena (2 Lingotes de Acero + 1 Lingote de Plomo + 5 Polvo de Azufre) -> 1 Lingote de Galena
        int[] inputSlots = { INPUT_1_SLOT, INPUT_2_SLOT, INPUT_3_SLOT };
        for (int i : inputSlots) {
            if (containsItem(this.items.get(i), ModItems.STEEL_INGOT.get(), 2)) {
                for (int j : inputSlots) {
                    if (j != i && containsItem(this.items.get(j), ModItems.LEAD_INGOT.get(), 1)) {
                        for (int k : inputSlots) {
                            if (k != i && k != j && containsItem(this.items.get(k), ModItems.SULFUR_DUST.get(), 5)) {
                                return new FoundryRecipeMatch(new ItemStack(ModItems.GALENA_INGOT.get(), 1), 3.5F, list -> {
                                    list.get(i).shrink(2);
                                    list.get(j).shrink(1);
                                    list.get(k).shrink(5);
                                });
                            }
                        }
                    }
                }
            }
        }

        // Receta 2B: Oro Concentrado (8 Bloques de Oro + 64 Manzanas Doradas + 64 Zanahorias Doradas) -> 1 Oro Concentrado
        for (int i : inputSlots) {
            if (containsItem(this.items.get(i), Blocks.GOLD_BLOCK.asItem(), 8)) {
                for (int j : inputSlots) {
                    if (j != i && containsItem(this.items.get(j), Items.GOLDEN_APPLE, 64)) {
                        for (int k : inputSlots) {
                            if (k != i && k != j && containsItem(this.items.get(k), Items.GOLDEN_CARROT, 64)) {
                                return new FoundryRecipeMatch(new ItemStack(ModItems.CONCENTRATED_GOLD.get(), 1), 5.0F, list -> {
                                    list.get(i).shrink(8);
                                    list.get(j).shrink(64);
                                    list.get(k).shrink(64);
                                });
                            }
                        }
                    }
                }
            }
        }

        // Receta 3: Azufre Refinado (1 Mineral de Azufre -> 2 Polvo de Azufre, velocidad x2.5 = 80 ticks)
        for (int slot : inputSlots) {
            ItemStack s = this.items.get(slot);
            if (!s.isEmpty() && s.is(ModBlocks.SULFUR_ORE.get().asItem())) {
                return new FoundryRecipeMatch(new ItemStack(ModItems.SULFUR_DUST.get(), 2), 80, false, 0.5F,
                        list -> list.get(slot).shrink(1));
            }
        }

        // Receta 4: Bloques de almacenamiento de minerales crudos -> Bloque metálico (velocidad x2.5 = 80 ticks)
        for (int slot : inputSlots) {
            ItemStack s = this.items.get(slot);
            if (s.isEmpty()) continue;
            ItemStack blockResult = getRawStorageBlockResult(s);
            if (!blockResult.isEmpty()) {
                return new FoundryRecipeMatch(blockResult, 80, false, 6.3F, list -> list.get(slot).shrink(1));
            }
        }

        // Receta 5: Fundición de Minerales Base de WereWorld (1-3 lingotes por mineral bruto, velocidad x2.5 = 80 ticks)
        for (int slot : inputSlots) {
            ItemStack s = this.items.get(slot);
            if (!s.isEmpty()) {
                if (s.is(ModItems.RAW_SILVER.get())) {
                    return new FoundryRecipeMatch(new ItemStack(ModItems.SILVER_INGOT.get(), 1), 80, true, 0.8F,
                            list -> list.get(slot).shrink(1));
                }
                if (s.is(ModItems.RAW_LEAD.get())) {
                    return new FoundryRecipeMatch(new ItemStack(ModItems.LEAD_INGOT.get(), 1), 80, true, 0.8F,
                            list -> list.get(slot).shrink(1));
                }
            }
        }

        // Receta 6: Recetas estándar de horno vanilla para recursos no alimenticios (velocidad x2.5)
        // Si la entrada es un mineral bruto (hierro, oro, cobre, etc.), aplica bono de 1-3 unidades.
        if (level instanceof ServerLevel serverLevel) {
            for (int slot : inputSlots) {
                ItemStack s = this.items.get(slot);
                if (s.isEmpty() || s.has(DataComponents.FOOD)) continue;

                SingleRecipeInput recipeInput = new SingleRecipeInput(s);
                RecipeHolder<SmeltingRecipe> match = serverLevel.recipeAccess()
                        .getRecipeFor(RecipeType.SMELTING, recipeInput, serverLevel)
                        .orElse(null);

                if (match != null) {
                    SmeltingRecipe recipe = match.value();
                    if (recipe.category() == CookingBookCategory.FOOD) continue;

                    ItemStack baseResult = recipe.assemble(recipeInput);
                    if (baseResult.isEmpty() || baseResult.has(DataComponents.FOOD)) continue;

                    int fastTime = Math.max(1, Math.round(recipe.cookingTime() / 2.5F));
                    boolean isRawOre = isRawOreItem(s);
                    float exp = Math.max(0.0F, recipe.experience());
                    return new FoundryRecipeMatch(baseResult, fastTime, isRawOre, exp,
                            list -> list.get(slot).shrink(1));
                }
            }
        }

        return null;
    }

    private static ItemStack getRawStorageBlockResult(ItemStack stack) {
        if (stack.is(Blocks.RAW_IRON_BLOCK.asItem())) return new ItemStack(Blocks.IRON_BLOCK, 1);
        if (stack.is(Blocks.RAW_GOLD_BLOCK.asItem())) return new ItemStack(Blocks.GOLD_BLOCK, 1);
        if (stack.is(Blocks.RAW_COPPER_BLOCK.asItem())) return new ItemStack(
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("copper_block")), 1);
        if (stack.is(ModBlocks.RAW_SILVER_BLOCK.get().asItem())) return new ItemStack(ModBlocks.SILVER_BLOCK.get(), 1);
        if (stack.is(ModBlocks.RAW_LEAD_BLOCK.get().asItem())) return new ItemStack(ModBlocks.LEAD_BLOCK.get(), 1);
        return ItemStack.EMPTY;
    }

    private static boolean isRawOreItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(Items.RAW_IRON) || stack.is(Items.RAW_GOLD) || stack.is(Items.RAW_COPPER)
                || stack.is(ModItems.RAW_SILVER.get()) || stack.is(ModItems.RAW_LEAD.get())
                || stack.is(C_RAW_MATERIALS)) {
            return true;
        }
        return stack.getItem().getDescriptionId().contains("raw_");
    }

    private static boolean containsItem(ItemStack stack, Item item, int count) {
        return !stack.isEmpty() && stack.is(item) && stack.getCount() >= count;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("LitTime", this.litTime);
        output.putInt("LitDuration", this.litDuration);
        output.putInt("CookingProgress", this.cookingProgress);
        output.putInt("CookingTotalTime", this.cookingTotalTime);
        output.putInt("FluidAmount", this.fluidAmount);
        output.putFloat("StoredExperience", this.storedExperience);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.litTime = input.getIntOr("LitTime", 0);
        this.litDuration = input.getIntOr("LitDuration", 0);
        this.cookingProgress = input.getIntOr("CookingProgress", 0);
        this.cookingTotalTime = input.getIntOr("CookingTotalTime", 200);
        this.fluidAmount = input.getIntOr("FluidAmount", 0);
        this.storedExperience = input.getFloatOr("StoredExperience", 0.0F);
    }

    @Override
    public int getContainerSize() {
        return TOTAL_SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty())
                return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) {
            this.setChanged();
        }
        return removed;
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
        return switch (slot) {
            case SOLID_FUEL_SLOT -> isSolidFuel(stack);
            case FLUID_IN_SLOT -> stack.is(Items.LAVA_BUCKET);
            case INPUT_1_SLOT, INPUT_2_SLOT, INPUT_3_SLOT ->
                    !stack.has(DataComponents.FOOD) || stack.is(Items.GOLDEN_APPLE) || stack.is(Items.GOLDEN_CARROT);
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
        if (side == Direction.DOWN) return false;
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (side == Direction.DOWN) {
            return slot == FLUID_OUT_SLOT || slot == OUTPUT_1_SLOT || slot == OUTPUT_2_SLOT;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.wereworld.foundry");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FoundryMenu(containerId, playerInventory, this, this.dataAccess);
    }
}
