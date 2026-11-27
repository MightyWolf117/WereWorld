package com.wereworld.item;

import com.wereworld.event.VillagerFollowHandler;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ArtisanBreadItem extends Item {
    public static final FoodProperties FOOD_PROPERTIES = new FoodProperties.Builder()
            .nutrition(9)
            .saturationModifier(1.0F) // 9.0F de saturación
            .build();

    public ArtisanBreadItem(Properties properties) {
        super(properties.food(FOOD_PROPERTIES));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity interactionTarget, InteractionHand hand) {
        if (interactionTarget instanceof Villager villager) {
            if (!player.level().isClientSide()) {
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                villager.playSound(SoundEvents.VILLAGER_YES, 1.0F, 1.0F);
                if (villager.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HEART,
                            villager.getX(), villager.getY() + 1.2, villager.getZ(),
                            5, 0.3, 0.3, 0.3, 0.05);
                }
                // El aldeano sigue al jugador durante 10 segundos (200 ticks)
                VillagerFollowHandler.makeVillagerFollow(villager, player, 200);
                player.sendSystemMessage(Component.translatable("message.wereworld.villager_follows_bread"));
            }
            return InteractionResult.SUCCESS;
        }
        return super.interactLivingEntity(stack, player, interactionTarget, hand);
    }
}
