package com.wereworld.effect;

import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class LunarGoddessConnectionEffect extends MobEffect {
    public LunarGoddessConnectionEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x00E5FF); // Azul divino lunar resplandeciente
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof Player player && LycanthropyManager.isLycanthrope(player)) {
            var data = player.getPersistentData();
            boolean atCriticalHealth = player.getHealth() <= 1.0F;

            // Manejo de stats de bonificación divina
            if (!atCriticalHealth) {
                if (!data.getBooleanOr("wereworld_goddess_boosted", false)) {
                    data.putBoolean("wereworld_goddess_boosted", true);
                    // Guardar estadísticas previas si no están guardadas
                    data.putInt("pre_goddess_hp", data.getIntOr("wereworld_alpha_health", 0));
                    data.putInt("pre_goddess_def", data.getIntOr("wereworld_alpha_defense", 0));
                    data.putInt("pre_goddess_spd", data.getIntOr("wereworld_alpha_speed", 0));
                    data.putInt("pre_goddess_jmp", data.getIntOr("wereworld_alpha_jump", 0));
                    data.putInt("pre_goddess_atk", data.getIntOr("wereworld_alpha_attack", 0));

                    // Boost: Si ya estaban al máximo (20), otorga 30 (+50% más), de lo contrario 20 (máximo estándar)
                    int targetStat = 20;
                    if (data.getIntOr("pre_goddess_hp", 0) >= 20 && data.getIntOr("pre_goddess_atk", 0) >= 20) {
                        targetStat = 30; // +50% del máximo
                    }

                    data.putInt("wereworld_alpha_health", targetStat);
                    data.putInt("wereworld_alpha_defense", targetStat);
                    data.putInt("wereworld_alpha_speed", targetStat);
                    data.putInt("wereworld_alpha_jump", targetStat);
                    data.putInt("wereworld_alpha_attack", targetStat);
                    LycanthropyManager.applyAttributes(player);
                }
            } else {
                // Si la vida baja a 1 punto, las estadísticas adicionales dejan de aumentarse por el efecto
                if (data.getBooleanOr("wereworld_goddess_boosted", false)) {
                    data.putBoolean("wereworld_goddess_boosted", false);
                    data.putInt("wereworld_alpha_health", data.getIntOr("pre_goddess_hp", 0));
                    data.putInt("wereworld_alpha_defense", data.getIntOr("pre_goddess_def", 0));
                    data.putInt("wereworld_alpha_speed", data.getIntOr("pre_goddess_spd", 0));
                    data.putInt("wereworld_alpha_jump", data.getIntOr("pre_goddess_jmp", 0));
                    data.putInt("wereworld_alpha_attack", data.getIntOr("pre_goddess_atk", 0));
                    LycanthropyManager.applyAttributes(player);
                }
            }

            // Partículas divinas sutiles
            if (player.tickCount % 20 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 3, 0.3, 0.5, 0.3, 0.02);
            }

            // Transición al expirar
            MobEffectInstance currentInst = player.getEffect(ModMobEffects.LUNAR_GODDESS_CONNECTION);
            if (currentInst != null && currentInst.getDuration() <= 1) {
                // Restaurar stats base
                if (data.getBooleanOr("wereworld_goddess_boosted", false)) {
                    data.putBoolean("wereworld_goddess_boosted", false);
                    data.putInt("wereworld_alpha_health", data.getIntOr("pre_goddess_hp", 0));
                    data.putInt("wereworld_alpha_defense", data.getIntOr("pre_goddess_def", 0));
                    data.putInt("wereworld_alpha_speed", data.getIntOr("pre_goddess_spd", 0));
                    data.putInt("wereworld_alpha_jump", data.getIntOr("pre_goddess_jmp", 0));
                    data.putInt("wereworld_alpha_attack", data.getIntOr("pre_goddess_atk", 0));
                    LycanthropyManager.applyAttributes(player);
                }
                player.addEffect(new MobEffectInstance(ModMobEffects.LUNAR_GODDESS_EXHAUSTION, 36000, 0));
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
