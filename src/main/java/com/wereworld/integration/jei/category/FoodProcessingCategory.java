package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes.FoodProcessingJeiRecipe;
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

public class FoodProcessingCategory implements IRecipeCategory<FoodProcessingJeiRecipe> {

    public static final IRecipeType<FoodProcessingJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "food_processing", FoodProcessingJeiRecipe.class);

    private final IDrawable icon;

    public FoodProcessingCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.FOOD_PROCESSING_TABLE.get());
    }

    @Override
    public IRecipeType<FoodProcessingJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.food_processing");
    }

    @Override
    public int getWidth() {
        return 130;
    }

    @Override
    public int getHeight() {
        return 46;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public @Nullable Identifier getIdentifier(FoodProcessingJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FoodProcessingJeiRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(14, 14)
                .setStandardSlotBackground()
                .addItemStacks(recipe.inputs());
        builder.addOutputSlot(92, 14)
                .setOutputSlotBackground()
                .add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, FoodProcessingJeiRecipe recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(30).setPosition(48, 14);
        builder.addText(Component.literal("1.5s"), 40, 10).setPosition(50, 32);
    }
}
