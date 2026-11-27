package com.wereworld.event;

import com.wereworld.Config;
import com.wereworld.WereWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

/**
 * Aumenta la aparición de fauna silvestre pasiva en las inmediaciones del jugador
 * para compensar la presencia de licántropos salvajes, configurable desde Config.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class WildlifeSpawnHandler {

    private static final int CHECK_INTERVAL_TICKS = 120; // Cada 6 segundos por jugador

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (!Config.WILDLIFE_BOOST_ENABLED.get()) {
            return;
        }
        double density = Config.WILDLIFE_DENSITY_MULTIPLIER.get();
        if (density <= 0.0 || !level.dimensionType().hasSkyLight() || player.isSpectator()) {
            return;
        }
        if ((player.tickCount + player.getId() * 17) % CHECK_INTERVAL_TICKS != 0) {
            return;
        }

        int radius = Config.WILDLIFE_SPAWN_RADIUS.get();
        int maxAnimals = Config.WILDLIFE_MAX_PER_AREA.get();

        int nearbyAnimals = level.getEntitiesOfClass(
                Animal.class,
                player.getBoundingBox().inflate(radius)
        ).size();

        if (nearbyAnimals >= maxAnimals) {
            return;
        }

        RandomSource random = level.getRandom();
        double baseChance = Math.min(1.0, 0.30 * density);
        int attempts = density >= 2.0 ? 2 : 1;

        for (int a = 0; a < attempts; a++) {
            if (nearbyAnimals >= maxAnimals) {
                break;
            }
            if (random.nextDouble() > baseChance) {
                continue;
            }
            int spawned = trySpawnWildlifeGroup(level, player, random, radius, density, maxAnimals - nearbyAnimals);
            nearbyAnimals += spawned;
        }
    }

    private static int trySpawnWildlifeGroup(
            ServerLevel level,
            Player player,
            RandomSource random,
            int radius,
            double density,
            int remainingCap) {

        int minDist = Math.min(18, Math.max(8, radius / 2));
        double angle = random.nextDouble() * Math.PI * 2.0;
        double dist = minDist + random.nextDouble() * Math.max(1, radius - minDist);

        int centerX = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
        int centerZ = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
        BlockPos centerPos = new BlockPos(centerX, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ), centerZ);

        if (!level.isLoaded(centerPos) || centerPos.getY() <= level.getMinY()) {
            return 0;
        }

        MobSpawnSettings mobSpawns = level.environmentAttributes()
                .getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, centerPos);
        if (mobSpawns == null) {
            return 0;
        }

        var creatureList = mobSpawns.getMobsToSpawn(MobCategory.CREATURE);
        if (creatureList == null || creatureList.isEmpty()) {
            return 0;
        }

        Optional<MobSpawnSettings.SpawnerData> optSpawner = creatureList.getRandom(random);
        if (optSpawner.isEmpty()) {
            return 0;
        }

        MobSpawnSettings.SpawnerData spawner = optSpawner.get();
        int rawCount = Math.max(1, (int) Math.round(spawner.count().sample(random) * Math.min(2.0, density)));
        int targetCount = Math.min(remainingCap, Math.min(4, rawCount));
        int spawned = 0;

        for (int i = 0; i < targetCount; i++) {
            int x = centerX + random.nextInt(7) - 3;
            int z = centerZ + random.nextInt(7) - 3;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);

            if (!level.isLoaded(pos) || !isValidGround(level, pos)) {
                continue;
            }

            var entity = spawner.type().create(level, EntitySpawnReason.NATURAL);
            if (!(entity instanceof Animal animal)) {
                if (entity != null) {
                    entity.discard();
                }
                return 0;
            }

            animal.setPos(x + 0.5, y, z + 0.5);
            animal.setYRot(random.nextFloat() * 360.0F);
            if (!level.noCollision(animal)) {
                animal.discard();
                continue;
            }

            animal.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
            if (level.addFreshEntity(animal)) {
                spawned++;
            }
        }
        return spawned;
    }

    private static boolean isValidGround(ServerLevel level, BlockPos pos) {
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());
        if (!feet.isAir() && !feet.canBeReplaced()) {
            return false;
        }
        if (!head.isAir() && !head.canBeReplaced()) {
            return false;
        }
        BlockState ground = level.getBlockState(pos.below());
        return ground.is(BlockTags.ANIMALS_SPAWNABLE_ON) || ground.isFaceSturdy(level, pos.below(), Direction.UP);
    }
}
