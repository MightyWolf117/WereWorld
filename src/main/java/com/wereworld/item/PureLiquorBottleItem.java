package com.wereworld.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PureLiquorBottleItem extends BaseBeverageItem {
    public PureLiquorBottleItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void applyBeverageEffects(ItemStack stack, Level level, LivingEntity entity) {
        // Náuseas I durante 15 segundos (300 ticks)
        entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 300, 0));
        // Fuerza IV durante 1 minuto y 15 segundos (75 segundos = 1500 ticks)
        entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 1500, 3));
    }
}
