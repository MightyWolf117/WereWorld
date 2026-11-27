package com.wereworld.item;

import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

public class CookedRiceBowlItem extends Item {
    public static final FoodProperties DEFAULT_FOOD = new FoodProperties.Builder()
            .nutrition(4)
            .saturationModifier(1.0F) // 4 * 1.0 = 4.0 de saturación
            .build();

    public CookedRiceBowlItem(Properties properties) {
        super(properties.food(DEFAULT_FOOD).stacksTo(16));
    }

    public static ItemStack createPortion(int extraNutrition, float extraSaturation, List<String> ingredientNames) {
        ItemStack stack = new ItemStack(com.wereworld.registry.ModItems.COOKED_RICE_BOWL.get());

        if (!ingredientNames.isEmpty()) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                tag.putInt("extra_nutrition", extraNutrition);
                tag.putFloat("extra_saturation", extraSaturation);
                tag.putBoolean("has_extras", true);

                net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
                for (String name : ingredientNames) {
                    list.add(net.minecraft.nbt.StringTag.valueOf(name));
                }
                tag.put("ingredients", list);
            });

            // Nombre dinámico: Arroz con {ingrediente 1}, {ingrediente 2} y {ingrediente 3}
            String formatted = formatIngredients(ingredientNames);
            stack.set(DataComponents.CUSTOM_NAME, Component.literal("§6Arroz con " + formatted));
        }

        return stack;
    }

    private static String formatIngredients(List<String> names) {
        if (names.isEmpty()) return "";
        if (names.size() == 1) return names.get(0);
        if (names.size() == 2) return names.get(0) + " y " + names.get(1);
        return names.get(0) + ", " + names.get(1) + " y " + names.get(2);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        boolean hasExtras = customData != null && customData.copyTag().getBooleanOr("has_extras", false);

        if (!level.isClientSide() && entity instanceof Player player) {
            if (hasExtras) {
                // Otorga el efecto especial de Saciedad durante 3 minutos (3600 ticks)
                player.addEffect(new MobEffectInstance(ModMobEffects.SATIATED, 3600, 0));

                int extraNutrition = customData.copyTag().getIntOr("extra_nutrition", 0);
                float extraSaturation = customData.copyTag().getFloatOr("extra_saturation", 0.0F);

                if (extraNutrition > 0) {
                    player.getFoodData().eat(extraNutrition, extraSaturation);
                }
            }

            // Devuelve el cuenco vacío al terminar de comer
            if (!player.isCreative()) {
                if (stack.getCount() == 1) {
                    super.finishUsingItem(stack, level, entity);
                    return new ItemStack(Items.BOWL);
                } else {
                    player.getInventory().add(new ItemStack(Items.BOWL));
                }
            }
        }

        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && customData.copyTag().getBooleanOr("has_extras", false)) {
            tooltip.accept(Component.literal("§e✦ Otorga el estado de Saciedad"));
            tooltip.accept(Component.literal("§7  • Inmunidad al hambre"));
            tooltip.accept(Component.literal("§7  • 50% menos duración de efectos negativos"));
        } else {
            tooltip.accept(Component.literal("§7Porción de arroz simple al vapor"));
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
