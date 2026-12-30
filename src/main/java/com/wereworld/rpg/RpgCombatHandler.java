package com.wereworld.rpg;

import java.util.ArrayList;
import java.util.List;

import com.unlimited.api.sanitization.VanillaSanitizer;
import com.unlimited.handler.EntityStatsHandler;
import com.unlimited.handler.EntityStatsHandler.EntityStatSheet;
import com.wereworld.WereWorld;
import com.wereworld.effect.ApexPredatorEffect;
import com.wereworld.integration.UnlimitedBridge;
import com.wereworld.network.DamageIndicatorPayload;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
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
    private static final java.util.Map<java.util.UUID, Float> PENDING_CRIT_MULT_MAP = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<java.util.UUID, Float> ATTACK_SCALE_MAP = new java.util.concurrent.ConcurrentHashMap<>();

    public static void markPendingCrit(java.util.UUID playerId) {
        PENDING_CRIT_MAP.put(playerId, Boolean.TRUE);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttackEntityTrackScale(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().isClientSide()) return;
        // El puente de ataques con Ataque = 0 (Golpe Blindado / Vitalidad Inagotable) lo gestiona Unlimited API
        ATTACK_SCALE_MAP.put(sp.getUUID(), DiamondReachHandler.isInDiamondStrike() ? 1.0F : sp.getAttackStrengthScale(0.5F));
    }

    /**
     * Etiqueta la probabilidad crítica (100%) sobre la entidad una sola vez al generarse
     * si algún jugador cercano lleva el set de Wolfita (evita recalcular miles de entidades por tick).
     */
    @SubscribeEvent
    public static void onEntityJoinMarkCrit(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel sl)) return;
        if (!(event.getEntity() instanceof LivingEntity living) || living instanceof Player) return;
        var lpd = living.getPersistentData();
        if (lpd.contains("wereworld_mob_crit_checked")) return;
        lpd.putBoolean("wereworld_mob_crit_checked", true);

        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(living) <= 160.0 * 160.0
                    && RpgStatsManager.getProfile(sp).unleashedLycanthropyActive) {
                lpd.putDouble("wereworld_mob_crit_chance", 100.0);
                break;
            }
        }
    }

    // =========================================================================
    // 1. CRÍTICOS POR PROBABILIDAD + DEPREDADOR APEX (vía Unlimited CombatEngineHandler)
    // =========================================================================
    public static void handleCriticalHitRule(CriticalHitEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (com.wereworld.lycanthropy.FangStormManager.isInFangStorm(player.getUUID())) {
            return;
        }

        // Eliminar el crítico vanilla basado en caída
        event.setCriticalHit(false);

        RpgStatsProfile profile = RpgStatsManager.getProfile(player);
        EntityStatSheet sheet = EntityStatsHandler.getStats(player);
        double critChance = Math.clamp(sheet.get(EntityStatsHandler.STAT_CRIT_CHANCE, profile.getFinalCritChance()), 0.0, RpgStatsProfile.MAX_CRIT_CHANCE);
        double critDamage = sheet.get(EntityStatsHandler.STAT_CRIT_DAMAGE, profile.getFinalCritDamage());

        if (critChance > 0.0 && player.getRandom().nextDouble() * 100.0 < critChance) {
            float mult = 1.0F + (float) (critDamage / 100.0);
            event.setCriticalHit(true);
            event.setDamageMultiplier(mult);
            PENDING_CRIT_MAP.put(player.getUUID(), Boolean.TRUE);
            PENDING_CRIT_MULT_MAP.put(player.getUUID(), mult);
            if (profile.isApexActive()) {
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
            PENDING_CRIT_MULT_MAP.put(player.getUUID(), 1.0F);
            if (profile.isApexActive()) {
                profile.consecutiveCrits = 0;
            }
        }
    }

    // =========================================================================
    // 2. BUILDS ESPECIALES, VULNERABILIDADES, FORTALEZA Y ŌKAMI NO KAMI
    // =========================================================================
    public static void handleIncomingSpecialBuildsRule(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        // Golpe Blindado (Hierro) & Vitalidad Inagotable (Netherite): ataque ofensivo alternativo
        Entity src = event.getSource().getEntity();
        boolean isProjectile = event.getSource().getDirectEntity() instanceof Projectile;
        if (src == null && isProjectile) {
            src = ((Projectile) event.getSource().getDirectEntity()).getOwner();
        }
        if (src instanceof ServerPlayer sp && !event.getSource().is(DamageTypes.THORNS)) {
            RpgStatsProfile atkProfile = RpgStatsManager.getProfile(sp);
            EntityStatSheet atkSheet = EntityStatsHandler.getStats(sp);
            boolean isCrit = Boolean.TRUE.equals(PENDING_CRIT_MAP.get(sp.getUUID()));
            float critMult = isCrit ? PENDING_CRIT_MULT_MAP.getOrDefault(sp.getUUID(), 1.0F) : 1.0F;
            float scale = ATTACK_SCALE_MAP.getOrDefault(sp.getUUID(), 1.0F);
            float cooldownMult = isProjectile ? 1.0F : (0.2F + scale * scale * 0.8F);

            if (atkProfile.diamondHardnessActive && DiamondReachHandler.isInDiamondStrike()) {
                float fullAtk = (float) atkSheet.get(UnlimitedBridge.STAT_ATTACK, atkProfile.getFinalAttack()) * critMult;
                if (event.getAmount() < fullAtk) {
                    event.setAmount(fullAtk);
                }
            }
            if (atkProfile.armoredStrikeActive) {
                float defOff = (float) atkSheet.get(UnlimitedBridge.STAT_DEFENSE, atkProfile.getFinalDefense()) * cooldownMult * critMult;
                event.setAmount(event.getAmount() + defOff);
            }
            if (atkProfile.inexhaustibleVitalityActive) {
                float hpOff = (sp.getMaxHealth() * 0.30F) * cooldownMult * critMult;
                if (isCrit) {
                    hpOff += sp.getHealth() * 0.50F;
                }
                event.setAmount(event.getAmount() + hpOff);
            }

            if (isCrit && !(event.getEntity() instanceof Player)) {
                double mobCritRes = event.getEntity().getPersistentData().getDoubleOr("wereworld_mob_crit_res", 0.0);
                if (mobCritRes > 0.0) {
                    event.setAmount(event.getAmount() * (float) (1.0 - VanillaSanitizer.clampFinite(mobCritRes, 0.0, 95.0, 0.0) / 100.0));
                }
            }
        }

        // Probabilidad Crítica en Mobs (100% con Set de Wolfita) y Resistencia Crítica
        if (event.getEntity() instanceof ServerPlayer spVictim && src instanceof LivingEntity attackerMob && !(attackerMob instanceof Player)) {
            RpgStatsProfile vicProfile = RpgStatsManager.getProfile(spVictim);
            EntityStatSheet vicSheet = EntityStatsHandler.getStats(spVictim);
            double mobCritChance = attackerMob.getPersistentData().getDoubleOr("wereworld_mob_crit_chance", 0.0);
            if (vicProfile.unleashedLycanthropyActive && mobCritChance < 100.0) {
                mobCritChance = 100.0;
                attackerMob.getPersistentData().putDouble("wereworld_mob_crit_chance", 100.0);
            }
            if (mobCritChance > 0.0 && spVictim.getRandom().nextDouble() * 100.0 < mobCritChance) {
                float dmg = event.getAmount() * 1.50F;
                double critResPct = vicSheet.get(EntityStatsHandler.STAT_CRIT_RESISTANCE, vicProfile.getFinalCritResistance());
                if (critResPct > 0.0) {
                    dmg *= (float) (1.0 - critResPct / 100.0);
                }
                event.setAmount(Math.max(0.0F, dmg));
                if (spVictim.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CRIT, spVictim.getX(), spVictim.getY() + 1.0, spVictim.getZ(), 8, 0.25, 0.3, 0.25, 0.12);
                    sl.playSound(null, spVictim.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 0.85F, 0.9F);
                }
            }
        }

        // Multiplicadores entrantes tempranos del jugador (Ōkami daño recibido, Vulnerabilidad al Calor y gracia de caída)
        if (event.getEntity() instanceof ServerPlayer player && !event.getSource().is(DamageTypes.GENERIC_KILL)) {
            ServerLevel sl = (ServerLevel) player.level();
            RpgStatsProfile p = RpgStatsManager.getProfile(player);
            long now = RpgStatsManager.getWorldNow(sl);

            if (p.skillPctDamageTaken > 0.0) {
                event.setAmount(event.getAmount() * (float) (1.0 + p.skillPctDamageTaken / 100.0));
            }
            if (player.hasEffect(ModMobEffects.HEAT_VULNERABILITY)
                    && (event.getSource().is(DamageTypeTags.IS_FIRE)
                    || event.getSource().is(DamageTypes.LAVA)
                    || event.getSource().is(DamageTypes.HOT_FLOOR))) {
                event.setAmount(event.getAmount() * 2.0F);
            }
            if (player.getPersistentData().getLongOr("wereworld_okami_grace_until", 0L) > now
                    && event.getSource().is(DamageTypeTags.IS_FALL)) {
                event.setAmount(Math.min(1.0F, event.getAmount()));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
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

        // Ōkami no kami: prioridad final tras defensas/evasiones y Fortaleza para evitar falsos consumos
        if (p.isOkamiGodActive() && player.hasEffect(ModMobEffects.OKAMI_NO_KAMI) && event.getAmount() >= player.getHealth()) {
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

        if (p.isImmovableWallActive()) {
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
    // 3. PERFORACIÓN, RESISTENCIA, DEPREDADOR APEX Y ŌKAMI GRAZING (vía Unlimited CombatEngineHandler)
    // =========================================================================
    public static void handleDamageMitigationRule(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }

        float damage = event.getNewDamage();
        if (damage <= 0.0F) {
            return;
        }

        double attackerPiercing = 0.0;
        Entity attacker = event.getSource().getEntity();
        if (attacker == null && event.getSource().getDirectEntity() instanceof Projectile proj) {
            attacker = proj.getOwner();
        }

        if (attacker instanceof ServerPlayer spAttacker) {
            RpgStatsProfile atkProfile = RpgStatsManager.getProfile(spAttacker);
            EntityStatSheet atkSheet = EntityStatsHandler.getStats(spAttacker);
            if (com.wereworld.enchantment.EnchantmentEffectsHandler.isPiercingLocked(spAttacker)) {
                attackerPiercing = 0.0;
            } else if (com.wereworld.enchantment.EnchantmentEffectsHandler.hasOverwhelmPrep(spAttacker)) {
                attackerPiercing = 100.0;
            } else {
                attackerPiercing = atkSheet.get(EntityStatsHandler.STAT_ARMOR_PIERCING, atkProfile.getFinalPiercing());
            }

            double dmgDealtMult = atkSheet.get(EntityStatsHandler.STAT_DAMAGE_DEALT_MULTIPLIER,
                    1.0 + (atkProfile.finalDamageDealtPct / 100.0));
            if (dmgDealtMult > 1.0) {
                damage *= (float) dmgDealtMult;
            }

            if (atkProfile.isApexActive()) {
                double remainingPct = Math.clamp((spAttacker.getHealth() / Math.max(1.0F, spAttacker.getMaxHealth())) * 100.0, 0.0, 100.0);
                damage *= (float) (1.0 + remainingPct / 100.0);
            }
        } else if (attacker instanceof Mob) {
            attackerPiercing = RpgStatsManager.getMobPiercingPercent(victim.level());
        }

        if (attacker instanceof ServerPlayer spAttacker && RpgStatsManager.getProfile(spAttacker).inexhaustibleVitalityActive) {
            damage += event.getContainer().getReduction(DamageContainer.Reduction.ARMOR);
            damage += event.getContainer().getReduction(DamageContainer.Reduction.ENCHANTMENTS);
            damage += event.getContainer().getReduction(DamageContainer.Reduction.MOB_EFFECTS);
        } else if (attackerPiercing > 0.0) {
            float armorBlocked = event.getContainer().getReduction(DamageContainer.Reduction.ARMOR);
            if (armorBlocked > 0.0F) {
                damage += armorBlocked * (float) (attackerPiercing / 100.0);
            }
        }

        if (victim instanceof ServerPlayer spVictim) {
            RpgStatsProfile vicProfile = RpgStatsManager.getProfile(spVictim);
            EntityStatSheet vicSheet = EntityStatsHandler.getStats(spVictim);
            double rawResistance = vicSheet.get(EntityStatsHandler.STAT_DAMAGE_REDUCTION, vicProfile.getFinalResistance());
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
                damage *= (float) (1.0 - VanillaSanitizer.clampFinite(effectiveResistance, 0.0, 95.0, 0.0) / 100.0);
            }
            double dietDr = com.wereworld.nutrition.NutritionManager.getDietDamageReductionMultiplier(spVictim);
            if (dietDr > 0.0) {
                damage *= (float) (1.0 - dietDr);
            }

            // 7 de la Suerte (Oro 2+): suerte sobrante sobre el tope de 200% drops -> prob. (máx 50%) de -45% daño final
            // en explosiones y golpes que superen el 30% de la vida máxima.
            if (damage > 0.0F && !event.getSource().is(DamageTypes.GENERIC_KILL)
                    && vicProfile.luckySevenActive && vicProfile.luckySevenMitigationChancePct > 0.0) {
                boolean isExplosion = event.getSource().is(DamageTypeTags.IS_EXPLOSION);
                boolean isHeavyHit = damage > (spVictim.getMaxHealth() * (float) RpgStatsProfile.LUCKY_SEVEN_HEAVY_HIT_HP_RATIO);
                if ((isExplosion || isHeavyHit)
                        && spVictim.getRandom().nextDouble() * 100.0 < vicProfile.luckySevenMitigationChancePct) {
                    float beforeDmg = damage;
                    damage *= (float) (1.0 - RpgStatsProfile.LUCKY_SEVEN_DAMAGE_REDUCTION);
                    if (spVictim.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                                spVictim.getX(), spVictim.getY() + 1.0, spVictim.getZ(), 10, 0.3, 0.4, 0.3, 0.08);
                        sl.playSound(null, spVictim.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                                SoundSource.PLAYERS, 0.9F, 1.35F);
                    }
                    spVictim.sendSystemMessage(Component.translatable("message.wereworld.lucky_seven_mitigated",
                            String.format(java.util.Locale.ROOT, "%.1f", beforeDmg),
                            String.format(java.util.Locale.ROOT, "%.1f", damage)));
                }
            }
        }

        event.setNewDamage(Math.max(0.0F, VanillaSanitizer.finite(damage, 0.0F)));
    }

    // =========================================================================
    // 4. ROBO DE VIDA (ŌKAMI +50% + EXCEDENTE), ABSORCIÓN WOLFITA & DESGASTE
    // =========================================================================
    public static void handlePostDamageRule(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;
        float dmg = event.getInflictedDamage();
        if (dmg <= 0.0F) return;

        if (event.getEntity() instanceof ServerPlayer victimPlayer) {
            RpgStatsProfile p = RpgStatsManager.getProfile(victimPlayer);
            if (p.isSpiritMagicActive()) {
                victimPlayer.addEffect(new MobEffectInstance(ModMobEffects.LYCANTHROPIC_MAGIC, 300, 0, false, true, true));
            }
            if (dmg >= 0.5F) {
                RpgGearManager.damageEquippedAccessories(victimPlayer, 1, null);
            }
        }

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
            EntityStatSheet atkSheet = EntityStatsHandler.getStats(attackerPlayer);
            long now = RpgStatsManager.getWorldNow(sl);

            if (dmg >= 1.0F && sl.getRandom().nextDouble() < 0.35) {
                RpgGearManager.damageEquippedAccessories(attackerPlayer, 1, null);
            }

            if (p.isSpiritMagicActive()) {
                attackerPlayer.addEffect(new MobEffectInstance(ModMobEffects.LYCANTHROPIC_MAGIC, 300, 0, false, true, true));
            }

            // Licantropía Desatada (Wolfita): >400% daño crítico -> 5% del daño infligido como Absorción (tope global: 300% base + 20% máx)
            double critDamage = atkSheet.get(EntityStatsHandler.STAT_CRIT_DAMAGE, p.getFinalCritDamage());
            if (p.unleashedLycanthropyActive && critDamage > 400.0) {
                float equipMaxAbsorb = (float) p.getMaxAbsorptionCap();
                if (attackerPlayer.getAbsorptionAmount() < equipMaxAbsorb) {
                    float targetAbsorb = Math.min(equipMaxAbsorb, attackerPlayer.getAbsorptionAmount() + dmg * 0.05F);
                    EntityStatsHandler.setAbsorptionSafe(attackerPlayer, targetAbsorb);
                    RpgStatsManager.enforceAbsorptionCap(attackerPlayer, p);
                }
            }

            if (!attackerPlayer.getPersistentData().getBooleanOr(com.wereworld.lycanthropy.FangStormManager.TAG_ACTIVE_HIT, false)) {
                double lsPct = atkSheet.get(EntityStatsHandler.STAT_LIFESTEAL, p.finalLifestealPct);
                if (lsPct > 0.0) {
                    float healTotal = dmg * (float) (lsPct / 100.0);
                    float missing = Math.max(0.0F, attackerPlayer.getMaxHealth() - attackerPlayer.getHealth());
                    float direct = Math.min(missing, healTotal);
                    if (direct > 0.0F) {
                        attackerPlayer.heal(direct);
                    }
                    if (p.lifestealExpireAt > now) {
                        float excess = Math.max(0.0F, healTotal - direct);
                        if (excess > 0.0F) {
                            p.storedExcessHeal += excess;
                            RpgStatsManager.getData(sl).setDirty();
                        }
                    }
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
        if (p.isImmovableWallActive() && p.fortressCooldownUntil > now) {
            // Reduce el cooldown de Fortaleza en 1:30 minutos (1,800 ticks)
            p.fortressCooldownUntil = Math.max(now, p.fortressCooldownUntil - 1800L);
            RpgStatsManager.getData(sl).setDirty();
            sp.sendSystemMessage(Component.translatable("message.wereworld.fortress_cooldown_reduced"));
        }
    }
}
