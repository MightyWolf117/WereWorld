package com.wereworld.rpg;

import java.util.ArrayList;
import java.util.List;

import com.wereworld.WereWorld;
import com.wereworld.effect.ApexPredatorEffect;
import com.wereworld.network.DamageIndicatorPayload;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;

/**
 * Motor de combate RPG:
 * - Críticos por probabilidad + daño crítico lineal + Pasiva [Depredador APEX] (consecutivos +10%).
 * - Perforación (jugador o mob según dificultad) y Resistencia porcentual.
 * - Pasiva [El Lobo que se volvió un Dios] (Ōkami no kami, prioridad #1 sobre todo).
 * - Pasiva [Mura Inamovible] (Fortaleza, tope 25% primer golpe, rotura de equipo en cooldown).
 * - Pasiva [Magia Espiritual] (Magia Licántropa + XP x5 acumulada en enemigos).
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class RpgCombatHandler {

    private static final long FORTRESS_COOLDOWN_TICKS = 12000L; // 10 minutos
    private static final long OKAMI_COOLDOWN_TICKS = 108000L;   // 90 minutos
    private static final long OKAMI_LIFESTEAL_TICKS = 1200L;    // 1 minuto
    private static final java.util.Map<java.util.UUID, Boolean> PENDING_CRIT_MAP = new java.util.concurrent.ConcurrentHashMap<>();

    public static void markPendingCrit(java.util.UUID playerId) {
        PENDING_CRIT_MAP.put(playerId, Boolean.TRUE);
    }

    // =========================================================================
    // 1. CRÍTICOS POR PROBABILIDAD + DEPREDADOR APEX
    // =========================================================================
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onCriticalHit(CriticalHitEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (com.wereworld.lycanthropy.FangStormManager.isInFangStorm(player.getUUID())) {
            return;
        }

        // Eliminar el crítico vanilla basado en caída
        event.setCriticalHit(false);

        RpgStatsProfile profile = RpgStatsManager.getProfile(player);
        double critChance = profile.getFinalCritChance();
        double critDamage = profile.getFinalCritDamage();

        // Pasiva [Depredador APEX]: por cada 1.5% de vida faltante -> +2.5% prob. crítico y +3% daño crítico
        if (profile.hasApexPassive) {
            double missingPct = Math.max(0.0, (1.0 - (player.getHealth() / Math.max(1.0F, player.getMaxHealth()))) * 100.0);
            double steps = missingPct / 1.5;
            critChance = Math.min(100.0, critChance + steps * 2.5);
            critDamage += steps * 3.0;
        }

        if (critChance > 0.0 && player.getRandom().nextDouble() * 100.0 < critChance) {
            event.setCriticalHit(true);
            event.setDamageMultiplier(1.0F + (float) (critDamage / 100.0));
            PENDING_CRIT_MAP.put(player.getUUID(), Boolean.TRUE);
            if (profile.hasApexPassive) {
                profile.consecutiveCrits++;
            }

            if (player.level() instanceof ServerLevel sl && event.getTarget() != null) {
                Entity target = event.getTarget();
                sl.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.6,
                        target.getZ(), 10, 0.25, 0.25, 0.25, 0.15);
                sl.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.9F, 1.05F);
            }
        } else {
            PENDING_CRIT_MAP.remove(player.getUUID());
            if (profile.hasApexPassive) {
                // Se reinicia si un golpe no hace crítico
                profile.consecutiveCrits = 0;
            }
        }
    }

    // =========================================================================
    // 2. PRIORIDAD #1: ŌKAMI NO KAMI & MURA INAMOVIBLE (FORTALEZA) EN DAÑO ENTRANTE
    // =========================================================================
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncomingDamageOkami(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if (event.getSource().is(DamageTypes.GENERIC_KILL)) {
            return;
        }

        ServerLevel sl = (ServerLevel) player.level();
        RpgStatsProfile p = RpgStatsManager.getProfile(player);
        long now = RpgStatsManager.getWorldNow(sl);

        // Rama 4: +250% daño recibido por pasos de Ōkami
        if (p.skillPctDamageTaken > 0.0) {
            event.setAmount(event.getAmount() * (float) (1.0 + p.skillPctDamageTaken / 100.0));
        }

        // Vulnerabilidad al Calor x2 (Rugido Triple de Cerbero)
        if (player.hasEffect(ModMobEffects.HEAT_VULNERABILITY)
                && (event.getSource().is(DamageTypeTags.IS_FIRE)
                || event.getSource().is(net.minecraft.world.damagesource.DamageTypes.LAVA)
                || event.getSource().is(net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR))) {
            event.setAmount(event.getAmount() * 2.0F);
        }

        // Reducir daño por caída a 1 durante los 30s tras activar Ōkami no kami
        if (player.getPersistentData().getLongOr("wereworld_okami_grace_until", 0L) > now
                && event.getSource().is(DamageTypeTags.IS_FALL)) {
            event.setAmount(Math.min(1.0F, event.getAmount()));
        }

        // Ōkami no kami: prioridad absoluta sobre Tótems, armadura de Wolfita Verdadera y otras pasivas
        if (p.hasOkamiGod && player.hasEffect(ModMobEffects.OKAMI_NO_KAMI) && event.getAmount() >= player.getHealth()) {
            event.setCanceled(true);
            player.removeEffect(ModMobEffects.OKAMI_NO_KAMI);
            player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.75F));

            p.okamiCooldownUntil = now + OKAMI_COOLDOWN_TICKS;
            p.lifestealExpireAt = now + OKAMI_LIFESTEAL_TICKS;
            player.getPersistentData().putLong("wereworld_okami_grace_until", now + 600L); // 30s
            RpgStatsManager.getData(sl).setDirty();

            sl.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.5F, 1.2F);
            sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 50, 1.0, 1.2, 1.0, 0.12);
            player.sendSystemMessage(Component.translatable("message.wereworld.okami_triggered"));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncomingDamageFortress(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return;
        }
        if (event.getSource().is(DamageTypes.GENERIC_KILL)) {
            return;
        }

        ServerLevel sl = (ServerLevel) player.level();
        RpgStatsProfile p = RpgStatsManager.getProfile(player);
        long now = RpgStatsManager.getWorldNow(sl);

        if (p.hasImmovableWall) {
            if (player.hasEffect(ModMobEffects.FORTRESS)) {
                // Primer golpe limitado al 25% de la vida máxima del jugador
                float maxFirstHit = player.getMaxHealth() * 0.25F;
                if (event.getAmount() > maxFirstHit) {
                    event.setAmount(maxFirstHit);
                }
                player.removeEffect(ModMobEffects.FORTRESS);
                p.fortressCooldownUntil = now + FORTRESS_COOLDOWN_TICKS;
                p.fortressDefenseStacks = 0;
                RpgStatsManager.getData(sl).setDirty();
                sl.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.2F, 0.7F);
            } else if (now < p.fortressCooldownUntil && event.getAmount() >= player.getHealth()) {
                // En cooldown de Fortaleza: si no tiene Totem activo ni resurrección de Wolfita Verdadera, rompe 1 pieza aleatoria
                boolean hasTotem = player.getMainHandItem().is(Items.TOTEM_OF_UNDYING)
                        || player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
                boolean hasTrueWolfiteRevive = player.hasEffect(ModMobEffects.APEX_PREDATOR);
                if (!hasTotem && !hasTrueWolfiteRevive) {
                    breakRandomArmorOrAccessory(player, sl);
                }
            }
        }
    }

    private static void breakRandomArmorOrAccessory(ServerPlayer player, ServerLevel sl) {
        List<Runnable> candidates = new ArrayList<>();
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack s = player.getItemBySlot(slot);
            if (!s.isEmpty()) {
                candidates.add(() -> player.setItemSlot(slot, ItemStack.EMPTY));
            }
        }
        var gear = RpgGearManager.getPlayerGearContainer(player);
        for (int i = 0; i < gear.getContainerSize(); i++) {
            final int idx = i;
            if (!gear.getItem(idx).isEmpty()) {
                candidates.add(() -> gear.setItem(idx, ItemStack.EMPTY));
            }
        }
        if (!candidates.isEmpty()) {
            candidates.get(player.getRandom().nextInt(candidates.size())).run();
            sl.playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK.value(), SoundSource.PLAYERS, 1.2F, 0.7F);
            player.sendSystemMessage(Component.translatable("message.wereworld.fortress_gear_broken"));
        }
    }

    // =========================================================================
    // 3. PERFORACIÓN, RESISTENCIA, DEPREDADOR APEX Y ŌKAMI GRAZING
    // =========================================================================
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }

        float damage = event.getNewDamage();
        if (damage <= 0.0F) {
            return;
        }

        // 1. Determinar Perforación y bono de Depredador APEX del atacante
        double attackerPiercing = 0.0;
        Entity attacker = event.getSource().getEntity();
        if (attacker == null && event.getSource().getDirectEntity() instanceof Projectile proj) {
            attacker = proj.getOwner();
        }

        if (attacker instanceof ServerPlayer spAttacker) {
            RpgStatsProfile atkProfile = RpgStatsManager.getProfile(spAttacker);
            if (com.wereworld.enchantment.EnchantmentEffectsHandler.isPiercingLocked(spAttacker)) {
                attackerPiercing = 0.0;
            } else if (com.wereworld.enchantment.EnchantmentEffectsHandler.hasOverwhelmPrep(spAttacker)) {
                attackerPiercing = 100.0;
            } else {
                attackerPiercing = atkProfile.getFinalPiercing();
            }

            // Stat RPG [Daño Infligido +%]
            if (atkProfile.finalDamageDealtPct > 0.0) {
                damage *= (float) (1.0 + atkProfile.finalDamageDealtPct / 100.0);
            }

            // Pasiva [Depredador APEX]: +1% daño adicional por cada 1% de vida restante
            if (atkProfile.hasApexPassive) {
                double remainingPct = Math.clamp((spAttacker.getHealth() / Math.max(1.0F, spAttacker.getMaxHealth())) * 100.0, 0.0, 100.0);
                damage *= (float) (1.0 + remainingPct / 100.0);
            }
        } else if (attacker instanceof Mob) {
            attackerPiercing = RpgStatsManager.getMobPiercingPercent(victim.level());
        }

        // 2. Aplicar Perforación sobre la reducción de armadura (Defensa)
        if (attackerPiercing > 0.0) {
            float armorBlocked = event.getContainer().getReduction(DamageContainer.Reduction.ARMOR);
            if (armorBlocked > 0.0F) {
                damage += armorBlocked * (float) (attackerPiercing / 100.0);
            }
        }

        // 3. Aplicar Resistencia porcentual del jugador (incluyendo +100% temporal de Ōkami no kami)
        if (victim instanceof ServerPlayer spVictim) {
            RpgStatsProfile vicProfile = RpgStatsManager.getProfile(spVictim);
            double rawResistance = vicProfile.getFinalResistance();
            var resEff = spVictim.getEffect(net.minecraft.world.effect.MobEffects.RESISTANCE);
            if (resEff != null) {
                rawResistance = Math.max(0.0, rawResistance - (resEff.getAmplifier() + 1) * 20.0);
            }
            long now = RpgStatsManager.getWorldNow((ServerLevel) spVictim.level());
            if (spVictim.getPersistentData().getLongOr("wereworld_okami_grace_until", 0L) > now) {
                rawResistance = Math.min(100.0, rawResistance + 100.0);
            }
            if (rawResistance > 0.0) {
                double effectiveResistance = rawResistance * (1.0 - (attackerPiercing / 100.0));
                damage *= (float) (1.0 - Math.clamp(effectiveResistance, 0.0, 95.0) / 100.0);
            }
            double dietDr = com.wereworld.nutrition.NutritionManager.getDietDamageReductionMultiplier(spVictim);
            if (dietDr > 0.0) {
                damage *= (float) (1.0 - dietDr);
            }
        }

        event.setNewDamage(Math.max(0.0F, damage));
    }

    // =========================================================================
    // 4. ROBO DE VIDA (ŌKAMI +50% + EXCEDENTE), MAGIA LICÁNTROPA & XP
    // =========================================================================
    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;
        float dmg = event.getInflictedDamage();
        if (dmg <= 0.0F) return;

        // Activar / renovar Magia Licántropa (15s) al recibir daño si posee [Magia Espiritual]
        if (event.getEntity() instanceof ServerPlayer victimPlayer) {
            RpgStatsProfile p = RpgStatsManager.getProfile(victimPlayer);
            if (p.hasSpiritMagic) {
                victimPlayer.addEffect(new MobEffectInstance(ModMobEffects.LYCANTHROPIC_MAGIC, 300, 0, false, true, true));
            }
        }

        // Robo de vida temporal +50% de Ōkami no kami (almacena excedente sobre MaxHP) e indicador de daño flotante
        if (event.getSource().getEntity() instanceof ServerPlayer attackerPlayer) {
            double noLs = attackerPlayer.getPersistentData().getDoubleOr("wereworld_no_lifesteal_bonus", 0.0);
            if (noLs > 0.0) {
                attackerPlayer.getPersistentData().remove("wereworld_no_lifesteal_bonus");
                dmg = Math.max(0.0F, dmg - (float) noLs);
            }
            boolean wasCrit = Boolean.TRUE.equals(PENDING_CRIT_MAP.remove(attackerPlayer.getUUID()));
            LivingEntity victim = event.getEntity();
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(attackerPlayer,
                    new DamageIndicatorPayload(victim.getX(), victim.getY() + victim.getBbHeight() * 0.75, victim.getZ(), dmg, wasCrit));

            ServerLevel sl = (ServerLevel) attackerPlayer.level();
            RpgStatsProfile p = RpgStatsManager.getProfile(attackerPlayer);
            long now = RpgStatsManager.getWorldNow(sl);

            if (p.hasSpiritMagic) {
                attackerPlayer.addEffect(new MobEffectInstance(ModMobEffects.LYCANTHROPIC_MAGIC, 300, 0, false, true, true));
            }

            if (p.lifestealExpireAt > now
                    && !attackerPlayer.getPersistentData().getBooleanOr(com.wereworld.lycanthropy.FangStormManager.TAG_ACTIVE_HIT, false)) {
                float healTotal = dmg * 0.50F;
                float missing = Math.max(0.0F, attackerPlayer.getMaxHealth() - attackerPlayer.getHealth());
                float direct = Math.min(missing, healTotal);
                attackerPlayer.heal(direct);
                float excess = Math.max(0.0F, healTotal - direct);
                if (excess > 0.0F) {
                    p.storedExcessHeal += excess;
                    RpgStatsManager.getData(sl).setDirty();
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerXpChange(PlayerXpEvent.XpChange event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getAmount() <= 0) return;
        RpgStatsProfile p = RpgStatsManager.getProfile(sp);
        if (p.skillPctXpGain > 0.0) {
            int bonus = (int) Math.round(event.getAmount() * (p.skillPctXpGain / 100.0));
            event.setAmount(event.getAmount() + bonus);
        }
        RpgStatsManager.applySpiritMagicXpBonus(sp, p, event.getAmount());
    }

    @SubscribeEvent
    public static void onEnemyDeathDropAccumulatedXp(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        int accXp = event.getEntity().getPersistentData().getIntOr(RpgStatsManager.TAG_ACCUMULATED_XP, 0);
        if (accXp > 0 && event.getSource().getEntity() instanceof ServerPlayer sp) {
            sp.giveExperiencePoints(accXp);
            RpgStatsManager.applySpiritMagicXpBonus(sp, RpgStatsManager.getProfile(sp), accXp);
        }
    }

    @SubscribeEvent
    public static void onMetalFoodConsumed(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().isClientSide()) return;
        ItemStack item = event.getItem();
        boolean isMetalFood = item.is(Items.GOLDEN_APPLE)
                || item.is(Items.ENCHANTED_GOLDEN_APPLE)
                || item.is(Items.GOLDEN_CARROT)
                || item.is(Items.GLISTERING_MELON_SLICE);
        if (!isMetalFood) return;

        ServerLevel sl = (ServerLevel) sp.level();
        RpgStatsProfile p = RpgStatsManager.getProfile(sp);
        long now = RpgStatsManager.getWorldNow(sl);
        if (p.hasImmovableWall && p.fortressCooldownUntil > now) {
            // Reduce el cooldown de Fortaleza en 1:30 minutos (1,800 ticks)
            p.fortressCooldownUntil = Math.max(now, p.fortressCooldownUntil - 1800L);
            RpgStatsManager.getData(sl).setDirty();
            sp.sendSystemMessage(Component.translatable("message.wereworld.fortress_cooldown_reduced"));
        }
    }
}
