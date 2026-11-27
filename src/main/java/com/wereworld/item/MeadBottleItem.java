package com.wereworld.item;

import com.wereworld.registry.ModMobEffects;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MeadBottleItem extends BaseBeverageItem {
    public MeadBottleItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void applyBeverageEffects(ItemStack stack, Level level, LivingEntity entity) {
        // Fuerza III durante 5 minutos (6000 ticks)
        entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 6000, 2));
        // Efecto de desorientación de proyectiles (Hidromiel) durante 5 minutos
        entity.addEffect(new MobEffectInstance(ModMobEffects.MEAD_DRUNKENNESS, 6000, 0));
    }
}
