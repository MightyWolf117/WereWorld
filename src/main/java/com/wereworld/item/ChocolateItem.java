package com.wereworld.item;

import com.wereworld.lycanthropy.LycanthropyManager;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ChocolateItem extends Item {
    public static final FoodProperties FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(4)
            .saturationModifier(0.25F) // 4 * 0.25 = 1.0F de saturación
            .build();

    public ChocolateItem(Properties properties) {
        super(properties.food(FOOD_PROPERTIES));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof Player player) {
            if (LycanthropyManager.isLycanthrope(player)) {
                // En licántropo: Náuseas máximo durante 5 segundos (100 ticks)
                player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 5 * 20, 255));
                player.sendSystemMessage(Component.translatable("message.wereworld.chocolate_toxic"));
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
