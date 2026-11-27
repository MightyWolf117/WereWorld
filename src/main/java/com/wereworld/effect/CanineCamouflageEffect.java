package com.wereworld.effect;

import java.util.List;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CanineCamouflageEffect extends MobEffect {
    public CanineCamouflageEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8B5A2B);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        AABB area = entity.getBoundingBox().inflate(12.0);
        List<PathfinderMob> mobs = level.getEntitiesOfClass(PathfinderMob.class, area);

        for (PathfinderMob mob : mobs) {
            String descId = mob.getType().getDescriptionId().toLowerCase();

            // Miedo por parte de creepers, zorros y ovejas ante el olor a lobo
            if (descId.contains("creeper") || descId.contains("fox") || descId.contains("sheep")) {
                Vec3 away = mob.position().subtract(entity.position()).normalize().scale(8.0);
                mob.getNavigation().moveTo(mob.getX() + away.x, mob.getY(), mob.getZ() + away.z, 1.3);
                if (mob instanceof Creeper creeper && creeper.getTarget() == entity) {
                    creeper.setTarget(null);
                }
            } else if (descId.contains("skeleton")) {
                // Los esqueletos son hostiles a los lobos y licántropos
                if (mob.getTarget() == null) {
                    mob.setTarget(entity);
                }
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 10 == 0;
    }
}
