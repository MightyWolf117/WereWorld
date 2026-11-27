package com.wereworld.item;

import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LunarGoddessConnectionItem extends BaseBeverageItem {
    public LunarGoddessConnectionItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void applyBeverageEffects(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof Player player) {
            if (LycanthropyManager.isLycanthrope(player)) {
                player.addEffect(new MobEffectInstance(ModMobEffects.LUNAR_GODDESS_CONNECTION, 72000, 0));
                level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, player.getSoundSource(), 1.0F, 1.2F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 50, 0.5, 1.0, 0.5, 0.1);
                }
                player.sendSystemMessage(Component.translatable("message.wereworld.lunar_goddess_connected_1"));
                player.sendSystemMessage(Component.translatable("message.wereworld.lunar_goddess_connected_2"));
            } else {
                player.sendSystemMessage(Component.translatable("message.wereworld.lunar_goddess_mortal_rejected"));
            }
        }
    }
}
