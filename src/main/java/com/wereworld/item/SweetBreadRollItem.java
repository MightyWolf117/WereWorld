package com.wereworld.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SweetBreadRollItem extends Item {
    public static final FoodProperties FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(4)
            .saturationModifier(1.5F) // 4 * 1.5 = 6.0F de saturación
            .build();

    public SweetBreadRollItem(Properties properties) {
        super(properties.food(FOOD_PROPERTIES));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!level.isClientSide() && entity instanceof Player player) {
            // Efecto Pico de Azúcar: Consume toda la saturación y cura los corazones equivalentes
            float currentSaturation = player.getFoodData().getSaturationLevel();
            if (currentSaturation > 0.0F) {
                player.heal(currentSaturation);
                player.getFoodData().setSaturation(0.0F);

                player.sendSystemMessage(Component.translatable("message.wereworld.sugar_rush_healed", String.format(java.util.Locale.ROOT, "%.1f", currentSaturation)));

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HEART,
                            player.getX(), player.getY() + 1.0, player.getZ(),
                            8, 0.4, 0.4, 0.4, 0.05);
                }
                player.playSound(SoundEvents.PLAYER_LEVELUP, 0.7F, 1.8F);
            }
        }

        return result;
    }
}
