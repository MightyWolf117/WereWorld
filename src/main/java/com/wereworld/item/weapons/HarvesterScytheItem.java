package com.wereworld.item.weapons;

import com.wereworld.entity.ThrownHarvesterScytheEntity;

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

/**
 * Guadaña de Cosechador:
 * Enorme guadaña lanzable que gira en el aire dañando por tick válido,
 * vuela hasta 10 bloques, gira 3 segundos en el punto final y regresa al slot original del jugador.
 */
public class HarvesterScytheItem extends Item {

    public HarvesterScytheItem(Properties properties) {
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
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return false;
        int charge = this.getUseDuration(stack, entity) - timeLeft;
        if (charge < 6) return false;

        if (!level.isClientSide() && level instanceof ServerLevel sl) {
            int originSlot = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? player.getInventory().getSelectedSlot()
                    : 40;
            ThrownHarvesterScytheEntity scythe = new ThrownHarvesterScytheEntity(sl, player, stack, originSlot);
            scythe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.35F, 0.2F);
            sl.addFreshEntity(scythe);
            sl.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 0.75F);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return true;
    }
}
