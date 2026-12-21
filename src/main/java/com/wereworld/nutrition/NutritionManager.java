package com.wereworld.nutrition;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.AnimalFoodValidator;
import com.wereworld.network.SyncNutritionPayload;
import com.wereworld.nutrition.NutritionSavedData.PlayerNutritionProfile;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

/**
 * Sistema de alimentación 50/50 y Tabla de Alimentación (Dieta Balanceada, Carnívoro, Vegetariano).
 * Corrige el límite vanilla de 20 para permitir 50 de hambre, 50 de saturación y saturación completa sin recortes.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class NutritionManager {

    public static final double MAX_HUNGER = 50.0;
    public static final double MAX_SATURATION = 50.0;

    private static final TagKey<Item> TAG_MEALS = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("c", "foods/meal"));
    private static final TagKey<Item> TAG_FD_MEALS = TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("farmersdelight", "meals"));

    // Espejo en cliente para HUD y Tabla de Alimentación
    public static double clientHunger = MAX_HUNGER;
    public static double clientSaturation = 10.0;
    public static int clientAnimalCount = 0;
    public static int clientPlantCount = 0;
    public static int clientMixedCount = 0;
    public static DietType clientDietType = DietType.NONE;
    public static List<String> clientRecentFoods = List.of();

    public enum FoodCategory {
        ANIMAL("A"),
        PLANT("V"),
        MIXED("M");

        public final String tag;
        FoodCategory(String tag) { this.tag = tag; }
    }

    public static FoodCategory classifyFood(ServerLevel sl, ItemStack stack) {
        if (stack.isEmpty()) return FoodCategory.PLANT;
        if (stack.is(Items.MUSHROOM_STEW) || stack.is(Items.BEETROOT_SOUP) || stack.is(Items.SUSPICIOUS_STEW)) {
            return FoodCategory.PLANT;
        }
        if (stack.is(Items.RABBIT_STEW) || stack.is(Items.PUMPKIN_PIE) || stack.is(Items.CAKE)
                || stack.is(TAG_MEALS) || stack.is(TAG_FD_MEALS)) {
            return FoodCategory.MIXED;
        }

        Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = key != null ? key.getPath().toLowerCase(Locale.ROOT) : "";
        if (path.contains("stew") || path.contains("soup") || path.contains("burger")
                || path.contains("sandwich") || path.contains("pizza") || path.contains("pie")
                || path.contains("taco") || path.contains("lasagna") || path.contains("pasta")
                || path.contains("ramen") || path.contains("curry") || path.contains("empanada")
                || path.contains("paella") || path.contains("feast") || path.contains("platter")
                || path.contains("roast_dinner") || path.contains("shepherds")) {
            return FoodCategory.MIXED;
        }

        if (stack.is(Items.MILK_BUCKET) || AnimalFoodValidator.isAnimalDerivedFood(sl, stack)) {
            return FoodCategory.ANIMAL;
        }
        return FoodCategory.PLANT;
    }

    public static DietType evaluateDiet(PlayerNutritionProfile p) {
        if (p.mixedCount > 10) {
            return DietType.BALANCED;
        }
        if (p.animalCount >= 3 && p.animalCount > p.plantCount) {
            return DietType.CARNIVORE;
        }
        if (p.plantCount >= 3 && p.plantCount > p.animalCount) {
            return DietType.VEGETARIAN;
        }
        return DietType.NONE;
    }

    public static DietType getDiet(ServerPlayer player) {
        NutritionSavedData data = NutritionSavedData.get((ServerLevel) player.level());
        return evaluateDiet(data.getOrCreate(player.getUUID()));
    }

    public static void applyDietBonuses(ServerPlayer player, RpgStatsProfile profile) {
        DietType diet = getDiet(player);
        switch (diet) {
            case BALANCED -> {
                profile.gearPctMaxHealth += 10.0;
                profile.gearPctDefense += 10.0;
                profile.gearPctAttack += 10.0;
                profile.gearPctResistance += 10.0;
                profile.gearPctPiercing += 10.0;
                profile.gearPctCritChance += 10.0;
                profile.gearPctCritDamage += 10.0;
            }
            case CARNIVORE -> {
                profile.gearPctAttack += 15.0;
                profile.gearPctPiercing += 15.0;
                profile.gearPctCritChance += 15.0;
                profile.gearPctCritDamage += 15.0;
            }
            case VEGETARIAN -> {
                profile.gearPctDefense += 15.0;
                profile.gearPctResistance += 15.0;
            }
            case NONE -> {}
        }
    }

    public static double getDietDamageReductionMultiplier(ServerPlayer player) {
        return switch (getDiet(player)) {
            case BALANCED -> 0.10;
            case VEGETARIAN -> 0.15;
            default -> 0.0;
        };
    }

    public static double getDietLifeBonusMultiplier(ServerPlayer player) {
        return getDiet(player) == DietType.BALANCED ? 0.10 : 0.0;
    }

    public static double getSaturation(ServerPlayer player) {
        return NutritionSavedData.get((ServerLevel) player.level()).getOrCreate(player.getUUID()).saturation;
    }

    public static double getHunger(ServerPlayer player) {
        return NutritionSavedData.get((ServerLevel) player.level()).getOrCreate(player.getUUID()).hunger;
    }

    public static void consumeSaturation(ServerPlayer player, double amount) {
        NutritionSavedData data = NutritionSavedData.get((ServerLevel) player.level());
        PlayerNutritionProfile p = data.getOrCreate(player.getUUID());
        p.saturation = Math.max(0.0, p.saturation - amount);
        data.setDirty();
        pushToVanillaFoodData(player.getFoodData(), p);
        syncTo(player, p);
    }

    public static void consumeHunger(ServerPlayer player, double amount) {
        NutritionSavedData data = NutritionSavedData.get((ServerLevel) player.level());
        PlayerNutritionProfile p = data.getOrCreate(player.getUUID());
        p.hunger = Math.max(0.0, p.hunger - amount);
        data.setDirty();
        pushToVanillaFoodData(player.getFoodData(), p);
        syncTo(player, p);
    }

    @SubscribeEvent
    public static void onFinishUseItem(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ItemStack stack = event.getItem();
        boolean hasFood = stack.has(DataComponents.FOOD);
        boolean isMilk = stack.is(Items.MILK_BUCKET);
        if (!hasFood && !isMilk) return;

        NutritionSavedData data = NutritionSavedData.get((ServerLevel) sp.level());
        PlayerNutritionProfile p = data.getOrCreate(sp.getUUID());

        if (hasFood) {
            FoodProperties fp = stack.get(DataComponents.FOOD);
            if (fp != null) {
                p.hunger = Math.min(MAX_HUNGER, p.hunger + fp.nutrition());
                p.saturation = Math.min(MAX_SATURATION, p.saturation + fp.saturation());
            }
        }

        FoodCategory cat = classifyFood((ServerLevel) sp.level(), stack);
        switch (cat) {
            case MIXED -> p.mixedCount++;
            case ANIMAL -> p.animalCount++;
            case PLANT -> p.plantCount++;
        }

        String entry = cat.tag + "|" + stack.getHoverName().getString();
        p.recentFoods.add(0, entry);
        if (p.recentFoods.size() > 8) {
            p.recentFoods = p.recentFoods.subList(0, 8);
        }

        data.setDirty();
        pushToVanillaFoodData(sp.getFoodData(), p);
        syncTo(sp, p);
        FoodStatBuffManager.onEatFood(sp, stack);
        RpgStatsManager.recalculateAndApply(sp);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        NutritionSavedData data = NutritionSavedData.get((ServerLevel) sp.level());
        PlayerNutritionProfile p = data.getOrCreate(sp.getUUID());
        FoodData fd = sp.getFoodData();

        if (p.lastSyncedFood >= 0) {
            int foodDrop = p.lastSyncedFood - fd.getFoodLevel();
            float satDrop = p.lastSyncedSat - fd.getSaturationLevel();
            boolean changed = false;
            if (satDrop > 0.01F) {
                p.saturation = Math.max(0.0, p.saturation - satDrop);
                changed = true;
            }
            if (foodDrop > 0) {
                p.hunger = Math.max(0.0, p.hunger - (foodDrop * (MAX_HUNGER / 20.0)));
                changed = true;
            }
            if (changed) {
                data.setDirty();
            }
        }

        pushToVanillaFoodData(fd, p);
        if (sp.tickCount % 10 == 0) {
            syncTo(sp, p);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            NutritionSavedData data = NutritionSavedData.get((ServerLevel) sp.level());
            PlayerNutritionProfile p = data.getOrCreate(sp.getUUID());
            pushToVanillaFoodData(sp.getFoodData(), p);
            syncTo(sp, p);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && !event.isEndConquered()) {
            NutritionSavedData data = NutritionSavedData.get((ServerLevel) sp.level());
            PlayerNutritionProfile p = data.getOrCreate(sp.getUUID());
            p.hunger = MAX_HUNGER;
            p.saturation = 10.0;
            data.setDirty();
            pushToVanillaFoodData(sp.getFoodData(), p);
            syncTo(sp, p);
        }
    }

    private static void pushToVanillaFoodData(FoodData fd, PlayerNutritionProfile p) {
        int mappedFood;
        if (p.hunger >= MAX_HUNGER - 0.01) {
            mappedFood = 20;
        } else if (p.hunger <= 0.01) {
            mappedFood = 0;
        } else {
            mappedFood = Math.clamp((int) Math.ceil(p.hunger * 19.0 / MAX_HUNGER), 1, 19);
        }
        float mappedSat = (float) Math.min(20.0, Math.max(0.0, p.saturation));
        fd.setFoodLevel(mappedFood);
        fd.setSaturation(mappedSat);
        p.lastSyncedFood = mappedFood;
        p.lastSyncedSat = mappedSat;
    }

    public static void drainHungerAndSaturation(ServerPlayer sp, double fraction) {
        NutritionSavedData data = NutritionSavedData.get((ServerLevel) sp.level());
        PlayerNutritionProfile p = data.getOrCreate(sp.getUUID());
        p.hunger = Math.max(0.0, p.hunger * (1.0 - fraction));
        p.saturation = Math.max(0.0, p.saturation * (1.0 - fraction));
        data.setDirty();
        pushToVanillaFoodData(sp.getFoodData(), p);
        syncTo(sp, p);
    }

    public static void syncTo(ServerPlayer sp, PlayerNutritionProfile p) {
        DietType diet = evaluateDiet(p);
        PacketDistributor.sendToPlayer(sp, new SyncNutritionPayload(
                p.hunger,
                p.saturation,
                p.animalCount,
                p.plantCount,
                p.mixedCount,
                diet.ordinal(),
                List.copyOf(p.recentFoods)
        ));
    }
}
