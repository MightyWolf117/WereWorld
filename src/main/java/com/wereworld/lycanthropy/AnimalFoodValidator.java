package com.wereworld.lycanthropy;

import com.wereworld.WereWorld;
import com.wereworld.registry.ModItems;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Validador universal de alimentos de origen animal para la dieta de licántropo.
 * Comprueba tanto el ítem directo (tags, ingredientes animales, ítems de mods)
 * como cualquier receta cargada en el RecipeManager (vanilla o de mods de comida)
 * para determinar si el alimento contiene algún producto de origen animal.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class AnimalFoodValidator {

    private static final int MAX_RECIPE_DEPTH = 4;

    private static final List<TagKey<Item>> ANIMAL_TAGS = List.of(
            ItemTags.MEAT,
            ItemTags.FISHES,
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/meat")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_meat")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_meat")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/fish")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_fish")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_fish")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/seafood")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/egg")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:eggs")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/milk")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/dairy")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cheese")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/butter")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/honey")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_beef")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_beef")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/beef")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_pork")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_pork")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_chicken")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_chicken")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_mutton")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_mutton")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_bacon")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_bacon")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_egg")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_cod")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_cod")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/raw_salmon")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:foods/cooked_salmon")),
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("farmersdelight:wolf_prey"))
    );

    private static final Set<String> ANIMAL_TOKENS = Set.of(
            "meat", "beef", "pork", "porkchop", "mutton", "chicken", "rabbit",
            "fish", "salmon", "cod", "tropical_fish", "pufferfish", "werewolf",
            "steak", "bacon", "ham", "sausage", "jerky", "venison", "duck",
            "turkey", "lamb", "veal", "crab", "shrimp", "prawn", "lobster",
            "squid", "calamari", "octopus", "oyster", "clam", "mussel",
            "egg", "milk", "cheese", "butter", "cream", "yogurt", "honey",
            "honey_bottle", "lard", "tallow", "broth", "gelatin", "roe",
            "caviar", "frog_leg", "turtle", "bone_marrow", "patty", "minced",
            "chops", "meatball", "meatballs", "cutlet", "cuts",
            "carne", "pollo", "res", "cerdo", "pescado", "huevo", "leche", "queso", "miel"
    );

    private static final java.util.concurrent.ExecutorService INDEX_EXECUTOR =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "WereWorld-RecipeIndexer");
                t.setDaemon(true);
                t.setPriority(Thread.MIN_PRIORITY);
                return t;
            });

    private static volatile Map<Item, List<Recipe<?>>> recipeOutputIndex = null;
    private static final Map<Item, Boolean> ANIMAL_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        clearCache();
        // Pre-indexar recetas en hilo secundario demonio sin bloquear el hilo principal del servidor
        ServerLevel overworld = event.getServer().overworld();
        List<RecipeHolder<?>> snapshot = List.copyOf(overworld.recipeAccess().getRecipes());
        ContextMap ctx = SlotDisplayContext.fromLevel(overworld);
        INDEX_EXECUTOR.submit(() -> buildIndexFromSnapshot(snapshot, ctx));
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        clearCache();
    }

    public static synchronized void clearCache() {
        recipeOutputIndex = null;
        ANIMAL_CACHE.clear();
    }

    private static void buildIndexFromSnapshot(List<RecipeHolder<?>> snapshot, ContextMap ctx) {
        if (recipeOutputIndex != null) {
            return;
        }
        Map<Item, List<Recipe<?>>> index = new HashMap<>();
        for (RecipeHolder<?> holder : snapshot) {
            Recipe<?> recipe = holder.value();
            for (RecipeDisplay display : recipe.display()) {
                for (ItemStack out : display.result().resolveForStacks(ctx)) {
                    if (!out.isEmpty()) {
                        index.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(recipe);
                    }
                }
            }
        }
        recipeOutputIndex = index;
    }

    /**
     * Determina si un ItemStack es de origen animal o fue elaborado con algún producto animal.
     */
    public static boolean isAnimalDerivedFood(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        // Caso especial: Cuenco de arroz cocido dinámico de WereWorld (revisa sus ingredientes en NBT)
        if (stack.is(ModItems.COOKED_RICE_BOWL.get())) {
            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
            if (customData != null) {
                ListTag ingredients = customData.copyTag().getListOrEmpty("ingredients");
                for (int i = 0; i < ingredients.size(); i++) {
                    String ingName = ingredients.getString(i).orElse("").toLowerCase(Locale.ROOT);
                    if (containsAnimalToken(ingName)) {
                        return true;
                    }
                }
            }
        }

        return isItemAnimalDerived(level, stack.getItem());
    }

    public static synchronized boolean isItemAnimalDerived(ServerLevel level, Item item) {
        Boolean cached = ANIMAL_CACHE.get(item);
        if (cached != null) {
            return cached;
        }

        ensureIndexBuilt(level);
        boolean result = checkItemRecursive(level, item, new HashSet<>(), 0);
        ANIMAL_CACHE.put(item, result);
        return result;
    }

    private static boolean checkItemRecursive(ServerLevel level, Item item, Set<Item> visited, int depth) {
        Boolean cached = ANIMAL_CACHE.get(item);
        if (cached != null) {
            return cached;
        }
        if (isDirectAnimalProduct(item)) {
            return true;
        }
        if (depth >= MAX_RECIPE_DEPTH || !visited.add(item)) {
            return false;
        }

        if (recipeOutputIndex != null) {
            List<Recipe<?>> recipes = recipeOutputIndex.get(item);
            if (recipes != null) {
                for (Recipe<?> recipe : recipes) {
                    if (recipeUsesAnimalProduct(level, recipe, visited, depth)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean recipeUsesAnimalProduct(ServerLevel level, Recipe<?> recipe, Set<Item> visited, int depth) {
        ContextMap ctx = SlotDisplayContext.fromLevel(level);
        for (Ingredient ingredient : recipe.placementInfo().ingredients()) {
            if (ingredient.isEmpty()) {
                continue;
            }
            boolean anyMatch;
            if (ingredient.isSimple()) {
                anyMatch = ingredient.getValues().stream()
                        .map(Holder::value)
                        .anyMatch(ingItem -> checkItemRecursive(level, ingItem, visited, depth + 1));
            } else {
                anyMatch = ingredient.display().resolveForStacks(ctx).stream()
                        .map(ItemStack::getItem)
                        .anyMatch(ingItem -> checkItemRecursive(level, ingItem, visited, depth + 1));
            }
            if (anyMatch) {
                return true;
            }
        }
        return false;
    }

    private static boolean isDirectAnimalProduct(Item item) {
        ItemStack probe = new ItemStack(item);
        for (TagKey<Item> tag : ANIMAL_TAGS) {
            if (probe.is(tag)) {
                return true;
            }
        }

        if (item == Items.EGG || item == Items.BROWN_EGG || item == Items.BLUE_EGG
                || item == Items.MILK_BUCKET || item == Items.HONEY_BOTTLE
                || item == Items.ROTTEN_FLESH || item == Items.SPIDER_EYE
                || item == Items.BONE || item == Items.BONE_MEAL) {
            return true;
        }

        Identifier key = BuiltInRegistries.ITEM.getKey(item);
        if (containsAnimalToken(key.getPath())) {
            return true;
        }
        return containsAnimalToken(item.getDescriptionId());
    }

    private static boolean containsAnimalToken(String raw) {
        if (raw == null || raw.isEmpty()) {
            return false;
        }
        String lower = raw.toLowerCase(Locale.ROOT);
        // Evitar falsos positivos vegetales conocidos como eggplant / milkweed / buttercup
        if (lower.contains("eggplant") || lower.contains("milkweed") || lower.contains("buttercup")) {
            return false;
        }
        String[] parts = lower.split("[^a-z0-9]+");
        for (String part : parts) {
            if (ANIMAL_TOKENS.contains(part)) {
                return true;
            }
        }
        return false;
    }

    private static void ensureIndexBuilt(ServerLevel level) {
        if (recipeOutputIndex != null) {
            return;
        }
        Map<Item, List<Recipe<?>>> index = new HashMap<>();
        ContextMap ctx = SlotDisplayContext.fromLevel(level);

        for (RecipeHolder<?> holder : level.recipeAccess().getRecipes()) {
            Recipe<?> recipe = holder.value();
            for (RecipeDisplay display : recipe.display()) {
                for (ItemStack out : display.result().resolveForStacks(ctx)) {
                    if (!out.isEmpty()) {
                        index.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(recipe);
                    }
                }
            }
        }
        recipeOutputIndex = index;
    }
}
