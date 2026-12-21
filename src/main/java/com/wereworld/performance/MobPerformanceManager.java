package com.wereworld.performance;

import com.wereworld.Config;
import com.wereworld.WereWorld;
import com.wereworld.entity.CerberusBossEntity;
import com.wereworld.entity.NyxarBossEntity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Optimizador masivo de IA y colisiones en servidor:
 * - Mobs hostiles sin objetivo ni jugador a <=60 bloques: suspenden IA, navegación y colisiones pesadas.
 * - Mobs neutrales/pacíficos sin jugador cercano <=60 bloques ni efectos activos: suspenden IA y colisiones.
 * - Despiertan de inmediato si se acerca un jugador, adquieren objetivo, reciben daño o efectos.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class MobPerformanceManager {

    private static final String TAG_PERF_HIBERNATED = "wereworld_perf_hibernated";

    public static boolean isHibernated(Mob mob) {
        return mob != null && (mob.isNoAi() || mob.getPersistentData().getBooleanOr(TAG_PERF_HIBERNATED, false));
    }

    private static boolean isExcludedBossOrPlayer(LivingEntity entity) {
        return entity instanceof Player
                || entity instanceof NyxarBossEntity
                || entity instanceof CerberusBossEntity
                || entity instanceof EnderDragon
                || entity instanceof WitherBoss;
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!Config.MOB_OPTIMIZATION_ENABLED.get()) return;
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()) return;
        if (isExcludedBossOrPlayer(mob)) return;

        // Escalonar evaluación cada 10 ticks por entidad para distribuir carga de CPU
        if ((mob.tickCount + mob.getId()) % 10 != 0) return;

        int maxDist = Config.MOB_HIBERNATION_DISTANCE.get();
        double maxDistSqr = (double) maxDist * (double) maxDist;
        ServerLevel sl = (ServerLevel) mob.level();

        boolean shouldStayActive = false;

        // 1. Verificar jugador cercano dentro del radio configurado (60 bloques por defecto)
        Player nearestPlayer = sl.getNearestPlayer(mob, maxDist);
        if (nearestPlayer != null) {
            shouldStayActive = true;
        } else if (mob instanceof Enemy) {
            // Hostiles: mantener activos si tienen un objetivo vivo cercano (<= 60 bloques)
            LivingEntity target = mob.getTarget();
            if (target != null && target.isAlive() && mob.distanceToSqr(target) <= maxDistSqr) {
                shouldStayActive = true;
            }
        } else {
            // Neutrales y Pacíficos: mantener activos si tienen efectos activos, están enfadados, montados o recién dañados
            if (!mob.getActiveEffects().isEmpty()
                    || mob.hurtTime > 0
                    || mob.isVehicle()
                    || mob.isLeashed()
                    || (mob instanceof NeutralMob nm && nm.isAngry())) {
                shouldStayActive = true;
            }
        }

        var pd = mob.getPersistentData();
        boolean wasHibernated = pd.getBooleanOr(TAG_PERF_HIBERNATED, false);

        if (!shouldStayActive) {
            if (!mob.isNoAi()) {
                mob.setNoAi(true);
                mob.getNavigation().stop();
                mob.setDeltaMovement(Vec3.ZERO);
                pd.putBoolean(TAG_PERF_HIBERNATED, true);
            }
        } else if (wasHibernated) {
            mob.setNoAi(false);
            pd.putBoolean(TAG_PERF_HIBERNATED, false);
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getEntity() instanceof Mob mob) {
            var pd = mob.getPersistentData();
            if (pd.getBooleanOr(TAG_PERF_HIBERNATED, false)) {
                mob.setNoAi(false);
                pd.putBoolean(TAG_PERF_HIBERNATED, false);
            }
        }
    }
}
