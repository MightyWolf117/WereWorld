package com.wereworld.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.registry.ModPotions;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

public class HunterEntity extends PathfinderMob implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.hunter.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.hunter.walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.hunter.attack");
    private static final RawAnimation ANIM_SWIM = RawAnimation.begin().thenLoop("animation.hunter.swim");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int potionCooldown = 0;

    public HunterEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 12;
        this.setPersistenceRequired();
        equipHunterGear();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 6.0D);
    }

    public void equipHunterGear() {
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.STEEL_HELMET.get()));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.STEEL_CHESTPLATE.get()));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.STEEL_LEGGINGS.get()));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.STEEL_BOOTS.get()));
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.SILVER_SWORD.get()));
        this.setItemSlot(EquipmentSlot.OFFHAND, PotionContents.createItemStack(Items.POTION, ModPotions.LYCANTHROPY_RESISTANCE));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setDropChance(slot, 0.08F);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("movement", 4, state -> {
            if (this.isInWater() && !this.onGround()) {
                return state.setAndContinue(ANIM_SWIM);
            }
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
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(3, new FollowSummonedOwnerGoal(this, 1.25D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, WerewolfEntity.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (target, lvl) -> {
                    if (!(target instanceof Player p) || p.isCreative() || p.isSpectator()) return false;
                    if (!this.getPersistentData().getStringOr(com.wereworld.faction.FactionManager.TAG_SUMMONED_HUNTER_OWNER, "").isEmpty()) {
                        return false;
                    }
                    String mercyTarget = this.getPersistentData().getStringOr("wereworld_mercy_target", "");
                    if (!mercyTarget.isEmpty()) {
                        if (this.getPersistentData().getBooleanOr("wereworld_mercy_retreat", false)) return false;
                        return p.getStringUUID().equals(mercyTarget) && p.getHealth() > p.getMaxHealth() * 0.25F;
                    }
                    if (isTransformedPlayer(p)) return true;
                    var faction = com.wereworld.faction.FactionManager.getFaction(p);
                    if (faction == com.wereworld.faction.FactionType.HUNTERS) return false;
                    if (faction == com.wereworld.faction.FactionType.WILD_WEREWOLVES
                            || faction == com.wereworld.faction.FactionType.TRUE_WEREWOLVES) return true;
                    return isNegativeKarmaPlayer(p);
                }));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, true));
    }

    private static boolean isTransformedPlayer(Player player) {
        if (player.isCreative() || player.isSpectator()) {
            return false;
        }
        return player.getPersistentData().getBooleanOr("wereworld_transformed", false);
    }

    private static boolean isNegativeKarmaPlayer(Player player) {
        if (player.isCreative() || player.isSpectator()) {
            return false;
        }
        var data = player.getPersistentData();
        return data.getIntOr("wereworld_karma", 0) < 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.potionCooldown > 0) {
                this.potionCooldown--;
            }
            // Si el cazador pierde vida o es infectado, bebe su poción de Wolfsbane
            if (this.potionCooldown == 0 && (this.getHealth() < this.getMaxHealth() * 0.65F || this.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION))) {
                this.removeEffect(ModMobEffects.LYCANTHROPY_INFECTION);
                this.addEffect(new MobEffectInstance(ModMobEffects.LYCANTHROPY_RESISTANCE, 2400, 1));
                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1));
                this.playSound(SoundEvents.GENERIC_DRINK.value(), 1.0F, 1.0F);
                this.potionCooldown = 400;
            }
            // Si el objetivo es un jugador cuyo karma volvió a neutral o positivo, deja de atacarlo
            if (this.getTarget() instanceof Player p && !isNegativeKarmaPlayer(p) && this.getLastHurtByMob() != p
                    && this.getPersistentData().getStringOr("wereworld_mercy_target", "").isEmpty()) {
                this.setTarget(null);
            }

            // Cazadores de advertencia (misión de Lobos): poción de veneno de plata máx, parar al 25% HP, despawn <= 500 ticks
            String mercyTarget = this.getPersistentData().getStringOr("wereworld_mercy_target", "");
            if (!mercyTarget.isEmpty() && this.level() instanceof net.minecraft.server.level.ServerLevel sl) {
                long despawnAt = this.getPersistentData().getLongOr("wereworld_mercy_despawn_at", 0L);
                if (despawnAt > 0L && sl.getGameTime() >= despawnAt) {
                    this.discard();
                    return;
                }
                try {
                    Player tp = sl.getPlayerByUUID(java.util.UUID.fromString(mercyTarget));
                    if (tp != null && tp.isAlive()) {
                        boolean retreating = this.getPersistentData().getBooleanOr("wereworld_mercy_retreat", false);
                        if (!retreating && tp.getHealth() <= tp.getMaxHealth() * 0.25F) {
                            this.getPersistentData().putBoolean("wereworld_mercy_retreat", true);
                            this.setTarget(null);
                            this.setLastHurtByMob(null);
                            retreating = true;
                        }
                        if (retreating) {
                            this.setTarget(null);
                            if (this.tickCount % 20 == 0) {
                                double dx = this.getX() - tp.getX();
                                double dz = this.getZ() - tp.getZ();
                                double len = Math.max(1.0, Math.hypot(dx, dz));
                                this.getNavigation().moveTo(this.getX() + (dx / len) * 16.0, this.getY(), this.getZ() + (dz / len) * 16.0, 1.25D);
                            }
                        } else if (this.tickCount % 70 == 15 && this.distanceToSqr(tp) < 256.0) {
                            // Arrojar poción de Veneno de Plata (nivel máximo IV/V, duración máxima 600 ticks)
                            ItemStack splash = PotionContents.createItemStack(Items.SPLASH_POTION, ModPotions.SILVER_POISON);
                            var pot = new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion(sl, this, splash);
                            double dx = tp.getX() - this.getX();
                            double dy = tp.getEyeY() - pot.getY();
                            double dz = tp.getZ() - this.getZ();
                            pot.shoot(dx, dy + Math.hypot(dx, dz) * 0.2, dz, 0.75F, 4.0F);
                            sl.addFreshEntity(pot);
                            tp.addEffect(new MobEffectInstance(ModMobEffects.SILVER_POISON, 600, 4));
                            this.playSound(SoundEvents.SPLASH_POTION_THROW, 1.0F, 1.0F);
                        }
                    }
                } catch (IllegalArgumentException ignored) {}
            }
        }
    }

    private static class FollowSummonedOwnerGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private final HunterEntity hunter;
        private final double speed;
        private Player owner;

        public FollowSummonedOwnerGoal(HunterEntity hunter, double speed) {
            this.hunter = hunter;
            this.speed = speed;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            String ownerStr = hunter.getPersistentData().getStringOr(com.wereworld.faction.FactionManager.TAG_SUMMONED_HUNTER_OWNER, "");
            if (ownerStr.isEmpty() || hunter.tickCount % 10 != 0) return false;
            try {
                Player p = hunter.level().getPlayerByUUID(java.util.UUID.fromString(ownerStr));
                if (p == null || !p.isAlive()) return false;
                if (hunter.getTarget() == p) hunter.setTarget(null);
                if (hunter.distanceToSqr(p) < 25.0) return false;
                this.owner = p;
                return true;
            } catch (IllegalArgumentException ignored) {
                return false;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return owner != null && owner.isAlive() && hunter.distanceToSqr(owner) > 12.0 && !hunter.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (owner != null) {
                if (hunter.distanceToSqr(owner) > 900.0) {
                    hunter.setPos(owner.getX() + 1.5, owner.getY(), owner.getZ() + 1.5);
                } else {
                    hunter.getNavigation().moveTo(owner, speed);
                }
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }
}
