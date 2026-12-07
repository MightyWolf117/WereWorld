package com.wereworld.entity;

import com.wereworld.block.LodgedGreatswordBlock;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Proyectil giratorio de la Espada Larga Lupina / Hoja del Depredador Infernal:
 * - Destruye vegetación en los primeros 10 bloques de vuelo.
 * - Al impactar un bloque tras 10 bloques (o cualquier bloque sólido), se clava como bloque caminable.
 */
public class ThrownGreatswordEntity extends ThrowableItemProjectile {

    private Vec3 startPos;
    private boolean infernal = false;

    public ThrownGreatswordEntity(EntityType<? extends ThrownGreatswordEntity> type, Level level) {
        super(type, level);
    }

    public ThrownGreatswordEntity(Level level, LivingEntity owner, boolean infernal) {
        this(level, owner, infernal, new net.minecraft.world.item.ItemStack(
                infernal ? ModItems.INFERNAL_PREDATOR_BLADE.get() : ModItems.LUPINE_GREATSWORD.get()));
    }

    public ThrownGreatswordEntity(Level level, LivingEntity owner, boolean infernal, net.minecraft.world.item.ItemStack stack) {
        super(ModEntities.THROWN_GREATSWORD.get(), owner, level, stack.copyWithCount(1));
        this.startPos = owner.position();
        this.infernal = infernal;
    }

    @Override
    protected Item getDefaultItem() {
        return infernal ? ModItems.INFERNAL_PREDATOR_BLADE.get() : ModItems.LUPINE_GREATSWORD.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        if (this.startPos == null) {
            this.startPos = this.position();
        }
        double dist = this.position().distanceTo(this.startPos);
        if (dist <= 10.0) {
            BlockPos bp = this.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(bp.offset(-1, -1, -1), bp.offset(1, 1, 1))) {
                BlockState bs = this.level().getBlockState(p);
                if (bs.is(BlockTags.LEAVES) || bs.is(BlockTags.FLOWERS) || bs.is(BlockTags.CROPS)
                        || bs.is(BlockTags.REPLACEABLE_BY_TREES) || bs.is(Blocks.TALL_GRASS) || bs.is(Blocks.SHORT_GRASS)
                        || bs.is(Blocks.FERN) || bs.is(Blocks.VINE)) {
                    this.level().destroyBlock(p, true);
                }
            }
        }
        if (this.level() instanceof ServerLevel sl && this.tickCount % 2 == 0) {
            sl.sendParticles(infernal ? ParticleTypes.FLAME : ParticleTypes.SWEEP_ATTACK,
                    this.getX(), this.getY(), this.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level() instanceof ServerLevel sl && result.getEntity() instanceof LivingEntity living) {
            float dmg = infernal ? 22.0F : 16.0F;
            int stabLvl = com.wereworld.enchantment.ModEnchantments.getLevel(sl, this.getItem(), com.wereworld.enchantment.ModEnchantments.STAB);
            if (stabLvl > 0) {
                double dist = this.startPos != null ? this.position().distanceTo(this.startPos) : 0.0;
                dmg *= (float) (1.0 + 0.10 * dist);
                living.hurtServer(sl, this.damageSources().thrown(this, this.getOwner()), dmg);
                // Programar 150% del daño como daño de muerte en el siguiente tick válido (sin i-frames)
                var lpd = living.getPersistentData();
                lpd.putFloat("wereworld_stab_death_dmg", dmg * 1.50F);
                lpd.putLong("wereworld_stab_death_at", sl.getGameTime() + 1L);
                if (this.getOwner() != null) {
                    lpd.putString("wereworld_stab_attacker", this.getOwner().getStringUUID());
                }
                if (this.getOwner() instanceof net.minecraft.server.level.ServerPlayer sp) {
                    com.wereworld.network.StatusAlertPayload.send(sp, "stab",
                            "✦ Puñalada (" + Math.round(dist) + "m): +150% Letal", 0xDC2626, 2500);
                }
            } else {
                living.hurtServer(sl, this.damageSources().thrown(this, this.getOwner()), dmg);
            }
            if (infernal) {
                living.igniteForSeconds(5.0F);
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level().isClientSide()) return;

        BlockPos placePos = result.getBlockPos().relative(result.getDirection());
        if (this.level().getBlockState(placePos).canBeReplaced()) {
            this.level().setBlock(placePos,
                    ModBlocks.LODGED_GREATSWORD.get().defaultBlockState()
                            .setValue(LodgedGreatswordBlock.INFERNAL, infernal)
                            .setValue(LodgedGreatswordBlock.FACING, result.getDirection()),
                    3);
            this.level().playSound(null, placePos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.9F, 1.2F);
        } else {
            this.spawnAtLocation((ServerLevel) this.level(), this.getItem());
        }
        this.discard();
    }
}
