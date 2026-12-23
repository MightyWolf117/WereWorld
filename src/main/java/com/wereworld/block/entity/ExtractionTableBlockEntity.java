package com.wereworld.block.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.wereworld.menu.ExtractionTableMenu;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModPotions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ExtractionTableBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int SLOT_FUEL = 0;
    public static final int SLOT_INGREDIENT = 1;
    public static final int SLOT_BOTTLE_1 = 2;
    public static final int SLOT_BOTTLE_2 = 3;
    public static final int SLOT_BOTTLE_3 = 4;
    public static final int TOTAL_SLOTS = 5;

    private static final int[] SLOTS_UP = {SLOT_INGREDIENT};
    private static final int[] SLOTS_SIDE = {SLOT_FUEL, SLOT_BOTTLE_1, SLOT_BOTTLE_2, SLOT_BOTTLE_3};
    private static final int[] SLOTS_DOWN = {SLOT_BOTTLE_1, SLOT_BOTTLE_2, SLOT_BOTTLE_3};

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);

    private int fuel;
    public static final int MAX_FUEL = 3; // 3 polvo de azufre para capacidad completa
    private int extractionProgress;
    private final int extractionTotalTime = 400; // 20 segundos de destilación mágica

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> ExtractionTableBlockEntity.this.fuel;
                case 1 -> MAX_FUEL;
                case 2 -> ExtractionTableBlockEntity.this.extractionProgress;
                case 3 -> ExtractionTableBlockEntity.this.extractionTotalTime;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> ExtractionTableBlockEntity.this.fuel = value;
                case 2 -> ExtractionTableBlockEntity.this.extractionProgress = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public ExtractionTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXTRACTION_TABLE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ExtractionTableBlockEntity entity) {
        boolean changed = false;

        // 1. Carga de combustible: 1 polvo de azufre = 1 unidad de combustible (hasta 3/3)
        ItemStack fuelStack = entity.items.get(SLOT_FUEL);
        if (!fuelStack.isEmpty() && fuelStack.is(ModItems.SULFUR_DUST.get()) && entity.fuel < MAX_FUEL) {
            entity.fuel++;
            fuelStack.shrink(1);
            changed = true;
        }

        // 2. Comprobación y ejecución de recetas
        ExtractionRecipe recipe = entity.getMatchingRecipe();

        if (recipe != null) {
            entity.extractionProgress++;
            if (entity.extractionProgress >= entity.extractionTotalTime) {
                entity.extractionProgress = 0;
                entity.executeRecipe(recipe);
                changed = true;
            }
        } else {
            entity.extractionProgress = 0;
        }

        if (changed) {
            entity.setChanged();
        }
    }

    private record ExtractionRecipe(int requiredFuel, java.util.function.Consumer<ExtractionTableBlockEntity> action) {}

    private ExtractionRecipe getMatchingRecipe() {
        ItemStack ingredient = this.items.get(SLOT_INGREDIENT);
        if (ingredient.isEmpty()) return null;

        // Receta 1: Vial de Sangre de Licántropo (Carne Alfa + 3 pociones raras, consume TODO el combustible = 3)
        if (ingredient.is(ModItems.ALPHA_WEREWOLF_MEAT.get())) {
            if (this.fuel >= MAX_FUEL && hasAnyAwkwardPotion()) {
                return new ExtractionRecipe(MAX_FUEL, entity -> {
                    entity.fuel = 0;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isAwkwardPotion(b)) {
                            entity.items.set(slot, new ItemStack(ModItems.WEREWOLF_BLOOD_VIAL.get()));
                        }
                    }
                });
            }
            return null;
        }

        // Receta 2: Poción de Resistencia a la Licantropía (Wolfsbane + Poción Rara, consume 1 de combustible mínimo)
        if (ingredient.is(ModItems.WOLFSBANE.get())) {
            if (this.fuel >= 1 && hasAnyAwkwardPotion()) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isAwkwardPotion(b)) {
                            entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.LYCANTHROPY_RESISTANCE));
                        }
                    }
                });
            }
            return null;
        }

        // Receta 3: Veneno de Plata (Lingote de Plata + Poción Rara, consume 1 combustible)
        if (ingredient.is(ModItems.SILVER_INGOT.get())) {
            if (this.fuel >= 1 && hasAnyAwkwardPotion()) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isAwkwardPotion(b)) {
                            entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.SILVER_POISON));
                        }
                    }
                });
            }
            return null;
        }

        // Receta 4: Camuflaje Canino (Restos de Licántropo + Poción Rara, consume 1 combustible)
        if (ingredient.is(ModItems.WEREWOLF_REMAINS.get())) {
            if (this.fuel >= 1 && hasAnyAwkwardPotion()) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isAwkwardPotion(b)) {
                            entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.CANINE_CAMOUFLAGE));
                        }
                    }
                });
            }
            return null;
        }

        // Receta 5: Poción de Infección de Licantropía (Carne de Licántropo + Poción Rara, consume 2 combustibles)
        if (ingredient.is(ModItems.WEREWOLF_MEAT.get())) {
            if (this.fuel >= 2 && hasAnyAwkwardPotion()) {
                return new ExtractionRecipe(2, entity -> {
                    entity.fuel -= 2;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isAwkwardPotion(b)) {
                            entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.LYCANTHROPY_INFECTION));
                        }
                    }
                });
            }
            return null;
        }

        // Receta 6A: Paso 1 Prisa Minera (64 Azúcar + Botellas de Agua -> Infusión Azucarada) o directo si hay Bloque de Miel abajo
        if (ingredient.is(Items.SUGAR) && ingredient.getCount() >= 64 && this.fuel >= 1) {
            int honeySlot = findSlotInBottles(Items.HONEY_BLOCK, 1);
            if (hasAnyWaterBottle()) {
                if (honeySlot >= 0) {
                    return new ExtractionRecipe(1, entity -> {
                        entity.fuel--;
                        entity.items.get(SLOT_INGREDIENT).shrink(64);
                        entity.items.get(honeySlot).shrink(1);
                        for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                            ItemStack b = entity.items.get(slot);
                            if (isWaterBottle(b)) {
                                entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.MINING_HASTE));
                            }
                        }
                    });
                }
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(64);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isWaterBottle(b)) {
                            entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.SUGAR_INFUSION));
                        }
                    }
                });
            }
            return null;
        }
        // Receta 6B: Paso 2 Prisa Minera (Bloque de Miel + Infusión Azucarada -> Prisa Minera V 5:00) o directo con 64 Azúcar abajo
        if (ingredient.is(Items.HONEY_BLOCK) && this.fuel >= 1) {
            int sugarSlot = findSlotInBottles(Items.SUGAR, 64);
            if (sugarSlot >= 0 && hasAnyWaterBottle()) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    entity.items.get(sugarSlot).shrink(64);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isWaterBottle(b)) {
                            entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.MINING_HASTE));
                        }
                    }
                });
            }
            if (hasAnySugarInfusion()) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isSugarInfusion(b)) {
                            entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.MINING_HASTE));
                        }
                    }
                });
            }
            return null;
        }

        // Receta 6C: Poción de Suerte Mejorada (Pan Dulce cocinado + Infusión Azucarada -> Suerte +3, 8:00)
        if (ingredient.is(ModItems.SWEET_BREAD_ROLL.get()) && this.fuel >= 1) {
            if (hasAnySugarInfusion()) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (isSugarInfusion(b)) {
                            entity.items.set(slot, PotionContents.createItemStack(Items.POTION, ModPotions.ENHANCED_LUCK));
                        }
                    }
                });
            }
            return null;
        }

        // Modificador A: Glowstone Dust (Aumenta nivel hasta Nivel 3, consume 1 combustible)
        if (ingredient.is(Items.GLOWSTONE_DUST) && this.fuel >= 1) {
            boolean anyUpgraded = false;
            for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                if (canApplyGlowstone(this.items.get(slot))) {
                    anyUpgraded = true;
                    break;
                }
            }
            if (anyUpgraded) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (canApplyGlowstone(b)) {
                            entity.items.set(slot, applyGlowstoneUpgrade(b));
                        }
                    }
                });
            }
            return null;
        }

        // Modificador B: Redstone Dust (Aumenta duración una sola vez en Nivel 1 base, consume 1 combustible)
        if (ingredient.is(Items.REDSTONE) && this.fuel >= 1) {
            boolean anyUpgraded = false;
            for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                if (canApplyRedstone(this.items.get(slot))) {
                    anyUpgraded = true;
                    break;
                }
            }
            if (anyUpgraded) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (canApplyRedstone(b)) {
                            entity.items.set(slot, applyRedstoneUpgrade(b));
                        }
                    }
                });
            }
            return null;
        }

        // Modificador C: Gunpowder (Convierte a Splash Potion con -40% de duración)
        if (ingredient.is(Items.GUNPOWDER) && this.fuel >= 1) {
            boolean anySplashable = false;
            for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                ItemStack b = this.items.get(slot);
                if (!b.isEmpty() && b.is(Items.POTION) && isWereWorldPotion(b)) {
                    anySplashable = true;
                    break;
                }
            }
            if (anySplashable) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (!b.isEmpty() && b.is(Items.POTION) && isWereWorldPotion(b)) {
                            entity.items.set(slot, convertToSplash(b));
                        }
                    }
                });
            }
            return null;
        }

        // Modificador D: Dragon's Breath (Convierte a Lingering Potion, solo Nivel 1 base no afectado por redstone)
        if (ingredient.is(Items.DRAGON_BREATH) && this.fuel >= 1) {
            boolean anyLingering = false;
            for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                ItemStack b = this.items.get(slot);
                if (canConvertToLingering(b)) {
                    anyLingering = true;
                    break;
                }
            }
            if (anyLingering) {
                return new ExtractionRecipe(1, entity -> {
                    entity.fuel--;
                    entity.items.get(SLOT_INGREDIENT).shrink(1);
                    for (int slot = SLOT_BOTTLE_1; slot <= SLOT_BOTTLE_3; slot++) {
                        ItemStack b = entity.items.get(slot);
                        if (canConvertToLingering(b)) {
                            entity.items.set(slot, convertToLingering(b));
                        }
                    }
                });
            }
            return null;
        }

        return null;
    }

    private void executeRecipe(ExtractionRecipe recipe) {
        recipe.action.accept(this);
    }

    private boolean hasAnyAwkwardPotion() {
        for (int i = SLOT_BOTTLE_1; i <= SLOT_BOTTLE_3; i++) {
            if (isAwkwardPotion(this.items.get(i))) return true;
        }
        return false;
    }

    private boolean hasAnyWaterBottle() {
        for (int i = SLOT_BOTTLE_1; i <= SLOT_BOTTLE_3; i++) {
            if (isWaterBottle(this.items.get(i))) return true;
        }
        return false;
    }

    private boolean hasAnySugarInfusion() {
        for (int i = SLOT_BOTTLE_1; i <= SLOT_BOTTLE_3; i++) {
            if (isSugarInfusion(this.items.get(i))) return true;
        }
        return false;
    }

    private static boolean isSugarInfusion(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(ModPotions.SUGAR_INFUSION);
    }

    private int findSlotInBottles(net.minecraft.world.item.Item item, int minCount) {
        for (int i = SLOT_BOTTLE_1; i <= SLOT_BOTTLE_3; i++) {
            ItemStack st = this.items.get(i);
            if (!st.isEmpty() && st.is(item) && st.getCount() >= minCount) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isWaterBottle(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(Potions.WATER);
    }

    private static boolean isAwkwardPotion(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(Potions.AWKWARD);
    }

    private static boolean isWereWorldPotion(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || contents.potion().isEmpty()) return false;
        String name = contents.potion().get().getRegisteredName();
        return name.startsWith("wereworld:");
    }

    private static boolean canApplyGlowstone(ItemStack stack) {
        if (stack.isEmpty() || stack.is(Items.LINGERING_POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || contents.potion().isEmpty()) return false;
        Potion p = contents.potion().get().value();
        // Solo aplica a resistencia licántropa (hasta nv 3), veneno de plata (hasta nv 3), prisa minera base y suerte mejorada estándar (no extendida)
        return p == ModPotions.LYCANTHROPY_RESISTANCE.get()
                || p == ModPotions.STRONG_LYCANTHROPY_RESISTANCE.get()
                || p == ModPotions.SILVER_POISON.get()
                || p == ModPotions.STRONG_SILVER_POISON.get()
                || p == ModPotions.MINING_HASTE.get()
                || p == ModPotions.ENHANCED_LUCK.get();
    }

    private static ItemStack applyGlowstoneUpgrade(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        Potion p = contents.potion().get().value();
        Holder<Potion> target;

        if (p == ModPotions.LYCANTHROPY_RESISTANCE.get()) {
            target = ModPotions.STRONG_LYCANTHROPY_RESISTANCE;
        } else if (p == ModPotions.STRONG_LYCANTHROPY_RESISTANCE.get()) {
            target = ModPotions.ULTRA_LYCANTHROPY_RESISTANCE;
        } else if (p == ModPotions.SILVER_POISON.get()) {
            target = ModPotions.STRONG_SILVER_POISON;
        } else if (p == ModPotions.MINING_HASTE.get()) {
            target = ModPotions.STRONG_MINING_HASTE;
        } else if (p == ModPotions.ENHANCED_LUCK.get()) {
            target = ModPotions.STRONG_ENHANCED_LUCK;
        } else {
            target = ModPotions.ULTRA_SILVER_POISON;
        }

        ItemStack res = PotionContents.createItemStack(stack.getItem(), target);
        if (stack.is(Items.SPLASH_POTION)) {
            res = applySplashPenalty(res);
        }
        return res;
    }

    private static boolean canApplyRedstone(ItemStack stack) {
        if (stack.isEmpty() || stack.is(Items.LINGERING_POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || contents.potion().isEmpty()) return false;
        Potion p = contents.potion().get().value();
        // Solo aplica a pociones base (único modificador)
        return p == ModPotions.LYCANTHROPY_RESISTANCE.get()
                || p == ModPotions.SILVER_POISON.get()
                || p == ModPotions.CANINE_CAMOUFLAGE.get()
                || p == ModPotions.MINING_HASTE.get()
                || p == ModPotions.ENHANCED_LUCK.get();
    }

    private static ItemStack applyRedstoneUpgrade(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        Potion p = contents.potion().get().value();
        Holder<Potion> target;

        if (p == ModPotions.LYCANTHROPY_RESISTANCE.get()) {
            target = ModPotions.LONG_LYCANTHROPY_RESISTANCE;
        } else if (p == ModPotions.SILVER_POISON.get()) {
            target = ModPotions.LONG_SILVER_POISON;
        } else if (p == ModPotions.MINING_HASTE.get()) {
            target = ModPotions.LONG_MINING_HASTE;
        } else if (p == ModPotions.ENHANCED_LUCK.get()) {
            target = ModPotions.LONG_ENHANCED_LUCK;
        } else {
            target = ModPotions.LONG_CANINE_CAMOUFLAGE;
        }

        ItemStack res = PotionContents.createItemStack(stack.getItem(), target);
        if (stack.is(Items.SPLASH_POTION)) {
            res = applySplashPenalty(res);
        }
        return res;
    }

    private static ItemStack convertToSplash(ItemStack normalPotion) {
        PotionContents contents = normalPotion.get(DataComponents.POTION_CONTENTS);
        ItemStack splash = PotionContents.createItemStack(Items.SPLASH_POTION, contents.potion().get());
        return applySplashPenalty(splash);
    }

    private static ItemStack applySplashPenalty(ItemStack splash) {
        PotionContents contents = splash.get(DataComponents.POTION_CONTENTS);
        List<MobEffectInstance> penalized = new ArrayList<>();
        for (MobEffectInstance inst : contents.getAllEffects()) {
            // Penalización del 40% del tiempo de duración (dura 60% del original)
            int dur = Math.max(1, (int) (inst.getDuration() * 0.60F));
            penalized.add(new MobEffectInstance(inst.getEffect(), dur, inst.getAmplifier(), inst.isAmbient(), inst.isVisible(), inst.showIcon()));
        }
        splash.set(DataComponents.POTION_CONTENTS, new PotionContents(contents.potion(), contents.customColor(), penalized, Optional.empty()));
        return splash;
    }

    private static boolean canConvertToLingering(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.SPLASH_POTION)) return false;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || contents.potion().isEmpty()) return false;
        Potion p = contents.potion().get().value();
        // Solo Nivel 1 base no afectado por redstone
        return p == ModPotions.LYCANTHROPY_RESISTANCE.get()
                || p == ModPotions.SILVER_POISON.get()
                || p == ModPotions.CANINE_CAMOUFLAGE.get()
                || p == ModPotions.ENHANCED_LUCK.get();
    }

    private static ItemStack convertToLingering(ItemStack splash) {
        PotionContents contents = splash.get(DataComponents.POTION_CONTENTS);
        return PotionContents.createItemStack(Items.LINGERING_POTION, contents.potion().get());
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("Fuel", this.fuel);
        output.putInt("ExtractionProgress", this.extractionProgress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.fuel = input.getIntOr("Fuel", 0);
        this.extractionProgress = input.getIntOr("ExtractionProgress", 0);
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
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) this.setChanged();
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

    private static boolean isValidIngredient(ItemStack stack) {
        return stack.is(ModItems.ALPHA_WEREWOLF_MEAT.get())
                || stack.is(ModItems.WOLFSBANE.get())
                || stack.is(ModItems.SILVER_INGOT.get())
                || stack.is(ModItems.WEREWOLF_REMAINS.get())
                || stack.is(ModItems.WEREWOLF_MEAT.get())
                || stack.is(Items.SUGAR)
                || stack.is(Items.HONEY_BLOCK)
                || stack.is(ModItems.SWEET_BREAD_ROLL.get())
                || stack.is(Items.GLOWSTONE_DUST)
                || stack.is(Items.REDSTONE)
                || stack.is(Items.GUNPOWDER)
                || stack.is(Items.DRAGON_BREATH);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (slot == SLOT_FUEL) return stack.is(ModItems.SULFUR_DUST.get());
        if (slot == SLOT_INGREDIENT) return isValidIngredient(stack);
        if (slot >= SLOT_BOTTLE_1 && slot <= SLOT_BOTTLE_3) {
            return ExtractionTableMenu.isPotionOrBottle(stack);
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
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @org.jspecify.annotations.Nullable Direction side) {
        if (side == Direction.DOWN) return false;
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (side != Direction.DOWN || slot < SLOT_BOTTLE_1 || slot > SLOT_BOTTLE_3) {
            return false;
        }
        // Solo extraer cuando terminó la destilación y no haya receta activa pendiente con poción base
        return this.extractionProgress == 0 && !isAwkwardPotion(stack) && getMatchingRecipe() == null;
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
        return Component.translatable("block.wereworld.extraction_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ExtractionTableMenu(containerId, playerInventory, this, this.dataAccess);
    }
}
