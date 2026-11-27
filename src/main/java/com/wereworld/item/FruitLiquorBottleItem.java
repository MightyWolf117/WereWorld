package com.wereworld.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FruitLiquorBottleItem extends BaseBeverageItem {
    public FruitLiquorBottleItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void applyBeverageEffects(ItemStack stack, Level level, LivingEntity entity) {
        // Efectos del licor puro:
        entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 300, 0));
        entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 1500, 3));

        // Efectos frutales añadidos:
        entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 2400, 1)); // Velocidad II
        entity.addEffect(new MobEffectInstance(MobEffects.HASTE, 2400, 1)); // Prisa minera II
    }
}
