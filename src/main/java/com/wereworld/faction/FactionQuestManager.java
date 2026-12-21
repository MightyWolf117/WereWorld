package com.wereworld.faction;

import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import com.wereworld.entity.HunterEntity;
import com.wereworld.entity.TrueWerewolfEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.network.OpenHunterAmbushPayload;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;
import com.wereworld.rpg.ProgressionManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Misiones secundarias de Facciones de WereWorld 3.0:
 * - Cazadores: Asaltar Aldeas de Lobos, Eliminar Alfas/No Muertos/Wither, Fabricar Armamento y Pociones.
 * - Licántropos Verdaderos: Entrega de Recursos (Alimentos, Minerales, Drops) con Emboscada Forzada de Cazadores.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class FactionQuestManager {

    public static final String KEY_QUEST_FACTION = "wereworld_fq_faction";
    public static final String KEY_QUEST_TYPE = "wereworld_fq_type";
    public static final String KEY_QUEST_PROG = "wereworld_fq_prog";
    public static final String KEY_QUEST_PROG_AUX = "wereworld_fq_prog_aux";
    public static final String KEY_ORIGIN_X = "wereworld_fq_origin_x";
    public static final String KEY_ORIGIN_Y = "wereworld_fq_origin_y";
    public static final String KEY_ORIGIN_Z = "wereworld_fq_origin_z";
    public static final String KEY_AMBUSH_STATE = "wereworld_fq_ambush_state"; // 0=pending, 1=gave_hunters, 2=loyal_wolves, 3=prompted
    public static final String KEY_PENALTY_UNTIL = "wereworld_ambush_penalty_until";
    public static final String KEY_NEXT_WAVE = "wereworld_ambush_next_wave";

    public static boolean hasDropPenalty(Player player) {
        if (player == null) return false;
        var pd = player.getPersistentData();
        return pd.getIntOr(KEY_AMBUSH_STATE, 0) == 1
                && player.level().getGameTime() < pd.getLongOr(KEY_PENALTY_UNTIL, 0L);
    }

    public static boolean hasWildSpawnBoost(Player player) {
        return hasDropPenalty(player);
    }

    public static void assignHunterSideQuest(ServerPlayer sp, int type) {
        var pd = sp.getPersistentData();
        pd.putString(KEY_QUEST_FACTION, FactionType.HUNTERS.id);
        pd.putInt(KEY_QUEST_TYPE, type % 3);
        pd.putInt(KEY_QUEST_PROG, 0);
        pd.putInt(KEY_QUEST_PROG_AUX, 0);
        String msg = switch (type % 3) {
            case 0 -> "Asalta una Aldea de Lobos y elimina 4 Licántropos Verdaderos.";
            case 1 -> "Elimina 1 Alfa Salvaje y 10 No Muertos hostiles (o derrota al Wither).";
            default -> "Fabrica y entrega 1 pieza de armamento de Plata/Acero y 2 Pociones.";
        };
        sp.sendSystemMessage(Component.literal("§e[Misión de Facción - Cazadores] §f" + msg));
    }

    public static void assignTrueWerewolfDeliveryQuest(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        pd.putString(KEY_QUEST_FACTION, FactionType.TRUE_WEREWOLVES.id);
        pd.putInt(KEY_QUEST_TYPE, 0);
        pd.putInt(KEY_QUEST_PROG, 0);
        pd.putDouble(KEY_ORIGIN_X, sp.getX());
        pd.putDouble(KEY_ORIGIN_Y, sp.getY());
        pd.putDouble(KEY_ORIGIN_Z, sp.getZ());
        pd.putInt(KEY_AMBUSH_STATE, 0);
        sp.sendSystemMessage(Component.literal("§6[Misión de Facción - Lobos] §fLleva recursos a la Nación: 16 Alimentos, 12 Minerales/Lingotes y 12 Drops de Mobs."));
    }

    public static boolean tryCompleteHunterSideQuest(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        if (!FactionType.HUNTERS.id.equals(pd.getStringOr(KEY_QUEST_FACTION, ""))) return false;
        int type = pd.getIntOr(KEY_QUEST_TYPE, 0);
        int prog = pd.getIntOr(KEY_QUEST_PROG, 0);
        int aux = pd.getIntOr(KEY_QUEST_PROG_AUX, 0);

        boolean done = switch (type) {
            case 0 -> prog >= 4;
            case 1 -> (prog >= 1 && aux >= 10) || prog >= 99;
            default -> checkAndConsumeGearAndPotions(sp);
        };
        if (!done) return false;

        FactionManager.addFactionRep(sp, FactionType.HUNTERS, 80);
        ProgressionManager.grantProgressionXp(sp, 350);
        sp.getInventory().add(new ItemStack(ModItems.SILVER_INGOT.get(), 8));
        sp.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 1.2F);
        sp.sendSystemMessage(Component.literal("§a[Cazadores] ¡Misión secundaria completada! +80 Reputación y +350 XP."));
        assignHunterSideQuest(sp, (type + 1) % 3);
        return true;
    }

    public static boolean tryCompleteWolfDeliveryQuest(ServerPlayer sp) {
        var pd = sp.getPersistentData();
        if (!FactionType.TRUE_WEREWOLVES.id.equals(pd.getStringOr(KEY_QUEST_FACTION, ""))) return false;
        if (pd.getIntOr(KEY_AMBUSH_STATE, 0) == 1) {
            sp.sendSystemMessage(Component.literal("§c[Nación de los Lobos] Entregaste los recursos a los Cazadores. La misión fue traicionada."));
            pd.remove(KEY_QUEST_FACTION);
            return false;
        }
        if (!hasDeliveryResources(sp)) return false;
        consumeDeliveryResources(sp);

        FactionManager.addFactionRep(sp, FactionType.TRUE_WEREWOLVES, 100);
        ProgressionManager.grantProgressionXp(sp, 400);
        sp.getInventory().add(new ItemStack(ModItems.WOLFITE_INGOT.get(), 3));
        sp.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 1.1F);
        sp.sendSystemMessage(Component.literal("§a[Nación de los Lobos] ¡Recursos entregados con honor! +100 Reputación y +400 XP."));
        pd.remove(KEY_QUEST_FACTION);
        return true;
    }

    public static void handleAmbushDecision(ServerPlayer sp, boolean giveToHunters) {
        var pd = sp.getPersistentData();
        long now = sp.level().getGameTime();
        pd.putLong(KEY_PENALTY_UNTIL, now + 20000L);

        if (giveToHunters) {
            pd.putInt(KEY_AMBUSH_STATE, 1);
            pd.remove(KEY_QUEST_FACTION);
            FactionManager.addFactionRep(sp, FactionType.HUNTERS, 120); // x2 reputación
            FactionManager.addFactionRep(sp, FactionType.TRUE_WEREWOLVES, -120); // -x2 reputación
            FactionManager.addFactionRep(sp, FactionType.WILD_WEREWOLVES, 25);
            sp.playSound(SoundEvents.VILLAGER_NO, 1.0F, 0.9F);
            sp.sendSystemMessage(Component.translatable("message.wereworld.ambush_chose_hunters"));
        } else {
            pd.putInt(KEY_AMBUSH_STATE, 2);
            pd.putLong(KEY_NEXT_WAVE, now + 100L);
            sp.playSound(com.wereworld.registry.ModSounds.WEREWOLF_VIOLENT_GROWL.get(), 1.0F, 0.9F);
            sp.sendSystemMessage(Component.translatable("message.wereworld.ambush_chose_wolves"));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 0) return;
        ServerLevel sl = (ServerLevel) sp.level();
        long now = sl.getGameTime();
        var pd = sp.getPersistentData();

        // 1. Verificar si el jugador se alejó >= 50 bloques con la misión de entrega de los Lobos
        if (FactionType.TRUE_WEREWOLVES.id.equals(pd.getStringOr(KEY_QUEST_FACTION, ""))
                && pd.getIntOr(KEY_AMBUSH_STATE, 0) == 0) {
            double ox = pd.getDoubleOr(KEY_ORIGIN_X, sp.getX());
            double oy = pd.getDoubleOr(KEY_ORIGIN_Y, sp.getY());
            double oz = pd.getDoubleOr(KEY_ORIGIN_Z, sp.getZ());
            if (sp.distanceToSqr(ox, oy, oz) >= 2500.0) {
                pd.putInt(KEY_AMBUSH_STATE, 3); // Prompted
                for (int i = 0; i < 3; i++) {
                    HunterEntity h = ModEntities.HUNTER.get().create(sl, EntitySpawnReason.EVENT);
                    if (h != null) {
                        double ang = (Math.PI * 2.0 / 3.0) * i;
                        h.setPos(sp.getX() + Math.cos(ang) * 4.0, sp.getY(), sp.getZ() + Math.sin(ang) * 4.0);
                        sl.addFreshEntity(h);
                    }
                }
                PacketDistributor.sendToPlayer(sp, new OpenHunterAmbushPayload());
            }
        }

        // 2. Penalización Opción A (2.5x aparición de licántropos salvajes durante 20000 ticks)
        if (hasWildSpawnBoost(sp) && sp.tickCount % 200 == 0 && sl.getRandom().nextFloat() < 0.65F) {
            double ang = sl.getRandom().nextDouble() * Math.PI * 2.0;
            double dist = 14.0 + sl.getRandom().nextDouble() * 10.0;
            WerewolfEntity ww = ModEntities.WEREWOLF.get().create(sl, EntitySpawnReason.NATURAL);
            if (ww != null) {
                ww.setPos(sp.getX() + Math.cos(ang) * dist, sp.getY() + 1.0, sp.getZ() + Math.sin(ang) * dist);
                sl.addFreshEntity(ww);
            }
        }

        // 3. Persecución Opción B (cada 5000 ticks durante 20000 ticks: cazadores de advertencia)
        if (pd.getIntOr(KEY_AMBUSH_STATE, 0) == 2 && now < pd.getLongOr(KEY_PENALTY_UNTIL, 0L)) {
            long nextWave = pd.getLongOr(KEY_NEXT_WAVE, Long.MAX_VALUE);
            if (now >= nextWave) {
                pd.putLong(KEY_NEXT_WAVE, now + 5000L);
                for (int i = 0; i < 3; i++) {
                    HunterEntity h = ModEntities.HUNTER.get().create(sl, EntitySpawnReason.EVENT);
                    if (h != null) {
                        double ang = (Math.PI * 2.0 / 3.0) * i;
                        h.setPos(sp.getX() + Math.cos(ang) * 8.0, sp.getY(), sp.getZ() + Math.sin(ang) * 8.0);
                        h.getPersistentData().putString("wereworld_mercy_target", sp.getStringUUID());
                        h.getPersistentData().putLong("wereworld_mercy_despawn_at", now + 500L);
                        sl.addFreshEntity(h);
                    }
                }
                sp.sendSystemMessage(Component.translatable("message.wereworld.mercy_hunters_arrived"));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        Entity directSrc = event.getSource().getEntity();
        ServerPlayer sp = null;
        if (directSrc instanceof ServerPlayer p) {
            sp = p;
        } else if (directSrc instanceof OwnableEntity ownable && ownable.getOwner() instanceof ServerPlayer p) {
            sp = p;
        }
        if (sp == null) return;

        // Si mata (jugador o su mascota) a un cazador de advertencia -> -x3 reputación con Cazadores
        if (victim instanceof HunterEntity && !victim.getPersistentData().getStringOr("wereworld_mercy_target", "").isEmpty()) {
            FactionManager.addFactionRep(sp, FactionType.HUNTERS, -90);
            sp.sendSystemMessage(Component.translatable("message.wereworld.mercy_hunter_killed_penalty"));
        }

        // Progreso de misiones secundarias de Cazadores
        var pd = sp.getPersistentData();
        if (FactionType.HUNTERS.id.equals(pd.getStringOr(KEY_QUEST_FACTION, ""))) {
            int type = pd.getIntOr(KEY_QUEST_TYPE, 0);
            if (type == 0 && victim instanceof TrueWerewolfEntity) {
                pd.putInt(KEY_QUEST_PROG, pd.getIntOr(KEY_QUEST_PROG, 0) + 1);
            } else if (type == 1) {
                if (victim instanceof WitherBoss) {
                    pd.putInt(KEY_QUEST_PROG, 99);
                    pd.putInt(KEY_QUEST_PROG_AUX, 99);
                } else if (victim instanceof AlphaWerewolfEntity) {
                    pd.putInt(KEY_QUEST_PROG, pd.getIntOr(KEY_QUEST_PROG, 0) + 1);
                } else if (victim.isInvertedHealAndHarm()) {
                    pd.putInt(KEY_QUEST_PROG_AUX, pd.getIntOr(KEY_QUEST_PROG_AUX, 0) + 1);
                }
            }
        }
    }

    private static boolean checkAndConsumeGearAndPotions(ServerPlayer sp) {
        int gearSlot = -1;
        int potionCount = 0;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.isEmpty()) continue;
            String id = st.getItem().getDescriptionId().toLowerCase();
            if (gearSlot < 0 && (id.contains("silver_") || id.contains("steel_"))
                    && (id.contains("sword") || id.contains("helmet") || id.contains("chestplate") || id.contains("leggings") || id.contains("boots"))) {
                gearSlot = i;
            } else if (st.is(Items.POTION) || st.is(Items.SPLASH_POTION)) {
                potionCount += st.getCount();
            }
        }
        if (gearSlot < 0 || potionCount < 2) return false;
        sp.getInventory().getItem(gearSlot).shrink(1);
        int toRemove = 2;
        for (int i = 0; i < sp.getInventory().getContainerSize() && toRemove > 0; i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.is(Items.POTION) || st.is(Items.SPLASH_POTION)) {
                int take = Math.min(toRemove, st.getCount());
                st.shrink(take);
                toRemove -= take;
            }
        }
        return true;
    }

    private static boolean hasDeliveryResources(ServerPlayer sp) {
        int food = 0, minerals = 0, drops = 0;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.isEmpty()) continue;
            if (st.has(DataComponents.FOOD)) food += st.getCount();
            else if (isMineral(st)) minerals += st.getCount();
            else if (isMobDrop(st)) drops += st.getCount();
        }
        return food >= 16 && minerals >= 12 && drops >= 12;
    }

    private static void consumeDeliveryResources(ServerPlayer sp) {
        int needFood = 16, needMin = 12, needDrop = 12;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.isEmpty()) continue;
            if (needFood > 0 && st.has(DataComponents.FOOD)) {
                int take = Math.min(needFood, st.getCount());
                st.shrink(take);
                needFood -= take;
            } else if (needMin > 0 && isMineral(st)) {
                int take = Math.min(needMin, st.getCount());
                st.shrink(take);
                needMin -= take;
            } else if (needDrop > 0 && isMobDrop(st)) {
                int take = Math.min(needDrop, st.getCount());
                st.shrink(take);
                needDrop -= take;
            }
        }
    }

    private static boolean isMineral(ItemStack st) {
        return st.is(Items.IRON_INGOT) || st.is(Items.GOLD_INGOT) || st.is(Items.DIAMOND)
                || st.is(Items.EMERALD) || st.is(ModItems.SILVER_INGOT.get()) || st.is(ModItems.WOLFITE_INGOT.get());
    }

    private static boolean isMobDrop(ItemStack st) {
        return st.is(Items.BONE) || st.is(Items.ROTTEN_FLESH) || st.is(Items.GUNPOWDER)
                || st.is(Items.LEATHER) || st.is(Items.STRING) || st.is(Items.SPIDER_EYE);
    }

    public static boolean isNeutralOrPassiveMob(LivingEntity entity) {
        MobCategory cat = entity.getType().getCategory();
        return cat == MobCategory.CREATURE || cat == MobCategory.AMBIENT || cat == MobCategory.WATER_CREATURE
                || cat == MobCategory.WATER_AMBIENT || cat == MobCategory.UNDERGROUND_WATER_CREATURE;
    }
}
