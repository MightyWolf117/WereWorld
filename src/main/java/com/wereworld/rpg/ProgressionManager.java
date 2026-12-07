package com.wereworld.rpg;

import com.wereworld.WereWorld;
import com.wereworld.network.SyncProgressionPayload;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Sistema de Niveles de Progresión (0..100), Puntos de Habilidad (3/nivel) y Reinicio de Build.
 * Totalmente independiente de la XP vanilla (salvo el costo en niveles vanilla del Reinicio de Build).
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class ProgressionManager {

    public static final int MAX_LEVEL = 100;
    public static final String TAG_LEVEL = "wereworld_prog_level";
    public static final String TAG_XP = "wereworld_prog_xp";
    public static final String TAG_POINTS = "wereworld_skill_points";
    public static final String TAG_INV_ATK = "wereworld_inv_attack";
    public static final String TAG_INV_DEF = "wereworld_inv_defense";
    public static final String TAG_INV_LIFE = "wereworld_inv_life";
    public static final String TAG_RESETS = "wereworld_build_resets";

    public static int getLevel(ServerPlayer sp) {
        return Math.clamp(sp.getPersistentData().getIntOr(TAG_LEVEL, 0), 0, MAX_LEVEL);
    }

    public static int getXpRequired(int currentLevel) {
        return 1000 + Math.max(0, currentLevel) * 250;
    }

    public static int getResetCost(ServerPlayer sp) {
        int resets = sp.getPersistentData().getIntOr(TAG_RESETS, 0);
        return 50 + resets * 10;
    }

    public static void grantProgressionXp(ServerPlayer sp, int amount) {
        if (amount <= 0) return;
        var pd = sp.getPersistentData();
        int level = getLevel(sp);
        if (level >= MAX_LEVEL) return;

        int xp = pd.getIntOr(TAG_XP, 0) + amount;
        int points = pd.getIntOr(TAG_POINTS, 0);
        boolean leveledUp = false;

        while (level < MAX_LEVEL) {
            int req = getXpRequired(level);
            if (xp < req) break;
            xp -= req;
            level++;
            points += 3;
            leveledUp = true;
        }
        if (level >= MAX_LEVEL) {
            xp = 0;
        }

        pd.putInt(TAG_LEVEL, level);
        pd.putInt(TAG_XP, xp);
        pd.putInt(TAG_POINTS, points);

        if (leveledUp) {
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.9F, 1.2F);
            sp.sendSystemMessage(Component.translatable("message.wereworld.prog_level_up", level, points));
            RpgStatsManager.recalculateAndApply(sp);
        } else {
            syncTo(sp);
        }
    }

    public static void investSkillPoint(ServerPlayer sp, String category, int amount) {
        if (amount <= 0) return;
        var pd = sp.getPersistentData();
        int avail = pd.getIntOr(TAG_POINTS, 0);
        int spend = Math.min(avail, amount);
        if (spend <= 0) return;

        String key = switch (category) {
            case "attack" -> TAG_INV_ATK;
            case "defense" -> TAG_INV_DEF;
            case "life" -> TAG_INV_LIFE;
            default -> null;
        };
        if (key == null) return;

        pd.putInt(TAG_POINTS, avail - spend);
        pd.putInt(key, pd.getIntOr(key, 0) + spend);
        RpgStatsManager.recalculateAndApply(sp);
        syncTo(sp);
    }

    public static void creativeBoost(ServerPlayer sp, int progLevels, int agilityLevels) {
        if (!sp.isCreative()) return;
        var pd = sp.getPersistentData();
        if (progLevels > 0) {
            int cur = getLevel(sp);
            int target = Math.min(MAX_LEVEL, cur + progLevels);
            int gained = target - cur;
            if (gained > 0) {
                pd.putInt(TAG_LEVEL, target);
                pd.putInt(TAG_POINTS, pd.getIntOr(TAG_POINTS, 0) + gained * 3);
                if (target >= MAX_LEVEL) {
                    pd.putInt(TAG_XP, 0);
                }
            }
        }
        if (agilityLevels > 0) {
            int curAgi = AgilityManager.getAgility(sp);
            pd.putInt(AgilityManager.TAG_AGILITY, curAgi + agilityLevels);
        }
        RpgStatsManager.recalculateAndApply(sp);
        syncTo(sp);
    }

    public static void resetBuild(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        int invAtk = pd.getIntOr(TAG_INV_ATK, 0);
        int invDef = pd.getIntOr(TAG_INV_DEF, 0);
        int invLife = pd.getIntOr(TAG_INV_LIFE, 0);
        int totalInvested = invAtk + invDef + invLife;
        if (totalInvested <= 0) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.build_reset_empty"), true);
            return;
        }

        int cost = getResetCost(sp);
        if (!sp.isCreative() && sp.experienceLevel < cost) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.build_reset_need_xp", cost), true);
            return;
        }

        if (!sp.isCreative()) {
            sp.giveExperienceLevels(-cost);
        }
        pd.putInt(TAG_POINTS, pd.getIntOr(TAG_POINTS, 0) + totalInvested);
        pd.putInt(TAG_INV_ATK, 0);
        pd.putInt(TAG_INV_DEF, 0);
        pd.putInt(TAG_INV_LIFE, 0);
        pd.putInt(TAG_RESETS, pd.getIntOr(TAG_RESETS, 0) + 1);

        sp.level().playSound(null, sp.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.8F, 1.1F);
        sp.sendSystemMessage(Component.translatable("message.wereworld.build_reset_done", totalInvested, cost));
        RpgStatsManager.recalculateAndApply(sp);
        syncTo(sp);
    }

    public static void applyProgressionBonuses(ServerPlayer sp, RpgStatsProfile profile) {
        var pd = sp.getPersistentData();
        int level = getLevel(sp);

        // Cada nivel de progresión aumenta un +5% las bonificaciones, EXCEPTO Robo de Vida y Resistencia
        if (level > 0) {
            double lvlPct = level * 5.0;
            profile.gearPctAttack += lvlPct;
            profile.gearPctPiercing += lvlPct;
            profile.gearPctCritChance += lvlPct;
            profile.gearPctCritDamage += lvlPct;
            profile.gearPctDefense += lvlPct;
            profile.gearPctMaxHealth += lvlPct;
        }

        // Puntos invertidos por categoría general: +1% a TODAS las stats de esa categoría
        int invAtk = pd.getIntOr(TAG_INV_ATK, 0);
        if (invAtk > 0) {
            profile.gearPctAttack += invAtk;
            profile.gearPctPiercing += invAtk;
            profile.gearPctCritChance += invAtk;
            profile.gearPctCritDamage += invAtk;
        }

        int invDef = pd.getIntOr(TAG_INV_DEF, 0);
        if (invDef > 0) {
            profile.gearPctDefense += invDef;
            profile.gearPctResistance += invDef;
        }

        int invLife = pd.getIntOr(TAG_INV_LIFE, 0);
        if (invLife > 0) {
            profile.gearPctMaxHealth += invLife;
        }
    }

    public static double getInvestedLifeCategoryPct(ServerPlayer sp) {
        return sp.getPersistentData().getIntOr(TAG_INV_LIFE, 0);
    }

    public static void syncTo(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        int lvl = getLevel(sp);
        int agi = AgilityManager.getAgility(sp);
        PacketDistributor.sendToPlayer(sp, new SyncProgressionPayload(
                lvl,
                pd.getIntOr(TAG_XP, 0),
                getXpRequired(lvl),
                pd.getIntOr(TAG_POINTS, 0),
                pd.getIntOr(TAG_INV_ATK, 0),
                pd.getIntOr(TAG_INV_DEF, 0),
                pd.getIntOr(TAG_INV_LIFE, 0),
                getResetCost(sp),
                agi,
                pd.getIntOr(AgilityManager.TAG_TRAINING_XP, 0),
                AgilityManager.getTrainingXpRequired(agi),
                AgilityManager.isMaceSlamActive(sp)
        ));
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp)) return;
        LivingEntity victim = event.getEntity();

        int xp;
        if (victim instanceof Enemy) {
            xp = 45 + (int) Math.min(155.0, victim.getMaxHealth() * 0.5);
        } else if (victim instanceof NeutralMob) {
            xp = 25;
        } else {
            xp = 12;
        }
        grantProgressionXp(sp, xp);
    }

    @SubscribeEvent
    public static void onAdvancementEarn(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        String path = event.getAdvancement().id().getPath();
        if (path.startsWith("recipes/")) return;

        int xp = 200;
        var display = event.getAdvancement().value().display();
        if (display.isPresent()) {
            AdvancementType type = display.get().type();
            xp = switch (type) {
                case TASK -> 150;
                case GOAL -> 220;
                case CHALLENGE -> 400;
            };
        }
        grantProgressionXp(sp, xp);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            syncTo(sp);
        }
    }
}
