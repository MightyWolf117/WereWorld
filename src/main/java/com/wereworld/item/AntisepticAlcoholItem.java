package com.wereworld.item;

import com.wereworld.registry.ModMobEffects;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class AntisepticAlcoholItem extends BaseBeverageItem {
    public AntisepticAlcoholItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void applyBeverageEffects(ItemStack stack, Level level, LivingEntity entity) {
        // 1. Elimina todos los efectos negativos
        List<MobEffectInstance> harmful = new ArrayList<>();
        for (MobEffectInstance inst : entity.getActiveEffects()) {
            if (inst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                harmful.add(inst);
            }
        }
        for (MobEffectInstance inst : harmful) {
            entity.removeEffect(inst.getEffect());
        }

        // 2. Elimina toda la saturación del jugador
        if (entity instanceof Player player) {
            player.getFoodData().setSaturation(0.0F);
            player.sendSystemMessage(Component.translatable("message.wereworld.antiseptic_purged"));
        }

        // 3. Inmunidad a Hambre, Wither y Debilidad durante 60 minutos (72000 ticks)
        entity.addEffect(new MobEffectInstance(ModMobEffects.ANTISEPTIC_PROTECTION, 72000, 0));
    }
}
