package com.wereworld.item.weapons;

import com.wereworld.entity.ThrownGreatswordEntity;
import com.wereworld.lycanthropy.LycanthropyManager;

import net.minecraft.network.chat.Component;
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
 * 2. Espada Larga del Espadachín Lupino:
 * - Humano: cooldown x10, velocidad -50%, daño de caída x2.5.
 * - Licántropo: sin penalizaciones, daño base 10 (+200% si es Alfa o ataque > 80).
 * - Se puede lanzar cargándola como un tridente; destruye vegetación en 10 bloques y se clava como bloque sólido.
 */
public class LupineGreatswordItem extends Item {

    public LupineGreatswordItem(Properties properties) {
        super(properties);
    }

    protected boolean isInfernal() {
        return false;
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
        if (!LycanthropyManager.isLycanthrope(player) || !LycanthropyManager.isTransformed(player)) {
            if (!level.isClientSide()) {
                player.sendSystemMessage(Component.translatable("message.wereworld.greatsword_throw_werewolf_only"));
            }
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return false;
        int charge = this.getUseDuration(stack, entity) - timeLeft;
        if (charge < 10) return false;

        if (!level.isClientSide() && level instanceof ServerLevel sl) {
            ThrownGreatswordEntity proj = new ThrownGreatswordEntity(sl, player, isInfernal(), stack);
            proj.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 0.5F);
            sl.addFreshEntity(proj);
            sl.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 0.85F);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return true;
    }
}
