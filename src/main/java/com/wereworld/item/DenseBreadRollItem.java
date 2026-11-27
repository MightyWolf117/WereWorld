package com.wereworld.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public class DenseBreadRollItem extends Item {
    public static final FoodProperties FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(5)
            .saturationModifier(1.2F) // 5 * 1.2 = 6.0F (equivalente al pan estándar vanilla)
            .build();

    public DenseBreadRollItem(Properties properties) {
        super(properties.food(FOOD_PROPERTIES));
    }

    @Override
    public int getUseDuration(net.minecraft.world.item.ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return 64; // Lento de comer por su alto nivel de miga húmeda (64 ticks = 3.2s vs 32 ticks estándar)
    }
}
