package com.wereworld.faction;

import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import com.wereworld.entity.CerberusBossEntity;
import com.wereworld.entity.DruidWerewolfEntity;
import com.wereworld.entity.HunterArcherEntity;
import com.wereworld.entity.HunterEntity;
import com.wereworld.entity.NyxarBossEntity;
import com.wereworld.entity.TrueWerewolfEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.network.SyncFactionPayload;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.registry.ModSounds;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Motor central de Facciones de WereWorld 3.0:
 * - Gestiona afiliación, reputación individual por facción (0..1000) y rango (I..III).
 * - Aplica bonificaciones RPG exclusivas, bono nocturno salvaje, neutralidad e invocación de aliados.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class FactionManager {

    public static final String KEY_FACTION = "wereworld_faction";
    public static final String KEY_REP = "wereworld_faction_rep";
    public static final String KEY_REP_HUNTERS = "wereworld_rep_hunters";
    public static final String KEY_REP_WILD = "wereworld_rep_wild";
    public static final String KEY_REP_TRUE = "wereworld_rep_true";

    public static final String TAG_SUMMONED_HUNTER_OWNER = "wereworld_summoned_hunter_owner";
    public static final String TAG_ALLIED_DRUID_OWNER = "wereworld_allied_druid_owner";

    public static FactionType getFaction(Player player) {
        if (player == null) return FactionType.NONE;
        return FactionType.byId(player.getPersistentData().getStringOr(KEY_FACTION, "none"));
    }

    private static String repKey(FactionType f) {
        return switch (f) {
            case HUNTERS -> KEY_REP_HUNTERS;
            case WILD_WEREWOLVES -> KEY_REP_WILD;
            case TRUE_WEREWOLVES -> KEY_REP_TRUE;
            default -> KEY_REP;
        };
    }

    public static int getFactionRep(Player player, FactionType f) {
        if (player == null || f == FactionType.NONE) return 0;
        var pd = player.getPersistentData();
        String key = repKey(f);
        if (pd.contains(key)) {
            return Math.clamp(pd.getIntOr(key, 0), 0, 1000);
        }
        // Migración transparente desde el campo único previo
        if (getFaction(player) == f) {
            int legacy = Math.clamp(pd.getIntOr(KEY_REP, 0), 0, 1000);
            pd.putInt(key, legacy);
            return legacy;
        }
        return 0;
    }

    public static int getReputation(Player player) {
        FactionType f = getFaction(player);
        if (f == FactionType.NONE) return 0;
        return getFactionRep(player, f);
    }

    public static int getRank(Player player) {
        FactionType f = getFaction(player);
        if (f == FactionType.NONE) return 0;
        int rep = getReputation(player);
        if (rep >= 600) return 3;
        if (rep >= 250) return 2;
        return 1;
    }

    public static boolean isWildWerewolfNeutral(Player player) {
        if (player == null) return false;
        if (getFaction(player) == FactionType.WILD_WEREWOLVES) return true;
        int repWild = getFactionRep(player, FactionType.WILD_WEREWOLVES);
        int repHunters = getFactionRep(player, FactionType.HUNTERS);
        int repTrue = getFactionRep(player, FactionType.TRUE_WEREWOLVES);
        return repWild > 0 && repWild > repHunters && repWild > repTrue;
    }

    public static boolean canSummonAllies(Player player) {
        FactionType f = getFaction(player);
        if (f != FactionType.HUNTERS && f != FactionType.TRUE_WEREWOLVES) return false;
        int cur = getFactionRep(player, f);
        int maxOther = switch (f) {
            case HUNTERS -> Math.max(getFactionRep(player, FactionType.WILD_WEREWOLVES), getFactionRep(player, FactionType.TRUE_WEREWOLVES));
            case TRUE_WEREWOLVES -> Math.max(getFactionRep(player, FactionType.HUNTERS), getFactionRep(player, FactionType.WILD_WEREWOLVES));
            default -> 0;
        };
        if (cur <= 0) return false;
        if (maxOther == 0) return cur >= 50;
        return cur >= (int) Math.ceil(maxOther * 2.5);
    }

    public static boolean joinFaction(ServerPlayer sp, FactionType target) {
        if (target == FactionType.NONE) {
            leaveFaction(sp);
            return true;
        }
        if (target == FactionType.HUNTERS && LycanthropyManager.isTransformed(sp)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.faction_hunters_no_beast"));
            return false;
        }
        if (target == FactionType.WILD_WEREWOLVES && !LycanthropyManager.isLycanthrope(sp)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.faction_wild_need_lycan"));
            return false;
        }
        int karma = sp.getPersistentData().getIntOr("wereworld_karma", 0);
        if (target == FactionType.TRUE_WEREWOLVES && karma < 0) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.faction_true_need_karma"));
            return false;
        }

        FactionType prev = getFaction(sp);
        if (prev == target) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.faction_already", Component.translatable("faction.wereworld." + target.id)));
            return false;
        }

        if (target == FactionType.HUNTERS || target == FactionType.WILD_WEREWOLVES) {
            dismissAlliedDruid(sp, Component.translatable("message.wereworld.allied_druid_left"));
        }

        int existingRep = Math.max(50, getFactionRep(sp, target));
        sp.getPersistentData().putString(KEY_FACTION, target.id);
        sp.getPersistentData().putInt(repKey(target), existingRep);
        sp.getPersistentData().putInt(KEY_REP, existingRep);
        sp.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.85F, 1.0F);
        sp.sendSystemMessage(Component.translatable("message.wereworld.faction_joined",
                Component.translatable("faction.wereworld." + target.id)));
        RpgStatsManager.recalculateAndApply(sp);
        syncTo(sp);
        return true;
    }

    public static void leaveFaction(ServerPlayer sp) {
        FactionType prev = getFaction(sp);
        if (prev == FactionType.NONE) return;
        sp.getPersistentData().putString(KEY_FACTION, "none");
        sp.getPersistentData().putInt(KEY_REP, 0);
        dismissAlliedDruid(sp, Component.translatable("message.wereworld.allied_druid_left"));
        dismissSummonedHunters(sp, Component.translatable("message.wereworld.summoned_hunters_betrayed"));
        sp.sendSystemMessage(Component.translatable("message.wereworld.faction_left",
                Component.translatable("faction.wereworld." + prev.id)));
        RpgStatsManager.recalculateAndApply(sp);
        syncTo(sp);
    }

    public static void addReputation(ServerPlayer sp, int delta) {
        FactionType f = getFaction(sp);
        if (f == FactionType.NONE) return;
        addFactionRep(sp, f, delta);
    }

    public static void addFactionRep(ServerPlayer sp, FactionType target, int delta) {
        if (target == FactionType.NONE || delta == 0) return;
        int oldRank = (getFaction(sp) == target) ? getRank(sp) : 0;
        int cur = getFactionRep(sp, target);
        int next = Math.clamp(cur + delta, 0, 1000);
        sp.getPersistentData().putInt(repKey(target), next);

        if (getFaction(sp) == target) {
            sp.getPersistentData().putInt(KEY_REP, next);
            int newRank = getRank(sp);
            if (newRank > oldRank) {
                sp.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 1.1F);
                sp.sendSystemMessage(Component.translatable("message.wereworld.faction_rank_up",
                        Component.translatable("faction.wereworld." + target.id), newRank));
                RpgStatsManager.recalculateAndApply(sp);
            }
        }

        // Ayudar a Cazadores o Salvajes hace que el Druida Aliado abandone al jugador
        if (delta > 0 && (target == FactionType.HUNTERS || target == FactionType.WILD_WEREWOLVES)) {
            dismissAlliedDruid(sp, Component.translatable("message.wereworld.allied_druid_left"));
        }

        syncTo(sp);
    }

    public static boolean summonFactionAllies(ServerPlayer sp) {
        FactionType f = getFaction(sp);
        if (!canSummonAllies(sp)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.summon_need_rep"));
            return false;
        }
        ServerLevel sl = (ServerLevel) sp.level();
        String ownerId = sp.getStringUUID();

        if (f == FactionType.HUNTERS) {
            List<HunterEntity> existing = sl.getEntitiesOfClass(HunterEntity.class, sp.getBoundingBox().inflate(128.0),
                    h -> h.isAlive() && ownerId.equals(h.getPersistentData().getStringOr(TAG_SUMMONED_HUNTER_OWNER, "")));
            if (!existing.isEmpty()) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.summon_hunters_active"));
                return false;
            }
            for (int i = 0; i < 4; i++) {
                HunterEntity h = (i < 2)
                        ? ModEntities.HUNTER.get().create(sl, EntitySpawnReason.MOB_SUMMONED)
                        : ModEntities.HUNTER_ARCHER.get().create(sl, EntitySpawnReason.MOB_SUMMONED);
                if (h != null) {
                    double angle = (Math.PI / 2.0) * i;
                    h.setPos(sp.getX() + Math.cos(angle) * 2.5, sp.getY(), sp.getZ() + Math.sin(angle) * 2.5);
                    h.getPersistentData().putString(TAG_SUMMONED_HUNTER_OWNER, ownerId);
                    sl.addFreshEntity(h);
                }
            }
            sp.playSound(SoundEvents.RAID_HORN.value(), 1.0F, 1.0F);
            sp.sendSystemMessage(Component.translatable("message.wereworld.summon_hunters_ok"));
            return true;
        }

        if (f == FactionType.TRUE_WEREWOLVES) {
            List<DruidWerewolfEntity> existing = sl.getEntitiesOfClass(DruidWerewolfEntity.class, sp.getBoundingBox().inflate(128.0),
                    d -> d.isAlive() && ownerId.equals(d.getPersistentData().getStringOr(TAG_ALLIED_DRUID_OWNER, "")));
            if (!existing.isEmpty()) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.summon_druid_active"));
                return false;
            }
            DruidWerewolfEntity druid = ModEntities.DRUID_WEREWOLF.get().create(sl, EntitySpawnReason.MOB_SUMMONED);
            if (druid != null) {
                druid.setPos(sp.getX() + 2.0, sp.getY(), sp.getZ() + 2.0);
                druid.setPersistenceRequired();
                druid.getPersistentData().putString(TAG_ALLIED_DRUID_OWNER, ownerId);
                var hpAttr = druid.getAttribute(Attributes.MAX_HEALTH);
                if (hpAttr != null) {
                    hpAttr.setBaseValue(hpAttr.getBaseValue() + sp.getMaxHealth() * 0.50);
                    druid.setHealth(druid.getMaxHealth());
                }
                sl.addFreshEntity(druid);
                sp.playSound(ModSounds.WEREWOLF_VIOLENT_HOWL.get(), 1.0F, 0.9F);
                sp.sendSystemMessage(Component.translatable("message.wereworld.summon_druid_ok"));
                RpgStatsManager.recalculateAndApply(sp);
                return true;
            }
        }
        return false;
    }

    public static DruidWerewolfEntity findActiveAlliedDruid(ServerPlayer sp) {
        if (sp == null || !(sp.level() instanceof ServerLevel sl)) return null;
        String ownerId = sp.getStringUUID();
        List<DruidWerewolfEntity> list = sl.getEntitiesOfClass(DruidWerewolfEntity.class, sp.getBoundingBox().inflate(32.0),
                d -> d.isAlive() && ownerId.equals(d.getPersistentData().getStringOr(TAG_ALLIED_DRUID_OWNER, "")));
        return list.isEmpty() ? null : list.get(0);
    }

    private static void dismissAlliedDruid(ServerPlayer sp, Component reason) {
        if (!(sp.level() instanceof ServerLevel sl)) return;
        String ownerId = sp.getStringUUID();
        List<DruidWerewolfEntity> list = sl.getEntitiesOfClass(DruidWerewolfEntity.class, sp.getBoundingBox().inflate(128.0),
                d -> d.isAlive() && ownerId.equals(d.getPersistentData().getStringOr(TAG_ALLIED_DRUID_OWNER, "")));
        if (!list.isEmpty()) {
            for (DruidWerewolfEntity d : list) {
                d.discard();
            }
            sp.sendSystemMessage(reason);
        }
    }

    private static void dismissSummonedHunters(ServerPlayer sp, Component reason) {
        if (!(sp.level() instanceof ServerLevel sl)) return;
        String ownerId = sp.getStringUUID();
        List<HunterEntity> list = sl.getEntitiesOfClass(HunterEntity.class, sp.getBoundingBox().inflate(128.0),
                h -> h.isAlive() && ownerId.equals(h.getPersistentData().getStringOr(TAG_SUMMONED_HUNTER_OWNER, "")));
        if (!list.isEmpty()) {
            for (HunterEntity h : list) {
                h.discard();
            }
            sp.sendSystemMessage(reason);
        }
    }

    public static void applyFactionBonuses(ServerPlayer sp, RpgStatsProfile profile) {
        FactionType f = getFaction(sp);
        if (f != FactionType.NONE) {
            int rank = getRank(sp);
            double mult = switch (rank) {
                case 3 -> 1.50;
                case 2 -> 1.25;
                default -> 1.00;
            };

            switch (f) {
                case HUNTERS -> {
                    profile.finalDamageDealtPct += 12.0 * mult;
                    profile.gearPctResistance += 10.0 * mult;
                    profile.finalDeepWoundsPct += 12.0 * mult;
                    String handId = sp.getMainHandItem().getItem().getDescriptionId().toLowerCase();
                    if (handId.contains("silver")) {
                        profile.gearFlatAttack += 6.0 * mult;
                        profile.gearPctPiercing += 12.0 * mult;
                    }
                }
                case WILD_WEREWOLVES -> {
                    if (LycanthropyManager.isTransformed(sp)) {
                        profile.gearPctAttack += 18.0 * mult;
                        profile.finalLifestealPct += 8.0 * mult;
                        profile.gearPctCritDamage += 18.0 * mult;
                    } else {
                        profile.gearPctAttack += 6.0 * mult;
                    }
                }
                case TRUE_WEREWOLVES -> {
                    profile.gearPctMaxHealth += 18.0 * mult;
                    profile.gearPctDefense += 14.0 * mult;
                    profile.gearPctResistance += 10.0 * mult;
                }
                default -> {}
            }
        }

        // Bono nocturno de Manada Salvaje (+8% todas las stats)
        if (isWildWerewolfNeutral(sp) && !sp.level().isBrightOutside()) {
            profile.gearPctMaxHealth += 8.0;
            profile.gearPctDefense += 8.0;
            profile.gearPctAttack += 8.0;
            profile.gearPctResistance += 8.0;
            profile.gearPctPiercing += 8.0;
            profile.gearPctCritChance += 8.0;
            profile.gearPctCritDamage += 8.0;
            profile.finalLifestealPct += 8.0;
        }

        // Efectos 3 y 5 del Druida Licántropo aliado
        if (findActiveAlliedDruid(sp) != null) {
            double atk = profile.getFinalAttack();
            double pierce = profile.getFinalPiercing();
            profile.finalLifestealPct += (atk / 10.0) * 0.1;
            profile.gearFlatCritDamage += pierce * 0.80;
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 0) {
            return;
        }
        FactionType f = getFaction(sp);
        if (f == FactionType.NONE) return;

        // Traición de Cazador: transformarse en licántropo siendo Cazador expulsa
        if (f == FactionType.HUNTERS && LycanthropyManager.isTransformed(sp)) {
            sp.getPersistentData().putString(KEY_FACTION, "none");
            sp.getPersistentData().putInt(KEY_REP, 0);
            dismissSummonedHunters(sp, Component.translatable("message.wereworld.summoned_hunters_betrayed"));
            sp.sendSystemMessage(Component.translatable("message.wereworld.faction_betrayed_hunters"));
            RpgStatsManager.recalculateAndApply(sp);
            syncTo(sp);
            return;
        }

        // Traición de la Nación de los Lobos: Karma < -20 expulsa al jugador
        if (f == FactionType.TRUE_WEREWOLVES && sp.getPersistentData().getIntOr("wereworld_karma", 0) < -20) {
            sp.getPersistentData().putString(KEY_FACTION, "none");
            sp.getPersistentData().putInt(KEY_REP, 0);
            dismissAlliedDruid(sp, Component.translatable("message.wereworld.allied_druid_left"));
            sp.sendSystemMessage(Component.translatable("message.wereworld.faction_betrayed_true"));
            RpgStatsManager.recalculateAndApply(sp);
            syncTo(sp);
        }
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        MobEffectInstance inst = event.getEffectInstance();
        if (inst == null || inst.getEffect().value().getCategory() != MobEffectCategory.HARMFUL) return;

        // Efecto 2 del Druida aliado: Inmunidad a efectos negativos, trasladándolos al Druida
        DruidWerewolfEntity druid = findActiveAlliedDruid(sp);
        if (druid != null) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            druid.addEffect(new MobEffectInstance(inst));
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        // Control Lunar de Licántropos Verdaderos: -30% daño por armas de plata
        if (event.getEntity() instanceof ServerPlayer sp) {
            if (getFaction(sp) == FactionType.TRUE_WEREWOLVES && event.getSource().getEntity() instanceof LivingEntity attacker) {
                String id = attacker.getMainHandItem().getItem().getDescriptionId().toLowerCase();
                if (id.contains("silver")) {
                    event.setAmount(event.getAmount() * 0.70F);
                }
            }
            // Efecto 4 del Druida aliado: Reducción del daño recibido final en un 20%
            if (findActiveAlliedDruid(sp) != null) {
                event.setAmount(event.getAmount() * 0.80F);
            }
        }

        if (event.getSource().getEntity() instanceof ServerPlayer sp) {
            FactionType f = getFaction(sp);
            LivingEntity target = event.getEntity();
            if (f == FactionType.HUNTERS && (target instanceof WerewolfEntity || target instanceof TrueWerewolfEntity
                    || target instanceof NyxarBossEntity || target instanceof CerberusBossEntity)) {
                event.setAmount(event.getAmount() * 1.15F);
            }
            // Efecto 1 del Druida aliado: Aumento de daño por golpe equivalente a 50% de la defensa del jugador
            if (findActiveAlliedDruid(sp) != null) {
                double def = RpgStatsManager.getProfile(sp).getFinalDefense();
                if (def > 0.0) {
                    event.setAmount(event.getAmount() + (float) (def * 0.50));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onDamagePost(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp)) return;
        FactionType f = getFaction(sp);
        LivingEntity victim = event.getEntity();
        int rank = getRank(sp);

        if (f == FactionType.HUNTERS) {
            String id = sp.getMainHandItem().getItem().getDescriptionId().toLowerCase();
            if (id.contains("silver")) {
                victim.addEffect(new MobEffectInstance(ModMobEffects.SILVER_POISON, 80 + rank * 20, 0));
                victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, false, false));
            }
        }
        if (f == FactionType.TRUE_WEREWOLVES && rank >= 3 && sp.getRandom().nextFloat() < 0.25F) {
            victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, false));
        }
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp)) return;
        FactionType f = getFaction(sp);
        LivingEntity victim = event.getEntity();

        // Si el jugador elimina a un Cazador, sus cazadores invocados desaparecen
        if (victim instanceof HunterEntity) {
            dismissSummonedHunters(sp, Component.translatable("message.wereworld.summoned_hunters_betrayed"));
        }

        // Frenesí de Sangre (Manada Salvaje): al matar una presa transformado, cura 15% HP
        if (f == FactionType.WILD_WEREWOLVES && LycanthropyManager.isTransformed(sp)) {
            sp.heal(sp.getMaxHealth() * 0.15F);
        }

        // Reputación automática por bajas enemigas de facción + subida de Salvajes al afectar a las otras dos
        if (victim instanceof HunterEntity) {
            addFactionRep(sp, FactionType.WILD_WEREWOLVES, 12);
            addFactionRep(sp, FactionType.TRUE_WEREWOLVES, 10);
            if (f == FactionType.HUNTERS) addFactionRep(sp, FactionType.HUNTERS, -30);
        } else if (victim instanceof TrueWerewolfEntity) {
            addFactionRep(sp, FactionType.WILD_WEREWOLVES, 12);
            addFactionRep(sp, FactionType.HUNTERS, 10);
            if (f == FactionType.TRUE_WEREWOLVES) addFactionRep(sp, FactionType.TRUE_WEREWOLVES, -30);
        } else if (victim instanceof WerewolfEntity) {
            int pts = victim instanceof AlphaWerewolfEntity ? 25 : 10;
            if (f == FactionType.HUNTERS) addFactionRep(sp, FactionType.HUNTERS, pts);
            if (f == FactionType.TRUE_WEREWOLVES) addFactionRep(sp, FactionType.TRUE_WEREWOLVES, pts);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            syncTo(sp);
        }
    }

    public static void syncTo(ServerPlayer sp) {
        FactionType f = getFaction(sp);
        PacketDistributor.sendToPlayer(sp, new SyncFactionPayload(
                f.id,
                getReputation(sp),
                getRank(sp),
                getFactionRep(sp, FactionType.HUNTERS),
                getFactionRep(sp, FactionType.WILD_WEREWOLVES),
                getFactionRep(sp, FactionType.TRUE_WEREWOLVES),
                canSummonAllies(sp)
        ));
    }
}
