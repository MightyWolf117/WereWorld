package com.wereworld.item.weapons;

import com.wereworld.registry.ModItems;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

/**
 * 1. El Colmillo del Lobo Primigenio:
 * - +300% ataque si el jugador tiene karma negativo.
 * - Saqueo x10 nativo independiente del encantamiento vanilla.
 * - Se repara usando viales de sangre de licántropo.
 * - Incompatible con cualquier encantamiento y no permite objeto en la segunda mano.
 */
public class PrimordialWolfFangItem extends Item {

    public PrimordialWolfFangItem(Properties properties) {
        super(properties);
    }

    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.FAIL;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isDamaged()) {
            // Buscar vial de sangre en el inventario para reparar
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack invStack = player.getInventory().getItem(i);
                if (invStack.is(ModItems.WEREWOLF_BLOOD_VIAL.get())) {
                    if (!level.isClientSide()) {
                        if (!player.isCreative()) {
                            invStack.shrink(1);
                        }
                        stack.setDamageValue(Math.max(0, stack.getDamageValue() - 250));
                        level.playSound(null, player.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.8F, 1.2F);
                        player.sendSystemMessage(Component.translatable("message.wereworld.primordial_fang_repaired"));
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }
}
