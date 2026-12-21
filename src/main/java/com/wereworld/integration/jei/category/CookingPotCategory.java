package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes.CookingPotJeiRecipe;
import com.wereworld.registry.ModBlocks;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class CookingPotCategory implements IRecipeCategory<CookingPotJeiRecipe> {

    public static final IRecipeType<CookingPotJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "cooking_pot", CookingPotJeiRecipe.class);

    private final IDrawable icon;

    public CookingPotCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.COOKING_POT.get());
    }

    @Override
    public IRecipeType<CookingPotJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.cooking_pot");
    }

    @Override
    public int getWidth() {
        return 176;
    }

    @Override
    public int getHeight() {
        return 66;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public @Nullable Identifier getIdentifier(CookingPotJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CookingPotJeiRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(8, 14).setStandardSlotBackground().add(recipe.water());
        builder.addInputSlot(30, 14).setStandardSlotBackground().add(recipe.rice());
        builder.addInputSlot(52, 14).setStandardSlotBackground().addItemStacks(recipe.optionalExtras());
        builder.addInputSlot(74, 14).setStandardSlotBackground().add(recipe.bowls());
        builder.addOutputSlot(144, 14).setOutputSlotBackground().add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, CookingPotJeiRecipe recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(1200).setPosition(108, 14);
        builder.addText(Component.translatable("jei.wereworld.cooking_pot.note"), 168, 10).setPosition(4, 42);
        builder.addText(Component.translatable("jei.wereworld.cooking_pot.extras"), 168, 10).setPosition(4, 53);
    }
}
