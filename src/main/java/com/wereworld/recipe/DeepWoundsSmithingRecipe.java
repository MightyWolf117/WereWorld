package com.wereworld.recipe;

import com.mojang.serialization.MapCodec;
import com.wereworld.event.DeepWoundsAndCerberusHandler;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModRecipeSerializers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class DeepWoundsSmithingRecipe implements SmithingRecipe {

    public static final DeepWoundsSmithingRecipe INSTANCE = new DeepWoundsSmithingRecipe();
    public static final MapCodec<DeepWoundsSmithingRecipe> CODEC = MapCodec.unit(() -> INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, DeepWoundsSmithingRecipe> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public boolean equals(Object obj) {
        return obj instanceof DeepWoundsSmithingRecipe;
    }

    @Override
    public int hashCode() {
        return DeepWoundsSmithingRecipe.class.hashCode();
    }

    private static boolean isValidTemplate(ItemStack stack) {
        return stack.is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                || stack.is(ModItems.WOLFITE_UPGRADE_TEMPLATE.get())
                || stack.is(ModItems.WOLFITE_UPGRADE_SMITHING_TEMPLATE.get());
    }

    private static boolean isValidArmor(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.is(ItemTags.HEAD_ARMOR) || stack.is(ItemTags.CHEST_ARMOR)
                || stack.is(ItemTags.LEG_ARMOR) || stack.is(ItemTags.FOOT_ARMOR))
                && !DeepWoundsAndCerberusHandler.hasDeepWounds(stack);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return isValidTemplate(input.template())
                && isValidArmor(input.base())
                && input.addition().is(Items.CACTUS);
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        ItemStack out = input.base().copyWithCount(1);
        DeepWoundsAndCerberusHandler.applyDeepWounds(out);
        return out;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.of(Ingredient.of(
                Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE,
                ModItems.WOLFITE_UPGRADE_TEMPLATE.get(),
                ModItems.WOLFITE_UPGRADE_SMITHING_TEMPLATE.get()));
    }

    @Override
    public Ingredient baseIngredient() {
        List<Item> armors = BuiltInRegistries.ITEM.stream()
                .filter(it -> {
                    var st = it.getDefaultInstance();
                    return st.is(ItemTags.HEAD_ARMOR) || st.is(ItemTags.CHEST_ARMOR)
                            || st.is(ItemTags.LEG_ARMOR) || st.is(ItemTags.FOOT_ARMOR);
                })
                .toList();
        return armors.isEmpty() ? Ingredient.of(Items.DIAMOND_CHESTPLATE) : Ingredient.of(armors.toArray(Item[]::new));
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(Ingredient.of(Items.CACTUS));
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(List.of(
                templateIngredient().orElseThrow(),
                baseIngredient(),
                additionIngredient().orElseThrow()
        ));
    }

    @Override
    public RecipeSerializer<DeepWoundsSmithingRecipe> getSerializer() {
        return ModRecipeSerializers.DEEP_WOUNDS_SMITHING.get();
    }
}
