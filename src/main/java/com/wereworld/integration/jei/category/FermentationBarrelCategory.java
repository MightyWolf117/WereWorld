package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes.FermentationJeiRecipe;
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

public class FermentationBarrelCategory implements IRecipeCategory<FermentationJeiRecipe> {

    public static final IRecipeType<FermentationJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "fermentation_barrel", FermentationJeiRecipe.class);

    private final IDrawable icon;

    public FermentationBarrelCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.FERMENTATION_BARREL.get());
    }

    @Override
    public IRecipeType<FermentationJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.fermentation_barrel");
    }

    @Override
    public int getWidth() {
        return 172;
    }

    @Override
    public int getHeight() {
        return 68;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public @Nullable Identifier getIdentifier(FermentationJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FermentationJeiRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(10, 14)
                .setStandardSlotBackground()
                .addItemStacks(recipe.waterInputs());
        builder.addInputSlot(34, 14)
                .setStandardSlotBackground()
                .addItemStacks(recipe.carbs());
        builder.addInputSlot(58, 14)
                .setStandardSlotBackground()
                .addItemStacks(recipe.yeastIn());
        builder.addOutputSlot(138, 14)
                .setOutputSlotBackground()
                .add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, FermentationJeiRecipe recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(200).setPosition(94, 14);
        builder.addText(recipe.modeLabel(), 164, 10).setPosition(4, 42);
        builder.addText(recipe.heatLabel(), 164, 10).setPosition(4, 54);
    }
}
