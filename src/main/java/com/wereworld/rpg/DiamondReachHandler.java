package com.wereworld.rpg;

import com.wereworld.WereWorld;
import com.wereworld.network.DiamondReachAttackPayload;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

/**
 * Dureza Diamantina (Diamante 2/4/6):
 * - Cuando la Perforación alcanza >= 100%, convierte cada 0.5% adicional en +0.5 de rango directo.
 * - Permite golpear múltiples mobs sin apuntar exactamente a su hitbox.
 * - Al señalar una entidad dentro del rango aumentado, ilumina (Glowing) a todas las entidades que serán alcanzadas.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class DiamondReachHandler {

    private static final ThreadLocal<Boolean> IN_DIAMOND_STRIKE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static boolean isInDiamondStrike() {
        return IN_DIAMOND_STRIKE.get();
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (IN_DIAMOND_STRIKE.get()) return;
        if (event.getEntity() instanceof ServerPlayer sp) {
            performWideStrike(sp, event.getTarget());
        }
    }

    @SubscribeEvent
    public static void onPlayerTickGlowPreview(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 5 != 0) return;
        RpgStatsProfile profile = RpgStatsManager.getProfile(sp);
        if (!profile.diamondHardnessActive || profile.diamondBonusRange <= 0.0) return;
        if (!(sp.level() instanceof ServerLevel sl)) return;

        double maxRange = Math.min(64.0, 3.5 + profile.diamondBonusRange);
        List<LivingEntity> targets = findWideTargets(sp, sl, null, maxRange);
        if (targets.isEmpty()) return;

        // Comprobar si el jugador está señalando al menos a una entidad dentro del cono/rango
        Vec3 eye = sp.getEyePosition();
        Vec3 look = sp.getLookAngle().normalize();
        boolean aimingAtAny = false;
        for (LivingEntity t : targets) {
            Vec3 toTarget = t.getBoundingBox().getCenter().subtract(eye);
            double dist = toTarget.length();
            if (dist < 0.01) continue;
            Vec3 dir = toTarget.scale(1.0 / dist);
            double dot = look.dot(dir);
            double perpDist = toTarget.subtract(look.scale(Math.max(0.0, toTarget.dot(look)))).length();
            if (dot > 0.85 || perpDist <= 1.8) {
                aimingAtAny = true;
                break;
            }
        }
        if (!aimingAtAny) return;

        for (LivingEntity t : targets) {
            t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 12, 0, false, false, false));
        }
    }

    private static List<LivingEntity> findWideTargets(ServerPlayer sp, ServerLevel sl, Entity exclude, double maxRange) {
        Vec3 eye = sp.getEyePosition();
        Vec3 look = sp.getLookAngle().normalize();
        AABB searchBox = sp.getBoundingBox().inflate(maxRange);

        return sl.getEntitiesOfClass(LivingEntity.class, searchBox, target -> {
            if (!target.isAlive() || target == sp || target == exclude) return false;
            if (target instanceof ArmorStand) return false;
            if (target instanceof TamableAnimal pet && pet.isOwnedBy(sp)) return false;

            Vec3 center = target.getBoundingBox().getCenter();
            Vec3 toTarget = center.subtract(eye);
            double dist = toTarget.length();
            if (dist > maxRange || dist < 0.01) return false;

            Vec3 dir = toTarget.scale(1.0 / dist);
            double dot = look.dot(dir);
            double perpDist = toTarget.subtract(look.scale(Math.max(0.0, toTarget.dot(look)))).length();
            return dot > 0.35 && (perpDist <= 3.0 || dot > 0.85);
        });
    }

    public static void performWideStrike(ServerPlayer sp, Entity primaryTarget) {
        if (IN_DIAMOND_STRIKE.get()) return;
        RpgStatsProfile profile = RpgStatsManager.getProfile(sp);
        if (!profile.diamondHardnessActive || profile.diamondBonusRange <= 0.0) return;
        if (!(sp.level() instanceof ServerLevel sl)) return;

        double maxRange = Math.min(64.0, 3.5 + profile.diamondBonusRange);
        List<LivingEntity> candidates = findWideTargets(sp, sl, primaryTarget, maxRange);
        if (candidates.isEmpty()) return;

        IN_DIAMOND_STRIKE.set(Boolean.TRUE);
        try {
            for (LivingEntity extra : candidates) {
                sp.attack(extra);
                sl.sendParticles(ParticleTypes.CRIT, extra.getX(), extra.getY() + extra.getBbHeight() * 0.5, extra.getZ(),
                        4, 0.2, 0.2, 0.2, 0.08);
            }
        } finally {
            IN_DIAMOND_STRIKE.set(Boolean.FALSE);
        }
    }

    @EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
            ClientPacketDistributor.sendToServer(new DiamondReachAttackPayload());
        }
    }
}
