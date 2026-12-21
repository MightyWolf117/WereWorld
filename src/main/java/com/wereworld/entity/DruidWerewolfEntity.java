package com.wereworld.entity;

import com.wereworld.WereWorld;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.List;

/**
 * Licántropo Druida:
 * - No ataca; siempre aparece junto a un Alfa.
 * - Cada 30s (600 ticks) cura al Alfa un 200% del ataque del Druida y le otorga Fuerza y Resistencia.
 * - Pasiva única "Refuerzos": +10% a la vida máxima de los licántropos salvajes cercanos (incluyéndose).
 */
public class DruidWerewolfEntity extends WerewolfEntity {

    private static final Identifier REFUERZOS_HP_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "druid_refuerzos_hp");
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_CASTING =
            net.minecraft.network.syncher.SynchedEntityData.defineId(DruidWerewolfEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private static final com.geckolib.animation.RawAnimation ANIM_CAST =
            com.geckolib.animation.RawAnimation.begin().thenLoop("animation.werewolf.cast");
    private static final com.geckolib.animation.RawAnimation ANIM_IDLE =
            com.geckolib.animation.RawAnimation.begin().thenLoop("animation.werewolf.idle");
    private static final com.geckolib.animation.RawAnimation ANIM_WALK =
            com.geckolib.animation.RawAnimation.begin().thenLoop("animation.werewolf.walk");
    private static final com.geckolib.animation.RawAnimation ANIM_SWIM =
            com.geckolib.animation.RawAnimation.begin().thenLoop("animation.werewolf.swim");

    private int castTicks = 0;

    public DruidWerewolfEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 25;
        this.infectionChance = 0.0F;
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CASTING, false);
    }

    @Override
    public void registerControllers(com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new com.geckolib.animation.AnimationController<>("movement", 4, state -> {
            if (this.isCasting()) {
                return state.setAndContinue(ANIM_CAST);
            }
            if (this.isInWater() && !this.onGround()) {
                return state.setAndContinue(ANIM_SWIM);
            }
            if (state.isMoving()) {
                return state.setAndContinue(ANIM_WALK);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
    }

    public boolean isCasting() {
        return this.entityData.get(DATA_CASTING);
    }

    public void setCasting(boolean casting) {
        this.entityData.set(DATA_CASTING, casting);
    }

    public static AttributeSupplier.Builder createDruidAttributes() {
        return WerewolfEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 45.0D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FollowAlliedPlayerGoal(this, 1.25D));
        this.goalSelector.addGoal(2, new FollowNearestAlphaGoal(this, 1.15D));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    public void applyDifficultyScaling(Difficulty diff) {
        switch (diff) {
            case EASY -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(28.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6.0D);
            }
            case NORMAL -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(45.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12.0D);
            }
            case HARD -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(65.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(16.0D);
            }
            default -> {}
        }
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        return false; // El Druida no tiene ataque ofensivo
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || !this.isAlive()
                || com.wereworld.performance.MobPerformanceManager.isHibernated(this)) {
            return;
        }

        if (!this.getPersistentData().getStringOr(com.wereworld.faction.FactionManager.TAG_ALLIED_DRUID_OWNER, "").isEmpty()) {
            // Druida aliado de facción: nunca ataca al jugador y emite aura esmeralda periódica
            if (this.getTarget() instanceof Player) {
                this.setTarget(null);
            }
            if (this.tickCount % 60 == 0 && this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.8, this.getZ(), 4, 0.4, 0.5, 0.4, 0.02);
            }
            return;
        }

        // Pasiva "Refuerzos": +10% vida máxima a licántropos salvajes en 20 bloques (incluyéndose)
        if (this.tickCount % 40 == 0) {
            List<WerewolfEntity> nearby = this.level().getEntitiesOfClass(
                    WerewolfEntity.class, this.getBoundingBox().inflate(20.0), Entity::isAlive);
            for (WerewolfEntity ww : nearby) {
                AttributeInstance hp = ww.getAttribute(Attributes.MAX_HEALTH);
                if (hp != null && hp.getModifier(REFUERZOS_HP_ID) == null) {
                    hp.addTransientModifier(new AttributeModifier(REFUERZOS_HP_ID, 0.10D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
            }
        }

        // Animación y partículas mágicas desde los brazos/báculo
        if (this.tickCount % 160 == 10) {
            this.castTicks = 36;
            this.setCasting(true);
        }
        if (this.castTicks > 0) {
            this.castTicks--;
            if (this.level() instanceof ServerLevel sl && this.castTicks % 3 == 0) {
                double yawRad = Math.toRadians(this.yBodyRot);
                double handX = this.getX() - Math.sin(yawRad) * 0.9;
                double handZ = this.getZ() + Math.cos(yawRad) * 0.9;
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, handX, this.getY() + 2.2, handZ, 3, 0.35, 0.35, 0.35, 0.02);
                sl.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 2.0, this.getZ(), 5, 0.5, 0.5, 0.5, 0.2);
            }
            if (this.castTicks == 0) {
                this.setCasting(false);
            }
        }

        // Cada 30 segundos (600 ticks): fortalece y cura al Alfa cercano por 200% del ataque del Druida
        if (this.tickCount % 600 == 20 && this.level() instanceof ServerLevel sl) {
            List<AlphaWerewolfEntity> alphas = sl.getEntitiesOfClass(
                    AlphaWerewolfEntity.class, this.getBoundingBox().inflate(18.0), Entity::isAlive);
            if (!alphas.isEmpty()) {
                this.castTicks = 40;
                this.setCasting(true);
                AlphaWerewolfEntity alpha = alphas.get(0);
                double atk = this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                float healAmt = (float) Math.max(2.0, atk * 2.0);
                alpha.heal(healAmt);
                alpha.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 700, 1, false, true, true));
                alpha.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 700, 1, false, true, true));

                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, alpha.getX(), alpha.getY() + 1.8, alpha.getZ(), 18, 0.7, 0.9, 0.7, 0.05);
                sl.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 1.5, this.getZ(), 16, 0.5, 0.6, 0.5, 0.1);
                this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.9F);
            }
        }
    }

    private static class FollowNearestAlphaGoal extends Goal {
        private final DruidWerewolfEntity druid;
        private final double speed;
        private AlphaWerewolfEntity targetAlpha;

        public FollowNearestAlphaGoal(DruidWerewolfEntity druid, double speed) {
            this.druid = druid;
            this.speed = speed;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!druid.getPersistentData().getStringOr(com.wereworld.faction.FactionManager.TAG_ALLIED_DRUID_OWNER, "").isEmpty()) return false;
            if ((druid.tickCount + druid.getId()) % 20 != 0) return false;
            List<AlphaWerewolfEntity> alphas = druid.level().getEntitiesOfClass(
                    AlphaWerewolfEntity.class, druid.getBoundingBox().inflate(24.0), Entity::isAlive);
            if (alphas.isEmpty()) return false;
            AlphaWerewolfEntity nearest = alphas.get(0);
            if (druid.distanceToSqr(nearest) < 25.0) return false;
            this.targetAlpha = nearest;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return targetAlpha != null && targetAlpha.isAlive()
                    && druid.distanceToSqr(targetAlpha) > 16.0
                    && !druid.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (targetAlpha != null) {
                druid.getNavigation().moveTo(targetAlpha, speed);
            }
        }
    }

    private static class FollowAlliedPlayerGoal extends Goal {
        private final DruidWerewolfEntity druid;
        private final double speed;
        private Player owner;

        public FollowAlliedPlayerGoal(DruidWerewolfEntity druid, double speed) {
            this.druid = druid;
            this.speed = speed;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            String ownerStr = druid.getPersistentData().getStringOr(com.wereworld.faction.FactionManager.TAG_ALLIED_DRUID_OWNER, "");
            if (ownerStr.isEmpty() || (druid.tickCount % 10 != 0)) return false;
            try {
                Player p = druid.level().getPlayerByUUID(java.util.UUID.fromString(ownerStr));
                if (p == null || !p.isAlive() || druid.distanceToSqr(p) < 16.0) return false;
                this.owner = p;
                return true;
            } catch (IllegalArgumentException ignored) {
                return false;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return owner != null && owner.isAlive() && druid.distanceToSqr(owner) > 9.0 && !druid.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (owner != null) {
                if (druid.distanceToSqr(owner) > 900.0) {
                    druid.setPos(owner.getX() + 1.5, owner.getY(), owner.getZ() + 1.5);
                } else {
                    druid.getNavigation().moveTo(owner, speed);
                }
            }
        }
    }
}
