package com.wereworld.item;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class MilkBreadRollItem extends Item {
    public static final FoodProperties FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(7)
            .saturationModifier(1.0F) // 7.0F de saturación
            .build();

    public MilkBreadRollItem(Properties properties) {
        super(properties.food(FOOD_PROPERTIES));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            // Limpia 1 efecto negativo aleatorio
            List<MobEffectInstance> harmfulEffects = new ArrayList<>();
            for (MobEffectInstance instance : entity.getActiveEffects()) {
                if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                    harmfulEffects.add(instance);
                }
            }

            if (!harmfulEffects.isEmpty()) {
                int index = entity.getRandom().nextInt(harmfulEffects.size());
                entity.removeEffect(harmfulEffects.get(index).getEffect());
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
