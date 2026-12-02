package com.wereworld.entity;

import com.wereworld.registry.ModItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AlphaWerewolfEntity extends WerewolfEntity {

    public AlphaWerewolfEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAlphaAttributes() {
        return WerewolfEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    public void applyDifficultyScaling(Difficulty diff) {
        switch (diff) {
            case EASY -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(30.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5.5D);
                this.infectionChance = 0.30F;
            }
            case NORMAL -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(50.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(9.0D);
                this.infectionChance = 0.50F;
            }
            case HARD -> {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80.0D);
                this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12.0D);
                this.infectionChance = 0.75F;
            }
            default -> {}
        }
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel sl) {
            var pd = this.getPersistentData();
            if (!pd.getBooleanOr("wereworld_druid_spawned", false)) {
                pd.putBoolean("wereworld_druid_spawned", true);
                var existing = sl.getEntitiesOfClass(DruidWerewolfEntity.class, this.getBoundingBox().inflate(12.0));
                if (existing.isEmpty()) {
                    DruidWerewolfEntity druid = com.wereworld.registry.ModEntities.DRUID_WEREWOLF.get()
                            .create(sl, net.minecraft.world.entity.EntitySpawnReason.NATURAL);
                    if (druid != null) {
                        druid.snapTo(this.getX() + 2.0, this.getY(), this.getZ() + 2.0, this.getYRot(), 0.0F);
                        druid.applyDifficultyScaling(sl.getDifficulty());
                        sl.addFreshEntity(druid);
                    }
                }
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);

        // Drop garantizado de Carne de Licántropo Alfa (1 a 2 unidades)
        int meatCount = 1 + this.random.nextInt(2);
        this.spawnAtLocation(level, new ItemStack(ModItems.ALPHA_WEREWOLF_MEAT.get(), meatCount));
    }

    @Override
    public float getVoicePitch() {
        return 0.45F; // Aún más grave e intimidante
    }
}
