package com.wereworld.item;

import com.wereworld.registry.ModMobEffects;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BurningPurificationAlcoholItem extends BaseBeverageItem {
    public BurningPurificationAlcoholItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void applyBeverageEffects(ItemStack stack, Level level, LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(ModMobEffects.BURNING_PURIFICATION, 1800, 0));
        if (entity instanceof Player player) {
            player.sendSystemMessage(Component.translatable("message.wereworld.burning_purification_drunk"));
        }
    }
}
