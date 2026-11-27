package com.wereworld.effect;

import com.wereworld.lycanthropy.LycanthropyManager;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class CanineChannelingEffect extends MobEffect {
    public CanineChannelingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8B0000); // Carmesí alfa
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof Player player && LycanthropyManager.isLycanthrope(player)) {
            // Activo durante la noche (oscuridad celestial >= 4)
            boolean isNight = level.getSkyDarken() >= 4;
            if (isNight) {
                // Regeneración 4 (amp 3)
                if (!player.hasEffect(MobEffects.REGENERATION)) {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 3, false, false, true));
                }

                // Cada 15 segundos (300 ticks) aumenta en +1 todos los atributos alfa de licántropo (acumulable)
                if (player.tickCount % 300 == 0) {
                    var data = player.getPersistentData();
                    int curHp = data.getIntOr("wereworld_alpha_health", 0);
                    int curDef = data.getIntOr("wereworld_alpha_defense", 0);
                    int curSpd = data.getIntOr("wereworld_alpha_speed", 0);
                    int curJmp = data.getIntOr("wereworld_alpha_jump", 0);
                    int curAtk = data.getIntOr("wereworld_alpha_attack", 0);

                    data.putInt("wereworld_alpha_health", curHp + 1);
                    data.putInt("wereworld_alpha_defense", curDef + 1);
                    data.putInt("wereworld_alpha_speed", curSpd + 1);
                    data.putInt("wereworld_alpha_jump", curJmp + 1);
                    data.putInt("wereworld_alpha_attack", curAtk + 1);

                    LycanthropyManager.applyAttributes(player);

                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 15, 0.4, 0.6, 0.4, 0.05);
                    player.sendSystemMessage(Component.translatable("message.wereworld.canine_channeling_boost"));
                }
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
