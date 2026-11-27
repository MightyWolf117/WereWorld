package com.wereworld.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Batalla Sangrienta: efecto de combate activo durante 30 segundos (600 ticks).
 * Se renueva cada vez que la entidad recibe daño de otra entidad y se elimina al agotarse.
 */
public class BloodyBattleEffect extends MobEffect {
    public BloodyBattleEffect() {
        super(MobEffectCategory.NEUTRAL, 0xAA1118);
    }
}
