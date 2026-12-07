package com.wereworld.registry;

import com.wereworld.WereWorld;
import com.wereworld.recipe.DeepWoundsSmithingRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, WereWorld.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DeepWoundsSmithingRecipe>> DEEP_WOUNDS_SMITHING =
            SERIALIZERS.register("deep_wounds_smithing", () -> new RecipeSerializer<>(
                    DeepWoundsSmithingRecipe.CODEC, DeepWoundsSmithingRecipe.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}
