package com.wereworld.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SilverPoisonEffect extends MobEffect {
    public SilverPoisonEffect() {
        super(MobEffectCategory.HARMFUL, 0xCCD1D9);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        boolean isUndead = entity.isInvertedHealAndHarm();
        boolean isLycanthrope = entity.getType().getDescriptionId().contains("werewolf");

        if (isUndead || isLycanthrope) {
            float damagePerSecond;
            switch (amplifier) {
                case 1 -> damagePerSecond = 7.0F; // Nivel 2: 3.5 corazones/s
                case 2 -> damagePerSecond = 10.0F; // Nivel 3: 5.0 corazones/s
                default -> damagePerSecond = 5.0F; // Nivel 1: 2.5 corazones/s (5.0 HP/s)
            }

            entity.hurtServer(level, entity.damageSources().magic(), damagePerSecond);

            level.sendParticles(ParticleTypes.CRIT,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    3, 0.2, 0.2, 0.2, 0.05);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }
}
