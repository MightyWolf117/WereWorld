package com.wereworld.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class LycanthropyResistanceEffect extends MobEffect {
    public LycanthropyResistanceEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x4682B4);
    }
}
