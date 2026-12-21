package com.wereworld.integration.jei;

import com.wereworld.event.DeepWoundsAndCerberusHandler;
import com.wereworld.recipe.DeepWoundsSmithingRecipe;
import com.wereworld.registry.ModItems;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.ISmithingCategoryExtension;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Extensión de JEI para mostrar la receta dinámica de Heridas Profundas en la Mesa de Herrería.
 */
public class DeepWoundsSmithingExtension implements ISmithingCategoryExtension<DeepWoundsSmithingRecipe> {

    @Override
    public <T extends IIngredientAcceptor<T>> void setTemplate(DeepWoundsSmithingRecipe recipe, T ingredientAcceptor) {
        ingredientAcceptor.addItemStacks(List.of(
                new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                new ItemStack(ModItems.WOLFITE_UPGRADE_TEMPLATE.get()),
                new ItemStack(ModItems.WOLFITE_UPGRADE_SMITHING_TEMPLATE.get())
        ));
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setBase(DeepWoundsSmithingRecipe recipe, T ingredientAcceptor) {
        ingredientAcceptor.add(recipe.baseIngredient());
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setAddition(DeepWoundsSmithingRecipe recipe, T ingredientAcceptor) {
        ingredientAcceptor.add(Items.CACTUS);
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setOutput(DeepWoundsSmithingRecipe recipe, T ingredientAcceptor) {
        List<ItemStack> examples = List.of(
                makeDeepWoundsExample(new ItemStack(ModItems.WOLFITE_CHESTPLATE.get())),
                makeDeepWoundsExample(new ItemStack(ModItems.TRUE_WOLFITE_CHESTPLATE.get())),
                makeDeepWoundsExample(new ItemStack(ModItems.SILVER_CHESTPLATE.get())),
                makeDeepWoundsExample(new ItemStack(Items.DIAMOND_CHESTPLATE)),
                makeDeepWoundsExample(new ItemStack(Items.NETHERITE_CHESTPLATE))
        );
        ingredientAcceptor.addItemStacks(examples);
    }

    @Override
    public void onDisplayedIngredientsUpdate(
            DeepWoundsSmithingRecipe recipe,
            IRecipeSlotDrawable templateSlot,
            IRecipeSlotDrawable baseSlot,
            IRecipeSlotDrawable additionSlot,
            IRecipeSlotDrawable outputSlot,
            IFocusGroup focuses
    ) {
        ItemStack base = baseSlot.getDisplayedIngredient(VanillaTypes.ITEM_STACK).orElse(ItemStack.EMPTY);
        if (!base.isEmpty()) {
            ItemStack out = makeDeepWoundsExample(base);
            outputSlot.createDisplayOverrides().add(out);
        }
    }

    private static ItemStack makeDeepWoundsExample(ItemStack base) {
        ItemStack out = base.copyWithCount(1);
        DeepWoundsAndCerberusHandler.applyDeepWounds(out);
        return out;
    }
}
