package com.wereworld.item;

import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModMobEffects;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CanineChannelingElixirItem extends BaseBeverageItem {
    public CanineChannelingElixirItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void applyBeverageEffects(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof Player player) {
            if (LycanthropyManager.isLycanthrope(player)) {
                player.addEffect(new MobEffectInstance(ModMobEffects.CANINE_CHANNELING, 3600, 0));
                player.sendSystemMessage(Component.translatable("message.wereworld.canine_channeling_activated"));
            } else {
                player.sendSystemMessage(Component.translatable("message.wereworld.mortal_cannot_channel"));
            }
        }
    }
}
