package com.wereworld.effect;

import java.util.List;

import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class LycanthropyInfectionEffect extends MobEffect {
    public LycanthropyInfectionEffect() {
        super(MobEffectCategory.HARMFUL, 0x4A0E17);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            // Partículas de infección periódicas
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                    player.getX(), player.getY() + player.getBbHeight() * 0.5, player.getZ(),
                    1, 0.2, 0.2, 0.2, 0.02);

            var effectInstance = player.getEffect(ModMobEffects.LYCANTHROPY_INFECTION);
            if (effectInstance != null && effectInstance.getDuration() <= 20) {
                // Transmutación al expirar los 15 minutos (solo si el jugador no es ya licántropo)
                if (!com.wereworld.lycanthropy.LycanthropyManager.isLycanthrope(player)) {
                    player.getPersistentData().putBoolean("wereworld_lycanthrope", true);
                    player.sendSystemMessage(Component.translatable("message.wereworld.curse_took_body"));
                    level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.2F, 0.8F);
                }
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 40 == 0 || duration <= 20;
    }

    // Incurable con leche o miel en NeoForge
    public List<ItemStack> getCurativeItems() {
        return List.of();
    }
}
