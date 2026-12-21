package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes.ExtractionJeiRecipe;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;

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
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class ExtractionTableCategory implements IRecipeCategory<ExtractionJeiRecipe> {

    public static final IRecipeType<ExtractionJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "extraction_table", ExtractionJeiRecipe.class);

    private final IDrawable icon;

    public ExtractionTableCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.EXTRACTION_TABLE.get());
    }

    @Override
    public IRecipeType<ExtractionJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.extraction_table");
    }

    @Override
    public int getWidth() {
        return 166;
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
    public @Nullable Identifier getIdentifier(ExtractionJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ExtractionJeiRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 8, 22)
                .setStandardSlotBackground()
                .add(new ItemStack(ModItems.SULFUR_DUST.get(), recipe.sulfurCost()));
        builder.addInputSlot(42, 8)
                .setStandardSlotBackground()
                .addItemStacks(recipe.reagent());
        builder.addInputSlot(42, 32)
                .setStandardSlotBackground()
                .add(recipe.bottleIn());
        if (recipe.extraIn() != null) {
            builder.addInputSlot(64, 32)
                    .setStandardSlotBackground()
                    .add(recipe.extraIn());
        }
        builder.addOutputSlot(132, 18)
                .setOutputSlotBackground()
                .add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ExtractionJeiRecipe recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(400).setPosition(94, 18);
        builder.addText(Component.translatable("jei.wereworld.extraction.sulfur", recipe.sulfurCost()), 80, 10)
                .setPosition(4, 53);
        if (recipe.note() != null) {
            builder.addText(recipe.note(), 88, 10).setPosition(76, 53);
        } else {
            builder.addText(Component.literal("20.0s"), 50, 10).setPosition(96, 38);
        }
    }
}
