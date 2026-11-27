package com.wereworld.event;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Evento climático invernal efímero:
 * Aleatoriamente durante 1 día de juego (24,000 ticks) cae nieve en un radio
 * de 15 chunks (240 bloques) alrededor del jugador, genera nieve de nivel 1 y
 * congela fuentes de agua superficiales. Al finalizar el día, revierte la nieve
 * y el hielo generados restaurando la temperatura normal del bioma.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class WinterStormManager extends SavedData {

    private static final long STORM_DURATION_TICKS = 24000L; // 1 día de juego
    private static final long CHECK_INTERVAL_TICKS = 6000L;  // Revisar cada 5 minutos
    private static final long COOLDOWN_TICKS = 72000L;       // Mínimo 3 días entre tormentas
    private static final int RADIUS_BLOCKS = 15 * 16;        // 15 chunks = 240 bloques
    private static final int MAX_RECORDED_POSITIONS = 25000;

    private static final Codec<WinterStormManager> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("active", false).forGetter(d -> d.active),
            Codec.LONG.optionalFieldOf("expiresAt", 0L).forGetter(d -> d.expiresAtGameTime),
            Codec.LONG.optionalFieldOf("nextCheckAt", 6000L).forGetter(d -> d.nextCheckAtGameTime),
            Codec.LONG.listOf().optionalFieldOf("snow", List.of()).forGetter(d -> List.copyOf(d.snowPositions)),
            Codec.LONG.listOf().optionalFieldOf("ice", List.of()).forGetter(d -> List.copyOf(d.icePositions))
    ).apply(instance, WinterStormManager::new));

    public static final SavedDataType<WinterStormManager> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(WereWorld.MODID, "winter_storm"),
            WinterStormManager::new,
            CODEC
    );

    private boolean active;
    private long expiresAtGameTime;
    private long nextCheckAtGameTime;
    private final Set<Long> snowPositions = new HashSet<>();
    private final Set<Long> icePositions = new HashSet<>();

    public WinterStormManager() {
        this(false, 0L, CHECK_INTERVAL_TICKS, List.of(), List.of());
    }

    private WinterStormManager(boolean active, long expiresAt, long nextCheckAt, List<Long> snow, List<Long> ice) {
        this.active = active;
        this.expiresAtGameTime = expiresAt;
        this.nextCheckAtGameTime = nextCheckAt;
        this.snowPositions.addAll(snow);
        this.icePositions.addAll(ice);
    }

    public static WinterStormManager get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (level.players().isEmpty()) {
            return;
        }

        WinterStormManager data = get(level);
        long now = level.getGameTime();

        if (data.active) {
            if (now >= data.expiresAtGameTime) {
                data.active = false;
                data.nextCheckAtGameTime = now + COOLDOWN_TICKS;
                data.setDirty();
                for (ServerPlayer sp : level.players()) {
                    sp.sendSystemMessage(Component.translatable("message.wereworld.winter_storm_end"));
                }
            } else {
                tickActiveStorm(level, data, now);
            }
        } else {
            // Si quedaron bloques de nieve/hielo por revertir tras terminar el día, limpiarlos gradualmente
            if (!data.snowPositions.isEmpty() || !data.icePositions.isEmpty()) {
                revertBatch(level, data, 256);
            } else if (now >= data.nextCheckAtGameTime) {
                data.nextCheckAtGameTime = now + CHECK_INTERVAL_TICKS;
                if (level.getRandom().nextFloat() < 0.18F) {
                    data.active = true;
                    data.expiresAtGameTime = now + STORM_DURATION_TICKS;
                    for (ServerPlayer sp : level.players()) {
                        sp.sendSystemMessage(Component.translatable("message.wereworld.winter_storm_start"));
                    }
                }
                data.setDirty();
            }
        }
    }

    private static void tickActiveStorm(ServerLevel level, WinterStormManager data, long now) {
        RandomSource random = level.getRandom();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }
            // Partículas de nieve cayendo cerca del jugador
            if (now % 5 == 0) {
                for (int p = 0; p < 10; p++) {
                    double px = player.getX() + (random.nextDouble() - 0.5) * 28.0;
                    double py = player.getY() + 4.0 + random.nextDouble() * 8.0;
                    double pz = player.getZ() + (random.nextDouble() - 0.5) * 28.0;
                    level.sendParticles(player, ParticleTypes.SNOWFLAKE, false, false, px, py, pz, 1, 0.2, 0.2, 0.2, 0.01);
                }
            }

            // Generar nieve capa 1 y congelar agua superficial en radio de 15 chunks (240 bloques)
            if (now % 4 == 0 && (data.snowPositions.size() + data.icePositions.size()) < MAX_RECORDED_POSITIONS) {
                for (int i = 0; i < 12; i++) {
                    int dx = random.nextInt(RADIUS_BLOCKS * 2 + 1) - RADIUS_BLOCKS;
                    int dz = random.nextInt(RADIUS_BLOCKS * 2 + 1) - RADIUS_BLOCKS;
                    int x = player.getBlockX() + dx;
                    int z = player.getBlockZ() + dz;

                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.isLoaded(pos)) {
                        continue;
                    }

                    BlockState atPos = level.getBlockState(pos);
                    if (atPos.is(Blocks.WATER) && level.getFluidState(pos).isSource() && level.getBlockState(pos.above()).isAir()) {
                        level.setBlock(pos, Blocks.ICE.defaultBlockState(), 3);
                        data.icePositions.add(pos.asLong());
                        data.setDirty();
                    } else if (atPos.isAir()
                            && !level.getBlockState(pos.below()).is(Blocks.SNOW)
                            && Blocks.SNOW.defaultBlockState().canSurvive(level, pos)) {
                        level.setBlock(pos, Blocks.SNOW.defaultBlockState(), 3);
                        data.snowPositions.add(pos.asLong());
                        data.setDirty();
                    }
                }
            }
        }
    }

    private static void revertBatch(ServerLevel level, WinterStormManager data, int maxOps) {
        int ops = 0;
        if (!data.snowPositions.isEmpty()) {
            List<Long> toRemove = new ArrayList<>();
            for (Long packed : data.snowPositions) {
                BlockPos pos = BlockPos.of(packed);
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockState(pos).is(Blocks.SNOW)) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
                toRemove.add(packed);
                if (++ops >= maxOps) {
                    break;
                }
            }
            if (!toRemove.isEmpty()) {
                toRemove.forEach(data.snowPositions::remove);
                data.setDirty();
            }
        }

        if (ops < maxOps && !data.icePositions.isEmpty()) {
            List<Long> toRemove = new ArrayList<>();
            for (Long packed : data.icePositions) {
                BlockPos pos = BlockPos.of(packed);
                if (!level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockState(pos).is(Blocks.ICE)) {
                    level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
                }
                toRemove.add(packed);
                if (++ops >= maxOps) {
                    break;
                }
            }
            if (!toRemove.isEmpty()) {
                toRemove.forEach(data.icePositions::remove);
                data.setDirty();
            }
        }
    }
}
