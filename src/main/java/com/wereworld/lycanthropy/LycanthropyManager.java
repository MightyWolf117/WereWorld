package com.wereworld.lycanthropy;

import com.wereworld.Config;
import com.wereworld.WereWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class LycanthropyManager {
    public static final Identifier SCALE_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_scale");
    public static final Identifier SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_speed");
    public static final Identifier HEALTH_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_health");
    public static final Identifier ARMOR_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_armor");
    public static final Identifier ATTACK_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_attack");
    public static final Identifier STEP_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_step_height");
    public static final Identifier LUCK_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_luck");
    public static final Identifier JUMP_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_jump");
    public static final Identifier BLOCK_RANGE_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_block_range");
    public static final Identifier ENTITY_RANGE_MODIFIER_ID = Identifier.fromNamespaceAndPath(WereWorld.MODID, "lycanthrope_entity_range");

    public static boolean isLycanthrope(Player player) {
        return player.getPersistentData().getBooleanOr("wereworld_lycanthrope", false);
    }

    public static boolean isTransformed(Player player) {
        return player.getPersistentData().getBooleanOr("wereworld_transformed", false);
    }

    public static void executeTransformation(ServerPlayer player) {
        var pData = player.getPersistentData();
        // Blindaje idempotente: nunca reiniciar Karma, ramas Control/Salvaje, puntos ni bajas de un licántropo existente
        if (isLycanthrope(player)) {
            pData.remove("wereworld_pending_transformation");
            player.removeEffect(com.wereworld.registry.ModMobEffects.LYCANTHROPY_INFECTION);
            applyAttributes(player);
            return;
        }

        // 1. Ceguera a nivel máximo
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 255));

        // 2. Teletransporte seguro a 100 bloques del punto de reaparición
        ServerLevel level = (ServerLevel) player.level();
        BlockPos respawnPos;
        var respawnConfig = player.getRespawnConfig();
        if (respawnConfig != null && respawnConfig.respawnData() != null && respawnConfig.respawnData().globalPos() != null) {
            respawnPos = respawnConfig.respawnData().globalPos().pos();
        } else {
            var rData = level.getLevelData().getRespawnData();
            respawnPos = (rData != null && rData.globalPos() != null) ? rData.globalPos().pos() : player.blockPosition();
        }

        double angle = player.getRandom().nextDouble() * 2.0 * Math.PI;
        double radius = 90.0 + player.getRandom().nextDouble() * 20.0; // ~100 bloques
        int targetX = (int) (respawnPos.getX() + radius * Math.cos(angle));
        int targetZ = (int) (respawnPos.getZ() + radius * Math.sin(angle));

        int targetY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, targetX, targetZ);
        if (targetY <= level.getMinY()) {
            targetY = 70;
        }

        player.teleportTo(targetX + 0.5, targetY, targetZ + 0.5);

        // 3. Inicializar estado de licantropía (conservando claves previas si existieran)
        pData.putBoolean("wereworld_lycanthrope", true);
        pData.putBoolean("wereworld_transformed", true);
        if (!pData.contains("wereworld_karma")) pData.putInt("wereworld_karma", 0);
        if (!pData.contains("wereworld_control_level")) pData.putInt("wereworld_control_level", 0);
        if (!pData.contains("wereworld_wild_level")) pData.putInt("wereworld_wild_level", 0);
        if (!pData.contains("wereworld_evolution_points")) pData.putInt("wereworld_evolution_points", 0);
        if (!pData.contains("wereworld_kill_count")) pData.putInt("wereworld_kill_count", 0);
        pData.remove("wereworld_pending_transformation");

        // 4. Efectos atmosféricos y mensajes
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 0.8F);
        level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.2F, 0.6F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.5, 1.0, 0.5, 0.1);

        player.sendSystemMessage(Component.translatable("message.wereworld.moon_claimed"));
        player.sendSystemMessage(Component.translatable("message.wereworld.awoke_transformed"));
        player.sendSystemMessage(Component.translatable("message.wereworld.transformation_commands_hint"));

        applyAttributes(player);
    }

    public static void toggleForm(Player player) {
        if (!player.getPersistentData().getBooleanOr("wereworld_lycanthrope", false)) {
            player.sendSystemMessage(Component.translatable("message.wereworld.not_lycanthrope"));
            return;
        }

        boolean current = player.getPersistentData().getBooleanOr("wereworld_transformed", false);
        boolean newState = !current;
        if (player instanceof ServerPlayer sp) {
            if (newState && FangStormManager.isTransformLocked(sp)) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.fang_storm_locked",
                        FangStormManager.getRemainingLockoutSeconds(sp)), true);
                return;
            }
            // Pacto de Cazadores en la dimensión: prohíbe transformarse
            if (newState && com.wereworld.worldgen.LunarPortalManager.isHunterPactActive(sp)
                    && sp.level().dimension().equals(com.wereworld.worldgen.ModDimensions.LUNAR_DEPTHS_LEVEL)) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.hunters_pact_no_transform"), true);
                return;
            }
            // Etapa 6 / Bestia Arcano: bloqueado permanentemente en forma licántropa
            if (!newState && com.wereworld.worldgen.CorruptionManager.isArcaneBeast(sp)) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.corruption_locked_human"), true);
                return;
            }
            // Etapa 5 QTE: presionar botón de transformar avanza el QTE antes de permitir volver a humano
            if (com.wereworld.worldgen.CorruptionManager.handleTransformPressForQte(sp)) {
                return;
            }
            // Control Mágico (Licántropos Verdaderos): cada cambio de forma acumula +20% corrupción
            if (com.wereworld.worldgen.LunarPortalManager.isMagicControlActive(sp)
                    && sp.level().dimension().equals(com.wereworld.worldgen.ModDimensions.LUNAR_DEPTHS_LEVEL)) {
                com.wereworld.worldgen.CorruptionManager.addCorruption(sp, 20.0);
            }
        }
        player.getPersistentData().putBoolean("wereworld_transformed", newState);

        if (newState) {
            player.sendSystemMessage(Component.translatable("message.wereworld.unleashed_beast"));
            player.level().playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.0F, 0.6F);
            player.getPersistentData().putInt("wereworld_transform_fx_ticks", 22);
            if (player.level() instanceof ServerLevel sl) {
                sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xFF1A0A, 2.0F),
                        player.getX(), player.getY() + 1.1, player.getZ(), 45, 0.55, 0.9, 0.55, 0.08);
                sl.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 28, 0.45, 0.8, 0.45, 0.06);
            }
        } else {
            player.sendSystemMessage(Component.translatable("message.wereworld.regained_human_form"));
            player.level().playSound(null, player.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 1.0F, 1.0F);
            MobEffectInstance nv = player.getEffect(MobEffects.NIGHT_VISION);
            if (nv != null && nv.getDuration() <= 420) {
                player.removeEffect(MobEffects.NIGHT_VISION);
            }
        }

        applyAttributes(player);
    }

    public static void applyAttributes(Player player) {
        var data = player.getPersistentData();
        boolean isLycan = data.getBooleanOr("wereworld_lycanthrope", false);
        boolean isTransformed = data.getBooleanOr("wereworld_transformed", false);
        boolean isAlpha = data.getBooleanOr("wereworld_is_alpha", false);

        int karma = data.getIntOr("wereworld_karma", 0);
        int ctrlMult = (karma > 0) ? 2 : ((karma == 0) ? 1 : 0);
        int wildMult = (karma < 0) ? 2 : ((karma == 0) ? 1 : 0);
        int controlLevel = data.getIntOr("wereworld_control_level", 0);
        int wildLevel = data.getIntOr("wereworld_wild_level", 0);
        boolean isBrutalSprint = isLycan && isTransformed && wildLevel >= 100 && wildMult > 0
                && data.getBooleanOr("wereworld_brutal_sprint", false);
        if (!isBrutalSprint && data.getBooleanOr("wereworld_brutal_sprint", false)) {
            data.putBoolean("wereworld_brutal_sprint", false);
        }

        int alphaHp = data.getIntOr("wereworld_alpha_health", 0);
        int alphaDef = data.getIntOr("wereworld_alpha_defense", 0);
        int alphaSpd = data.getIntOr("wereworld_alpha_speed", 0);
        int alphaJump = data.getIntOr("wereworld_alpha_jump", 0);
        int alphaAtk = data.getIntOr("wereworld_alpha_attack", 0);

        // 1. ESCALA Y HITBOX (Attributes.SCALE y STEP_HEIGHT)
        AttributeInstance scaleAttr = player.getAttribute(Attributes.SCALE);
        AttributeInstance stepAttr = player.getAttribute(Attributes.STEP_HEIGHT);

        if (scaleAttr != null) {
            scaleAttr.removeModifier(SCALE_MODIFIER_ID);
            if (isLycan && isTransformed) {
                // Escala de licántropo común = 1.944 (altura 3.5m); Alfa = 2.916 (altura 5.25m, +50%)
                double scaleIncrease = isAlpha ? 1.916 : 0.944;
                scaleAttr.addPermanentModifier(new AttributeModifier(SCALE_MODIFIER_ID, scaleIncrease, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }

        if (stepAttr != null) {
            stepAttr.removeModifier(STEP_MODIFIER_ID);
            if (isLycan && isTransformed) {
                stepAttr.addPermanentModifier(new AttributeModifier(STEP_MODIFIER_ID, 1.0, AttributeModifier.Operation.ADD_VALUE)); // Paso de 1.6m
            }
        }

        // 2. VELOCIDAD DE MOVIMIENTO
        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(SPEED_MODIFIER_ID);
            if (isLycan && isTransformed) {
                // Velocidad x1.5 base (+50%) + bonificación de velocidad Alfa (0.5 escala = +0.015 por punto) + Carrera Brutal (+50%)
                double speedBonus = 0.50 + (alphaSpd * 0.015) + (isBrutalSprint ? 0.50 : 0.0);
                speedAttr.addPermanentModifier(new AttributeModifier(SPEED_MODIFIER_ID, speedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }

        // 3. VIDA MÁXIMA
        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.removeModifier(HEALTH_MODIFIER_ID);
            double hpBonus = 0.0;
            // Control Nivel 5: +10% de vida máxima en forma humana (x2 con Karma positivo)
            if (isLycan && !isTransformed && controlLevel >= 5 && ctrlMult > 0) {
                hpBonus += 2.0 * ctrlMult;
            }
            // Control Niveles 51 a 100: +0.5 PV por nivel (x2 con Karma positivo)
            if (controlLevel > 50 && ctrlMult > 0) {
                hpBonus += (controlLevel - 50) * 0.5 * ctrlMult;
            }
            // Stats de Alfa: Vida
            hpBonus += alphaHp * 1.0;

            if (hpBonus > 0) {
                healthAttr.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID, hpBonus, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        // 4. DEFENSA / ARMADURA
        AttributeInstance armorAttr = player.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.removeModifier(ARMOR_MODIFIER_ID);
            double armorBonus = 0.0;
            if (isLycan && isTransformed) {
                armorBonus += alphaDef * 1.0;
            }
            if (armorBonus > 0) {
                armorAttr.addPermanentModifier(new AttributeModifier(ARMOR_MODIFIER_ID, armorBonus, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        // 5. ATAQUE
        AttributeInstance attackAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.removeModifier(ATTACK_MODIFIER_ID);
            double atkBonus = 0.0;
            if (wildLevel >= 10 && wildMult > 0) {
                atkBonus += 2.0 * wildMult; // Salvaje nivel 10 (+2 ataque, x2 con Karma negativo)
            }
            if (isLycan && isTransformed) {
                atkBonus += alphaAtk * 1.0;
            }
            if (atkBonus > 0) {
                attackAttr.addPermanentModifier(new AttributeModifier(ATTACK_MODIFIER_ID, atkBonus, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        // 6. SUERTE (Control Nivel 50; x2 con Karma positivo)
        AttributeInstance luckAttr = player.getAttribute(Attributes.LUCK);
        if (luckAttr != null) {
            luckAttr.removeModifier(LUCK_MODIFIER_ID);
            if (controlLevel >= 50 && ctrlMult > 0) {
                luckAttr.addPermanentModifier(new AttributeModifier(LUCK_MODIFIER_ID, 2.0 * ctrlMult, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        // 7. SALTO (Stat Alfa + Carrera Brutal x3 altura)
        AttributeInstance jumpAttr = player.getAttribute(Attributes.JUMP_STRENGTH);
        if (jumpAttr != null) {
            jumpAttr.removeModifier(JUMP_MODIFIER_ID);
            if (isLycan && isTransformed && (alphaJump > 0 || isBrutalSprint)) {
                double jumpBonus = (alphaJump * 0.025) + (isBrutalSprint ? 0.732 : 0.0);
                jumpAttr.addPermanentModifier(new AttributeModifier(JUMP_MODIFIER_ID, jumpBonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }

        // 8. ALCANCE DE INTERACCIÓN (Bloques y Entidades para compensar gran altura)
        AttributeInstance blockRangeAttr = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if (blockRangeAttr != null) {
            blockRangeAttr.removeModifier(BLOCK_RANGE_MODIFIER_ID);
            if (isLycan && isTransformed) {
                double reach = isAlpha ? com.wereworld.Config.ALPHA_REACH_BONUS.get() : com.wereworld.Config.WEREWOLF_REACH_BONUS.get();
                blockRangeAttr.addPermanentModifier(new AttributeModifier(BLOCK_RANGE_MODIFIER_ID, reach, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        AttributeInstance entityRangeAttr = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if (entityRangeAttr != null) {
            entityRangeAttr.removeModifier(ENTITY_RANGE_MODIFIER_ID);
            if (isLycan && isTransformed) {
                double reach = isAlpha ? com.wereworld.Config.ALPHA_REACH_BONUS.get() : com.wereworld.Config.WEREWOLF_REACH_BONUS.get();
                entityRangeAttr.addPermanentModifier(new AttributeModifier(ENTITY_RANGE_MODIFIER_ID, reach, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        if (player instanceof ServerPlayer sp) {
            syncToClient(sp);
            com.wereworld.rpg.RpgStatsManager.recalculateAndApply(sp);
        }
    }

    public static void setKarma(ServerPlayer sp, int newKarma) {
        var data = sp.getPersistentData();
        int oldKarma = data.getIntOr("wereworld_karma", 0);
        data.putInt("wereworld_karma", newKarma);
        if (Integer.signum(oldKarma) != Integer.signum(newKarma)) {
            applyAttributes(sp);
        } else {
            syncToClient(sp);
        }
    }

    public static void syncToClient(ServerPlayer player) {
        var data = player.getPersistentData();
        com.wereworld.network.SyncLycanthropyPayload payload = new com.wereworld.network.SyncLycanthropyPayload(
                data.getBooleanOr("wereworld_lycanthrope", false),
                data.getBooleanOr("wereworld_transformed", false),
                data.getBooleanOr("wereworld_is_alpha", false),
                data.getIntOr("wereworld_karma", 0),
                data.getIntOr("wereworld_control_level", 0),
                data.getIntOr("wereworld_wild_level", 0),
                data.getIntOr("wereworld_evolution_points", 0),
                data.getIntOr("wereworld_alpha_health", 0),
                data.getIntOr("wereworld_alpha_defense", 0),
                data.getIntOr("wereworld_alpha_speed", 0),
                data.getIntOr("wereworld_alpha_jump", 0),
                data.getIntOr("wereworld_alpha_attack", 0),
                data.getBooleanOr("wereworld_brutal_sprint", false)
        );
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, payload);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player newPlayer = event.getEntity();
        boolean wasDeath = event.isWasDeath();

        var oldData = original.getPersistentData();
        var newData = newPlayer.getPersistentData();

        for (String key : oldData.keySet()) {
            if (key.startsWith("wereworld_") || key.startsWith("InfectionHealthPenalty") || key.equals("LycanthropyResistanceDrinks")) {
                // Al morir: se pierde únicamente la infección y transformación en espera
                if (wasDeath && (key.equals("wereworld_pending_transformation") || key.equals("LycanthropyResistanceDrinks"))) {
                    continue;
                }
                var tag = oldData.get(key);
                if (tag != null) {
                    newData.put(key, tag.copy());
                }
            }
        }

        // Si el jugador era licántropo y murió, su condición de licántropo (wereworld_lycanthrope = true)
        // y todo su progreso se conservan. Reaparece en forma humana para estabilizarse.
        if (wasDeath && isLycanthrope(newPlayer)) {
            newData.putBoolean("wereworld_transformed", false);
        }

        applyAttributes(newPlayer);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        applyAttributes(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        applyAttributes(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        int fxTicks = player.getPersistentData().getIntOr("wereworld_transform_fx_ticks", 0);
        if (fxTicks > 0 && player.level() instanceof ServerLevel sl) {
            player.getPersistentData().putInt("wereworld_transform_fx_ticks", fxTicks - 1);
            double angle = (22 - fxTicks) * 0.55;
            double r = 0.85 * (fxTicks / 22.0) + 0.35;
            for (int i = 0; i < 4; i++) {
                double a = angle + i * (Math.PI / 2.0);
                double px = player.getX() + Math.cos(a) * r;
                double pz = player.getZ() + Math.sin(a) * r;
                double py = player.getY() + 0.3 + ((22 - fxTicks) / 22.0) * 1.6;
                sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xFF1A0A, 1.8F),
                        px, py, pz, 2, 0.08, 0.12, 0.08, 0.02);
                sl.sendParticles(ParticleTypes.FLAME, px, py, pz, 1, 0.05, 0.08, 0.05, 0.01);
            }
        }

        // Forma Licántropa: Visión Nocturna pasiva + Instinto de Cazador (Glowing a mobs cercanos)
        if (isLycanthrope(player) && isTransformed(player)) {
            if (player.tickCount % 20 == 0) {
                // Visión nocturna continua sin parpadeo (renovar antes de bajar de 260 ticks para evitar el fade-out vanilla)
                MobEffectInstance curNv = player.getEffect(MobEffects.NIGHT_VISION);
                if (curNv == null || curNv.getDuration() < 260) {
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 440, 0, true, false, true));
                }

                if (com.wereworld.Config.HUNTER_SENSE_ENABLED.get()) {
                    double radius = com.wereworld.Config.HUNTER_SENSE_RADIUS.get();
                    var filterMode = com.wereworld.Config.HUNTER_SENSE_FILTER.get();
                    int maxCount = com.wereworld.Config.HUNTER_SENSE_MAX_COUNT.get();

                    AABB box = player.getBoundingBox().inflate(radius);
                    var mobs = player.level().getEntitiesOfClass(LivingEntity.class, box, e -> {
                        if (e == player || !e.isAlive() || e instanceof ArmorStand) {
                            return false;
                        }
                        return switch (filterMode) {
                            case HOSTILE -> e instanceof net.minecraft.world.entity.monster.Enemy;
                            case NEUTRAL -> e instanceof net.minecraft.world.entity.NeutralMob || e instanceof Player;
                            case PASSIVE -> !(e instanceof net.minecraft.world.entity.monster.Enemy)
                                    && !(e instanceof net.minecraft.world.entity.NeutralMob)
                                    && !(e instanceof Player);
                            case ALL -> true;
                        };
                    });
                    mobs.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(player)));
                    int limit = maxCount <= 0 ? mobs.size() : Math.min(maxCount, mobs.size());
                    for (int i = 0; i < limit; i++) {
                        mobs.get(i).addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false, false));
                    }
                }
            }
        }
    }
}
