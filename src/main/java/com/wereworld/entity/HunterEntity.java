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
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, WerewolfEntity.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (target, lvl) -> target instanceof Player p && (isTransformedPlayer(p) || isNegativeKarmaPlayer(p))));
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
            if (this.getTarget() instanceof Player p && !isNegativeKarmaPlayer(p) && this.getLastHurtByMob() != p) {
                this.setTarget(null);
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
