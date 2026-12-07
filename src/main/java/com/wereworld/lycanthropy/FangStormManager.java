package com.wereworld.lycanthropy;

import com.wereworld.WereWorld;
import com.wereworld.network.FangStormCinematicPayload;
import com.wereworld.network.OpenFangStormFilterPayload;
import com.wereworld.network.OpenFangStormFilterPayload.TargetEntry;
import com.wereworld.nutrition.NutritionManager;
import com.wereworld.nutrition.NutritionSavedData;
import com.wereworld.registry.ModItems;
import com.wereworld.rpg.RpgCombatHandler;
import com.wereworld.rpg.RpgStatsManager;
import com.wereworld.rpg.RpgStatsProfile;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = WereWorld.MODID)
public class FangStormManager {

    public static final String TAG_LOCKOUT_UNTIL = "wereworld_fang_storm_lockout_until";
    public static final String TAG_ACTIVE_HIT = "wereworld_fang_storm_active_hit";
    public static final String TAG_IGNORE_PASSIVE_DR = "wereworld_ignore_passive_dr";

    private static final int DURATION_TICKS = 200; // 10 segundos
    private static final int LOCKOUT_TICKS = 1200; // 1 minuto sin forma licántropa
    private static final int DEBUFF_TICKS = 600;   // 30 segundos debuffs
    private static final double RADIUS_XZ = 20.0;
    private static final double RADIUS_Y = 8.0;
    private static final double ORBIT_RADIUS = 4.5;

