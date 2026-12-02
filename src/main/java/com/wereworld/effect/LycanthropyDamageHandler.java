package com.wereworld.effect;

import com.wereworld.Config;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = "wereworld")
public class LycanthropyDamageHandler {

    @SubscribeEvent
    public static void onLivingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();

        // 1. VULNERABILIDAD AL FUEGO SOLO EN FORMA DE BESTIA (nunca en forma humana)
        if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
            boolean isLycanBeast = false;
            if (victim instanceof Player player) {
                isLycanBeast = LycanthropyManager.isLycanthrope(player) && LycanthropyManager.isTransformed(player);
            } else {
                isLycanBeast = victim instanceof com.wereworld.entity.WerewolfEntity;
            }

            if (isLycanBeast) {
                float fireMultiplier = Config.FIRE_DAMAGE_MULTIPLIER.get().floatValue();
                event.setAmount(event.getAmount() * fireMultiplier);
                // Evitar que el licántropo apague el fuego instantáneamente o regenere pasivamente en llamas
                if (victim.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION)) {
                    victim.removeEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
                }
            }
        }

        // 2. RESISTENCIA A LICÁNTROPOS OTORGADA POR POCIONES/BEBIDAS
        if (victim.hasEffect(ModMobEffects.LYCANTHROPY_RESISTANCE)) {
            var attacker = event.getSource().getEntity();
            if (attacker instanceof LivingEntity livingAttacker) {
                boolean isLycanthrope = livingAttacker.getType().getDescriptionId().contains("werewolf");
                if (isLycanthrope) {
                    MobEffectInstance effect = victim.getEffect(ModMobEffects.LYCANTHROPY_RESISTANCE);
                    if (effect != null) {
                        int amp = effect.getAmplifier();
                        float reduction;
                        switch (amp) {
                            case 1 -> reduction = 0.40F; // Nivel 2: 40% reducción
                            case 2 -> reduction = 0.50F; // Nivel 3: 50% reducción
                            default -> reduction = 0.30F; // Nivel 1: 30% reducción
                        }
                        event.setAmount(event.getAmount() * (1.0F - reduction));
                    }
                }
            }
        }
    }
}
