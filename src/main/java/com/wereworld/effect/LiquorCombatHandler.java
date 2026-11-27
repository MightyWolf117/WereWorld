package com.wereworld.effect;

import com.wereworld.WereWorld;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class LiquorCombatHandler {

    // 1. Desviación de trayectoria en proyectiles lanzados por jugadores con Hidromiel
    @SubscribeEvent
    public static void onProjectileJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Projectile projectile && !event.getLevel().isClientSide()) {
            Entity owner = projectile.getOwner();
            if (owner instanceof Player player && player.hasEffect(ModMobEffects.MEAD_DRUNKENNESS)) {
                var vel = projectile.getDeltaMovement();
                double speed = vel.length();
                if (speed > 0.05) {
                    double spread = 0.35;
                    double rx = (player.getRandom().nextDouble() - 0.5) * spread * speed;
                    double ry = (player.getRandom().nextDouble() - 0.5) * spread * speed;
                    double rz = (player.getRandom().nextDouble() - 0.5) * spread * speed;
                    projectile.setDeltaMovement(vel.add(rx, ry, rz));
                }
            }
        }
    }

    // 2. Modificaciones de daño en combate por licores y elixires
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        Entity attackerEntity = event.getSource().getEntity();

        // A) Atacante con Conexión Lunar (+50% daño y golpe crítico garantizado)
        if (attackerEntity instanceof Player attPlayer && attPlayer.hasEffect(ModMobEffects.LUNAR_GODDESS_CONNECTION)) {
            event.setAmount(event.getAmount() * 1.50F);
            if (victim.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + 1.0, victim.getZ(), 15, 0.4, 0.4, 0.4, 0.1);
                sl.sendParticles(ParticleTypes.ENCHANTED_HIT, victim.getX(), victim.getY() + 1.0, victim.getZ(), 10, 0.4, 0.4, 0.4, 0.1);
            }
            victim.level().playSound(null, victim.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, victim.getSoundSource(), 1.0F, 1.2F);
        }

        // B) Atacante con Resaca Lunar (daño forzado a 1 punto, sin críticos)
        if (attackerEntity instanceof Player attPlayer && attPlayer.hasEffect(ModMobEffects.LUNAR_GODDESS_EXHAUSTION)) {
            event.setAmount(1.0F);
        }

        // C) Víctima con Conexión Lunar: la vida no puede bajar de 1 punto de vida
        if (victim instanceof Player player && player.hasEffect(ModMobEffects.LUNAR_GODDESS_CONNECTION)) {
            float health = player.getHealth();
            if (event.getAmount() >= health) {
                event.setAmount(Math.max(0.0F, health - 1.0F));
            }
        }

        // D) Víctima con Alcohol Ardiente de la Purificación (-80% daño de no-muertos y licántropos)
        if (victim instanceof Player player && player.hasEffect(ModMobEffects.BURNING_PURIFICATION)) {
            if (isUndeadOrLycanthrope(attackerEntity)) {
                event.setAmount(event.getAmount() * 0.20F);
            }
        }

        // E) Víctima con Resaca de Purificación (+80% daño de no-muertos y licántropos, -50% eficacia de armadura)
        if (victim instanceof Player player && player.hasEffect(ModMobEffects.PURIFICATION_EXHAUSTION)) {
            if (isUndeadOrLycanthrope(attackerEntity)) {
                event.setAmount(event.getAmount() * 1.80F);
            } else {
                event.setAmount(event.getAmount() * 1.25F);
            }
        }
    }

    // 3. Inmunidades contra efectos nocivos
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();

        // Inmunidad del Alcohol Antiséptico a Hambre, Wither y Debilidad
        if (entity.hasEffect(ModMobEffects.ANTISEPTIC_PROTECTION)) {
            var effect = event.getEffectInstance().getEffect();
            if (effect.is(MobEffects.HUNGER.unwrapKey().orElse(null))
                    || effect.is(MobEffects.WITHER.unwrapKey().orElse(null))
                    || effect.is(MobEffects.WEAKNESS.unwrapKey().orElse(null))) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }

        // Inmunidad del Alcohol Ardiente a la Infección de Licantropía
        if (entity.hasEffect(ModMobEffects.BURNING_PURIFICATION)) {
            var effect = event.getEffectInstance().getEffect();
            if (effect.is(ModMobEffects.LYCANTHROPY_INFECTION.unwrapKey().orElse(null))) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
    }

    private static boolean isUndeadOrLycanthrope(Entity entity) {
        if (entity instanceof LivingEntity living) {
            if (living.isInvertedHealAndHarm()) {
                return true; // No-muertos vanilla (Zombies, Esqueletos, Wither, Phantoms, Zoglins, etc.)
            }
            if (living instanceof WerewolfEntity) {
                return true; // Licántropos del mod
            }
            if (living instanceof Player p && LycanthropyManager.isLycanthrope(p)) {
                return true; // Jugadores infectados o licántropos
            }
        }
        return false;
    }
}
