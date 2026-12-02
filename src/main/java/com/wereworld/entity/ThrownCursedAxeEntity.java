package com.wereworld.entity;

import com.wereworld.dungeon.DungeonProtectionManager;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

/**
 * Hacha de Guerrero Maldito lanzada:
 * - Explosión del radio de un Creeper cargado (6.0F), respetando dungeons protegidas.
 * - Quema el 90% de la vida máxima de todos los mobs alcanzados por la explosión.
 */
public class ThrownCursedAxeEntity extends ThrowableItemProjectile {

    public ThrownCursedAxeEntity(EntityType<? extends ThrownCursedAxeEntity> type, Level level) {
        super(type, level);
    }

    public ThrownCursedAxeEntity(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.THROWN_CURSED_AXE.get(), owner, level, stack.copy());
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.CURSED_WARRIOR_AXE.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(this.level() instanceof ServerLevel sl)) return;

        boolean isProtected = DungeonProtectionManager.isProtected(sl, this.blockPosition());
        Level.ExplosionInteraction interaction = isProtected
                ? Level.ExplosionInteraction.NONE
                : Level.ExplosionInteraction.MOB;

        sl.explode(this.getOwner(), this.getX(), this.getY(), this.getZ(), 6.0F, false, interaction);
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(), this.getZ(), 45, 2.5, 1.5, 2.5, 0.15);

        AABB blast = new AABB(this.blockPosition()).inflate(6.5);
        for (LivingEntity target : sl.getEntitiesOfClass(LivingEntity.class, blast, e -> e.isAlive() && e != this.getOwner())) {
            float burn90 = Math.max(1.0F, target.getMaxHealth() * 0.90F);
            target.hurtServer(sl, this.damageSources().explosion(this, this.getOwner()), burn90);
            target.igniteForSeconds(6.0F);
        }

        // Clavar el hacha 3D en el bloque si impactó un bloque reemplazable, orientándola según la dirección
        boolean lodged = false;
        if (result instanceof net.minecraft.world.phys.BlockHitResult bhr) {
            net.minecraft.core.BlockPos placePos = bhr.getBlockPos().relative(bhr.getDirection());
            if (sl.getBlockState(placePos).canBeReplaced()) {
                sl.setBlock(placePos,
                        com.wereworld.registry.ModBlocks.LODGED_CURSED_AXE.get().defaultBlockState()
                                .setValue(com.wereworld.block.LodgedCursedAxeBlock.FACING, bhr.getDirection()),
                        3);
                lodged = true;
            }
        }
        if (!lodged) {
            ItemStack stack = this.getItem();
            if (this.getOwner() instanceof net.minecraft.world.entity.player.Player player) {
                if (!player.getInventory().add(stack)) {
                    player.spawnAtLocation(sl, stack);
                }
            } else {
                this.spawnAtLocation(sl, stack);
            }
        }
        this.discard();
    }
}