    private static final TagKey<Item> TAG_C_KNIFE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/knife"));
    private static final TagKey<Item> TAG_C_KNIVES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/knives"));
    private static final TagKey<Item> TAG_FD_KNIVES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("farmersdelight", "tools/knives"));

    private static class PendingSession {
        final Vec3 originPos;
        final float baseYaw;
        final Map<UUID, Boolean> frozenPrevNoAi;

        PendingSession(Vec3 originPos, float baseYaw, Map<UUID, Boolean> frozenPrevNoAi) {
            this.originPos = originPos;
            this.baseYaw = baseYaw;
            this.frozenPrevNoAi = frozenPrevNoAi;
        }
    }

    private static class ActiveSession {
        final Vec3 originPos;
        final float baseYaw;
        final Set<String> selectedTypeIds;
        final Map<UUID, Boolean> frozenPrevNoAi;
        int ticksRemaining;
        double mainDurabilityAcc = 0.0;
        double offDurabilityAcc = 0.0;

        ActiveSession(Vec3 originPos, float baseYaw, Set<String> selectedTypeIds, Map<UUID, Boolean> frozenPrevNoAi) {
            this.originPos = originPos;
            this.baseYaw = baseYaw;
            this.selectedTypeIds = selectedTypeIds;
            this.frozenPrevNoAi = frozenPrevNoAi;
            this.ticksRemaining = DURATION_TICKS;
        }
    }

    private static final Map<UUID, PendingSession> PENDING = new ConcurrentHashMap<>();
    private static final Map<UUID, ActiveSession> ACTIVE = new ConcurrentHashMap<>();

    public static boolean isInFangStorm(UUID playerId) {
        return ACTIVE.containsKey(playerId);
    }

    public static boolean isTransformLocked(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel sl)) return false;
        long until = player.getPersistentData().getLongOr(TAG_LOCKOUT_UNTIL, 0L);
        return sl.getGameTime() < until;
    }

    public static long getRemainingLockoutSeconds(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel sl)) return 0L;
        long until = player.getPersistentData().getLongOr(TAG_LOCKOUT_UNTIL, 0L);
        long rem = Math.max(0L, until - sl.getGameTime());
        return (rem + 19L) / 20L;
    }

    public static boolean isSmallWeapon(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(ModItems.PRIMORDIAL_WOLF_FANG.get()) || stack.is(ModItems.HARVESTER_SCYTHE.get())) {
            return true;
        }
        if (stack.is(ItemTags.HOES)) {
            return true;
        }
        if (stack.is(TAG_C_KNIFE) || stack.is(TAG_C_KNIVES) || stack.is(TAG_FD_KNIVES)) {
            return true;
        }
        Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = key != null ? key.getPath().toLowerCase(Locale.ROOT) : "";
        return path.contains("knife") || path.contains("dagger") || path.contains("cuchillo")
                || path.contains("scythe") || path.contains("sickle");
    }

    private static boolean hasLargeWeaponInHand(ItemStack stack) {
        if (stack.isEmpty() || isSmallWeapon(stack)) return false;
        if (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS)) {
            return true;
        }
        var mods = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (mods != null) {
            for (var entry : mods.modifiers()) {
                if (entry.attribute().equals(Attributes.ATTACK_DAMAGE) && entry.slot().test(EquipmentSlot.MAINHAND)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void tryActivate(ServerPlayer sp) {
        if (!(sp.level() instanceof ServerLevel sl)) return;
        if (ACTIVE.containsKey(sp.getUUID()) || PENDING.containsKey(sp.getUUID())) return;
        if (AlphaCinematicManager.isInCinematic(sp.getUUID())) return;

        if (!LycanthropyManager.isLycanthrope(sp) || !LycanthropyManager.isTransformed(sp)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.fang_storm_need_form"), true);
            return;
        }
        if (isTransformLocked(sp)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.fang_storm_locked", getRemainingLockoutSeconds(sp)), true);
            return;
        }

        // 1. Verificar armas pequeñas
        ItemStack main = sp.getMainHandItem();
        ItemStack off = sp.getOffhandItem();
        if (hasLargeWeaponInHand(main) || hasLargeWeaponInHand(off) || (!isSmallWeapon(main) && !isSmallWeapon(off))) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.fang_storm_too_big"), true);
            return;
        }

        // 2. Verificar >= 80% de hambre y saturación (50.0 * 0.8 = 40.0)
        var nProfile = NutritionSavedData.get(sl).getOrCreate(sp.getUUID());
        if (nProfile.hunger < NutritionManager.MAX_HUNGER * 0.80 || nProfile.saturation < NutritionManager.MAX_SATURATION * 0.80) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.fang_storm_low_nutrition"), true);
            return;
        }

        // 3. Escanear área (20 bloques radio, +-8 altura) y congelar IA
        Vec3 origin = sp.position();
        AABB area = new AABB(origin.x - RADIUS_XZ, origin.y - RADIUS_Y, origin.z - RADIUS_XZ,
                origin.x + RADIUS_XZ, origin.y + RADIUS_Y, origin.z + RADIUS_XZ);
        List<Mob> mobs = sl.getEntitiesOfClass(Mob.class, area, Mob::isAlive);
        if (mobs.isEmpty()) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.fang_storm_no_targets"), true);
            return;
        }

        Map<UUID, Boolean> frozenPrev = new HashMap<>();
        Map<String, TargetEntry> grouped = new LinkedHashMap<>();

        for (Mob mob : mobs) {
            frozenPrev.put(mob.getUUID(), mob.isNoAi());
            mob.setNoAi(true);
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);

            Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
            String typeId = key != null ? key.toString() : "unknown";
            String cat = classifyEntity(mob);
            TargetEntry prev = grouped.get(typeId);
            if (prev == null) {
                grouped.put(typeId, new TargetEntry(typeId, mob.getType().getDescription().getString(), cat, 1));
            } else {
                grouped.put(typeId, new TargetEntry(typeId, prev.displayName(), prev.categoryTag(), prev.count() + 1));
            }
        }

        PENDING.put(sp.getUUID(), new PendingSession(origin, sp.getYRot(), frozenPrev));
        OpenFangStormFilterPayload.send(sp, new ArrayList<>(grouped.values()));
    }

    private static String classifyEntity(Mob mob) {
        if (mob instanceof AbstractVillager) return "VILLAGER";
        if (mob instanceof TamableAnimal ta && ta.isTame()) return "PET";
        if (mob instanceof Enemy) return "HOSTILE";
        if (mob instanceof NeutralMob) return "NEUTRAL";
        return "PASSIVE";
    }

    public static void cancelPending(ServerPlayer sp) {
        PendingSession pending = PENDING.remove(sp.getUUID());
        if (pending != null && sp.level() instanceof ServerLevel sl) {
            restoreFrozenMobs(sl, pending.frozenPrevNoAi);
        }
    }

    public static void confirmAndStart(ServerPlayer sp, List<String> selectedTypeIds) {
        PendingSession pending = PENDING.remove(sp.getUUID());
        if (pending == null || !(sp.level() instanceof ServerLevel sl)) return;

        Set<String> selected = new HashSet<>(selectedTypeIds);
        if (selected.isEmpty()) {
            restoreFrozenMobs(sl, pending.frozenPrevNoAi);
            return;
        }

        // Restaurar IA de los mobs NO seleccionados de inmediato
        Map<UUID, Boolean> activeFrozen = new HashMap<>();
        for (var entry : pending.frozenPrevNoAi.entrySet()) {
            Entity ent = sl.getEntity(entry.getKey());
            if (ent instanceof Mob mob) {
                Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
                String typeId = key != null ? key.toString() : "unknown";
                if (selected.contains(typeId)) {
                    activeFrozen.put(entry.getKey(), entry.getValue());
                } else {
                    mob.setNoAi(entry.getValue());
                }
            }
        }

        if (activeFrozen.isEmpty()) {
            return;
        }

        ActiveSession session = new ActiveSession(pending.originPos, pending.baseYaw, selected, activeFrozen);
        ACTIVE.put(sp.getUUID(), session);
        sl.playSound(null, sp.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.4F, 0.75F);
        FangStormCinematicPayload.send(sp, true, DURATION_TICKS,
                pending.originPos.x, pending.originPos.y, pending.originPos.z, pending.baseYaw);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE.isEmpty()) return;
        var server = event.getServer();

        for (var it = ACTIVE.entrySet().iterator(); it.hasNext(); ) {
            var entry = it.next();
            ServerPlayer sp = server.getPlayerList().getPlayer(entry.getKey());
            ActiveSession s = entry.getValue();
            if (sp == null || !sp.isAlive() || !(sp.level() instanceof ServerLevel sl)) {
                it.remove();
                continue;
            }

            int elapsed = DURATION_TICKS - s.ticksRemaining;
            double angle = elapsed * 0.42;
            double nx = s.originPos.x + Math.cos(angle) * ORBIT_RADIUS;
            double nz = s.originPos.z + Math.sin(angle) * ORBIT_RADIUS;
            float tangentYaw = (float) Math.toDegrees(Math.atan2(-Math.cos(angle), Math.sin(angle)));

            sp.teleportTo(nx, s.originPos.y, nz);
            sp.setYRot(tangentYaw);
            sp.setYHeadRot(tangentYaw);
            sp.setSprinting(true);

            // Partículas densas cubriendo todo el modelo del jugador mientras corre
            sl.sendParticles(new DustParticleOptions(0xDC2626, 1.9F),
                    nx, s.originPos.y + 1.1, nz, 12, 0.55, 0.9, 0.55, 0.04);
            sl.sendParticles(ParticleTypes.CLOUD,
                    nx, s.originPos.y + 0.5, nz, 6, 0.45, 0.5, 0.45, 0.05);
            if (elapsed % 2 == 0) {
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK,
                        nx, s.originPos.y + 1.1, nz, 3, 0.8, 0.5, 0.8, 0.0);
            }

            // Cada 4 ticks: atacar a todos los mobs filtrados disponibles en el área
            if (elapsed % 4 == 0) {
                AABB area = new AABB(
                        s.originPos.x - RADIUS_XZ, s.originPos.y - RADIUS_Y, s.originPos.z - RADIUS_XZ,
                        s.originPos.x + RADIUS_XZ, s.originPos.y + RADIUS_Y, s.originPos.z + RADIUS_XZ);
                List<Mob> targets = sl.getEntitiesOfClass(Mob.class, area, m -> {
                    if (!m.isAlive()) return false;
                    Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType());
                    return key != null && s.selectedTypeIds.contains(key.toString());
                });

                if (targets.isEmpty()) {
                    // Garantizar una duración mínima de 8 segundos (160 ticks) para la cinemática
                    if (elapsed >= 160) {
                        it.remove();
                        finishStorm(sp, sl, s);
                        continue;
                    }
                } else {
                    executeStormStrike(sp, sl, s, targets);
                }
            }

            s.ticksRemaining--;
            if (s.ticksRemaining <= 0) {
                it.remove();
                finishStorm(sp, sl, s);
            }
        }
    }

    private static void executeStormStrike(ServerPlayer sp, ServerLevel sl, ActiveSession s, List<Mob> targets) {
        RpgStatsProfile profile = RpgStatsManager.getProfile(sp);
        double baseAtk = sp.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double rpgAtk = profile.getFinalAttack();
        double offhandAtk = getWeaponAttackBonus(sp.getOffhandItem());
        double totalAtk = Math.max(1.0, Math.max(baseAtk, rpgAtk) + offhandAtk);

        // Escalado: 300% al inicio -> 80% al final
        double progress = (double) (DURATION_TICKS - s.ticksRemaining) / (double) DURATION_TICKS;
        double scale = 3.0 - (2.2 * Math.clamp(progress, 0.0, 1.0));

        // Crítico: solo 40% del valor de Daño Crítico
        double critChance = profile.getFinalCritChance();
        double critDmg = profile.getFinalCritDamage();
        boolean isCrit = critChance > 0.0 && sp.getRandom().nextDouble() * 100.0 < critChance;
        double critMult = isCrit ? (1.0 + (critDmg * 0.40) / 100.0) : 1.0;

        float finalDamage = (float) (totalAtk * scale * critMult);

        ItemStack main = sp.getMainHandItem();
        ItemStack off = sp.getOffhandItem();
        var enchReg = sl.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var lootingHolder = enchReg.get(Enchantments.LOOTING).orElse(null);
        int mainLooting = (lootingHolder != null && !main.isEmpty()) ? main.getEnchantmentLevel(lootingHolder) : 0;
        int offLooting = (lootingHolder != null && !off.isEmpty()) ? off.getEnchantmentLevel(lootingHolder) : 0;

        // Suprimir Saqueo temporalmente durante el golpe
        if (lootingHolder != null) {
            if (mainLooting > 0) stripEnchantment(main, lootingHolder);
            if (offLooting > 0) stripEnchantment(off, lootingHolder);
        }

        try {
            sp.getPersistentData().putBoolean(TAG_ACTIVE_HIT, true);
            for (Mob target : targets) {
                if (!target.isAlive()) continue;
                target.getPersistentData().putBoolean(TAG_IGNORE_PASSIVE_DR, true);
                if (isCrit) {
                    RpgCombatHandler.markPendingCrit(sp.getUUID());
                }
                target.hurtServer(sl, sp.damageSources().playerAttack(sp), finalDamage);
                target.getPersistentData().remove(TAG_IGNORE_PASSIVE_DR);

                sl.sendParticles(ParticleTypes.SWEEP_ATTACK,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        1, 0.2, 0.2, 0.2, 0.0);

                // Desgaste x1.3 a la durabilidad por cada uso
                if (isSmallWeapon(main) && main.isDamageableItem()) {
                    s.mainDurabilityAcc += 1.3;
                    int dmg = (int) s.mainDurabilityAcc;
                    if (dmg > 0) {
                        s.mainDurabilityAcc -= dmg;
                        main.hurtAndBreak(dmg, sp, EquipmentSlot.MAINHAND);
                    }
                }
                if (isSmallWeapon(off) && off.isDamageableItem()) {
                    s.offDurabilityAcc += 1.3;
                    int dmg = (int) s.offDurabilityAcc;
                    if (dmg > 0) {
                        s.offDurabilityAcc -= dmg;
                        off.hurtAndBreak(dmg, sp, EquipmentSlot.OFFHAND);
                    }
                }
            }
        } finally {
            sp.getPersistentData().remove(TAG_ACTIVE_HIT);
            if (lootingHolder != null) {
                if (mainLooting > 0 && !main.isEmpty()) main.enchant(lootingHolder, mainLooting);
                if (offLooting > 0 && !off.isEmpty()) off.enchant(lootingHolder, offLooting);
            }
        }
    }

    private static void stripEnchantment(ItemStack stack, net.minecraft.core.Holder<Enchantment> ench) {
        ItemEnchantments current = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable mut = new ItemEnchantments.Mutable(current);
        mut.set(ench, 0);
        stack.set(DataComponents.ENCHANTMENTS, mut.toImmutable());
    }

    private static double getWeaponAttackBonus(ItemStack stack) {
        if (stack.isEmpty() || !isSmallWeapon(stack)) return 0.0;
        var mods = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (mods == null) return 0.0;
        double sum = 0.0;
        for (var entry : mods.modifiers()) {
            if (entry.attribute().equals(Attributes.ATTACK_DAMAGE) && entry.slot().test(EquipmentSlot.MAINHAND)) {
                sum += entry.modifier().amount();
            }
        }
        return Math.max(0.0, sum);
    }

    private static void finishStorm(ServerPlayer sp, ServerLevel sl, ActiveSession s) {
        restoreFrozenMobs(sl, s.frozenPrevNoAi);

        sp.setSprinting(false);
        sp.teleportTo(s.originPos.x, s.originPos.y, s.originPos.z);
        sp.setYRot(s.baseYaw);

        // Vaciar por completo barra de hambre y saturación
        var nData = NutritionSavedData.get(sl);
        var nProfile = nData.getOrCreate(sp.getUUID());
        nProfile.hunger = 0.0;
        nProfile.saturation = 0.0;
        nData.setDirty();
        sp.getFoodData().setFoodLevel(0);
        sp.getFoodData().setSaturation(0.0F);
        NutritionManager.syncTo(sp, nProfile);

        // Volver a forma humana y deshabilitar forma licántropa por 1 minuto
        sp.getPersistentData().putBoolean("wereworld_transformed", false);
        sp.getPersistentData().putLong(TAG_LOCKOUT_UNTIL, sl.getGameTime() + LOCKOUT_TICKS);
        LycanthropyManager.applyAttributes(sp);

        // Debuffs por 30 segundos: Debilidad, Fatiga Minera y Lentitud II
        sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, DEBUFF_TICKS, 0));
        sp.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, DEBUFF_TICKS, 0));
        sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, DEBUFF_TICKS, 1));

        sl.playSound(null, sp.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.7F);
        FangStormCinematicPayload.send(sp, false, 0, s.originPos.x, s.originPos.y, s.originPos.z, s.baseYaw);
        sp.sendSystemMessage(Component.translatable("message.wereworld.fang_storm_ended"), true);
    }

    private static void restoreFrozenMobs(ServerLevel sl, Map<UUID, Boolean> frozen) {
        for (var e : frozen.entrySet()) {
            Entity ent = sl.getEntity(e.getKey());
            if (ent instanceof Mob mob) {
                mob.setNoAi(e.getValue());
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer sp)) return;
        ActiveSession s = ACTIVE.get(sp.getUUID());
        if (s == null) return;
        for (ItemEntity drop : event.getDrops()) {
            drop.setPos(s.originPos.x, s.originPos.y + 0.3, s.originPos.z);
            drop.setDeltaMovement(Vec3.ZERO);
        }
    }

    @SubscribeEvent
    public static void onLivingXpDrop(LivingExperienceDropEvent event) {
        Player attacker = event.getAttackingPlayer();
        if (!(attacker instanceof ServerPlayer sp)) return;
        ActiveSession s = ACTIVE.get(sp.getUUID());
        if (s != null && event.getDroppedExperience() > 0 && sp.level() instanceof ServerLevel sl) {
            net.minecraft.world.entity.ExperienceOrb.award(sl, s.originPos, event.getDroppedExperience());
            event.setDroppedExperience(0);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && ACTIVE.containsKey(sp.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && sp.level() instanceof ServerLevel sl) {
            cancelPending(sp);
            ActiveSession s = ACTIVE.remove(sp.getUUID());
            if (s != null) {
                finishStorm(sp, sl, s);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PENDING.clear();
        ACTIVE.clear();
    }
}
