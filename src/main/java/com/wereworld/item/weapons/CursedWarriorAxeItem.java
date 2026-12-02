package com.wereworld.item.weapons;

import com.wereworld.entity.ThrownCursedAxeEntity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 5. Hacha de Guerrero Maldito:
 * - Clic derecho normal: Corte Giratorio (cámara en 3ª persona mientras gira, ignora 100% defensa y resistencia).
 * - Agachado + mantener cargado y soltar: Lanza el hacha provocando una explosión de Creeper cargado que quema 90% de vida máxima.
 */
public class CursedWarriorAxeItem extends Item {

    public CursedWarriorAxeItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && level instanceof ServerLevel sl) {
                performSpinSlash(sl, player);
            } else if (level.isClientSide()) {
                WeaponEffectsHandler.triggerClientThirdPersonSpin(20);
            }
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 30);
            return InteractionResult.SUCCESS;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return false;
        int charge = this.getUseDuration(stack, entity) - timeLeft;
        if (charge < 8) {
            // Tap rápido: ejecuta Corte Giratorio en 3ª persona
            if (!level.isClientSide() && level instanceof ServerLevel sl) {
                performSpinSlash(sl, player);
            } else if (level.isClientSide()) {
                WeaponEffectsHandler.triggerClientThirdPersonSpin(20);
            }
            player.getCooldowns().addCooldown(stack, 30);
            return true;
        }

        if (!level.isClientSide() && level instanceof ServerLevel sl) {
            ThrownCursedAxeEntity axe = new ThrownCursedAxeEntity(sl, player, stack);
            axe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.2F, 0.4F);
            sl.addFreshEntity(axe);
            sl.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return true;
    }

    private static void performSpinSlash(ServerLevel sl, Player player) {
        sl.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.6F);
        sl.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1.0, player.getZ(), 8, 1.8, 0.4, 1.8, 0.0);
        sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 24, 2.0, 0.5, 2.0, 0.08);

        AABB area = player.getBoundingBox().inflate(4.5, 1.5, 4.5);
        for (LivingEntity target : sl.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e != player)) {
            target.getPersistentData().putBoolean("wereworld_ignore_def_res_once", true);
            target.hurtServer(sl, player.damageSources().playerAttack(player), 26.0F);
        }
    }
}
