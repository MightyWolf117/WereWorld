package com.wereworld.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.wereworld.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Jefe del Nether: Cerbero, el Guardián Caído.
 * Posee 3 cabezas y 4 fases de combate (Incineración, Ascua Infernal, Frenesí de Almas).
 * Dropea el Corazón de Cerbero al morir.
 */
public class CerberusBossEntity extends Monster implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.cerberus.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.cerberus.walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.cerberus.attack");
    private static final RawAnimation ANIM_ROAR = RawAnimation.begin().thenPlay("animation.cerberus.roar");
    private static final RawAnimation ANIM_FIREBALL = RawAnimation.begin().thenPlay("animation.cerberus.fireball");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getUUID(),
            Component.translatable("entity.wereworld.cerberus_boss"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_12
    );

    private int currentPhase = 1;
    private int fireballCooldown = 50;
    private int specialCooldown = 120;

    public CerberusBossEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 350;
        this.setPersistenceRequired();
        this.bossEvent.setDarkenScreen(true);
        this.bossEvent.setCreateWorldFog(true);
    }

    public static AttributeSupplier.Builder createCerberusAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 450.0D)
                .add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (!this.getPersistentData().getBooleanOr("wereworld_visual_preview", false)) {
            this.bossEvent.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    private float lifestealPct = 0.0F;

    public float getLifestealPct() {
        return this.lifestealPct;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(net.minecraft.world.damagesource.DamageTypes.THORNS)) {
            return false;
        }
        float maxCap = this.getMaxHealth() * 0.30F;
        boolean hitCap = amount >= maxCap;
        float capped = Math.min(amount, maxCap);
        boolean hurt = super.hurtServer(level, source, capped);
        if (hurt && hitCap && this.isAlive()) {
            // Al recibir el máximo del cap (30% MaxHP): recupera 50% del daño recibido y acumula +20% robo de vida sin límite
            this.heal(capped * 0.50F);
            this.lifestealPct += 0.20F;
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 2.0, this.getZ(), 20, 0.8, 0.8, 0.8, 0.06);
        }
        return hurt;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || !this.isAlive()
                || this.getPersistentData().getBooleanOr("wereworld_visual_preview", false)) {
            return;
        }
        ServerLevel sl = (ServerLevel) this.level();
        float hpRatio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        this.bossEvent.setProgress(hpRatio);

        int newPhase = hpRatio > 0.75F ? 1 : (hpRatio > 0.50F ? 2 : (hpRatio > 0.25F ? 3 : 4));
        if (newPhase > this.currentPhase) {
            this.currentPhase = newPhase;
            onPhaseTransition(sl, newPhase);
        }

        // Impulso fuera de la lava para evitar que Cerbero se quede nadando
        if (this.isInLava()) {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x * 1.15, Math.max(vel.y, 0.38), vel.z * 1.15);
        }

        // Partículas de fuego azul / magma alrededor de las 3 cabezas
        if (this.tickCount % 5 == 0) {
            sl.sendParticles(this.currentPhase >= 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                    this.getX(), this.getY() + 2.2, this.getZ(), 4, 0.9, 0.5, 0.9, 0.02);
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            if (--fireballCooldown <= 0) {
                fireballCooldown = Math.max(25, 70 - this.currentPhase * 12);
                shootTripleHeadFireballs(sl, target);
            }
            if (this.tickCount % 440 == 160) {
                triggerTripleHeadFlameRoar(sl, target);
            }
            if (this.currentPhase >= 2 && --specialCooldown <= 0) {
                specialCooldown = this.currentPhase == 4 ? 80 : 120;
                performPhaseSpecial(sl);
            }
        }
    }

    private void triggerTripleHeadFlameRoar(ServerLevel sl, LivingEntity target) {
        this.triggerAnim("action", "roar");
        Vec3 origin = new Vec3(this.getX(), this.getY() + 2.4, this.getZ());
        Vec3 baseDir = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin).normalize();
        sl.playSound(null, this.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.6F, 0.78F);
        sl.playSound(null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.55F);

        // Cada una de las 3 cabezas ruge y lanza una llamarada de fuego en abanico
        for (int head = -1; head <= 1; head++) {
            Vec3 headDir = baseDir.yRot(head * 0.42F);
            for (int step = 1; step <= 12; step++) {
                Vec3 pt = origin.add(headDir.scale(step * 0.95));
                sl.sendParticles(ParticleTypes.FLAME, pt.x, pt.y, pt.z, 6, 0.35, 0.35, 0.35, 0.04);
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pt.x, pt.y, pt.z, 3, 0.25, 0.25, 0.25, 0.02);
            }
            for (int f = -1; f <= 1; f++) {
                SmallFireball fb = new SmallFireball(sl, this, headDir.yRot(f * 0.10F));
                fb.setPos(origin.x + headDir.x * 1.2, origin.y, origin.z + headDir.z * 1.2);
                sl.addFreshEntity(fb);
            }
        }

        // Limpia Resistencia al Fuego y aplica Vulnerabilidad al Calor x2
        for (ServerPlayer sp : sl.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(32.0))) {
            sp.removeEffect(MobEffects.FIRE_RESISTANCE);
            sp.addEffect(new MobEffectInstance(com.wereworld.registry.ModMobEffects.HEAT_VULNERABILITY, 300, 0, false, true, true));
            if (sp.distanceToSqr(this) <= 14.0 * 14.0) {
                sp.igniteForSeconds(5.0F);
                sp.hurtServer(sl, this.damageSources().inFire(), 8.0F);
            }
            com.wereworld.network.BossRoarEffectPayload.send(sp, 40, 4,
                    "🔥 ¡Rugido Triple de Cerbero: Calor x2!", 0xF97316);
        }
    }

    private void onPhaseTransition(ServerLevel sl, int phase) {
        sl.playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.4F, 0.7F);
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 1.5, this.getZ(), 50, 1.5, 1.5, 1.5, 0.12);
        for (ServerPlayer sp : sl.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0))) {
            sp.sendSystemMessage(Component.translatable("message.wereworld.cerberus_phase_" + phase));
        }
        if (phase == 4) {
            this.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 2400, 1, false, true, true));
            this.addEffect(new MobEffectInstance(MobEffects.SPEED, 2400, 0, false, true, true));
        }
        if (this.getTarget() != null) {
            triggerTripleHeadFlameRoar(sl, this.getTarget());
        }
    }

    private void shootTripleHeadFireballs(ServerLevel sl, LivingEntity target) {
        this.triggerAnim("action", "fireball");
        Vec3 origin = new Vec3(this.getX(), this.getY() + 2.2, this.getZ());
        Vec3 dir = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin).normalize();
        for (int head = -1; head <= 1; head++) {
            Vec3 spreadDir = dir.yRot(head * 0.16F);
            SmallFireball fb = new SmallFireball(sl, this, spreadDir);
            fb.setPos(origin.x, origin.y, origin.z);
            sl.addFreshEntity(fb);
        }
        sl.playSound(null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.2F, 0.65F);
    }

    private void performPhaseSpecial(ServerLevel sl) {
        List<ServerPlayer> players = sl.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(18.0));
        if (this.currentPhase == 2) {
            // Incineración + invocación de guardia
            for (ServerPlayer sp : players) {
                sp.igniteForSeconds(6.0F);
                sp.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
            }
            var witherSkelType = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                    .getValue(net.minecraft.resources.Identifier.withDefaultNamespace("wither_skeleton"));
            var guard = witherSkelType.create(sl, EntitySpawnReason.REINFORCEMENT);
            if (guard != null) {
                guard.snapTo(this.getX() + 2.0, this.getY(), this.getZ() + 2.0, 0.0F, 0.0F);
                sl.addFreshEntity(guard);
            }
        } else {
            // Ascua Infernal / Onda de Fuego Azul
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 1.0, this.getZ(), 65, 3.5, 0.8, 3.5, 0.1);
            for (ServerPlayer sp : players) {
                if (sp.distanceToSqr(this) <= 100.0) {
                    sp.hurtServer(sl, this.damageSources().mobAttack(this), 10.0F + this.currentPhase * 2.0F);
                    sp.igniteForSeconds(5.0F);
                }
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("movement", 4, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(ANIM_WALK);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
        controllers.add(new AnimationController<>("attack", 2, state -> {
            if (this.getSwingAnimation(0.0F) > 0.0F) {
                return state.setAndContinue(ANIM_ATTACK);
            }
            state.controller().reset();
            return PlayState.STOP;
        }));
        controllers.add(new AnimationController<>("action", 2, state -> PlayState.STOP)
                .triggerableAnim("roar", ANIM_ROAR)
                .triggerableAnim("fireball", ANIM_FIREBALL));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        this.spawnAtLocation(level, new ItemStack(ModItems.CERBERUS_HEART.get(), 1));
        for (ServerPlayer sp : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(48.0))) {
            sp.getPersistentData().putBoolean("wereworld_ach_cerberus_slain", true);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.4F;
    }
}
