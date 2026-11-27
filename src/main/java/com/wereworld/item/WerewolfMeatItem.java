package com.wereworld.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class WerewolfMeatItem extends Item {
    public static final FoodProperties FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(6)
            .saturationModifier(1.0F) // 6.0 de saturación
            .build();

    public static final FoodProperties COOKED_FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(8)
            .saturationModifier(1.8F) // Alta saturación (28.8)
            .build();

    public static final FoodProperties COOKED_ALPHA_FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(10)
            .saturationModifier(2.0F) // Muy alta saturación (40.0)
            .build();

    private final int buffTicks;

    public WerewolfMeatItem(Properties properties) {
        this(properties, false, false);
    }

    public WerewolfMeatItem(Properties properties, boolean cooked, boolean isAlpha) {
        super(properties.food(cooked
                ? (isAlpha ? COOKED_ALPHA_FOOD_PROPERTIES : COOKED_FOOD_PROPERTIES)
                : FOOD_PROPERTIES));
        this.buffTicks = (cooked && isAlpha) ? 8400 : 6000;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            // Buff de Fuerza 1 y Resistencia 1 durante 5-7 minutos
            entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, this.buffTicks, 0));
            entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, this.buffTicks, 0));
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
