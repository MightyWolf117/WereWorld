package com.wereworld.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animatable.manager.AnimatableManager;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NyxarBossEntity extends AlphaWerewolfEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.nyxar.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.nyxar.walk");
    private static final RawAnimation ANIM_SPRINT = RawAnimation.begin().thenLoop("animation.nyxar.sprint");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.nyxar.attack");
    private static final RawAnimation ANIM_ROAR = RawAnimation.begin().thenPlay("animation.nyxar.roar");
    private static final RawAnimation ANIM_SUMMON = RawAnimation.begin().thenPlay("animation.nyxar.summon");

    public static final double ARENA_RADIUS = 42.0D;
    private static final List<Item> PHASE3_BLOCKED_ITEMS = List.of(
            Items.ENDER_PEARL,
            Items.SPLASH_POTION,
            Items.LINGERING_POTION,
            Items.POTION,
            Items.BOW,
            Items.CROSSBOW,
            Items.SNOWBALL,
            Items.EGG,
            Items.WIND_CHARGE,
            Items.TRIDENT
    );

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            this.getUUID(),
            Component.translatable("entity.wereworld.nyxar_boss"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private int currentPhase = 1;
    private int rangedAttackCooldown = 40;
    private int summonCooldown = 100;
    private int bleedRefreshCooldown = 0;
    private int phase4TickCounter = 0;
    private boolean phase4PurgeDone = false;
    private final Set<UUID> disabledPetIds = new HashSet<>();
    private final Set<UUID> phase3AffectedPlayers = new HashSet<>();

    public NyxarBossEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 250;
        this.setPersistenceRequired();
        this.bossEvent.setDarkenScreen(true);
        this.bossEvent.setCreateWorldFog(true);
    }

    public static AttributeSupplier.Builder createNyxarAttributes() {
        return AlphaWerewolfEntity.createAlphaAttributes()
                .add(Attributes.MAX_HEALTH, 240.0D) // Doble de vida de un Alfa
                .add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    public void applyDifficultyScaling(Difficulty diff) {
        switch (diff) {
            case EASY -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(160.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(14.0D);
            }
            case NORMAL -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(240.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(22.0D);
            }
            case HARD -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(360.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(28.0D);
            }
            default -> {}
        }
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public boolean isImmuneToSilver() {
        return true; // Totalmente inmune a los efectos de la plata
    }

    @Override
    public boolean avoidsWolfsbane() {
        return false; // No huye del Wolfsbane
    }

    public int getPhase() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        if (ratio > 0.70F) return 1;
        if (ratio > 0.40F) return 2;
        if (ratio > 0.10F) return 3;
        return 4;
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

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || this.getPersistentData().getBooleanOr("wereworld_visual_preview", false)) {
            return;
        }
        ServerLevel sl = (ServerLevel) this.level();

        // Actualizar barra de jefe y detectar transiciones de fase
        this.bossEvent.setProgress(this.getHealth() / Math.max(1.0F, this.getMaxHealth()));
        int newPhase = getPhase();
        if (newPhase != this.currentPhase) {
            onPhaseTransition(sl, this.currentPhase, newPhase);
            this.currentPhase = newPhase;
        }

        // Inmunidad absoluta a Veneno de Plata si alguien intenta aplicarlo por poción
        if (this.hasEffect(ModMobEffects.SILVER_POISON)) {
            this.removeEffect(ModMobEffects.SILVER_POISON);
        }

        switch (this.currentPhase) {
            case 1 -> tickPhase1(sl);
            case 2 -> tickPhase2(sl);
            case 3 -> tickPhase3(sl);
            case 4 -> tickPhase4(sl);
        }

        if (this.getTarget() != null && this.getTarget().isAlive()) {
            if (this.tickCount % 500 == 200) {
                triggerNyxarRoar(sl);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("movement", 4, state -> {
            if (state.isMoving()) {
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
        controllers.add(new AnimationController<>("action", 2, state -> PlayState.STOP)
                .triggerableAnim("roar", ANIM_ROAR)
                .triggerableAnim("summon", ANIM_SUMMON));
    }

    private void triggerNyxarRoar(ServerLevel sl) {
        this.triggerAnim("action", "roar");
        sl.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.8F, 0.72F);
        sl.playSound(null, this.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.6F, 0.85F);
        sl.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 3.0, this.getZ(), 4, 0.5, 0.6, 0.5, 0.0);
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 2.5, this.getZ(), 45, 2.5, 1.5, 2.5, 0.12);
        for (ServerPlayer sp : sl.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(36.0))) {
            boolean forcedHuman = false;
            if (com.wereworld.lycanthropy.LycanthropyManager.isLycanthrope(sp)
                    && com.wereworld.lycanthropy.LycanthropyManager.isTransformed(sp)) {
                sp.getPersistentData().putBoolean("wereworld_transformed", false);
                sp.getPersistentData().putBoolean("wereworld_brutal_sprint", false);
                com.wereworld.lycanthropy.LycanthropyManager.applyAttributes(sp);
                forcedHuman = true;
            }
            com.wereworld.network.BossRoarEffectPayload.send(sp, 50, 5,
                    forcedHuman ? "👁 ¡Rugido de Nyxar: Forma Humana Forzada!" : "👁 ¡Rugido de Nyxar!",
                    0xA855F7);
        }
    }

    private void onPhaseTransition(ServerLevel level, int oldPhase, int newPhase) {
        if (oldPhase == 3 && newPhase != 3) {
            clearPhase3Cooldowns(level);
        }

        level.playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5F, 0.7F);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 2.5, this.getZ(), 50, 1.5, 1.5, 1.5, 0.1);

        String key = switch (newPhase) {
            case 2 -> "message.wereworld.nyxar_phase_2";
            case 3 -> "message.wereworld.nyxar_phase_3";
            case 4 -> "message.wereworld.nyxar_phase_4";
            default -> "message.wereworld.nyxar_phase_1";
        };
        for (ServerPlayer sp : this.bossEvent.getPlayers()) {
            sp.sendSystemMessage(Component.translatable(key));
        }

        if (newPhase == 2) {
            applyArenaBleeding(level);
        } else if (newPhase == 4) {
            executePhase4Purge(level);
        }
        triggerNyxarRoar(level);
    }

    // FASE 1 (>70% HP): Ataques a distancia e invocación de licántropos al 33% de sus stats originales
    private void tickPhase1(ServerLevel level) {
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            double dist = this.distanceTo(target);
            // Mantener distancia preferente en Fase 1
            if (dist < 10.0D) {
                this.getNavigation().stop();
            }
            if (this.rangedAttackCooldown > 0) {
                this.rangedAttackCooldown--;
            } else if (dist <= 36.0D) {
                fireCursedSilverBolt(level, target);
                this.rangedAttackCooldown = 45;
            }
        }

        if (this.summonCooldown > 0) {
            this.summonCooldown--;
        } else if (target != null) {
            AABB box = this.getBoundingBox().inflate(ARENA_RADIUS);
            long existingMinions = level.getEntitiesOfClass(WerewolfEntity.class, box,
                    w -> w != this && w.getPersistentData().getBooleanOr("wereworld_nyxar_minion", false)).size();
            if (existingMinions < 4) {
                summonWeakenedWerewolf(level);
            }
            this.summonCooldown = 140;
        }
    }

    private void fireCursedSilverBolt(ServerLevel level, LivingEntity target) {
        Vec3 start = new Vec3(this.getX(), this.getY() + 3.2, this.getZ());
        Vec3 end = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
        Vec3 dir = end.subtract(start);
        int steps = Math.max(8, (int) (dir.length() * 2));
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3 p = start.add(dir.scale(t));
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.01);
            level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
        level.playSound(null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.2F, 0.6F);
        target.hurtServer(level, this.damageSources().mobAttack(this), 8.0F);
    }

    private void summonWeakenedWerewolf(ServerLevel level) {
        this.triggerAnim("action", "summon");
        WerewolfEntity minion = ModEntities.WEREWOLF.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if (minion == null) return;
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double rx = this.getX() + Math.cos(angle) * 4.5;
        double rz = this.getZ() + Math.sin(angle) * 4.5;
        minion.setPos(rx, this.getY(), rz);
        minion.getPersistentData().putBoolean("wereworld_nyxar_minion", true);

        // Solo el 33% de las estadísticas originales del Mob
        var hpAttr = minion.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(Math.max(4.0D, hpAttr.getBaseValue() * 0.33D));
            minion.setHealth(minion.getMaxHealth());
        }
        var atkAttr = minion.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) {
            atkAttr.setBaseValue(Math.max(1.5D, atkAttr.getBaseValue() * 0.33D));
        }
        var spdAttr = minion.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spdAttr != null) {
            spdAttr.setBaseValue(spdAttr.getBaseValue() * 0.85D);
        }
        if (this.getTarget() != null) {
            minion.setTarget(this.getTarget());
        }
        level.addFreshEntity(minion);
        level.sendParticles(ParticleTypes.SMOKE, rx, this.getY() + 1.0, rz, 15, 0.4, 0.8, 0.4, 0.05);
    }

    // FASE 2 (40%–70% HP): Aplica Sangrado a todas las demás entidades en el sitio menos a sí mismo
    private void tickPhase2(ServerLevel level) {
        if (this.bleedRefreshCooldown > 0) {
            this.bleedRefreshCooldown--;
        } else {
            applyArenaBleeding(level);
            this.bleedRefreshCooldown = 220;
        }
    }

    private void applyArenaBleeding(ServerLevel level) {
        AABB arena = this.getBoundingBox().inflate(ARENA_RADIUS);
        List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, arena,
                e -> e != this && e.isAlive());
        for (LivingEntity victim : victims) {
            victim.addEffect(new MobEffectInstance(ModMobEffects.BLEEDING, 200, 0)); // 10 segundos
            victim.getPersistentData().putString("wereworld_bleed_source", this.getStringUUID());
            victim.getPersistentData().putFloat("wereworld_bleed_accumulated", 0.0F);
        }
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.4F, 0.45F);
    }

    // FASE 3 (10%–40% HP): Anula proyectiles y bloquea cooldown de pociones/perlas/proyectiles hasta siguiente fase
    private void tickPhase3(ServerLevel level) {
        AABB arena = this.getBoundingBox().inflate(ARENA_RADIUS);

        // Anular cualquier proyectil en vuelo dentro de la arena
        List<Projectile> projectiles = level.getEntitiesOfClass(Projectile.class, arena);
        for (Projectile proj : projectiles) {
            level.sendParticles(ParticleTypes.SMOKE, proj.getX(), proj.getY(), proj.getZ(), 5, 0.1, 0.1, 0.1, 0.02);
            proj.discard();
        }

        // Fijar cooldown infinito mientras dure la Fase 3 a proyectiles, pociones y perlas de Ender
        if (this.tickCount % 10 == 0) {
            List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, arena);
            for (ServerPlayer sp : players) {
                this.phase3AffectedPlayers.add(sp.getUUID());
                for (Item item : PHASE3_BLOCKED_ITEMS) {
                    sp.getCooldowns().addCooldown(new ItemStack(item), 999999);
                }
            }
        }
    }

    private void clearPhase3Cooldowns(ServerLevel level) {
        for (UUID pid : this.phase3AffectedPlayers) {
            Player p = level.getServer().getPlayerList().getPlayer(pid);
            if (p != null) {
                for (Item item : PHASE3_BLOCKED_ITEMS) {
                    p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(new ItemStack(item)));
                }
            }
        }
        this.phase3AffectedPlayers.clear();
    }

    // FASE 4 (<=10% HP): Purga de arena, mascotas con IA apagada, 10% durabilidad restante (mín 1) y fuego exclusivo
    private void executePhase4Purge(ServerLevel level) {
        if (this.phase4PurgeDone) return;
        this.phase4PurgeDone = true;

        AABB arena = this.getBoundingBox().inflate(ARENA_RADIUS);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, arena, e -> e != this);
        for (LivingEntity e : entities) {
            if (e instanceof Player) {
                continue;
            }
            if (e instanceof TamableAnimal pet && pet.isTame()) {
                pet.setNoAi(true);
                this.disabledPetIds.add(pet.getUUID());
                level.sendParticles(ParticleTypes.ENCHANT, pet.getX(), pet.getY() + 0.5, pet.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
            } else {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, e.getX(), e.getY() + 0.5, e.getZ(), 8, 0.3, 0.3, 0.3, 0.05);
                e.discard();
            }
        }
    }

    private void tickPhase4(ServerLevel level) {
        this.phase4TickCounter++;
        AABB arena = this.getBoundingBox().inflate(ARENA_RADIUS);

        // Cada 40 ticks (2s): dañar durabilidad de herramientas equipadas y armaduras un 10% de la restante, hasta quedar en 1
        if (this.phase4TickCounter % 40 == 0) {
            List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, arena, LivingEntity::isAlive);
            for (ServerPlayer sp : players) {
                corrodeItemBy10Percent(sp.getMainHandItem());
                corrodeItemBy10Percent(sp.getOffhandItem());
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    corrodeItemBy10Percent(sp.getItemBySlot(slot));
                }
            }
        }

        // Cada 20 ticks: llenar la zona con bloques de fuego que solo afectan al jugador y al Boss
        if (this.phase4TickCounter % 20 == 0) {
            for (int i = 0; i < 6; i++) {
                int fx = this.getBlockX() + this.random.nextInt(19) - 9;
                int fz = this.getBlockZ() + this.random.nextInt(19) - 9;
                int fy = this.getBlockY() + this.random.nextInt(5) - 2;
                BlockPos fpos = new BlockPos(fx, fy, fz);
                if (level.getBlockState(fpos).isAir() && level.getBlockState(fpos.below()).isSolidRender()) {
                    level.setBlock(fpos, Blocks.FIRE.defaultBlockState(), 3);
                }
            }
        }
    }

    private static void corrodeItemBy10Percent(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return;
        int max = stack.getMaxDamage();
        int curDamage = stack.getDamageValue();
        int remaining = max - curDamage;
        if (remaining <= 1) return;
        int loss = Math.max(1, (int) Math.ceil(remaining * 0.10F));
        int newDamage = Math.min(max - 1, curDamage + loss);
        stack.setDamageValue(newDamage);
    }

    public void restoreDisabledPets(ServerLevel level) {
        for (UUID petId : this.disabledPetIds) {
            Entity ent = level.getEntity(petId);
            if (ent instanceof TamableAnimal pet) {
                pet.setNoAi(false);
            }
        }
        this.disabledPetIds.clear();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // En Fase 3: inmune a todo daño a distancia / proyectiles (solo cuerpo a cuerpo)
        if (this.currentPhase == 3) {
            if (source.is(DamageTypeTags.IS_PROJECTILE) || source.getDirectEntity() instanceof Projectile) {
                level.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 1.0F, 0.8F);
                return false;
            }
        }
        // En Fase 4: el fuego maldito también afecta al Boss (ignora su fireImmune parcial en Fase 4)
        if (this.currentPhase == 4 && source.is(DamageTypeTags.IS_FIRE)) {
            this.setHealth(Math.max(1.0F, this.getHealth() - Math.min(2.0F, amount)));
            return true;
        }
        // Pasiva Plata Maldita: Nyxar no puede recibir más del 25% de su vida máxima en un único golpe,
        // efecto mágico o daño ambiental (solo comandos como /kill pueden superarlo).
        if (!source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) {
            float cap = this.getMaxHealth() * 0.25F;
            if (amount > cap) {
                amount = cap;
            }
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void die(DamageSource cause) {
        if (this.level() instanceof ServerLevel sl) {
            clearPhase3Cooldowns(sl);
            restoreDisabledPets(sl);
        }
        this.bossEvent.removeAllPlayers();
        super.die(cause);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.level() instanceof ServerLevel sl) {
            clearPhase3Cooldowns(sl);
            restoreDisabledPets(sl);
        }
        this.bossEvent.removeAllPlayers();
        super.remove(reason);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        int fragments = 1 + this.random.nextInt(2);
        // Pasiva Plata Maldita: +500% de botín (x6) si se derrota durante la Luna Roja
        if (com.wereworld.event.RedMoonManager.isRedMoonActive(level)) {
            fragments *= 6;
        }
        this.spawnAtLocation(level, new ItemStack(ModItems.ARCANE_ENERGY_FRAGMENT.get(), fragments));
    }

    @Override
    public float getVoicePitch() {
        return 0.35F;
    }
}
