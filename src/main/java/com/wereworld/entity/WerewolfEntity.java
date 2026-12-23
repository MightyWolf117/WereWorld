package com.wereworld.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.wereworld.WereWorld;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMobEffects;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

public class WerewolfEntity extends Monster implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.werewolf.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.werewolf.walk");
    private static final RawAnimation ANIM_SPRINT = RawAnimation.begin().thenLoop("animation.werewolf.sprint");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.werewolf.attack");
    private static final RawAnimation ANIM_DANCE = RawAnimation.begin().thenLoop("animation.werewolf.dance");
    private static final RawAnimation ANIM_EAT = RawAnimation.begin().thenLoop("animation.werewolf.eat");
    private static final RawAnimation ANIM_EAT_ONE_HAND = RawAnimation.begin().thenLoop("animation.werewolf.eat_one_hand");
    private static final RawAnimation ANIM_SLEEP = RawAnimation.begin().thenLoop("animation.werewolf.sleep");
    private static final RawAnimation ANIM_SWIM = RawAnimation.begin().thenLoop("animation.werewolf.swim");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private static final Identifier NIGHT_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("wereworld",
            "night_speed_boost");
    private static final Identifier NIGHT_ARMOR_MODIFIER_ID = Identifier.fromNamespaceAndPath("wereworld",
            "night_armor_boost");
    private static final EntityDataAccessor<Integer> DATA_EAT_TICKS = SynchedEntityData.defineId(WerewolfEntity.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FESTIVE = SynchedEntityData.defineId(WerewolfEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_BIOME_VARIANT = SynchedEntityData.defineId(WerewolfEntity.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DANCING = SynchedEntityData.defineId(WerewolfEntity.class,
            EntityDataSerializers.BOOLEAN);

    protected float infectionChance = 0.24F;
    private int danceTicks = 0;

    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE_JUKEBOXES = new ConcurrentHashMap<>();

    public static void trackActiveJukebox(Level level, BlockPos pos) {
        if (!level.isClientSide()) {
            ACTIVE_JUKEBOXES.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet()).add(pos.immutable());
        }
    }

    @EventBusSubscriber(modid = WereWorld.MODID)
    public static class JukeboxTracker {
        @SubscribeEvent
        public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
            if (event.getLevel().isClientSide()) return;
            var state = event.getLevel().getBlockState(event.getPos());
            if (state.is(Blocks.JUKEBOX) || event.getItemStack().has(DataComponents.JUKEBOX_PLAYABLE)) {
                trackActiveJukebox(event.getLevel(), event.getPos());
            }
        }

        @SubscribeEvent
        public static void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
            if (event.getLevel() instanceof Level level && !level.isClientSide()) {
                var state = event.getState();
                if (state.is(Blocks.JUKEBOX) && state.getValue(JukeboxBlock.HAS_RECORD)) {
                    trackActiveJukebox(level, event.getPos());
                }
            }
        }

        @SubscribeEvent
        public static void onServerStopping(ServerStoppingEvent event) {
            ACTIVE_JUKEBOXES.clear();
        }
    }

    public WerewolfEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 15;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_EAT_TICKS, 0);
        builder.define(DATA_FESTIVE, false);
        builder.define(DATA_BIOME_VARIANT, 0);
        builder.define(DATA_DANCING, false);
    }

    public WerewolfBiomeVariant getBiomeVariant() {
        return WerewolfBiomeVariant.byOrdinal(this.entityData.get(DATA_BIOME_VARIANT));
    }

    public void setBiomeVariant(WerewolfBiomeVariant variant) {
        this.entityData.set(DATA_BIOME_VARIANT, variant.ordinal());
    }

    public boolean isDancing() {
        return this.entityData.get(DATA_DANCING);
    }

    public void setDancing(boolean dancing) {
        this.entityData.set(DATA_DANCING, dancing);
    }

    public void triggerDance(int ticks) {
        this.danceTicks = Math.max(this.danceTicks, ticks);
        this.setDancing(true);
    }

    public void stopDancing() {
        this.danceTicks = 0;
        this.setDancing(false);
    }

    public boolean isFestive() {
        return this.entityData.get(DATA_FESTIVE);
    }

    public void setFestive(boolean festive) {
        this.entityData.set(DATA_FESTIVE, festive);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!this.level().isClientSide() && !(this instanceof AlphaWerewolfEntity)) {
            var pd = this.getPersistentData();
            if (!pd.contains("wereworld_biome_variant")) {
                WerewolfBiomeVariant variant = WerewolfBiomeVariant.fromBiome(this.level().getBiome(this.blockPosition()));
                pd.putInt("wereworld_biome_variant", variant.ordinal());
                setBiomeVariant(variant);
            } else {
                setBiomeVariant(WerewolfBiomeVariant.byOrdinal(pd.getIntOr("wereworld_biome_variant", 0)));
            }
            if (!pd.getBooleanOr("wereworld_festive_rolled", false)) {
                pd.putBoolean("wereworld_festive_rolled", true);
                int month = java.time.LocalDate.now().getMonthValue();
                float chance = (month == 12) ? 0.65F : 0.30F;
                boolean festive = this.random.nextFloat() < chance;
                pd.putBoolean("wereworld_festive", festive);
                setFestive(festive);
            } else {
                setFestive(pd.getBooleanOr("wereworld_festive", false));
            }
        }
    }

    public int getEatTicks() {
        return this.entityData.get(DATA_EAT_TICKS);
    }

    public void setEatTicks(int ticks) {
        this.entityData.set(DATA_EAT_TICKS, ticks);
    }

    public boolean isEatingFood() {
        return this.getEatTicks() > 0 || this.isUsingItem();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        if (this instanceof NyxarBossEntity) {
            return false;
        }
        var pd = this.getPersistentData();
        if (!pd.getStringOr(com.wereworld.faction.FactionManager.TAG_ALLIED_DRUID_OWNER, "").isEmpty()
                || !pd.getStringOr(com.wereworld.worldgen.LunarPortalManager.TAG_COMPANION_OWNER, "").isEmpty()
                || pd.getBooleanOr(com.wereworld.worldgen.LunarPortalManager.TAG_CORRUPTED_HUNTER, false)
                || pd.getBooleanOr("wereworld_cinematic_minion", false)) {
            return false;
        }
        return true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 35.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D) // 1.5x de velocidad base del jugador
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(Attributes.ARMOR, 0.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidWolfsbaneGoal(this, 8.0D, 1.35D));
        this.goalSelector.addGoal(1, new AvoidAlphaPlayerGoal(this, 24.0D, 1.35D));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                (target, level) -> {
                    if (!(target instanceof Player p)) return false;
                    if (!(this instanceof NyxarBossEntity)
                            && com.wereworld.faction.FactionManager.isWildWerewolfNeutral(p)
                            && this.getLastHurtByMob() != p) {
                        return false;
                    }
                    if (!(this instanceof NyxarBossEntity)
                            && com.wereworld.event.SpecialGearHandler.hasFullWerewolfLightArmor(p)
                            && this.getLastHurtByMob() != p) {
                        return false;
                    }
                    return !this.shouldFearAlphaPlayer(p);
                }));
    }

    public boolean isImmuneToSilver() {
        return false;
    }

    public boolean avoidsWolfsbane() {
        return true;
    }

    public boolean shouldFearAlphaPlayer(Player p) {
        if (this instanceof AlphaWerewolfEntity || this instanceof NyxarBossEntity || this instanceof DruidWerewolfEntity) {
            return false;
        }
        var pd = p.getPersistentData();
        if (!pd.getBooleanOr("wereworld_is_alpha", false) || !pd.getBooleanOr("wereworld_transformed", false)) {
            return false;
        }
        if (this.level().isClientSide()) return false;
        var box = p.getBoundingBox().inflate(24.0);
        var nearby = this.level().getEntitiesOfClass(WerewolfEntity.class, box,
                w -> w.isAlive() && !(w instanceof NyxarBossEntity));
        int normalCount = 0;
        for (WerewolfEntity w : nearby) {
            if (w instanceof AlphaWerewolfEntity) {
                return false; // Acompañados de un Alfa salvaje -> sin miedo
            }
            if (!(w instanceof DruidWerewolfEntity)) {
                normalCount++;
            }
        }
        return normalCount < 3;
    }

    private static class AvoidAlphaPlayerGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private final WerewolfEntity mob;
        private final double detectRadius;
        private final double fleeSpeed;
        private Player fearedAlpha;

        public AvoidAlphaPlayerGoal(WerewolfEntity mob, double detectRadius, double fleeSpeed) {
            this.mob = mob;
            this.detectRadius = detectRadius;
            this.fleeSpeed = fleeSpeed;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (mob instanceof AlphaWerewolfEntity || mob instanceof NyxarBossEntity || mob instanceof DruidWerewolfEntity) {
                return false;
            }
            if (com.wereworld.performance.MobPerformanceManager.isHibernated(mob)) {
                return false;
            }
            if ((mob.tickCount + mob.getId()) % 10 != 0) {
                return false;
            }
            Player nearest = mob.level().getNearestPlayer(mob, detectRadius);
            if (nearest != null && mob.shouldFearAlphaPlayer(nearest)) {
                this.fearedAlpha = nearest;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return fearedAlpha != null && fearedAlpha.isAlive()
                    && mob.distanceToSqr(fearedAlpha) < detectRadius * detectRadius
                    && mob.shouldFearAlphaPlayer(fearedAlpha)
                    && !mob.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (fearedAlpha != null) {
                if (mob.getTarget() == fearedAlpha) {
                    mob.setTarget(null);
                }
                var away = mob.position().subtract(fearedAlpha.position());
                var dir = away.horizontalDistanceSqr() > 0.01
                        ? new net.minecraft.world.phys.Vec3(away.x, 0, away.z).normalize()
                        : new net.minecraft.world.phys.Vec3(1, 0, 0);
                mob.getNavigation().moveTo(mob.getX() + dir.x * 16.0, mob.getY(), mob.getZ() + dir.z * 16.0, fleeSpeed);
            }
        }

        @Override
        public void stop() {
            this.fearedAlpha = null;
        }
    }

    private static class AvoidWolfsbaneGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private final WerewolfEntity mob;
        private final double detectRadius;
        private final double fleeSpeed;
        private net.minecraft.world.phys.Vec3 fleeTarget;

        public AvoidWolfsbaneGoal(WerewolfEntity mob, double detectRadius, double fleeSpeed) {
            this.mob = mob;
            this.detectRadius = detectRadius;
            this.fleeSpeed = fleeSpeed;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!mob.avoidsWolfsbane() || com.wereworld.performance.MobPerformanceManager.isHibernated(mob)) {
                return false;
            }
            // Reducido 1:8 (de cada 10 ticks a cada 80 ticks) y solo si el mob está activo cerca de un jugador
            if ((mob.tickCount + mob.getId()) % 80 != 0) {
                return false;
            }
            if (mob.level().getNearestPlayer(mob, 40.0) == null) {
                return false;
            }
            net.minecraft.world.phys.Vec3 threatPos = findNearestWolfsbaneThreat();
            if (threatPos == null) {
                return false;
            }
            net.minecraft.world.phys.Vec3 away = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(mob, 12,
                    5, threatPos);
            if (away == null) {
                return false;
            }
            this.fleeTarget = away;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !mob.getNavigation().isDone() && mob.avoidsWolfsbane();
        }

        @Override
        public void start() {
            if (this.fleeTarget != null) {
                mob.setTarget(null);
                mob.getNavigation().moveTo(this.fleeTarget.x, this.fleeTarget.y, this.fleeTarget.z, this.fleeSpeed);
            }
        }

        private net.minecraft.world.phys.Vec3 findNearestWolfsbaneThreat() {
            // 1. Jugador sosteniendo Wolfsbane en mano
            Player nearestPlayer = mob.level().getNearestPlayer(mob, this.detectRadius);
            if (nearestPlayer != null && (nearestPlayer.getMainHandItem().is(ModItems.WOLFSBANE.get())
                    || nearestPlayer.getOffhandItem().is(ModItems.WOLFSBANE.get()))) {
                return nearestPlayer.position();
            }
            // 2. Bloques de Wolfsbane plantados en el entorno inmediato (con corte temprano)
            net.minecraft.core.BlockPos origin = mob.blockPosition();
            int r = Math.min(6, (int) this.detectRadius);
            net.minecraft.core.BlockPos best = null;
            double bestDist = Double.MAX_VALUE;
            for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(
                    origin.offset(-r, -1, -r), origin.offset(r, 1, r))) {
                if (mob.level().getBlockState(pos).is(com.wereworld.registry.ModBlocks.WOLFSBANE.get())) {
                    double d = pos.distSqr(origin);
                    if (d < bestDist) {
                        bestDist = d;
                        best = pos.immutable();
                        if (d <= 9.0) {
                            break;
                        }
                    }
                }
            }
            return best != null ? net.minecraft.world.phys.Vec3.atCenterOf(best) : null;
        }
    }

    public void applyDifficultyScaling(Difficulty diff) {
        switch (diff) {
            case EASY -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(16.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(3.0D);
                this.infectionChance = 0.08F; // 8%
            }
            case NORMAL -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(26.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5.5D);
                this.infectionChance = 0.24F; // 24%
            }
            case HARD -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(42.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(7.5D);
                this.infectionChance = 0.35F; // 35%
            }
            default -> {
            }
        }
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide() && com.wereworld.performance.MobPerformanceManager.isHibernated(this)) {
            return;
        }

        int eat = this.getEatTicks();
        if (eat > 0) {
            if (!this.level().isClientSide()) {
                this.setEatTicks(eat - 1);
                if (eat % 6 == 0) {
                    this.playSound(SoundEvents.GENERIC_EAT.value(), 0.9F, 0.85F + this.random.nextFloat() * 0.2F);
                }
                if (eat == 1) {
                    this.heal(6.0F);
                }
            }
        } else if (!this.level().isClientSide() && (this.tickCount + this.getId()) % 160 == 0 && this.getTarget() == null
                && this.getHealth() < this.getMaxHealth()) {
            // Si está herido fuera de combate, saca un trozo de carne y lo mastica entre
            // sus manos para curarse
            this.setEatTicks(60);
        }

        // Modificador Nocturno: Furia de la Noche (solo se aplica/retira cuando cambia el estado día/noche)
        if (!this.level().isClientSide() && (this.tickCount + this.getId()) % 20 == 0) {
            boolean isNight = this.level().getSkyDarken() >= 4;
            var speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr != null) {
                boolean hasMod = speedAttr.hasModifier(NIGHT_SPEED_MODIFIER_ID);
                if (isNight && !hasMod) {
                    speedAttr.addPermanentModifier(new AttributeModifier(NIGHT_SPEED_MODIFIER_ID, 0.35D,
                            AttributeModifier.Operation.ADD_VALUE));
                } else if (!isNight && hasMod) {
                    speedAttr.removeModifier(NIGHT_SPEED_MODIFIER_ID);
                }
            }

            var armorAttr = this.getAttribute(Attributes.ARMOR);
            if (armorAttr != null) {
                boolean hasMod = armorAttr.hasModifier(NIGHT_ARMOR_MODIFIER_ID);
                if (isNight && !hasMod) {
                    armorAttr.addPermanentModifier(new AttributeModifier(NIGHT_ARMOR_MODIFIER_ID, 8.0D,
                            AttributeModifier.Operation.ADD_VALUE));
                } else if (!isNight && hasMod) {
                    armorAttr.removeModifier(NIGHT_ARMOR_MODIFIER_ID);
                }
            }
        }

        // Baile de manada por tocadiscos cercano o activación aleatoria
        if (!this.level().isClientSide()) {
            if (this.getTarget() != null || this.isAggressive()) {
                this.danceTicks = 0;
                if (this.isDancing()) {
                    this.setDancing(false);
                }
            } else {
                if (this.tickCount % 20 == 0 && hasPlayingJukeboxNearby()) {
                    this.danceTicks = Math.max(this.danceTicks, 60);
                } else if (this.tickCount % 200 == 0 && this.danceTicks <= 0 && this.random.nextFloat() < 0.04F) {
                    var pack = this.level().getEntitiesOfClass(WerewolfEntity.class, this.getBoundingBox().inflate(12.0));
                    if (pack.size() >= 2) {
                        for (WerewolfEntity member : pack) {
                            if (member.getTarget() == null && !member.isAggressive()) {
                                member.triggerDance(120);
                            }
                        }
                    }
                }
                if (this.danceTicks > 0) {
                    this.danceTicks--;
                    if (!this.isDancing()) {
                        this.setDancing(true);
                    }
                } else if (this.isDancing()) {
                    this.setDancing(false);
                }
            }
        }
    }

    private boolean hasPlayingJukeboxNearby() {
        Set<BlockPos> tracked = ACTIVE_JUKEBOXES.get(this.level().dimension());
        if (tracked == null || tracked.isEmpty()) {
            return false;
        }
        BlockPos origin = this.blockPosition();
        Iterator<BlockPos> it = tracked.iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next();
            if (!this.level().isLoaded(pos)) {
                continue;
            }
            var state = this.level().getBlockState(pos);
            if (!state.is(Blocks.JUKEBOX) || !state.getValue(JukeboxBlock.HAS_RECORD)) {
                it.remove();
                continue;
            }
            if (pos.distSqr(origin) <= 100.0D) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof Player player) {
            // 1. Probabilidad de aplicar infección
            if (this.random.nextFloat() < this.infectionChance) {
                // Verificar si tiene inmunidad conferida por la Poción de Resistencia
                if (!player.hasEffect(ModMobEffects.LYCANTHROPY_RESISTANCE)
                        && !com.wereworld.lycanthropy.LycanthropyManager.isLycanthrope(player)) {
                    if (!player.hasEffect(ModMobEffects.LYCANTHROPY_INFECTION)) {
                        player.addEffect(new MobEffectInstance(ModMobEffects.LYCANTHROPY_INFECTION, 18000, 0)); // 15
                                                                                                                // min =
                                                                                                                // 18000
                                                                                                                // ticks
                        player.sendSystemMessage(Component.translatable("message.wereworld.infected_by_bite"));
                    }
                }
            }

            // 2. Reducción de durabilidad en x2 de armadura y escudo del jugador si el
            // material NO es Wolfita
            damagePlayerEquipment(player);
        }
        if (hurt && target instanceof LivingEntity livingTarget && !livingTarget.isAlive()) {
            // Al abatir una presa, el licántropo devora y mastica durante 3 segundos (60
            // ticks)
            this.setEatTicks(60);
        }
        return hurt;
    }

    private void damagePlayerEquipment(Player player) {
        // Reducción al escudo
        if (player.isBlocking()) {
            ItemStack useItem = player.getUseItem();
            if (!useItem.isEmpty() && !isWolfiteItem(useItem)) {
                useItem.hurtAndBreak(2, player,
                        player.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                                ? EquipmentSlot.MAINHAND
                                : EquipmentSlot.OFFHAND);
            }
        }

        // Reducción a las piezas de armadura
        for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET }) {
            ItemStack armor = player.getItemBySlot(slot);
            if (!armor.isEmpty() && !isWolfiteItem(armor) && armor.isDamageableItem()) {
                armor.hurtAndBreak(2, player, slot);
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity livingAttacker) {
            ItemStack weapon = livingAttacker.getMainHandItem();

            // Interacción 1: Herramientas de PLATA (x2.5 de daño + veneno de plata 2.5
            // corazones/s)
            if (isSilverItem(weapon) && !this.isImmuneToSilver()) {
                amount *= 2.5F;
                this.addEffect(new MobEffectInstance(ModMobEffects.SILVER_POISON, 200, 0)); // 10s a 5.0 HP/s (2.5
                                                                                            // corazones/s)
                level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + this.getBbHeight() * 0.5,
                        this.getZ(), 8, 0.3, 0.3, 0.3, 0.1);
            }
            // Interacción 2: Herramientas de WOLFITA (x2.5 de daño + -25% de velocidad)
            else if (isWolfiteItem(weapon)) {
                amount *= 2.5F;
                this.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1)); // -25% de velocidad por 5 segundos
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + this.getBbHeight() * 0.5,
                        this.getZ(), 10, 0.3, 0.3, 0.3, 0.1);
            }
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        // Drop de 1 a 5 de cuero
        int leatherCount = 1 + this.random.nextInt(5);
        this.spawnAtLocation(level, new ItemStack(Items.LEATHER, leatherCount));

        // Drop de Restos de Licántropo (1 a 2)
        int remainsCount = 1 + (this.random.nextBoolean() ? 1 : 0);
        this.spawnAtLocation(level, new ItemStack(ModItems.WEREWOLF_REMAINS.get(), remainsCount));

        // Drop de Carne de Licántropo común (1 a 2) para licántropos normales (los Alfa
        // sueltan su propia variante)
        if (!(this instanceof AlphaWerewolfEntity)) {
            int meatCount = 1 + this.random.nextInt(2);
            this.spawnAtLocation(level, new ItemStack(ModItems.WEREWOLF_MEAT.get(), meatCount));
        }
    }

    protected boolean isSilverItem(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        String id = stack.getItem().getDescriptionId().toLowerCase();
        return id.contains("silver") || stack.is(ModItems.SILVER_INGOT.get());
    }

    protected boolean isWolfiteItem(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        String id = stack.getItem().getDescriptionId().toLowerCase();
        return id.contains("wolfite");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isAggressive()
                ? com.wereworld.registry.ModSounds.WEREWOLF_VIOLENT_HOWL.get()
                : com.wereworld.registry.ModSounds.WEREWOLF_VIOLENT_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return com.wereworld.registry.ModSounds.WEREWOLF_VIOLENT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.wereworld.registry.ModSounds.WEREWOLF_VIOLENT_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.6F; // Pitch grave para sonar monstruoso y corpulento
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("movement", 4, state -> {
            if (this.isSleeping()) {
                return state.setAndContinue(ANIM_SLEEP);
            }
            if (this.isDancing() || (this.level().isClientSide()
                    && com.wereworld.network.SyncDancePayload.isEntityDancingClient(this.getId(), this.level().getGameTime()))) {
                return state.setAndContinue(ANIM_DANCE);
            }
            if (this.isEatingFood()) {
                return state.setAndContinue((this.getId() & 1) == 0 ? ANIM_EAT : ANIM_EAT_ONE_HAND);
            }
            if (this.isInWater() && !this.onGround()) {
                return state.setAndContinue(ANIM_SWIM);
            }
            if (state.isMoving() || (this.isNoAi() && (this.isAggressive() || this.isSprinting()))) {
                if (this.isAggressive() || this.isSprinting()) {
                    return state.setAndContinue(ANIM_SPRINT);
                }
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
