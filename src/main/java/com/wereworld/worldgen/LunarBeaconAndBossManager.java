package com.wereworld.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;
import com.wereworld.entity.NyxarBossEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.faction.FactionManager;
import com.wereworld.performance.MobPerformanceManager;
import com.wereworld.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Mecánicas especiales de Profundidades Lunares (wereworld:lunar_depths):
 * 1. Mayor tasa de aparición de Jefes Licántropos (Alfas aumentados en bioma + Nyxar errante controlado).
 * 2. Faros Lunares con haz de luz roja generados aleatoriamente:
 *    - Otorgan los 6 efectos del faro vanilla a todos los licántropos salvajes cercanos.
 *    - Al minarlos explotan como Creeper eléctrico (potencia 6.0F) y sueltan abundante XP (450 XP).
 *    - Se regeneran automáticamente tras un mínimo de 25,000 ticks después de ser destruidos.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class LunarBeaconAndBossManager {

    public static final long MIN_RESPAWN_TICKS = 25000L;
    private static final double BEACON_EFFECT_RADIUS = 50.0D;
    private static final double BEACON_SPACING_SQR = 140.0D * 140.0D;
    private static final int XP_REWARD = 450;

    public static class BeaconEntry {
        public static final Codec<BeaconEntry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.LONG.fieldOf("pos").forGetter(e -> e.posLong),
                Codec.BOOL.fieldOf("active").forGetter(e -> e.active),
                Codec.LONG.fieldOf("respawn_at").forGetter(e -> e.respawnAtTick)
        ).apply(inst, BeaconEntry::new));

        public long posLong;
        public boolean active;
        public long respawnAtTick;

        public BeaconEntry(long posLong, boolean active, long respawnAtTick) {
            this.posLong = posLong;
            this.active = active;
            this.respawnAtTick = respawnAtTick;
        }
    }

    public static class LunarBeaconSavedData extends SavedData {
        public static final Codec<LunarBeaconSavedData> CODEC = BeaconEntry.CODEC.listOf()
                .fieldOf("beacons")
                .xmap(LunarBeaconSavedData::new, d -> d.beacons)
                .codec();

        public static final SavedDataType<LunarBeaconSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "lunar_beacons_v1"),
                LunarBeaconSavedData::new,
                CODEC
        );

        public final List<BeaconEntry> beacons = new ArrayList<>();

        public LunarBeaconSavedData() {}

        public LunarBeaconSavedData(List<BeaconEntry> list) {
            this.beacons.addAll(list);
        }
    }

    public static LunarBeaconSavedData getData(ServerLevel lunarLevel) {
        return lunarLevel.getDataStorage().computeIfAbsent(LunarBeaconSavedData.TYPE);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || !sl.dimension().equals(ModDimensions.LUNAR_DEPTHS_LEVEL)) {
            return;
        }
        if (sl.players().isEmpty()) return;

        long now = sl.getGameTime();
        LunarBeaconSavedData data = getData(sl);

        // 1. Cada 40 ticks: regenerar faros cumplidos >=25,000 ticks y aplicar efectos a licántropos salvajes
        if (now % 40L == 0L) {
            boolean dirty = false;
            for (BeaconEntry entry : data.beacons) {
                BlockPos bPos = BlockPos.of(entry.posLong);
                if (!sl.isLoaded(bPos)) continue;

                if (!entry.active) {
                    if (now >= entry.respawnAtTick) {
                        placeRedBeacon(sl, bPos);
                        entry.active = true;
                        entry.respawnAtTick = 0L;
                        dirty = true;
                        spawnVisualLightning(sl, bPos);
                        sl.playSound(null, bPos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.4F, 0.85F);
                    }
                    continue;
                }

                // Si el faro desapareció por cualquier otro motivo (ej. Creativo), iniciar su cuenta de regeneración >=25,000 ticks
                if (!sl.getBlockState(bPos).is(Blocks.BEACON)) {
                    clearRedBeaconStructure(sl, bPos);
                    entry.active = false;
                    entry.respawnAtTick = now + MIN_RESPAWN_TICKS + sl.getRandom().nextInt(2500);
                    dirty = true;
                    continue;
                }

                // Comprobar si algún jugador está en rango de simulación (96 bloques) para no gastar CPU en zonas vacías
                boolean nearPlayer = false;
                for (ServerPlayer sp : sl.players()) {
                    if (sp.blockPosition().distSqr(bPos) <= 96.0D * 96.0D) {
                        nearPlayer = true;
                        break;
                    }
                }
                if (!nearPlayer) continue;

                // Partículas rojas sutiles sobre el faro
                sl.sendParticles(new DustParticleOptions(0xFFDC143C, 1.4F),
                        bPos.getX() + 0.5, bPos.getY() + 1.5, bPos.getZ() + 0.5,
                        4, 0.35, 0.6, 0.35, 0.02);

                // Aplicar los 6 efectos del faro a los licántropos salvajes activos en 50 bloques
                List<WerewolfEntity> wilds = sl.getEntitiesOfClass(WerewolfEntity.class,
                        new AABB(bPos).inflate(BEACON_EFFECT_RADIUS),
                        ww -> ww.isAlive() && !MobPerformanceManager.isHibernated(ww)
                                && ww.getPersistentData().getStringOr(FactionManager.TAG_ALLIED_DRUID_OWNER, "").isEmpty()
                                && ww.getPersistentData().getStringOr(LunarPortalManager.TAG_COMPANION_OWNER, "").isEmpty());
                for (WerewolfEntity ww : wilds) {
                    ww.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 1, false, true, true));
                    ww.addEffect(new MobEffectInstance(MobEffects.HASTE, 100, 1, false, true, true));
                    ww.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100, 1, false, true, true));
                    ww.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 100, 1, false, true, true));
                    ww.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 100, 1, false, true, true));
                    ww.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, true, true));
                }
            }
            if (dirty) data.setDirty();
        }

        // 2. Cada 100 ticks: generar aleatoriamente nuevos faros rojos en zonas exploradas sin faro cercano
        if (now % 100L == 0L) {
            for (ServerPlayer sp : sl.players()) {
                if (sp.isSpectator()) continue;
                BlockPos spPos = sp.blockPosition();
                // Evitar invadir el santuario de origen (0,0)
                if (spPos.distSqr(BlockPos.ZERO) < 36.0D * 36.0D) continue;

                boolean hasNearbyBeacon = false;
                for (BeaconEntry entry : data.beacons) {
                    if (BlockPos.of(entry.posLong).distSqr(spPos) <= BEACON_SPACING_SQR) {
                        hasNearbyBeacon = true;
                        break;
                    }
                }
                if (!hasNearbyBeacon && sl.getRandom().nextFloat() < 0.40F) {
                    BlockPos candidate = findSurfaceSpot(sl, spPos, 32, 68);
                    if (candidate != null && candidate.distSqr(BlockPos.ZERO) >= 32.0D * 32.0D) {
                        placeRedBeacon(sl, candidate);
                        data.beacons.add(new BeaconEntry(candidate.asLong(), true, 0L));
                        data.setDirty();
                        break;
                    }
                }
            }
        }

        // 3. Cada 200 ticks: mayor aparición de Jefes Licántropos (Nyxar errante en Profundidades Lunares)
        if (now % 200L == 0L) {
            for (ServerPlayer sp : sl.players()) {
                if (sp.isSpectator()) continue;
                BlockPos spPos = sp.blockPosition();
                if (spPos.distSqr(BlockPos.ZERO) < 44.0D * 44.0D) continue;

                boolean bossNear = !sl.getEntitiesOfClass(NyxarBossEntity.class,
                        sp.getBoundingBox().inflate(110.0D), NyxarBossEntity::isAlive).isEmpty();
                if (bossNear) continue;

                boolean nearBeacon = false;
                for (BeaconEntry entry : data.beacons) {
                    if (entry.active && BlockPos.of(entry.posLong).distSqr(spPos) <= 72.0D * 72.0D) {
                        nearBeacon = true;
                        break;
                    }
                }
                float chance = nearBeacon ? 0.45F : 0.22F;
                if (sl.getRandom().nextFloat() < chance) {
                    BlockPos spawnPos = findSurfaceSpot(sl, spPos, 28, 48);
                    if (spawnPos != null) {
                        NyxarBossEntity nyxar = ModEntities.NYXAR_BOSS.get().create(sl, EntitySpawnReason.NATURAL);
                        if (nyxar != null) {
                            nyxar.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                            nyxar.applyDifficultyScaling(sl.getDifficulty());
                            sl.addFreshEntity(nyxar);
                            sp.sendSystemMessage(Component.translatable("message.wereworld.lunar_boss_spawned"));
                            break;
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLeftClickProtectedBeaconParts(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || !sl.dimension().equals(ModDimensions.LUNAR_DEPTHS_LEVEL)) {
            return;
        }
        if (event.getEntity().isCreative()) return;
        BlockPos pos = event.getPos();
        LunarBeaconSavedData data = getData(sl);
        for (BeaconEntry entry : data.beacons) {
            if (!entry.active) continue;
            BlockPos bPos = BlockPos.of(entry.posLong);
            boolean isGlass = pos.equals(bPos.above());
            boolean isBase = pos.getY() == bPos.getY() - 1
                    && Math.abs(pos.getX() - bPos.getX()) <= 1
                    && Math.abs(pos.getZ() - bPos.getZ()) <= 1;
            if (isGlass || isBase) {
                event.setCanceled(true);
                if (event.getEntity() instanceof ServerPlayer sp) {
                    sp.sendSystemMessage(Component.translatable("message.wereworld.lunar_beacon_mine_core"), true);
                }
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onBeaconMinedDrops(BlockDropsEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || !sl.dimension().equals(ModDimensions.LUNAR_DEPTHS_LEVEL)) {
            return;
        }
        if (!event.getState().is(Blocks.BEACON)) return;
        BlockPos pos = event.getPos();
        LunarBeaconSavedData data = getData(sl);
        for (BeaconEntry entry : data.beacons) {
            if (!entry.active) continue;
            BlockPos bPos = BlockPos.of(entry.posLong);
            if (!pos.equals(bPos)) continue;

            // Minar el Faro Carmesí: suprime el drop del faro, explota como Creeper eléctrico y otorga abundante XP
            event.getDrops().clear();
            event.setDroppedExperience(0);
            event.setCanceled(true);
            clearRedBeaconStructure(sl, bPos);

            sl.explode(null, bPos.getX() + 0.5, bPos.getY() + 0.5, bPos.getZ() + 0.5,
                    6.0F, false, Level.ExplosionInteraction.BLOCK);
            spawnVisualLightning(sl, bPos);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, bPos.getX() + 0.5, bPos.getY() + 0.8, bPos.getZ() + 0.5,
                    48, 1.5, 1.2, 1.5, 0.2);
            sl.playSound(null, bPos, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 1.6F, 0.8F);

            ExperienceOrb.award(sl, Vec3.atCenterOf(bPos), XP_REWARD);

            entry.active = false;
            entry.respawnAtTick = sl.getGameTime() + MIN_RESPAWN_TICKS + sl.getRandom().nextInt(2500);
            data.setDirty();

            if (event.getBreaker() instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.lunar_beacon_destroyed", XP_REWARD));
            }
            return;
        }
    }

    private static BlockPos findSurfaceSpot(ServerLevel sl, BlockPos center, int minDist, int maxDist) {
        RandomSource rand = sl.getRandom();
        for (int attempt = 0; attempt < 8; attempt++) {
            double ang = rand.nextDouble() * Math.PI * 2.0;
            double dist = minDist + rand.nextDouble() * (maxDist - minDist);
            int x = center.getX() + (int) Math.round(Math.cos(ang) * dist);
            int z = center.getZ() + (int) Math.round(Math.sin(ang) * dist);
            BlockPos probe = new BlockPos(x, center.getY(), z);
            if (!sl.isLoaded(probe)) continue;
            int y = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y < 62 || y > 220) continue;
            BlockPos spot = new BlockPos(x, y, z);
            BlockState below = sl.getBlockState(spot.below());
            if (below.isSolidRender() && !below.is(Blocks.WATER) && !below.is(Blocks.LAVA)) {
                return spot;
            }
        }
        return null;
    }

    private static void placeRedBeacon(ServerLevel sl, BlockPos beaconPos) {
        // Base 3x3 necesaria para que el faro emita el haz vertical
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                sl.setBlock(beaconPos.offset(dx, -1, dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        sl.setBlock(beaconPos, Blocks.BEACON.defaultBlockState(), 3);
        var redGlass = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace("red_stained_glass"));
        sl.setBlock(beaconPos.above(), redGlass.defaultBlockState(), 3);

        // Despejar la columna 1x1 de cielo sobre el vidrio rojo para garantizar que el haz rojo sea visible siempre
        int topY = Math.max(beaconPos.getY() + 2, sl.getHeight(Heightmap.Types.WORLD_SURFACE, beaconPos.getX(), beaconPos.getZ()) + 2);
        for (int cy = beaconPos.getY() + 2; cy <= topY; cy++) {
            BlockPos col = new BlockPos(beaconPos.getX(), cy, beaconPos.getZ());
            if (!sl.getBlockState(col).isAir()) {
                sl.setBlock(col, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static void clearRedBeaconStructure(ServerLevel sl, BlockPos beaconPos) {
        sl.setBlock(beaconPos.above(), Blocks.AIR.defaultBlockState(), 3);
        sl.setBlock(beaconPos, Blocks.AIR.defaultBlockState(), 3);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos base = beaconPos.offset(dx, -1, dz);
                if (sl.getBlockState(base).is(Blocks.IRON_BLOCK)) {
                    sl.setBlock(base, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private static void spawnVisualLightning(ServerLevel sl, BlockPos pos) {
        if (BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("lightning_bolt"))
                .create(sl, EntitySpawnReason.EVENT) instanceof LightningBolt bolt) {
            bolt.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            bolt.setVisualOnly(true);
            sl.addFreshEntity(bolt);
        }
    }
}
