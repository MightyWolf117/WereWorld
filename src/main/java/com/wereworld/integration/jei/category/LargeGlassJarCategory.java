package com.wereworld.integration.jei.category;

import com.wereworld.WereWorld;
import com.wereworld.integration.jei.WereWorldJeiRecipes.LargeGlassJarJeiRecipe;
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

public class LargeGlassJarCategory implements IRecipeCategory<LargeGlassJarJeiRecipe> {

    public static final IRecipeType<LargeGlassJarJeiRecipe> TYPE =
            IRecipeType.create(WereWorld.MODID, "large_glass_jar", LargeGlassJarJeiRecipe.class);

    private final IDrawable icon;

    public LargeGlassJarCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(ModBlocks.LARGE_GLASS_JAR.get());
    }

    @Override
    public IRecipeType<LargeGlassJarJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.wereworld.category.large_glass_jar");
    }

    @Override
    public int getWidth() {
        return 166;
    }

    @Override
    public int getHeight() {
        return 62;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public @Nullable Identifier getIdentifier(LargeGlassJarJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LargeGlassJarJeiRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(16, 14)
                .setStandardSlotBackground()
                .addItemStacks(recipe.waterInputs());
        builder.addInputSlot(56, 14)
                .setStandardSlotBackground()
                .addItemStacks(recipe.cultureFoods());
        builder.addOutputSlot(130, 14)
                .setOutputSlotBackground()
                .add(recipe.output());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, LargeGlassJarJeiRecipe recipe, IFocusGroup focuses) {
        builder.addRecipePlusSignWidget().setPosition(38, 15);
        builder.addAnimatedRecipeArrowWidget(1200).setPosition(88, 14);
        builder.addText(Component.translatable("jei.wereworld.jar.cycle"), 158, 10).setPosition(4, 38);
        builder.addText(Component.translatable("jei.wereworld.jar.bonus"), 158, 10).setPosition(4, 49);
    }
}
