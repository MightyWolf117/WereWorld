package com.wereworld.item;

import com.wereworld.lycanthropy.LycanthropyManager;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class WolfsbaneItem extends BlockItem {
    public WolfsbaneItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof Player player) {
            if (LycanthropyManager.isLycanthrope(player)) {
                // En jugador licántropo (ya sea en forma humana o de lobo/alfa): Veneno II durante 15 segundos
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 15 * 20, 1));
            } else {
                // En jugador normal: Náuseas durante 30 segundos
                player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 30 * 20, 0));
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
