package com.wereworld.command;

import com.wereworld.WereWorld;
import com.wereworld.entity.CerberusBossEntity;
import com.wereworld.entity.NyxarBossEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.faction.FactionManager;
import com.wereworld.faction.FactionType;
import com.wereworld.network.AlphaCinematicPayload;
import com.wereworld.network.BossRoarEffectPayload;
import com.wereworld.network.FangStormCinematicPayload;
import com.wereworld.network.SyncDancePayload;
import com.wereworld.registry.ModEntities;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reproductor visual aislado de cinemáticas y animaciones especiales para /wereworld animations.
 * No activa portales reales, ni altera atributos, tiempo, corrupción, daño ni habilidades.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public final class VisualAnimationManager {

    public static final String TAG_VISUAL_PREVIEW = "wereworld_visual_preview";

    private static final Map<String, String> ANIMATIONS = new LinkedHashMap<>();
    static {
        ANIMATIONS.put("alpha_transformation", "animation.wereworld.desc.alpha_transformation");
        ANIMATIONS.put("lunar_portal_ritual", "animation.wereworld.desc.lunar_portal_ritual");
        ANIMATIONS.put("faction_portal", "animation.wereworld.desc.faction_portal");
        ANIMATIONS.put("fang_storm", "animation.wereworld.desc.fang_storm");
        ANIMATIONS.put("nyxar_roar", "animation.wereworld.desc.nyxar_roar");
        ANIMATIONS.put("cerberus_roar", "animation.wereworld.desc.cerberus_roar");
        ANIMATIONS.put("mace_slam", "animation.wereworld.desc.mace_slam");
        ANIMATIONS.put("arcane_beast", "animation.wereworld.desc.arcane_beast");
        ANIMATIONS.put("werewolf_dance", "animation.wereworld.desc.werewolf_dance");
    }

    private static final Map<UUID, ActivePreview> ACTIVE = new ConcurrentHashMap<>();

    private VisualAnimationManager() {}

    public static List<String> getAnimationIds() {
        return List.copyOf(ANIMATIONS.keySet());
    }

    public static boolean isValidAnimation(String id) {
        return id != null && ANIMATIONS.containsKey(id.toLowerCase(Locale.ROOT));
    }

    public static void sendList(ServerPlayer sp) {
        sp.sendSystemMessage(Component.translatable("message.wereworld.animations_list_header"));
        for (var entry : ANIMATIONS.entrySet()) {
            String id = entry.getKey();
            Component line = Component.literal(" • ")
                    .append(Component.literal(id).withStyle(s -> s
                            .withColor(ChatFormatting.AQUA)
                            .withClickEvent(new ClickEvent.SuggestCommand("/wereworld animations " + id))
                            .withHoverEvent(new HoverEvent.ShowText(Component.translatable("message.wereworld.animations_click_hint", id)))))
                    .append(Component.literal(" §7- ").append(Component.translatable(entry.getValue())));
            sp.sendSystemMessage(line);
        }
    }

    public static boolean stop(ServerPlayer sp, boolean notify) {
        ActivePreview prev = ACTIVE.remove(sp.getUUID());
        if (prev == null) {
            if (notify) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.animations_none_active"));
            }
            return false;
        }
        cleanupPreview(prev, sp);
        if (notify) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.animations_stopped"));
        }
        return true;
    }

    public static boolean play(ServerPlayer sp, String rawId) {
        if (!(sp.level() instanceof ServerLevel sl)) return false;
        String id = rawId.toLowerCase(Locale.ROOT);
        if (!ANIMATIONS.containsKey(id)) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.animations_unknown", rawId));
            return false;
        }

        // Reemplazar cualquier vista previa activa del jugador antes de iniciar otra
        ActivePreview existing = ACTIVE.remove(sp.getUUID());
        if (existing != null) {
            cleanupPreview(existing, sp);
        }

        Vec3 look = sp.getLookAngle();
        Vec3 horiz = new Vec3(look.x, 0.0, look.z);
        Vec3 forward = horiz.lengthSqr() > 0.001 ? horiz.normalize() : new Vec3(0.0, 0.0, 1.0);
        Vec3 origin = sp.position();
        Vec3 anchor = origin.add(forward.scale(6.5));

        int duration = switch (id) {
            case "alpha_transformation" -> 215;
            case "lunar_portal_ritual", "fang_storm", "werewolf_dance" -> 160;
            case "faction_portal" -> 120;
            case "nyxar_roar", "cerberus_roar", "arcane_beast" -> 80;
            case "mace_slam" -> 35;
            default -> 80;
        };

        ActivePreview preview = new ActivePreview(sp.getUUID(), sl, id, origin, sp.getYRot(), anchor, forward, duration);
        initAnimation(sp, sl, preview);
        ACTIVE.put(sp.getUUID(), preview);
        sp.sendSystemMessage(Component.translatable("message.wereworld.animations_started", id));
        return true;
    }

    private static void initAnimation(ServerPlayer sp, ServerLevel sl, ActivePreview p) {
        switch (p.id) {
            case "alpha_transformation" -> {
                spawnDancingCircle(sl, p, p.origin, 5.0, 160);
                AlphaCinematicPayload.send(sp, true, p.duration);
            }
            case "lunar_portal_ritual" -> {
                spawnDancingCircle(sl, p, p.anchor, 4.5, 160);
                sl.playSound(null, BlockPos.containing(p.anchor),
                        SoundEvents.WITHER_SPAWN, SoundSource.BLOCKS, 1.4F, 0.8F);
            }
            case "faction_portal" -> {
                FactionType f = FactionManager.getFaction(sp);
                EntityType<? extends Mob> escortType = switch (f) {
                    case HUNTERS -> ModEntities.HUNTER.get();
                    case WILD_WEREWOLVES -> ModEntities.WEREWOLF.get();
                    default -> ModEntities.TRUE_WEREWOLF.get();
                };
                Vec3 right = new Vec3(-p.forward.z, 0.0, p.forward.x);
                for (int i = 0; i < 6; i++) {
                    int row = i / 2;
                    int side = (i % 2 == 0) ? -1 : 1;
                    Vec3 pos = p.anchor
                            .subtract(p.forward.scale(2.0 + row * 2.2))
                            .add(right.scale(side * 2.8));
                    Vec3 toCenter = p.anchor.subtract(pos);
                    float yaw = (float) Math.toDegrees(Math.atan2(toCenter.z, toCenter.x)) - 90.0F;
                    Mob mob = spawnPreviewMob(sl, escortType, pos, yaw);
                    if (mob != null) {
                        p.entities.add(mob.getUUID());
                    }
                }
                sl.playSound(null, BlockPos.containing(p.anchor),
                        SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.1F, 0.9F);
            }
            case "fang_storm" -> {
                sl.playSound(null, sp.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.3F, 0.75F);
                FangStormCinematicPayload.send(sp, true, p.duration,
                        p.origin.x, p.origin.y, p.origin.z, p.baseYaw);
            }
            case "nyxar_roar" -> {
                float faceYaw = (float) Math.toDegrees(Math.atan2(p.origin.z - p.anchor.z, p.origin.x - p.anchor.x)) - 90.0F;
                NyxarBossEntity nyxar = spawnPreviewMob(sl, ModEntities.NYXAR_BOSS.get(), p.anchor, faceYaw);
                if (nyxar != null) {
                    p.entities.add(nyxar.getUUID());
                    nyxar.triggerAnim("action", "roar");
                }
                sl.playSound(null, sp.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.6F, 0.72F);
                sl.playSound(null, sp.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.4F, 0.85F);
                sl.sendParticles(ParticleTypes.SONIC_BOOM, p.anchor.x, p.anchor.y + 3.0, p.anchor.z, 3, 0.4, 0.5, 0.4, 0.0);
                BossRoarEffectPayload.send(sp, 50, 5, "[Vista Previa] Rugido de Nyxar", 0xA855F7);
            }
            case "cerberus_roar" -> {
                Vec3 spot = p.origin.add(p.forward.scale(7.5));
                float faceYaw = (float) Math.toDegrees(Math.atan2(p.origin.z - spot.z, p.origin.x - spot.x)) - 90.0F;
                CerberusBossEntity cerb = spawnPreviewMob(sl, ModEntities.CERBERUS_BOSS.get(), spot, faceYaw);
                if (cerb != null) {
                    p.entities.add(cerb.getUUID());
                    cerb.triggerAnim("action", "roar");
                }
                emitCerberusFlameCones(sl, spot.add(0, 2.4, 0), p.origin.subtract(spot).normalize());
                sl.playSound(null, sp.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.5F, 0.78F);
                sl.playSound(null, sp.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.4F, 0.55F);
                BossRoarEffectPayload.send(sp, 40, 4, "[Vista Previa] Rugido Triple de Cerbero", 0xF97316);
            }
            case "mace_slam" -> {
                sl.sendParticles(ParticleTypes.GUST, p.origin.x, p.origin.y + 0.5, p.origin.z, 10, 0.4, 0.6, 0.4, 0.05);
                sl.playSound(null, sp.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.9F);
            }
            case "arcane_beast" -> {
                sl.playSound(null, sp.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.PLAYERS, 1.4F, 0.7F);
                sl.playSound(null, sp.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.0F, 1.15F);
                sl.sendParticles(ParticleTypes.SONIC_BOOM, p.origin.x, p.origin.y + 1.5, p.origin.z, 2, 0.3, 0.3, 0.3, 0.0);
                BossRoarEffectPayload.send(sp, 30, 4, "[Vista Previa] Bestia Arcana", 0xDC2626);
            }
            case "werewolf_dance" -> {
                spawnDancingCircle(sl, p, p.origin, 5.0, 160);
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(sp, new SyncDancePayload(sp.getId(), 160));
            }
            default -> {
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE.isEmpty()) return;
        Iterator<Map.Entry<UUID, ActivePreview>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            ActivePreview p = entry.getValue();
            ServerPlayer sp = p.level.getServer().getPlayerList().getPlayer(p.playerId);
            if (sp == null || !sp.isAlive() || sp.level() != p.level) {
                cleanupPreview(p, sp);
                it.remove();
                continue;
            }

            p.tick++;
            tickAnimation(sp, p.level, p);

            if (p.tick >= p.duration) {
                cleanupPreview(p, sp);
                it.remove();
            }
        }
    }

    private static void tickAnimation(ServerPlayer sp, ServerLevel sl, ActivePreview p) {
        switch (p.id) {
            case "alpha_transformation" -> {
                if (p.tick <= 160) {
                    if (p.tick == 2 || p.tick == 5 || p.tick == 10) {
                        resendDancePayloads(sp, sl, p, 160 - p.tick);
                    }
                    if (p.tick == 1 || p.tick % 25 == 0) {
                        spawnVisualLightning(sl, sp.getX(), sp.getY(), sp.getZ());
                    }
                    if (p.tick % 2 == 0) {
                        sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.8, sp.getZ(), 18, 1.1, 1.7, 1.1, 0.08);
                        sl.sendParticles(ParticleTypes.WITCH, sp.getX(), sp.getY() + 1.8, sp.getZ(), 16, 1.0, 1.6, 1.0, 0.05);
                        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sp.getX(), sp.getY() + 1.4, sp.getZ(), 14, 0.9, 1.4, 0.9, 0.04);
                        sl.sendParticles(ParticleTypes.LARGE_SMOKE, sp.getX(), sp.getY() + 1.5, sp.getZ(), 8, 0.9, 1.3, 0.9, 0.02);
                    }
                    if (p.tick == 160) {
                        spawnVisualLightning(sl, sp.getX(), sp.getY(), sp.getZ());
                        sl.sendParticles(ParticleTypes.SONIC_BOOM, sp.getX(), sp.getY() + 2.2, sp.getZ(), 3, 0.3, 0.5, 0.3, 0.0);
                        sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, sp.getX(), sp.getY() + 2.2, sp.getZ(), 2, 0.4, 0.4, 0.4, 0.0);
                        sl.playSound(null, sp.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.2F, 0.85F);
                        for (UUID uid : p.entities) {
                            if (sl.getEntity(uid) instanceof WerewolfEntity ww && ww.isAlive()) {
                                ww.stopDancing();
                                var stopPkt = new SyncDancePayload(ww.getId(), 0);
                                PacketDistributor.sendToPlayer(sp, stopPkt);
                                PacketDistributor.sendToPlayersTrackingEntity(ww, stopPkt);
                                ww.setAggressive(true);
                                ww.setSprinting(true);
                            }
                        }
                    }
                } else {
                    for (UUID uid : p.entities) {
                        if (sl.getEntity(uid) instanceof WerewolfEntity ww && ww.isAlive()) {
                            Vec3 away = ww.position().subtract(sp.position());
                            Vec3 dir = away.horizontalDistanceSqr() > 0.01
                                    ? new Vec3(away.x, 0, away.z).normalize()
                                    : new Vec3(1, 0, 0);
                            if (away.horizontalDistance() < 50.0) {
                                Vec3 nextPos = ww.position().add(dir.scale(0.95));
                                ww.setYRot((float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0F);
                                ww.setYHeadRot(ww.getYRot());
                                ww.setSprinting(true);
                                ww.setPos(nextPos.x, nextPos.y, nextPos.z);
                                ww.walkAnimation.update(1.0F, 1.0F, 1.0F);
                            }
                        }
                    }
                }
            }
            case "lunar_portal_ritual" -> {
                if (p.tick == 2 || p.tick == 5 || p.tick == 10) {
                    resendDancePayloads(sp, sl, p, 160 - p.tick);
                }
                if (p.tick % 2 == 0) {
                    sl.sendParticles(new DustParticleOptions(0xB91C1C, 1.5F), p.anchor.x, p.anchor.y + 0.5, p.anchor.z, 10, 1.3, 0.4, 1.3, 0.03);
                    sl.sendParticles(ParticleTypes.CRIMSON_SPORE, p.anchor.x, p.anchor.y + 0.9, p.anchor.z, 8, 1.5, 0.6, 1.5, 0.04);
                }
                if (p.tick % 10 == 0) {
                    spawnVisualLightning(sl, p.anchor.x, p.anchor.y, p.anchor.z);
                    sl.sendParticles(ParticleTypes.WITCH, p.anchor.x, p.anchor.y + 1.0, p.anchor.z, 18, 1.5, 0.8, 1.5, 0.08);
                }
                if (p.tick == 160) {
                    sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, p.anchor.x, p.anchor.y + 0.5, p.anchor.z, 3, 1.2, 0.5, 1.2, 0.0);
                    sl.sendParticles(ParticleTypes.SONIC_BOOM, p.anchor.x, p.anchor.y + 1.2, p.anchor.z, 3, 0.5, 0.4, 0.5, 0.0);
                    sl.playSound(null, BlockPos.containing(p.anchor), SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.4F, 0.75F);
                }
            }
            case "faction_portal" -> {
                if (p.tick % 2 == 0) {
                    Vec3 right = new Vec3(-p.forward.z, 0.0, p.forward.x);
                    for (int k = 0; k < 6; k++) {
                        double rx = (sl.getRandom().nextDouble() - 0.5) * 2.6;
                        double ry = 0.2 + sl.getRandom().nextDouble() * 3.2;
                        Vec3 pt = p.anchor.add(right.scale(rx)).add(0.0, ry, 0.0);
                        sl.sendParticles(ParticleTypes.PORTAL, pt.x, pt.y, pt.z, 3, 0.15, 0.2, 0.15, 0.25);
                        sl.sendParticles(ParticleTypes.CRIMSON_SPORE, pt.x, pt.y, pt.z, 2, 0.2, 0.2, 0.2, 0.02);
                    }
                    sl.sendParticles(ParticleTypes.END_ROD, p.anchor.x, p.anchor.y + 1.8, p.anchor.z, 2, 0.9, 1.2, 0.9, 0.02);
                }
            }
            case "fang_storm" -> {
                double angle = p.tick * 0.42;
                double nx = p.origin.x + Math.cos(angle) * 4.5;
                double nz = p.origin.z + Math.sin(angle) * 4.5;
                float tangentYaw = (float) Math.toDegrees(Math.atan2(-Math.cos(angle), Math.sin(angle)));
                sp.teleportTo(nx, p.origin.y, nz);
                sp.setYRot(tangentYaw);
                sp.setYHeadRot(tangentYaw);
                sp.setSprinting(true);
                sl.sendParticles(new DustParticleOptions(0xDC2626, 1.9F), nx, p.origin.y + 1.1, nz, 12, 0.55, 0.9, 0.55, 0.04);
                sl.sendParticles(ParticleTypes.CLOUD, nx, p.origin.y + 0.5, nz, 6, 0.45, 0.5, 0.45, 0.05);
                if (p.tick % 2 == 0) {
                    sl.sendParticles(ParticleTypes.SWEEP_ATTACK, nx, p.origin.y + 1.1, nz, 3, 0.8, 0.5, 0.8, 0.0);
                }
            }
            case "nyxar_roar" -> {
                if (p.tick % 8 == 0 && p.tick <= 48) {
                    sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.anchor.x, p.anchor.y + 2.5, p.anchor.z, 20, 1.8, 1.2, 1.8, 0.08);
                    sl.sendParticles(ParticleTypes.CRIMSON_SPORE, p.anchor.x, p.anchor.y + 2.2, p.anchor.z, 18, 1.5, 1.0, 1.5, 0.05);
                }
            }
            case "cerberus_roar" -> {
                if (p.tick == 12 || p.tick == 24 || p.tick == 36) {
                    Vec3 spot = p.origin.add(p.forward.scale(7.5));
                    emitCerberusFlameCones(sl, spot.add(0, 2.4, 0), p.origin.subtract(spot).normalize());
                }
            }
            case "mace_slam" -> {
                if (p.tick < 18) {
                    sl.sendParticles(ParticleTypes.GUST, sp.getX(), sp.getY() + 0.6 + p.tick * 0.12, sp.getZ(), 2, 0.3, 0.2, 0.3, 0.02);
                } else if (p.tick == 18) {
                    sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, sp.getX(), sp.getY() + 0.2, sp.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                    sl.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, sp.getX(), sp.getY() + 0.2, sp.getZ(), 8, 1.5, 0.2, 1.5, 0.05);
                    sl.playSound(null, sp.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.4F, 0.9F);
                    BossRoarEffectPayload.send(sp, 12, 3, "", 0xEAB308);
                }
            }
            case "arcane_beast" -> {
                if (p.tick % 3 == 0) {
                    sl.sendParticles(ParticleTypes.WITCH, sp.getX(), sp.getY() + 1.5, sp.getZ(), 14, 1.1, 1.2, 1.1, 0.06);
                    sl.sendParticles(ParticleTypes.CRIMSON_SPORE, sp.getX(), sp.getY() + 1.2, sp.getZ(), 12, 1.0, 1.0, 1.0, 0.04);
                    sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sp.getX(), sp.getY() + 1.0, sp.getZ(), 8, 0.9, 0.9, 0.9, 0.04);
                }
            }
            case "werewolf_dance" -> {
                if (p.tick == 2 || p.tick == 5 || p.tick == 10) {
                    resendDancePayloads(sp, sl, p, 160 - p.tick);
                }
                if (p.tick % 8 == 0) {
                    sl.sendParticles(ParticleTypes.NOTE, sp.getX(), sp.getY() + 2.2, sp.getZ(), 6, 3.0, 0.8, 3.0, 0.1);
                }
            }
            default -> {
            }
        }
    }

    private static void cleanupPreview(ActivePreview p, ServerPlayer sp) {
        for (UUID uid : p.entities) {
            Entity e = p.level.getEntity(uid);
            if (e != null) {
                p.level.sendParticles(ParticleTypes.POOF, e.getX(), e.getY() + 1.2, e.getZ(), 12, 0.4, 0.6, 0.4, 0.04);
                e.discard();
            }
        }
        if ("alpha_transformation".equals(p.id) && sp != null) {
            AlphaCinematicPayload.send(sp, false, 0);
        }
        if ("fang_storm".equals(p.id) && sp != null) {
            sp.teleportTo(p.origin.x, p.origin.y, p.origin.z);
            sp.setYRot(p.baseYaw);
            sp.setYHeadRot(p.baseYaw);
            sp.setSprinting(false);
            FangStormCinematicPayload.send(sp, false, 0, p.origin.x, p.origin.y, p.origin.z, p.baseYaw);
        }
        if ("werewolf_dance".equals(p.id) && sp != null) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(sp, new SyncDancePayload(sp.getId(), 0));
        }
    }

    private static void spawnDancingCircle(ServerLevel sl, ActivePreview p, Vec3 center, double radius, int ticks) {
        for (int i = 0; i < 5; i++) {
            double angle = (Math.PI * 2.0 * i) / 5.0;
            double sx = center.x + Math.cos(angle) * radius;
            double sz = center.z + Math.sin(angle) * radius;
            float yaw = (float) Math.toDegrees(Math.atan2(center.z - sz, center.x - sx)) - 90.0F;
            WerewolfEntity ww = spawnPreviewMob(sl, ModEntities.WEREWOLF.get(), new Vec3(sx, center.y, sz), yaw);
            if (ww != null) {
                ww.triggerDance(ticks);
                p.entities.add(ww.getUUID());
                PacketDistributor.sendToPlayersTrackingEntity(ww, new SyncDancePayload(ww.getId(), ticks));
            }
        }
    }

    private static <T extends Mob> T spawnPreviewMob(ServerLevel sl, EntityType<T> type, Vec3 pos, float yaw) {
        T mob = type.create(sl, EntitySpawnReason.EVENT);
        if (mob == null) return null;
        mob.setPos(pos.x, pos.y, pos.z);
        mob.setNoAi(true);
        mob.setYRot(yaw);
        mob.setYHeadRot(yaw);
        mob.yBodyRot = yaw;
        mob.getPersistentData().putBoolean(TAG_VISUAL_PREVIEW, true);
        sl.addFreshEntity(mob);
        return mob;
    }

    private static void resendDancePayloads(ServerPlayer sp, ServerLevel sl, ActivePreview p, int remaining) {
        for (UUID uid : p.entities) {
            if (sl.getEntity(uid) instanceof WerewolfEntity ww && ww.isAlive()) {
                var pkt = new SyncDancePayload(ww.getId(), remaining);
                PacketDistributor.sendToPlayer(sp, pkt);
                PacketDistributor.sendToPlayersTrackingEntity(ww, pkt);
            }
        }
    }

    private static void emitCerberusFlameCones(ServerLevel sl, Vec3 origin, Vec3 baseDir) {
        for (int head = -1; head <= 1; head++) {
            Vec3 headDir = baseDir.yRot(head * 0.42F);
            for (int step = 1; step <= 11; step++) {
                Vec3 pt = origin.add(headDir.scale(step * 0.85));
                sl.sendParticles(ParticleTypes.FLAME, pt.x, pt.y, pt.z, 5, 0.3, 0.3, 0.3, 0.03);
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pt.x, pt.y, pt.z, 2, 0.2, 0.2, 0.2, 0.02);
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

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().getPersistentData().getBooleanOr(TAG_VISUAL_PREVIEW, false)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            stop(sp, false);
        }
    }

    @SubscribeEvent
    public static void onChangeDim(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            stop(sp, false);
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (ActivePreview p : ACTIVE.values()) {
            cleanupPreview(p, null);
        }
        ACTIVE.clear();
    }

    private static class ActivePreview {
        final UUID playerId;
        final ServerLevel level;
        final String id;
        final Vec3 origin;
        final float baseYaw;
        final Vec3 anchor;
        final Vec3 forward;
        final int duration;
        final List<UUID> entities = new ArrayList<>();
        int tick = 0;

        ActivePreview(UUID playerId, ServerLevel level, String id, Vec3 origin, float baseYaw, Vec3 anchor, Vec3 forward, int duration) {
            this.playerId = playerId;
            this.level = level;
            this.id = id;
            this.origin = origin;
            this.baseYaw = baseYaw;
            this.anchor = anchor;
            this.forward = forward;
            this.duration = duration;
        }
    }
}
