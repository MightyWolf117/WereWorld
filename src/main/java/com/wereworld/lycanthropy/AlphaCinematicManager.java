package com.wereworld.lycanthropy;

import com.wereworld.WereWorld;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.network.AlphaCinematicPayload;
import com.wereworld.network.SyncDancePayload;
import com.wereworld.registry.ModEntities;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cinemática especial de primera evolución a Licántropo Alfa:
 * - Guarda la hora del mundo, cambia a noche, vuelve invulnerable al jugador y aleja la cámara 20m.
 * - 0..160 ticks (8s): Forma básica de licántropo, rayos, partículas prominentes, 5 licántropos sin IA bailando (/dance) y rayos de luz.
 * - 160..215 ticks: Cambia a hitbox y modelo Alfa, los 5 licántropos corren hacia 50 bloques de distancia y desaparecen, restaura la hora.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class AlphaCinematicManager {

    private static final int PHASE1_TICKS = 160; // 8 segundos
    private static final int TOTAL_TICKS = 215;

    private static class ActiveCinematic {
        final UUID playerId;
        final ServerLevel level;
        final long savedDayTime;
        final Vec3 origin;
        final List<WerewolfEntity> minions = new ArrayList<>();
        int tick = 0;

        ActiveCinematic(UUID playerId, ServerLevel level, long savedDayTime, Vec3 origin) {
            this.playerId = playerId;
            this.level = level;
            this.savedDayTime = savedDayTime;
            this.origin = origin;
        }
    }

    private static final Map<UUID, ActiveCinematic> ACTIVE = new ConcurrentHashMap<>();

    public static boolean isInCinematic(UUID playerId) {
        return ACTIVE.containsKey(playerId);
    }

    public static void startCinematic(ServerPlayer sp) {
        if (!(sp.level() instanceof ServerLevel sl)) return;
        if (ACTIVE.containsKey(sp.getUUID())) return;

        var pd = sp.getPersistentData();
        pd.putBoolean("wereworld_alpha_cinematic_seen", true);
        pd.putBoolean("wereworld_transformed", true);
        pd.putBoolean("wereworld_is_alpha", false); // Inicia en forma licántropa básica
        LycanthropyManager.applyAttributes(sp);

        long savedTime = sl.getOverworldClockTime();
        var cmdSrc = sl.getServer().createCommandSourceStack().withSuppressedOutput().withLevel(sl);
        sl.getServer().getCommands().performPrefixedCommand(cmdSrc, "time set night");

        ActiveCinematic cin = new ActiveCinematic(sp.getUUID(), sl, savedTime, sp.position());

        // Spawnear 5 licántropos sin IA en círculo de radio 5 bloques haciendo /dance
        for (int i = 0; i < 5; i++) {
            double angle = (Math.PI * 2.0 * i) / 5.0;
            double sx = sp.getX() + Math.cos(angle) * 5.0;
            double sz = sp.getZ() + Math.sin(angle) * 5.0;
            WerewolfEntity ww = ModEntities.WEREWOLF.get().create(sl, EntitySpawnReason.EVENT);
            if (ww != null) {
                ww.setPos(sx, sp.getY(), sz);
                ww.setNoAi(true);
                ww.triggerDance(PHASE1_TICKS);
                ww.getPersistentData().putBoolean("wereworld_cinematic_minion", true);
                ww.setYRot((float) Math.toDegrees(Math.atan2(sp.getZ() - sz, sp.getX() - sx)) - 90.0F);
                ww.setYHeadRot(ww.getYRot());
                sl.addFreshEntity(ww);
                cin.minions.add(ww);
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(ww,
                        new SyncDancePayload(ww.getId(), PHASE1_TICKS));
            }
        }

        ACTIVE.put(sp.getUUID(), cin);
        AlphaCinematicPayload.send(sp, true, TOTAL_TICKS);
        sp.sendSystemMessage(Component.translatable("message.wereworld.alpha_cinematic_start"));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE.isEmpty()) return;
        Iterator<Map.Entry<UUID, ActiveCinematic>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            ActiveCinematic cin = entry.getValue();
            ServerPlayer sp = cin.level.getServer().getPlayerList().getPlayer(cin.playerId);
            if (sp == null || !sp.isAlive()) {
                cleanupCinematic(cin, null);
                it.remove();
                continue;
            }

            cin.tick++;
            ServerLevel sl = cin.level;

            // Fijar posición del jugador durante la cinemática
            if (cin.tick <= PHASE1_TICKS + 10) {
                sp.setDeltaMovement(Vec3.ZERO);
                sp.teleportTo(cin.origin.x, cin.origin.y, cin.origin.z);
            }

            if (cin.tick <= PHASE1_TICKS) {
                // Reenviar SyncDancePayload en los primeros ticks una vez que el cliente ya recibió el spawn de los 5 licántropos
                if (cin.tick == 2 || cin.tick == 5 || cin.tick == 10) {
                    for (WerewolfEntity ww : cin.minions) {
                        if (ww.isAlive()) {
                            var pkt = new SyncDancePayload(ww.getId(), PHASE1_TICKS - cin.tick);
                            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, pkt);
                            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(ww, pkt);
                        }
                    }
                }
                // Rayos visuales sobre el jugador periódicamente
                if (cin.tick == 1 || cin.tick % 25 == 0) {
                    spawnVisualLightning(sl, sp.getX(), sp.getY(), sp.getZ());
                }
                // Partículas prominentes cubriendo todo el modelo del licántropo (3.5m)
                if (cin.tick % 2 == 0) {
                    sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.8, sp.getZ(), 18, 1.1, 1.7, 1.1, 0.08);
                    sl.sendParticles(ParticleTypes.WITCH, sp.getX(), sp.getY() + 1.8, sp.getZ(), 16, 1.0, 1.6, 1.0, 0.05);
                    sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sp.getX(), sp.getY() + 1.4, sp.getZ(), 14, 0.9, 1.4, 0.9, 0.04);
                    sl.sendParticles(ParticleTypes.LARGE_SMOKE, sp.getX(), sp.getY() + 1.5, sp.getZ(), 8, 0.9, 1.3, 0.9, 0.02);
                }
            }

            // Transición a Alfa al terminar los 8 segundos (tick 160)
            if (cin.tick == PHASE1_TICKS) {
                sp.getPersistentData().putBoolean("wereworld_is_alpha", true);
                LycanthropyManager.applyAttributes(sp);
                sp.setHealth(sp.getMaxHealth());

                spawnVisualLightning(sl, sp.getX(), sp.getY(), sp.getZ());
                sl.sendParticles(ParticleTypes.SONIC_BOOM, sp.getX(), sp.getY() + 2.2, sp.getZ(), 3, 0.3, 0.5, 0.3, 0.0);
                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, sp.getX(), sp.getY() + 2.2, sp.getZ(), 2, 0.4, 0.4, 0.4, 0.0);
                sl.playSound(null, sp.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.2F, 0.85F);
                sp.sendSystemMessage(Component.translatable("message.wereworld.evolved_to_alpha"));

                for (WerewolfEntity ww : cin.minions) {
                    if (ww.isAlive()) {
                        ww.stopDancing();
                        var stopPkt = new SyncDancePayload(ww.getId(), 0);
                        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp, stopPkt);
                        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(ww, stopPkt);
                        ww.setAggressive(true);
                        ww.setSprinting(true);
                    }
                }
            }

            // Fase de huida rápida de los 5 licántropos hasta ~50 bloques lejos del jugador
            if (cin.tick > PHASE1_TICKS && cin.tick < TOTAL_TICKS) {
                for (WerewolfEntity ww : cin.minions) {
                    if (!ww.isAlive()) continue;
                    Vec3 away = ww.position().subtract(sp.position());
                    Vec3 dir = away.horizontalDistanceSqr() > 0.01
                            ? new Vec3(away.x, 0, away.z).normalize()
                            : new Vec3(1, 0, 0);
                    double dist = away.horizontalDistance();
                    if (dist < 50.0) {
                        Vec3 nextPos = ww.position().add(dir.scale(0.95));
                        ww.setYRot((float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0F);
                        ww.setYHeadRot(ww.getYRot());
                        ww.setSprinting(true);
                        ww.setPos(nextPos.x, nextPos.y, nextPos.z);
                        ww.walkAnimation.update(1.0F, 1.0F, 1.0F);
                    }
                }
            }

            if (cin.tick >= TOTAL_TICKS) {
                cleanupCinematic(cin, sp);
                it.remove();
            }
        }
    }

    private static void spawnVisualLightning(ServerLevel sl, double x, double y, double z) {
        var boltType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("lightning_bolt"));
        var ent = boltType.create(sl, EntitySpawnReason.EVENT);
        if (ent instanceof LightningBolt bolt) {
            bolt.setPos(x, y, z);
            bolt.setVisualOnly(true);
            sl.addFreshEntity(bolt);
        }
    }

    private static void cleanupCinematic(ActiveCinematic cin, ServerPlayer sp) {
        for (WerewolfEntity ww : cin.minions) {
            if (ww.isAlive()) {
                cin.level.sendParticles(ParticleTypes.POOF, ww.getX(), ww.getY() + 1.5, ww.getZ(), 14, 0.5, 0.8, 0.5, 0.04);
                ww.discard();
            }
        }
        var cmdSrc = cin.level.getServer().createCommandSourceStack().withSuppressedOutput().withLevel(cin.level);
        cin.level.getServer().getCommands().performPrefixedCommand(cmdSrc, "time set " + Math.max(0L, cin.savedDayTime));
        if (sp != null) {
            AlphaCinematicPayload.send(sp, false, 0);
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp && ACTIVE.containsKey(sp.getUUID())) {
            event.setCanceled(true);
        } else if (event.getEntity() instanceof WerewolfEntity ww
                && ww.getPersistentData().getBooleanOr("wereworld_cinematic_minion", false)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            ActiveCinematic cin = ACTIVE.remove(sp.getUUID());
            if (cin != null) {
                cleanupCinematic(cin, sp);
            }
        }
    }
}
