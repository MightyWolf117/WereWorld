package com.wereworld.effect;

import com.wereworld.WereWorld;
import com.wereworld.mixin.MobEffectInstanceAccessor;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * Acumulación de duración y jerarquía para el efecto Suerte (MobEffects.LUCK):
 * - Mismo nivel: suma la duración restante + nueva duración hasta un máximo de 30:00 (36,000 ticks).
 * - Nivel mayor: reemplaza por completo el efecto anterior con el nuevo nivel y su duración (sin hiddenEffect).
 * - Nivel menor: no degrada ni sobreescribe el efecto activo de nivel superior.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class LuckPotionHandler {

    public static final int MAX_LUCK_DURATION_TICKS = 36000; // 30:00 min

    @SubscribeEvent
    public static void onLuckApplicable(MobEffectEvent.Applicable event) {
        MobEffectInstance incoming = event.getEffectInstance();
        if (incoming.getEffect().value() != MobEffects.LUCK.value()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        MobEffectInstance current = entity.getEffect(MobEffects.LUCK);
        if (current != null && current.getAmplifier() > incoming.getAmplifier()) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void onLuckAdded(MobEffectEvent.Added event) {
        MobEffectInstance incoming = event.getEffectInstance();
        if (incoming.getEffect().value() != MobEffects.LUCK.value()) {
            return;
        }
        MobEffectInstance old = event.getOldEffectInstance();
        if (old == null || old.getEffect().value() != MobEffects.LUCK.value()) {
            if (!incoming.isInfiniteDuration() && incoming.getDuration() > MAX_LUCK_DURATION_TICKS) {
                ((MobEffectInstanceAccessor) incoming).wereworld$setDuration(MAX_LUCK_DURATION_TICKS);
            }
            return;
        }

        if (old.getAmplifier() == incoming.getAmplifier()) {
            if (!old.isInfiniteDuration() && !incoming.isInfiniteDuration()) {
                int combined = (int) Math.min((long) MAX_LUCK_DURATION_TICKS,
                        (long) old.getDuration() + (long) incoming.getDuration());
                ((MobEffectInstanceAccessor) incoming).wereworld$setDuration(combined);
            }
        } else if (incoming.getAmplifier() > old.getAmplifier()) {
            if (!incoming.isInfiniteDuration() && incoming.getDuration() > MAX_LUCK_DURATION_TICKS) {
                ((MobEffectInstanceAccessor) incoming).wereworld$setDuration(MAX_LUCK_DURATION_TICKS);
            }
            // Evita que vanilla empuje el efecto de nivel menor a hiddenEffect si su duración era mayor
            if (!old.isInfiniteDuration() && !incoming.isInfiniteDuration() && incoming.getDuration() < old.getDuration()) {
                ((MobEffectInstanceAccessor) old).wereworld$setDuration(0);
            }
        }
    }
}
