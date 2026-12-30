package com.wereworld.effect;

import com.wereworld.registry.ModMobEffects;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class WolfsbaneStewEffect extends MobEffect {
    public WolfsbaneStewEffect() {
        super(MobEffectCategory.HARMFUL, 0x4B0082);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        int roll = level.getRandom().nextInt(100) + 1; // 1 a 100

        if (roll == 1) {
            // 1% Probabilidad: Absorción equivalente al 200% de la vida total del jugador
            float maxHealth = entity.getMaxHealth();
            float absorption = maxHealth * 2.0F;
            ServerPlayer sp = entity instanceof ServerPlayer s ? s : null;
            RpgStatsProfile profile = sp != null ? RpgStatsManager.getProfile(sp) : null;
            if (profile != null) {
                absorption = Math.min(absorption, (float) profile.getMaxAbsorptionCap());
            }
            int absAmplifier = Math.max(0, (int) Math.ceil(absorption / 4.0F) - 1);
            entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, absAmplifier));
            entity.setAbsorptionAmount(absorption);
            if (sp != null) {
                RpgStatsManager.enforceAbsorptionCap(sp, profile);
            }

            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    15, 0.3, 0.3, 0.3, 0.1);
        } else if (roll <= 34) {
            // 33% Probabilidad (2..34): Náuseas durante 30 segundos
            entity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 30 * 20, 0));

            level.sendParticles(ParticleTypes.WITCH,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    8, 0.2, 0.2, 0.2, 0.05);
        } else if (roll <= 67) {
            // 33% Probabilidad (35..67): Veneno II durante 15 segundos
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 15 * 20, 1));

            level.sendParticles(ParticleTypes.ITEM_SLIME,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    10, 0.2, 0.2, 0.2, 0.05);
        } else {
            // 33% Probabilidad (68..100): Daño instantáneo que deja al jugador a 1 punto de vida (0.5 corazón)
            if (entity.getHealth() > 1.0F) {
                entity.setHealth(1.0F);
                entity.hurtServer(level, entity.damageSources().magic(), 0.001F);
            }

            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    12, 0.3, 0.3, 0.3, 0.1);
        }

        // Remueve el efecto marcador inmediatamente tras resolver el resultado
        entity.removeEffect(ModMobEffects.WOLFSBANE_STEW_EFFECT);
        return false;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
