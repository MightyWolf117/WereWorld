package com.wereworld.dungeon;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.rpg.RpgStatsManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * El Foso de los Caídos (Pit of the Fallen):
 * Dungeon persistente e indestructible de escalado dinámico (30% / 45% / 70%)
 * con ruleta de 10 pasivas influenciada por Suerte, ceguera en la entrada,
 * drops x3, temporizador elegido sin salida anticipada y penalización de muerte (-80% XP, durabilidad a 1).
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class PitOfTheFallenManager {

    private static final List<String> HOSTILE_POOL = List.of(
            "zombie", "skeleton", "creeper", "spider", "cave_spider", "enderman",
            "witch", "pillager", "vindicator", "evoker", "ravager", "blaze",
            "wither_skeleton", "piglin_brute", "hoglin", "breeze", "bogged"
    );

    private static final List<PitInstance> PITS = new ArrayList<>();

    public static class PitInstance {
        public final BlockPos center;
        public final AABB arenaBox;
        public final AABB entranceBox;
        public int activePassive = 0; // 1..10
        public boolean rouletteSpun = false;
        public int timerTicks = 0;
        public boolean runActive = false;
        public final Map<UUID, List<UUID>> summonedWolves = new HashMap<>();

        public PitInstance(BlockPos center) {
            this.center = center;
            this.arenaBox = AABB.encapsulatingFullBlocks(center.offset(-17, 0, -17), center.offset(17, 10, 17));
            this.entranceBox = AABB.encapsulatingFullBlocks(center.offset(-22, -2, -22), center.offset(22, 12, 22));
        }
    }

    public static BlockPos generatePit(ServerLevel level, BlockPos center) {
        for (int x = -18; x <= 18; x++) {
            for (int z = -18; z <= 18; z++) {
                boolean border = Math.abs(x) == 18 || Math.abs(z) == 18;
                for (int y = -1; y <= 11; y++) {
                    BlockPos p = center.offset(x, y, z);
                    if (y == -1) {
                        level.setBlock(p, ((x + z) % 4 == 0) ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()
                                : Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
                    } else if (y == 11) {
                        level.setBlock(p, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
                    } else if (border) {
                        boolean isDoor = Math.abs(x) <= 2 && z == -18 && y >= 0 && y <= 3;
                        level.setBlock(p, isDoor ? Blocks.AIR.defaultBlockState()
                                : (y == 5 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : Blocks.DEEPSLATE_BRICKS.defaultBlockState()), 2);
                    } else {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        level.setBlock(center.offset(0, 8, 0), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        level.setBlock(center.offset(0, 0, -17), Blocks.LODESTONE.defaultBlockState(), 2); // Altar de entrada
        level.setBlock(center.offset(-1, 1, -17), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        level.setBlock(center.offset(1, 1, -17), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        DungeonProtectionManager.registerRegion(level, "pit_of_fallen_" + center.asLong(),
                center.offset(-19, -2, -19), center.offset(19, 12, 19));

        PITS.add(new PitInstance(center));
        return center;
    }

    @SubscribeEvent
    public static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
        PITS.clear();
        ServerLevel overworld = event.getServer().overworld();
        for (var reg : DungeonProtectionSavedData.get(overworld).getRegions()) {
            if (reg.id().startsWith("pit_of_fallen_")) {
                int cx = (reg.minX() + reg.maxX()) / 2;
                int cy = reg.minY() + 2;
                int cz = (reg.minZ() + reg.maxZ()) / 2;
                PITS.add(new PitInstance(new BlockPos(cx, cy, cz)));
            }
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(net.neoforged.neoforge.event.level.ChunkEvent.Load event) {
        if (!event.isNewChunk() || !(event.getLevel() instanceof ServerLevel sl)) return;
        if (sl.dimension() != Level.OVERWORLD) return;

        var cpos = event.getChunk().getPos();
        if (Math.abs(cpos.x()) < 10 && Math.abs(cpos.z()) < 10) return;
        if (sl.getRandom().nextInt(380) != 0) return;

        int bx = cpos.getMinBlockX() + 8;
        int bz = cpos.getMinBlockZ() + 8;
        int by = sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        if (by < 63) return;

        BlockPos center = new BlockPos(bx, by, bz);
        for (var reg : DungeonProtectionSavedData.get(sl).getRegions()) {
            if (reg.id().startsWith("pit_of_fallen_")) {
                double dx = ((reg.minX() + reg.maxX()) * 0.5) - center.getX();
                double dz = ((reg.minZ() + reg.maxZ()) * 0.5) - center.getZ();
                if (dx * dx + dz * dz < 500.0 * 500.0) {
                    return;
                }
            }
        }
        generatePit(sl, center);
    }

    public static boolean startRun(ServerPlayer player, int durationMinutes) {
        if (!(player.level() instanceof ServerLevel sl)) return false;
        PitInstance pit = findNearestPit(player.blockPosition(), 64.0);
        if (pit == null) {
            pit = new PitInstance(generatePit(sl, player.blockPosition()));
        }
        if (pit.activePassive == 0) {
            spinRoulette(sl, pit, player);
        }
        pit.timerTicks = Math.clamp(durationMinutes, 1, 30) * 1200;
        pit.runActive = true;
        player.teleportTo(pit.center.getX() + 0.5, pit.center.getY() + 0.5, pit.center.getZ() + 0.5);
        player.getPersistentData().putBoolean("wereworld_in_pit", true);
        player.getPersistentData().putInt("wereworld_pit_passive", pit.activePassive);

        if (pit.activePassive == 4 && !LycanthropyManager.isTransformed(player)) {
            player.getPersistentData().putBoolean("wereworld_lycanthrope", true);
            player.getPersistentData().putBoolean("wereworld_transformed", true);
            LycanthropyManager.applyAttributes(player);
        }
        player.sendSystemMessage(Component.translatable("message.wereworld.pit_started", durationMinutes, pit.activePassive));
        PitQuestManager.startRunQuest(player, sl);
        return true;
    }

    private static boolean isExcludedFromRandomPitPool(MobEffect effect) {
        return effect == ModMobEffects.LYCANTHROPY_INFECTION.get()
                || effect == ModMobEffects.OKAMI_NO_KAMI.get()
                || effect == ModMobEffects.FORTRESS.get()
                || effect == ModMobEffects.LYCANTHROPIC_MAGIC.get()
                || effect == ModMobEffects.APEX_PREDATOR.get()
                || effect == ModMobEffects.ARCANE_OVERFLOW.get();
    }

    private static PitInstance findNearestPit(BlockPos pos, double maxDist) {
        PitInstance best = null;
        double bestSq = maxDist * maxDist;
        for (PitInstance p : PITS) {
            double d = p.center.distSqr(pos);
            if (d <= bestSq) {
                bestSq = d;
                best = p;
            }
        }
        return best;
    }

    private static void spinRoulette(ServerLevel sl, PitInstance pit, ServerPlayer triggerPlayer) {
        pit.rouletteSpun = true;
        // Ceguera y reducción de FOV (Lentitud) durante la animación de ruleta
        List<ServerPlayer> nearby = sl.getEntitiesOfClass(ServerPlayer.class,
                new AABB(triggerPlayer.blockPosition()).inflate(100.0));
        double totalLuck = 0.0;
        for (ServerPlayer sp : nearby) {
            totalLuck += sp.getAttributeValue(Attributes.LUCK);
            if (sp.distanceToSqr(pit.center.getX(), pit.center.getY(), pit.center.getZ()) <= 900.0) {
                sp.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false, true));
                sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2, false, false, true));
            }
        }
        // Pasivas favorables al jugador: 2, 3, 4, 7, 10; desfavorables/mob: 1, 5, 6, 8, 9
        int[] playerFavored = {2, 3, 4, 7, 10};
        int[] mobFavored = {1, 5, 6, 8, 9};
        double favorChance = Math.clamp(0.5 + (totalLuck * 0.015), 0.15, 0.90);
        boolean pickPlayer = sl.getRandom().nextDouble() < favorChance;
        int[] pool = pickPlayer ? playerFavored : mobFavored;
        pit.activePassive = pool[sl.getRandom().nextInt(pool.length)];

        sl.playSound(null, pit.center, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.AMBIENT, 1.2F, 0.8F);
        for (ServerPlayer sp : nearby) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.pit_roulette_result", pit.activePassive));
            sp.sendSystemMessage(Component.translatable("message.wereworld.pit_passive_" + pit.activePassive));
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ServerLevel overworld = event.getServer().overworld();
        if (overworld == null || PITS.isEmpty()) return;

        for (PitInstance pit : PITS) {
            if (!pit.runActive) {
                continue;
            }
            if (!overworld.isLoaded(pit.center)) continue;

            // Impedir salida anticipada mientras la incursión está activa y mostrar HUD MM:SS
            int secsLeft = Math.max(0, pit.timerTicks / 20);
            String timeStr = String.format("%02d:%02d", secsLeft / 60, secsLeft % 60);
            for (ServerPlayer sp : overworld.players()) {
                if (sp.getPersistentData().getBooleanOr("wereworld_in_pit", false)) {
                    if (overworld.getGameTime() % 20 == 0) {
                        sp.sendSystemMessage(Component.translatable("message.wereworld.pit_hud_timer", timeStr, pit.activePassive), true);
                    }
                    if (!pit.arenaBox.contains(sp.position())) {
                        sp.teleportTo(pit.center.getX() + 0.5, pit.center.getY() + 0.5, pit.center.getZ() + 0.5);
                        sp.sendSystemMessage(Component.translatable("message.wereworld.pit_no_escape"), true);
                    }
                    // Pasiva 4: Invocar 3 lobos cada 30s (máx 12)
                    if (pit.activePassive == 4 && overworld.getGameTime() % 600 == 0) {
                        List<UUID> wolves = pit.summonedWolves.computeIfAbsent(sp.getUUID(), k -> new ArrayList<>());
                        wolves.removeIf(id -> overworld.getEntity(id) == null);
                        for (int i = 0; i < 3 && wolves.size() < 12; i++) {
                            var wolfType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("wolf"));
                            Entity wolfEnt = wolfType.create(overworld, EntitySpawnReason.MOB_SUMMONED);
                            if (wolfEnt instanceof Wolf w) {
                                w.tame(sp);
                                w.snapTo(sp.getX() + (i - 1), sp.getY(), sp.getZ() + 1.0, 0.0F, 0.0F);
                                overworld.addFreshEntity(w);
                                wolves.add(w.getUUID());
                            }
                        }
                    }
                    // Pasiva 10: Efecto aleatorio cada 30s (excluye infección de licantropía y efectos estructurales/definitivos)
                    if (pit.activePassive == 10 && overworld.getGameTime() % 600 == 20) {
                        var effects = BuiltInRegistries.MOB_EFFECT.listElements()
                                .filter(holder -> !isExcludedFromRandomPitPool(holder.value()))
                                .toList();
                        if (!effects.isEmpty()) {
                            var eff = effects.get(overworld.getRandom().nextInt(effects.size()));
                            sp.addEffect(new MobEffectInstance(eff, 600, 0));
                        }
                    }
                }
            }

            // Spawn periódico de mobs escalados (excluyendo Dragón y Wither)
            if (overworld.getGameTime() % 100 == 0) {
                int currentMobs = overworld.getEntitiesOfClass(Mob.class, pit.arenaBox, m -> m instanceof Enemy && m.isAlive()).size();
                if (currentMobs < 8) {
                    spawnScaledPitMob(overworld, pit);
                }
            }

            pit.timerTicks--;
            if (pit.timerTicks <= 0) {
                endRun(overworld, pit);
            }
        }
    }

    private static void endRun(ServerLevel sl, PitInstance pit) {
        pit.runActive = false;
        pit.rouletteSpun = false;
        for (List<UUID> wolves : pit.summonedWolves.values()) {
            for (UUID id : wolves) {
                Entity e = sl.getEntity(id);
                if (e != null) e.discard();
            }
        }
        pit.summonedWolves.clear();
        for (ServerPlayer sp : sl.players()) {
            if (sp.getPersistentData().getBooleanOr("wereworld_in_pit", false)) {
                sp.getPersistentData().putBoolean("wereworld_in_pit", false);
                sp.getPersistentData().remove("wereworld_pit_passive");
                sp.getPersistentData().putBoolean("wereworld_ach_pit_cleared", true);
                sp.teleportTo(pit.center.getX() + 0.5, pit.center.getY() + 1.0, pit.center.getZ() - 19.5);
                sp.sendSystemMessage(Component.translatable("message.wereworld.pit_completed"));
            }
        }
        pit.activePassive = 0;
    }

    private static void spawnScaledPitMob(ServerLevel sl, PitInstance pit) {
        String id = HOSTILE_POOL.get(sl.getRandom().nextInt(HOSTILE_POOL.size()));
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(id));
        Entity e = type.create(sl, EntitySpawnReason.SPAWNER);
        if (!(e instanceof Mob mob)) return;

        double ox = (sl.getRandom().nextDouble() - 0.5) * 24.0;
        double oz = (sl.getRandom().nextDouble() - 0.5) * 24.0;
        mob.snapTo(pit.center.getX() + ox, pit.center.getY() + 0.5, pit.center.getZ() + oz, 0.0F, 0.0F);
        mob.getPersistentData().putBoolean("wereworld_pit_mob", true);
        mob.getPersistentData().putInt("wereworld_pit_passive", pit.activePassive);

        // Escalado dinámico: 30% Fácil, 45% Normal, 70% Difícil respecto a stats máximos + mejor equipo en inventario
        double pct = switch (sl.getDifficulty()) {
            case EASY -> 0.30;
            case NORMAL -> 0.45;
            case HARD -> 0.70;
            default -> 0.30;
        };
        double maxPlayerHp = 20.0;
        double maxPlayerAtk = 4.0;
        for (ServerPlayer sp : sl.getEntitiesOfClass(ServerPlayer.class, new AABB(pit.center).inflate(100.0))) {
            maxPlayerHp = Math.max(maxPlayerHp, sp.getMaxHealth());
            maxPlayerAtk = Math.max(maxPlayerAtk, sp.getAttributeValue(Attributes.ATTACK_DAMAGE));
            for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
                ItemStack st = sp.getInventory().getItem(i);
                if (!st.isEmpty() && st.getMaxDamage() > 0) {
                    maxPlayerAtk = Math.max(maxPlayerAtk, 8.0);
                }
            }
        }

        var hpAttr = mob.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.addPermanentModifier(new AttributeModifier(
                    Identifier.fromNamespaceAndPath(WereWorld.MODID, "pit_hp"),
                    maxPlayerHp * pct, AttributeModifier.Operation.ADD_VALUE));
            mob.setHealth(mob.getMaxHealth());
        }
        var atkAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) {
            atkAttr.addPermanentModifier(new AttributeModifier(
                    Identifier.fromNamespaceAndPath(WereWorld.MODID, "pit_atk"),
                    maxPlayerAtk * pct, AttributeModifier.Operation.ADD_VALUE));
        }

        // Pasiva 8: Efecto de licántropo aleatorio
        if (pit.activePassive == 8) {
            mob.addEffect(new MobEffectInstance(MobEffects.SPEED, 6000, 1));
            mob.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 6000, 0));
        }
        sl.addFreshEntity(mob);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        // Pasivas ofensivas/defensivas del jugador en el Foso
        if (event.getSource().getEntity() instanceof ServerPlayer sp
                && sp.getPersistentData().getBooleanOr("wereworld_in_pit", false)) {
            int passive = sp.getPersistentData().getIntOr("wereworld_pit_passive", 0);
            float dmg = event.getAmount();
            if (passive == 2) {
                int roll = sp.getRandom().nextInt(101);
                boolean isCrit = sp.getRandom().nextInt(100) < roll;
                ItemStack held = sp.getMainHandItem();
                if (isCrit) {
                    dmg *= 11.0F; // +1000% daño crítico
                    sp.getPersistentData().putBoolean("wereworld_pit_xp3", true);
                } else if (!held.isEmpty() && held.isDamageableItem()) {
                    int maxD = held.getMaxDamage();
                    int loss = Math.max(1, (int) (maxD * 0.33));
                    int next = Math.min(maxD - 1, held.getDamageValue() + loss);
                    held.setDamageValue(next);
                }
            } else if (passive == 3) {
                boolean isRanged = event.getSource().getDirectEntity() != sp;
                dmg = isRanged ? dmg * 10.0F : Math.min(1.0F, dmg);
            } else if (passive == 4) {
                dmg *= 0.20F; // -80% ataque
            }
            if (passive == 9 && event.getEntity().getPersistentData().getBooleanOr("wereworld_pit_mob", false)) {
                double critRes = Math.min(0.95, RpgStatsManager.getProfile(sp).getFinalCritDamage() * 2.0 / 100.0);
                dmg *= (float) (1.0 - critRes);
            }
            event.setAmount(dmg);
        }

        // Pasiva 1 & 6 cuando un mob del Foso golpea al jugador
        if (event.getEntity() instanceof ServerPlayer spVictim
                && event.getSource().getEntity() instanceof Mob attacker
                && attacker.getPersistentData().getBooleanOr("wereworld_pit_mob", false)) {
            int passive = attacker.getPersistentData().getIntOr("wereworld_pit_passive", 0);
            if (passive == 1 && spVictim.getHealth() < spVictim.getMaxHealth()) {
                spVictim.getPersistentData().putBoolean("wereworld_ignore_def_res_once", true);
            } else if (passive == 6) {
                var negEffects = List.of(MobEffects.POISON, MobEffects.WEAKNESS, MobEffects.SLOWNESS, MobEffects.WITHER);
                var chosen = negEffects.get(spVictim.getRandom().nextInt(negEffects.size()));
                MobEffectInstance existing = spVictim.getEffect(chosen);
                int prevDur = existing != null ? existing.getDuration() : 0;
                int newDur = Math.min(6000, prevDur + 300); // +15s hasta 5 min
                int amp = newDur > 2400 ? 3 : 0; // >2 min -> nivel máximo
                spVictim.addEffect(new MobEffectInstance(chosen, newDur, amp));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel sl)) return;

        // Pasiva 5: Resurrección de mobs (1 vez con 70% de vida)
        if (event.getEntity() instanceof Mob mob
                && mob.getPersistentData().getBooleanOr("wereworld_pit_mob", false)
                && mob.getPersistentData().getIntOr("wereworld_pit_passive", 0) == 5
                && !mob.getPersistentData().getBooleanOr("wereworld_pit_revived", false)) {
            event.setCanceled(true);
            mob.getPersistentData().putBoolean("wereworld_pit_revived", true);
            mob.setHealth(mob.getMaxHealth() * 0.70F);
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, mob.getX(), mob.getY() + 1.0, mob.getZ(), 20, 0.5, 0.5, 0.5, 0.1);
            return;
        }

        // Penalización de muerte en el Foso: -80% XP y durabilidad de equipo/herramientas a 1
        if (event.getEntity() instanceof ServerPlayer sp
                && sp.getPersistentData().getBooleanOr("wereworld_in_pit", false)) {
            sp.getPersistentData().putBoolean("wereworld_in_pit", false);
            sp.totalExperience = (int) (sp.totalExperience * 0.20);
            sp.experienceLevel = (int) (sp.experienceLevel * 0.20);
            for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
                ItemStack st = sp.getInventory().getItem(i);
                if (!st.isEmpty() && st.isDamageableItem() && st.getMaxDamage() > 1) {
                    st.setDamageValue(st.getMaxDamage() - 1);
                }
            }
            sp.sendSystemMessage(Component.translatable("message.wereworld.pit_death_penalty"));
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel sl)) return;
        if (event.getEntity().getPersistentData().getBooleanOr("wereworld_pit_mob", false)) {
            // Drops x3 en el Foso
            List<ItemEntity> orig = new ArrayList<>(event.getDrops());
            for (ItemEntity drop : orig) {
                for (int i = 0; i < 2; i++) {
                    ItemEntity copy = new ItemEntity(sl, drop.getX(), drop.getY(), drop.getZ(), drop.getItem().copy());
                    copy.setDefaultPickUpDelay();
                    event.getDrops().add(copy);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickAltar(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || !(event.getEntity() instanceof ServerPlayer sp)) return;
        if (sl.getBlockState(event.getPos()).is(Blocks.LODESTONE)) {
            PitInstance pit = findNearestPit(event.getPos(), 24.0);
            if (pit != null && !pit.runActive) {
                if (!pit.rouletteSpun) {
                    spinRoulette(sl, pit, sp);
                }
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp,
                        new com.wereworld.network.OpenPitTimerPayload(pit.activePassive));
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onTeleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp
                && sp.getPersistentData().getBooleanOr("wereworld_in_pit", false)) {
            PitInstance pit = findNearestPit(sp.blockPosition(), 64.0);
            if (pit != null && pit.runActive && !pit.arenaBox.contains(event.getTarget())) {
                event.setCanceled(true);
                sp.sendSystemMessage(Component.translatable("message.wereworld.pit_no_escape"), true);
            }
        }
    }

    @SubscribeEvent
    public static void onXpDrop(net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent event) {
        if (event.getAttackingPlayer() instanceof ServerPlayer sp
                && sp.getPersistentData().getBooleanOr("wereworld_pit_xp3", false)) {
            sp.getPersistentData().remove("wereworld_pit_xp3");
            event.setDroppedExperience(event.getDroppedExperience() * 3);
        }
    }

    public static void applyPassive7Sacrifice(ServerPlayer sp, com.wereworld.rpg.RpgStatsProfile p) {
        var pd = sp.getPersistentData();
        if (!pd.getBooleanOr("wereworld_in_pit", false) || pd.getIntOr("wereworld_pit_passive", 0) != 7) {
            return;
        }
        String sac = pd.getStringOr("wereworld_pit_sacrifice_stat", "");
        if (sac.isEmpty()) return;

        // Las planas solo aumentan planas; las porcentuales solo aumentan porcentuales
        switch (sac) {
            case "attack" -> {
                double gain = Math.max(0.0, p.gearFlatAttack - 1.0);
                p.gearFlatAttack = 1.0 - p.baseAttack - p.flatAttack - p.skillFlatAttack;
                p.gearFlatDefense += gain;
                p.gearFlatMaxHealth += gain;
            }
            case "defense" -> {
                double gain = Math.max(0.0, p.gearFlatDefense - 1.0);
                p.gearFlatDefense = 1.0 - p.baseDefense - p.flatDefense - p.skillFlatDefense;
                p.gearFlatAttack += gain;
                p.gearFlatMaxHealth += gain;
            }
            case "max_health" -> {
                double gain = Math.max(0.0, p.gearFlatMaxHealth - 1.0);
                p.gearFlatMaxHealth = 1.0 - p.baseMaxHealth - p.flatMaxHealth - p.skillFlatMaxHealth;
                p.gearFlatAttack += gain;
                p.gearFlatDefense += gain;
            }
            case "piercing" -> {
                double gain = Math.max(0.0, p.getFinalPiercing() - 0.1);
                p.gearPctPiercing -= gain;
                p.gearPctCritChance += gain;
                p.gearPctCritDamage += gain;
            }
            case "crit_chance" -> {
                double gain = Math.max(0.0, p.getFinalCritChance() - 0.1);
                p.gearPctCritChance -= gain;
                p.gearPctPiercing += gain;
                p.gearPctCritDamage += gain;
            }
            case "crit_damage" -> {
                double gain = Math.max(0.0, p.getFinalCritDamage() - 0.1);
                p.gearPctCritDamage -= gain;
                p.gearPctPiercing += gain;
                p.gearPctCritChance += gain;
            }
            default -> {}
        }
    }
}
