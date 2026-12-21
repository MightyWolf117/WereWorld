package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes.BeverageBarrelJeiRecipe;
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

public class BeverageBarrelCategory implements IRecipeCategory<BeverageBarrelJeiRecipe> {

    public static final IRecipeType<BeverageBarrelJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "beverage_barrel", BeverageBarrelJeiRecipe.class);

    private final IDrawable icon;

    public BeverageBarrelCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.BEVERAGE_BARREL.get());
    }

    @Override
    public IRecipeType<BeverageBarrelJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.beverage_barrel");
    }

    @Override
    public int getWidth() {
        return 172;
    }

    @Override
    public int getHeight() {
        return 64;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public @Nullable Identifier getIdentifier(BeverageBarrelJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BeverageBarrelJeiRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(8, 14).setStandardSlotBackground().add(recipe.water());
        builder.addInputSlot(30, 14).setStandardSlotBackground().add(recipe.baseIngredient());
        builder.addInputSlot(52, 14).setStandardSlotBackground().add(recipe.yeast());
        builder.addInputSlot(74, 14).setStandardSlotBackground().add(recipe.bottleIn());
        builder.addOutputSlot(140, 14).setOutputSlotBackground().add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, BeverageBarrelJeiRecipe recipe, IFocusGroup focuses) {
        builder.addAnimatedRecipeArrowWidget(1200).setPosition(104, 14);
        builder.addText(Component.translatable("jei.wereworld.beverage.note"), 164, 10).setPosition(4, 44);
    }
}
