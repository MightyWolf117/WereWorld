package com.wereworld.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.wereworld.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.level.Level;

/**
 * Facción "Licántropos Verdaderos" (La Nación de los Lobos):
 * - Role 0 = Aldeano/Comerciante (neutral, comercia con jugadores de Karma >= 0).
 * - Role 1 = Guardia (ataca a jugadores con Karma negativo o que intenten saquear).
 */
public class TrueWerewolfEntity extends PathfinderMob implements GeoEntity {

    private static final EntityDataAccessor<Integer> DATA_ROLE =
            SynchedEntityData.defineId(TrueWerewolfEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.werewolf.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.werewolf.walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.werewolf.attack");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private int tradeIndex = 0;

    public TrueWerewolfEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 14;
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ROLE, 0);
    }

    public boolean isGuard() {
        return this.entityData.get(DATA_ROLE) == 1;
    }

    public void setGuard(boolean guard) {
        this.entityData.set(DATA_ROLE, guard ? 1 : 0);
    }

    public static AttributeSupplier.Builder createTrueWerewolfAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 55.0D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (target, lvl) -> {
                    if (!isGuard() || !(target instanceof Player p) || p.isCreative() || p.isSpectator()) return false;
                    var f = com.wereworld.faction.FactionManager.getFaction(p);
                    if (f == com.wereworld.faction.FactionType.HUNTERS || f == com.wereworld.faction.FactionType.WILD_WEREWOLVES) {
                        return true;
                    }
                    return p.getPersistentData().getIntOr("wereworld_karma", 0) < 0;
                }));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, WerewolfEntity.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                (target, lvl) -> isGuard() && !(target instanceof TrueWerewolfEntity)));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide() || hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        int karma = sp.getPersistentData().getIntOr("wereworld_karma", 0);
        var faction = com.wereworld.faction.FactionManager.getFaction(sp);
        if (karma < 0 || faction == com.wereworld.faction.FactionType.HUNTERS
                || faction == com.wereworld.faction.FactionType.WILD_WEREWOLVES) {
            sp.sendSystemMessage(Component.literal("§c[Licántropo Verdadero] ¡No comerciamos con enemigos de la Nación de los Lobos!"));
            if (isGuard()) {
                this.setTarget(sp);
            }
            return InteractionResult.SUCCESS;
        }
        if (isGuard()) {
            sp.sendSystemMessage(Component.literal("§7[Guardia Licántropo] Mantén la paz dentro de la Nación de los Lobos."));
            return InteractionResult.SUCCESS;
        }

        // Comerciante de la Nación de los Lobos: 50% de descuento para ciudadanos de Licántropos Verdaderos
        int cost = (faction == com.wereworld.faction.FactionType.TRUE_WEREWOLVES) ? 2 : 4;
        ItemStack held = sp.getMainHandItem();
        if (held.is(Items.EMERALD) && held.getCount() >= cost) {
            held.shrink(cost);
            ItemStack reward = switch (tradeIndex % 4) {
                case 0 -> new ItemStack(ModItems.WOLFITE_INGOT.get(), 1);
                case 1 -> new ItemStack(ModItems.SILVER_INGOT.get(), 3);
                case 2 -> new ItemStack(ModItems.WEREWOLF_MEAT.get(), 2);
                default -> new ItemStack(Items.GOLDEN_APPLE, 1);
            };
            sp.getInventory().add(reward);
            sp.playSound(SoundEvents.VILLAGER_TRADE, 1.0F, 0.9F);
            sp.sendSystemMessage(Component.literal("§a[Comerciante Licántropo] §fIntercambio completado: §b" + reward.getHoverName().getString()));
            tradeIndex++;
        } else {
            tradeIndex = (tradeIndex + 1) % 4;
            String offer = switch (tradeIndex) {
                case 0 -> cost + " Esmeraldas -> 1 Lingote de Wolfita";
                case 1 -> cost + " Esmeraldas -> 3 Lingotes de Plata";
                case 2 -> cost + " Esmeraldas -> 2 Carne de Licántropo";
                default -> cost + " Esmeraldas -> 1 Manzana Dorada";
            };
            sp.sendSystemMessage(Component.literal("§b[Comerciante Licántropo] §fOferta actual: §e" + offer + " §7(Haz clic con Esmeraldas en mano)"));
        }
        return InteractionResult.SUCCESS;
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
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
