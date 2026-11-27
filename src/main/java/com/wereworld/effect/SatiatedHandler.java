package com.wereworld.effect;

import com.wereworld.WereWorld;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class SatiatedHandler {

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(ModMobEffects.SATIATED)) {
            // Inmunidad completa al efecto de Hambre
            if (event.getEffectInstance().getEffect().is(MobEffects.HUNGER.unwrapKey().orElse(null))) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(ModMobEffects.SATIATED)) {
            MobEffectInstance effect = event.getEffectInstance();
            // Los efectos negativos duran un 50% menos (excepto la infección de licantropía)
            if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                if (!effect.getEffect().is(ModMobEffects.LYCANTHROPY_INFECTION.unwrapKey().orElse(null))) {
                    effect.mapDuration(dur -> Math.max(1, dur / 2));
                }
            }
        }
    }
}
