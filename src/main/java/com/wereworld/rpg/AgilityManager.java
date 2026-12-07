package com.wereworld.rpg;

import com.wereworld.WereWorld;
import com.wereworld.lycanthropy.LycanthropyManager;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

/**
 * Factor RPG de Agilidad:
 * - Inicia en 1; subir el primer nivel cuesta 100 de XP de entrenamiento.
 * - Gana XP al sobrevivir caídas, explosiones, correr 1,000 bloques y saltar en carrera.
 * - Cada 1 de Agilidad reduce 0.1% el daño de caídas y explosiones.
 * - Desbloquea por Nivel de Progresión: Evasión de Explosiones (Nv.10), Impulso de Pared (Nv.20) y Combo de Mazo 3D (Nv.40).
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class AgilityManager {

    public static final String TAG_AGILITY = "wereworld_agility_level";
    public static final String TAG_TRAINING_XP = "wereworld_training_xp";
    public static final String TAG_SPRINT_DIST = "wereworld_sprint_dist_acc";
    public static final String TAG_SPRINT_JUMPS = "wereworld_sprint_jumps";
    public static final String TAG_WALL_CD = "wereworld_wall_jump_cd";
    public static final String TAG_MACE_SLAM = "wereworld_mace_slam_active";
    public static final String TAG_MACE_SLAM_TICKS = "wereworld_mace_slam_ticks";
    public static final String TAG_MACE_SLAM_PEAK_Y = "wereworld_mace_slam_peak_y";

    public static int getAgility(ServerPlayer sp) {
        return Math.max(1, sp.getPersistentData().getIntOr(TAG_AGILITY, 1));
    }

    public static int getTrainingXpRequired(int agility) {
        return 100 * Math.max(1, agility);
    }

    public static boolean isMaceSlamActive(ServerPlayer sp) {
        return sp.getPersistentData().getBooleanOr(TAG_MACE_SLAM, false);
    }

    public static void grantTrainingXp(ServerPlayer sp, int amount) {
        if (amount <= 0) return;
        var pd = sp.getPersistentData();
        int agi = getAgility(sp);
        int xp = pd.getIntOr(TAG_TRAINING_XP, 0) + amount;
        boolean leveled = false;

        while (xp >= getTrainingXpRequired(agi)) {
            xp -= getTrainingXpRequired(agi);
            agi++;
            leveled = true;
        }

        pd.putInt(TAG_AGILITY, agi);
        pd.putInt(TAG_TRAINING_XP, xp);

        if (leveled) {
            sp.level().playSound(null, sp.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9F, 1.4F);
            sp.sendSystemMessage(Component.translatable("message.wereworld.agility_level_up", agi));
        }
        ProgressionManager.syncTo(sp);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().isClientSide()) return;
        boolean isFall = event.getSource().is(DamageTypeTags.IS_FALL);
        boolean isExplosion = event.getSource().is(DamageTypeTags.IS_EXPLOSION);
        if (!isFall && !isExplosion) return;

        // Si está cayendo en el combo de Mazo 3D, es inmune al daño de caída del impacto
        if (isFall && isMaceSlamActive(sp)) {
            event.setCanceled(true);
            return;
        }

        int agi = getAgility(sp);
        int progLevel = ProgressionManager.getLevel(sp);
        boolean transformed = LycanthropyManager.isLycanthrope(sp) && LycanthropyManager.isTransformed(sp);

        // Evasión de explosión en forma licántropa (Nv.10+)
        if (isExplosion && transformed && progLevel >= 10) {
            double evadeChance = Math.min(45.0, agi * 0.5 + progLevel * 0.25);
            if (sp.getRandom().nextDouble() * 100.0 < evadeChance) {
                event.setCanceled(true);
                if (sp.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 1.0, sp.getZ(), 16, 0.5, 0.5, 0.5, 0.12);
                    sl.playSound(null, sp.blockPosition(), SoundEvents.WIND_CHARGE_THROW, SoundSource.PLAYERS, 1.0F, 1.3F);
                }
                sp.sendSystemMessage(Component.translatable("message.wereworld.agility_evade_explosion"), true);
                grantTrainingXp(sp, 20);
                return;
            }
        }

        // Reducción de daño de caída y explosión: 0.1% por cada 1 de Agilidad
        double reductionPct = Math.min(80.0, agi * 0.1);
        event.setAmount(event.getAmount() * (float) (1.0 - reductionPct / 100.0));
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !sp.isAlive()) return;
        if (event.getInflictedDamage() <= 0.0F) return;

        if (event.getSource().is(DamageTypeTags.IS_FALL)) {
            int xp = 5 + Math.min(40, (int) (event.getInflictedDamage() * 2.0F));
            grantTrainingXp(sp, xp);
        } else if (event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
            grantTrainingXp(sp, 25);
        }
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().isClientSide()) return;
        if (sp.isSprinting()) {
            var pd = sp.getPersistentData();
            int jumps = pd.getIntOr(TAG_SPRINT_JUMPS, 0) + 1;
            if (jumps >= 20) {
                pd.putInt(TAG_SPRINT_JUMPS, 0);
                grantTrainingXp(sp, 2);
            } else {
                pd.putInt(TAG_SPRINT_JUMPS, jumps);
            }
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.level().isClientSide()) return;
        if (!LycanthropyManager.isLycanthrope(sp) || !LycanthropyManager.isTransformed(sp)) return;
        if (ProgressionManager.getLevel(sp) < 40) return;
        if (!sp.getMainHandItem().is(Items.MACE)) return;
        if (isMaceSlamActive(sp)) return;

        // Combo único de Mazo en forma licántropa (Nv.40+): lanzarse sobre la entidad para caída cinemática
        var target = event.getTarget();
        Vec3 dir = target.position().subtract(sp.position());
        Vec3 horiz = new Vec3(dir.x, 0.0, dir.z);
        if (horiz.lengthSqr() > 0.001) {
            horiz = horiz.normalize().scale(0.55);
        }
        sp.setDeltaMovement(horiz.x, 1.05, horiz.z);
        sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
        sp.fallDistance = 0.0F;

        var pd = sp.getPersistentData();
        pd.putBoolean(TAG_MACE_SLAM, true);
        pd.putInt(TAG_MACE_SLAM_TICKS, 0);
        pd.putDouble(TAG_MACE_SLAM_PEAK_Y, sp.getY());
        ProgressionManager.syncTo(sp);

        if (sp.level() instanceof ServerLevel sl) {
            sl.playSound(null, sp.blockPosition(), SoundEvents.WIND_CHARGE_THROW, SoundSource.PLAYERS, 1.2F, 0.8F);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !(sp.level() instanceof ServerLevel sl)) return;
        var pd = sp.getPersistentData();

        // 1. Acumulador de bloques corridos (cada 1,000 bloques = +1 XP de entrenamiento)
        if (sp.isSprinting() && sp.onGround()) {
            Vec3 dm = sp.getDeltaMovement();
            double horizStep = Math.sqrt(dm.x * dm.x + dm.z * dm.z);
            if (horizStep > 0.05 && horizStep < 2.5) {
                double acc = pd.getDoubleOr(TAG_SPRINT_DIST, 0.0) + horizStep;
                if (acc >= 1000.0) {
                    int gained = (int) (acc / 1000.0);
                    acc -= gained * 1000.0;
                    pd.putDouble(TAG_SPRINT_DIST, acc);
                    grantTrainingXp(sp, gained);
                } else {
                    pd.putDouble(TAG_SPRINT_DIST, acc);
                }
            }
        }

        // 2. Impulso sobre pared en forma licántropa (Nv.20+)
        if (LycanthropyManager.isLycanthrope(sp) && LycanthropyManager.isTransformed(sp)
                && ProgressionManager.getLevel(sp) >= 20
                && !sp.onGround() && sp.horizontalCollision && sp.getDeltaMovement().y > 0.0) {
            long now = sl.getGameTime();
            if (now >= pd.getLongOr(TAG_WALL_CD, 0L)) {
                pd.putLong(TAG_WALL_CD, now + 15L);
                Vec3 look = sp.getLookAngle();
                sp.setDeltaMovement(look.x * 0.35, 0.62, look.z * 0.35);
                sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
                sl.sendParticles(ParticleTypes.POOF, sp.getX(), sp.getY() + 0.5, sp.getZ(), 8, 0.25, 0.2, 0.25, 0.04);
                sl.playSound(null, sp.blockPosition(), SoundEvents.WOLF_STEP.value(), SoundSource.PLAYERS, 0.8F, 1.4F);
            }
        }

        // 3. Caída cinemática de Mazo 3D garantizado
        if (isMaceSlamActive(sp)) {
            int slamTicks = pd.getIntOr(TAG_MACE_SLAM_TICKS, 0) + 1;
            pd.putInt(TAG_MACE_SLAM_TICKS, slamTicks);
            double peakY = Math.max(pd.getDoubleOr(TAG_MACE_SLAM_PEAK_Y, sp.getY()), sp.getY());
            pd.putDouble(TAG_MACE_SLAM_PEAK_Y, peakY);

            sl.sendParticles(ParticleTypes.GUST, sp.getX(), sp.getY() + 0.5, sp.getZ(), 2, 0.3, 0.3, 0.3, 0.02);

            if ((sp.onGround() && slamTicks >= 5) || slamTicks > 100) {
                pd.putBoolean(TAG_MACE_SLAM, false);
                ProgressionManager.syncTo(sp);

                double fallHeight = Math.max(3.0, peakY - sp.getY());
                double baseAtk = Math.max(sp.getAttributeValue(Attributes.ATTACK_DAMAGE),
                        RpgStatsManager.getProfile(sp).getFinalAttack());
                float smashDmg = (float) (baseAtk + fallHeight * 4.5 + getAgility(sp) * 0.5);

                AABB smashBox = sp.getBoundingBox().inflate(3.0);
                List<LivingEntity> victims = sl.getEntitiesOfClass(LivingEntity.class, smashBox,
                        e -> e.isAlive() && e != sp);
                for (LivingEntity v : victims) {
                    v.hurtServer(sl, sp.damageSources().playerAttack(sp), smashDmg);
                    v.push(0.0, 0.45, 0.0);
                }

                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, sp.getX(), sp.getY() + 0.2, sp.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                sl.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, sp.getX(), sp.getY() + 0.2, sp.getZ(), 8, 1.5, 0.2, 1.5, 0.05);
                sl.playSound(null, sp.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.4F, 0.9F);
                grantTrainingXp(sp, 10);
            }
        }
    }
}
