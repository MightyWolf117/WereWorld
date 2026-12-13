package com.wereworld.dungeon;

import com.wereworld.WereWorld;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Misiones secundarias del Foso de los Caídos:
 * - Cada incursión genera una misión secundaria con progreso en tiempo real.
 * - Recompensas: XP vanilla fija, restauración de durabilidad o buffs temporales (15-30m) acumulables a cualquier stat.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class PitQuestManager {

    private static final String TAG_TIMED_BUFFS = "wereworld_pit_timed_buffs";
    private static final String[] BUFF_STATS = {
            "max_health", "attack", "defense", "piercing", "crit_chance", "crit_damage", "resistance", "lifesteal", "luck"
    };

    public enum QuestType { SLAY_MOBS, CRIT_STRIKES, SURVIVE_NO_HIT }

    public static class ActiveQuest {
        public final QuestType type;
        public final int target;
        public int progress = 0;

        public ActiveQuest(QuestType type, int target) {
            this.type = type;
            this.target = target;
        }
    }

    private static final Map<UUID, ActiveQuest> ACTIVE_QUESTS = new ConcurrentHashMap<>();

    public static void startRunQuest(ServerPlayer sp, ServerLevel sl) {
        rollNewQuest(sp, sl);
    }

    public static void clearQuest(ServerPlayer sp) {
        ACTIVE_QUESTS.remove(sp.getUUID());
    }

    private static void rollNewQuest(ServerPlayer sp, ServerLevel sl) {
        var rng = sl.getRandom();
        QuestType[] types = QuestType.values();
        QuestType chosen = types[rng.nextInt(types.length)];
        int target = switch (chosen) {
            case SLAY_MOBS -> 6 + rng.nextInt(7);        // 6..12 enemigos
            case CRIT_STRIKES -> 4 + rng.nextInt(5);     // 4..8 críticos
            case SURVIVE_NO_HIT -> 500;                  // 25s sin recibir daño
        };
        ACTIVE_QUESTS.put(sp.getUUID(), new ActiveQuest(chosen, target));
        sp.sendSystemMessage(Component.translatable("message.wereworld.pit_quest_new_" + chosen.name().toLowerCase(), target));
    }

    private static void completeQuest(ServerPlayer sp, ServerLevel sl, ActiveQuest q) {
        ACTIVE_QUESTS.remove(sp.getUUID());
        var rng = sl.getRandom();
        int rewardType = rng.nextInt(3);

        sp.level().playSound(null, sp.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9F, 1.2F);

        switch (rewardType) {
            case 0 -> {
                int xp = 200;
                sp.giveExperiencePoints(xp);
                sp.sendSystemMessage(Component.translatable("message.wereworld.pit_quest_reward_xp", xp));
            }
            case 1 -> {
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack st = sp.getItemBySlot(slot);
                    if (!st.isEmpty() && st.isDamageableItem() && st.getDamageValue() > 0) {
                        int restore = Math.max(1, (int) Math.round(st.getMaxDamage() * 0.35));
                        st.setDamageValue(Math.max(0, st.getDamageValue() - restore));
                    }
                }
                sp.sendSystemMessage(Component.translatable("message.wereworld.pit_quest_reward_durability"));
            }
            default -> {
                String stat = BUFF_STATS[rng.nextInt(BUFF_STATS.length)];
                int mins = 15 + rng.nextInt(16); // 15..30 minutos
                long expiresAt = sl.getGameTime() + (mins * 1200L);
                double amount = switch (stat) {
                    case "max_health", "attack", "defense", "crit_damage" -> 12.0;
                    case "lifesteal", "luck" -> 3.0;
                    default -> 8.0;
                };
                addTimedBuff(sp, stat, amount, expiresAt);
                RpgStatsManager.recalculateAndApply(sp);
                sp.sendSystemMessage(Component.translatable("message.wereworld.pit_quest_reward_buff",
                        String.format("%.0f", amount), stat, mins));
            }
        }

        // Si sigue dentro de la incursión, generar una nueva misión secundaria
        if (sp.getPersistentData().getBooleanOr("wereworld_in_pit", false)) {
            rollNewQuest(sp, sl);
        }
    }

    private static void addTimedBuff(ServerPlayer sp, String stat, double amount, long expiresAt) {
        var pd = sp.getPersistentData();
        String raw = pd.getStringOr(TAG_TIMED_BUFFS, "");
        String entry = stat + ":" + amount + ":" + expiresAt;
        pd.putString(TAG_TIMED_BUFFS, raw.isEmpty() ? entry : (raw + ";" + entry));
    }

    public static void applyTimedBuffs(ServerPlayer sp, RpgStatsProfile profile) {
        if (!(sp.level() instanceof ServerLevel sl)) return;
        var pd = sp.getPersistentData();
        String raw = pd.getStringOr(TAG_TIMED_BUFFS, "");
        if (raw.isEmpty()) return;

        long now = sl.getGameTime();
        String[] parts = raw.split(";");
        List<String> kept = new ArrayList<>();
        boolean changed = false;

        for (String part : parts) {
            if (part.isEmpty()) continue;
            String[] f = part.split(":");
            if (f.length != 3) {
                changed = true;
                continue;
            }
            try {
                String stat = f[0];
                double val = Double.parseDouble(f[1]);
                long exp = Long.parseLong(f[2]);
                if (now >= exp) {
                    changed = true;
                    continue;
                }
                kept.add(part);
                switch (stat) {
                    case "max_health" -> profile.gearPctMaxHealth += val;
                    case "attack" -> profile.gearPctAttack += val;
                    case "defense" -> profile.gearPctDefense += val;
                    case "piercing" -> profile.gearFlatPiercing += val;
                    case "crit_chance" -> profile.gearFlatCritChance += val;
                    case "crit_damage" -> profile.gearFlatCritDamage += val;
                    case "resistance" -> profile.gearFlatResistance += val;
                    case "lifesteal" -> profile.finalLifestealPct += val;
                    case "luck" -> profile.finalLuck += val;
                }
            } catch (NumberFormatException ignored) {
                changed = true;
            }
        }

        if (changed) {
            pd.putString(TAG_TIMED_BUFFS, String.join(";", kept));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp) || !(sp.level() instanceof ServerLevel sl)) return;
        if (!(event.getEntity() instanceof Enemy)) return;
        ActiveQuest q = ACTIVE_QUESTS.get(sp.getUUID());
        if (q != null && q.type == QuestType.SLAY_MOBS) {
            q.progress++;
            if (q.progress >= q.target) {
                completeQuest(sp, sl, q);
            }
        }
    }

    @SubscribeEvent
    public static void onCrit(CriticalHitEvent event) {
        if (!event.isCriticalHit()) return;
        if (!(event.getEntity() instanceof ServerPlayer sp) || !(sp.level() instanceof ServerLevel sl)) return;
        ActiveQuest q = ACTIVE_QUESTS.get(sp.getUUID());
        if (q != null && q.type == QuestType.CRIT_STRIKES) {
            q.progress++;
            if (q.progress >= q.target) {
                completeQuest(sp, sl, q);
            }
        }
    }

    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || event.getInflictedDamage() <= 0.0F) return;
        ActiveQuest q = ACTIVE_QUESTS.get(sp.getUUID());
        if (q != null && q.type == QuestType.SURVIVE_NO_HIT) {
            q.progress = 0;
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !(sp.level() instanceof ServerLevel sl)) return;
        if (!sp.getPersistentData().getBooleanOr("wereworld_in_pit", false)) {
            ACTIVE_QUESTS.remove(sp.getUUID());
            return;
        }
        ActiveQuest q = ACTIVE_QUESTS.get(sp.getUUID());
        if (q != null && q.type == QuestType.SURVIVE_NO_HIT) {
            q.progress++;
            if (q.progress >= q.target) {
                completeQuest(sp, sl, q);
            }
        }
    }
}
