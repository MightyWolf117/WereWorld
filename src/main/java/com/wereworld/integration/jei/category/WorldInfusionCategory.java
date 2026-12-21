package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes.WorldInfusionJeiRecipe;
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
import org.jspecify.annotations.Nullable;

public class WorldInfusionCategory implements IRecipeCategory<WorldInfusionJeiRecipe> {

    public static final IRecipeType<WorldInfusionJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "world_infusion", WorldInfusionJeiRecipe.class);

    private final IDrawable icon;

    public WorldInfusionCategory(IGuiHelper guiHelper) {
        var holder = ModItems.ENCHANTED_MINERALS.get("wolfite");
        this.icon = guiHelper.createDrawableItemLike(holder != null ? holder.get() : ModItems.WOLFITE_INGOT.get());
    }

    @Override
    public IRecipeType<WorldInfusionJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.world_infusion");
    }

    @Override
    public int getWidth() {
        return 172;
    }

    @Override
    public int getHeight() {
        return 60;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public @Nullable Identifier getIdentifier(WorldInfusionJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, WorldInfusionJeiRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(14, 14).setStandardSlotBackground().add(recipe.input());
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 56, 14)
                .setStandardSlotBackground()
                .addItemStacks(recipe.catalystBlocks());
        builder.addOutputSlot(136, 14).setOutputSlotBackground().add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, WorldInfusionJeiRecipe recipe, IFocusGroup focuses) {
        builder.addRecipePlusSignWidget().setPosition(36, 15);
        builder.addRecipeArrowWidget().setPosition(94, 14);
        builder.addText(recipe.requirementText(), 164, 16).setPosition(4, 38);
    }
}
