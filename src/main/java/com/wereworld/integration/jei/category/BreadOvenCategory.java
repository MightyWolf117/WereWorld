package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes;
import com.wereworld.integration.jei.WereWorldJeiRecipes.BreadOvenJeiRecipe;
import com.wereworld.registry.ModBlocks;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class BreadOvenCategory implements IRecipeCategory<BreadOvenJeiRecipe> {

    public static final IRecipeType<BreadOvenJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "bread_oven", BreadOvenJeiRecipe.class);

    private final IDrawable icon;

    public BreadOvenCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.BREAD_OVEN.get());
    }

    @Override
    public IRecipeType<BreadOvenJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.bread_oven");
    }

    @Override
    public int getWidth() {
        return 144;
    }

    @Override
    public int getHeight() {
        return 56;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public @Nullable Identifier getIdentifier(BreadOvenJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BreadOvenJeiRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(14, 6).setStandardSlotBackground().add(recipe.input());
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 14, 34)
                .setStandardSlotBackground()
                .addItemStacks(WereWorldJeiRecipes.breadOvenFuels());
        builder.addOutputSlot(108, 16).setOutputSlotBackground().add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, BreadOvenJeiRecipe recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeFlameWidget(400).setPosition(15, 22);
        builder.addAnimatedRecipeArrowWidget(recipe.cookTimeTicks()).setPosition(56, 16);
        builder.addText(Component.translatable("jei.wereworld.bread_oven.note"), 90, 10).setPosition(44, 40);
    }
}
