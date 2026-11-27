package com.wereworld.effect;

import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class BurningPurificationEffect extends MobEffect {
    public BurningPurificationEffect() {
        super(MobEffectCategory.NEUTRAL, 0xE25822); // Fuego plateado
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        // Inmunidad a la infección: Si la tiene, la remueve
        if (entity.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION)) {
            entity.removeEffect(ModMobEffects.LYCANTHROPY_INFECTION);
        }

        // 1 punto de daño por segundo (20 ticks)
        if (entity.tickCount % 20 == 0) {
            entity.hurtServer(level, level.damageSources().magic(), 1.0F);
            level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY() + 0.8, entity.getZ(), 5, 0.2, 0.4, 0.2, 0.02);
        }

        // Chequeo de expiración para activar el efecto residual
        MobEffectInstance currentInst = entity.getEffect(ModMobEffects.BURNING_PURIFICATION);
        if (currentInst != null && currentInst.getDuration() <= 1) {
            entity.addEffect(new MobEffectInstance(ModMobEffects.PURIFICATION_EXHAUSTION, 3600, 0));
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
