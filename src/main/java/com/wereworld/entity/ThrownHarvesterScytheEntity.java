package com.wereworld.entity;

import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Proyectil de Guadaña de Cosechador:
 * - Gira en el aire infligiendo daño por cada tick válido a las entidades que toca.
 * - Vuela hasta 10 bloques si no choca con ningún bloque, gira en el último punto 3 segundos (60 ticks)
 *   y regresa al slot original de la hotbar del jugador (o al primer slot disponible).
 */
public class ThrownHarvesterScytheEntity extends ThrowableItemProjectile {

    private Vec3 startPos;
    private int originSlot = 0;
    private int hoverTicks = -1; // -1 = volando, 0..maxHoverTicks = girando en último punto, >= maxHoverTicks = regresando
    private int maxHoverTicks = 60;
    private boolean returning = false;

    public ThrownHarvesterScytheEntity(EntityType<? extends ThrownHarvesterScytheEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public ThrownHarvesterScytheEntity(Level level, LivingEntity owner, ItemStack stack, int originSlot) {
        super(ModEntities.THROWN_HARVESTER_SCYTHE.get(), owner, level, stack.copyWithCount(1));
        this.setNoGravity(true);
        this.startPos = owner.getEyePosition();
        this.originSlot = originSlot;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.HARVESTER_SCYTHE.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (this.startPos == null) this.startPos = this.position();

        boolean hasBloodHarvest = com.wereworld.enchantment.ModEnchantments.getLevel(
                sl, this.getItem(), com.wereworld.enchantment.ModEnchantments.BLOOD_HARVEST) > 0;
        boolean hitAnyThisTick = false;

        // Dañar en cada tick válido (cuando hurtTime <= 2) a entidades tocadas
        for (LivingEntity target : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.25),
                e -> e.isAlive() && e != this.getOwner())) {
            if (target.hurtTime <= 2) {
                if (hasBloodHarvest && this.getOwner() instanceof net.minecraft.server.level.ServerPlayer sp) {
                    var profile = com.wereworld.rpg.RpgStatsManager.getProfile(sp);
                    float atk = (float) Math.max(8.0, sp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
                    if (sp.hasEffect(com.wereworld.registry.ModMobEffects.BLOODY_BATTLE)) {
                        atk *= 1.25F;
                    }
                    boolean isCrit = sp.getRandom().nextDouble() * 100.0 < profile.getFinalCritChance();
                    if (isCrit) {
                        atk *= (float) (1.0 + profile.getFinalCritDamage() / 100.0);
                        sl.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.3, 0.4, 0.3, 0.08);
                    }
                    target.hurtServer(sl, sp.damageSources().playerAttack(sp), atk);
                    this.getItem().hurtEnemy(target, sp);
                    sl.sendParticles(ParticleTypes.CRIMSON_SPORE, target.getX(), target.getY() + 1.0, target.getZ(), 8, 0.3, 0.4, 0.3, 0.04);
                } else {
                    target.hurtServer(sl, this.damageSources().thrown(this, this.getOwner()), 8.0F);
                }
                hitAnyThisTick = true;
            }
        }

        if (hasBloodHarvest && hitAnyThisTick) {
            this.maxHoverTicks += 100; // +5 segundos por golpe (una sola vez por tick de golpe)
            if (this.getOwner() instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.wereworld.network.StatusAlertPayload.send(sp, "blood_harvest", "✦ Cosecha Sangrienta (+5s Giro)", 0xDC2626, 2200);
            }
        }

        if (this.tickCount % 2 == 0) {
            sl.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY(), this.getZ(), 1, 0.2, 0.1, 0.2, 0.0);
        }

        if (!returning) {
            if (hoverTicks < 0) {
                if (this.position().distanceTo(this.startPos) >= 10.0) {
                    this.hoverTicks = 0;
                    this.setDeltaMovement(Vec3.ZERO);
                }
            } else {
                this.setDeltaMovement(Vec3.ZERO);
                this.hoverTicks++;
                if (this.hoverTicks >= this.maxHoverTicks) { // 3s base + 5s por golpe con Cosecha Sangrienta
                    this.returning = true;
                }
            }
        } else {
            if (this.getOwner() instanceof Player owner && owner.isAlive()) {
                Vec3 toOwner = owner.getEyePosition().subtract(this.position());
                double dist = toOwner.length();
                if (dist < 1.8) {
                    returnToOwnerSlot(sl, owner);
                    this.discard();
                    return;
                }
                this.setDeltaMovement(toOwner.normalize().scale(1.25));
            } else {
                this.spawnAtLocation(sl, this.getItem());
                this.discard();
            }
        }
    }

    private void returnToOwnerSlot(ServerLevel sl, Player owner) {
        ItemStack stack = this.getItem();
        var inv = owner.getInventory();
        if (originSlot >= 0 && originSlot < inv.getContainerSize() && inv.getItem(originSlot).isEmpty()) {
            inv.setItem(originSlot, stack);
            return;
        }
        // Primer slot más cercano disponible en hotbar (0..8) o inventario (9..35)
        for (int i = 0; i < 36; i++) {
            if (inv.getItem(i).isEmpty()) {
                inv.setItem(i, stack);
                return;
            }
        }
        owner.spawnAtLocation(sl, stack);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!returning && hoverTicks < 0) {
            this.hoverTicks = 0;
            this.setDeltaMovement(Vec3.ZERO);
        }
    }
}
