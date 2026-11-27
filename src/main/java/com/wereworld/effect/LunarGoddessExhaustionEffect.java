package com.wereworld.effect;

import com.wereworld.WereWorld;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class LunarGoddessExhaustionEffect extends MobEffect {
    public static final Identifier EXHAUSTION_HEALTH_MOD_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "goddess_exhaustion_health");
    public static final Identifier EXHAUSTION_DAMAGE_MOD_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "goddess_exhaustion_damage");

    public LunarGoddessExhaustionEffect() {
        super(MobEffectCategory.HARMFUL, 0x1A052A); // Púrpura sombrío
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof Player player) {
            // Ajustar vida máxima a 2 puntos (1 corazón)
            AttributeInstance hpAttr = player.getAttribute(Attributes.MAX_HEALTH);
            if (hpAttr != null) {
                hpAttr.removeModifier(EXHAUSTION_HEALTH_MOD_ID);
                double baseValue = hpAttr.getBaseValue();
                // Reducción para dejar exactamente 2 puntos
                double penalty = -(baseValue - 2.0);
                hpAttr.addPermanentModifier(new AttributeModifier(EXHAUSTION_HEALTH_MOD_ID, penalty, AttributeModifier.Operation.ADD_VALUE));
                if (player.getHealth() > 2.0F) {
                    player.setHealth(2.0F);
                }
            }

            // Ajustar daño base del jugador a 1 punto
            AttributeInstance dmgAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
            if (dmgAttr != null) {
                dmgAttr.removeModifier(EXHAUSTION_DAMAGE_MOD_ID);
                double baseDmg = dmgAttr.getBaseValue();
                double penaltyDmg = -(baseDmg - 1.0);
                dmgAttr.addPermanentModifier(new AttributeModifier(EXHAUSTION_DAMAGE_MOD_ID, penaltyDmg, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 40 == 0; // chequeo cada 2 segundos
    }
}
