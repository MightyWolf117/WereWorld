package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes;
import com.wereworld.integration.jei.WereWorldJeiRecipes.FoundryJeiRecipe;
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

import java.util.Locale;

public class FoundryCategory implements IRecipeCategory<FoundryJeiRecipe> {

    public static final IRecipeType<FoundryJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "foundry", FoundryJeiRecipe.class);

    private final IDrawable icon;

    public FoundryCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.FOUNDRY.get());
    }

    @Override
    public IRecipeType<FoundryJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.foundry");
    }

    @Override
    public int getWidth() {
        return 166;
    }

    @Override
    public int getHeight() {
        return 72;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public @Nullable Identifier getIdentifier(FoundryJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FoundryJeiRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < 3; i++) {
            var slot = builder.addInputSlot(8 + i * 20, 10).setStandardSlotBackground();
            if (i < recipe.inputs().size()) {
                slot.addItemStacks(recipe.inputs().get(i));
            }
        }
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 28, 46)
                .setStandardSlotBackground()
                .addItemStacks(WereWorldJeiRecipes.foundryFuels());
        builder.addOutputSlot(132, 10)
                .setOutputSlotBackground()
                .add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, FoundryJeiRecipe recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(recipe.cookTimeTicks()).setPosition(84, 10);
        builder.addAnimatedRecipeFlameWidget(400).setPosition(29, 29);
        builder.addCookingExperienceText(recipe.experience(), 84, 10).setPosition(76, 36);
        String secs = String.format(Locale.ROOT, "%.1fs", recipe.cookTimeTicks() / 20.0);
        builder.addText(Component.literal(secs), 84, 10).setPosition(76, 47);
        if (recipe.note() != null) {
            builder.addText(recipe.note(), 158, 10).setPosition(4, 59);
        }
    }
}
