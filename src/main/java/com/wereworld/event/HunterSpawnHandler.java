package com.wereworld.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;
import com.wereworld.entity.HunterEntity;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Gestiona:
 * 1. Patrullas aleatorias de 4 Cazadores por el mundo.
 * 2. Aparición aleatoria en Cabañas de Cazadores (máx. 10/minuto, máx. 15 en 100 bloques).
 * 3. Coto de Cazadores (pilar 1x3 rodeado por las 4 caras de su base con Wolfsbane):
 *    radio de 20 bloques, hasta 6 cazadores para proteger hogares y aldeas.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class HunterSpawnHandler {

    private static final int PATROL_SIZE = 4;
    private static final int CABIN_MAX_PER_MINUTE = 10;
    private static final int CABIN_MAX_NEARBY = 15;
    private static final double CABIN_RADIUS = 100.0D;

    private static final int OUTPOST_MAX_HUNTERS = 6;
    private static final int OUTPOST_RADIUS = 20;

    private static final Map<Long, MinuteWindow> CABIN_MINUTE_LIMITS = new HashMap<>();

    private static class MinuteWindow {
        long windowStartTick;
        int spawnsInWindow;
    }

    public static class HunterStructuresSavedData extends SavedData {
        public static final Codec<HunterStructuresSavedData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.LONG.listOf().optionalFieldOf("cabins", List.of()).forGetter(d -> new ArrayList<>(d.cabins)),
                Codec.LONG.listOf().optionalFieldOf("outposts", List.of()).forGetter(d -> new ArrayList<>(d.outposts))
        ).apply(inst, HunterStructuresSavedData::new));

        public static final SavedDataType<HunterStructuresSavedData> TYPE = new SavedDataType<>(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(WereWorld.MODID, "hunter_structures"),
                HunterStructuresSavedData::new,
                CODEC
        );

        public final Set<Long> cabins = new LinkedHashSet<>();
        public final Set<Long> outposts = new LinkedHashSet<>();

        public HunterStructuresSavedData() {}

        public HunterStructuresSavedData(List<Long> cabins, List<Long> outposts) {
            this.cabins.addAll(cabins);
            this.outposts.addAll(outposts);
        }
    }

    private static HunterStructuresSavedData getData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(HunterStructuresSavedData.TYPE);
    }

    public static void registerCabin(ServerLevel level, BlockPos origin) {
        HunterStructuresSavedData data = getData(level);
        if (data.cabins.add(origin.asLong())) {
            data.setDirty();
        }
    }

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || sl.dimension() != Level.OVERWORLD) {
            return;
        }
        BlockPos placedPos = event.getPos();
        BlockState placedState = event.getPlacedBlock();
        List<BlockPos> candidates = new ArrayList<>();

        if (placedState.is(ModBlocks.WOLFSBANE.get())) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                candidates.add(placedPos.relative(dir));
            }
        } else {
            candidates.add(placedPos);
            candidates.add(placedPos.below(1));
            candidates.add(placedPos.below(2));
        }

        HunterStructuresSavedData data = getData(sl);
        for (BlockPos base : candidates) {
            if (isValidOutpost(sl, base) && data.outposts.add(base.asLong())) {
                data.setDirty();
                sl.playSound(null, base, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.9F, 1.15F);
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, base.getX() + 0.5, base.getY() + 1.5, base.getZ() + 0.5, 16, 0.6, 0.8, 0.6, 0.05);
                if (event.getEntity() instanceof ServerPlayer sp) {
                    sp.sendSystemMessage(Component.translatable("message.wereworld.hunter_outpost_created"));
                }
            }
        }
    }

    public static boolean isValidOutpost(ServerLevel level, BlockPos base) {
        // Suelo bajo la base debe ser sólido
        if (level.getBlockState(base.below()).isAir()) {
            return false;
        }
        // Pilar 1x3 vertical (base, base+1, base+2) sólido, y base+3 libre
        for (int dy = 0; dy < 3; dy++) {
            BlockState st = level.getBlockState(base.above(dy));
            if (st.isAir() || st.is(ModBlocks.WOLFSBANE.get())) {
                return false;
            }
        }
        if (!level.getBlockState(base.above(3)).isAir()) {
            return false;
        }
        // Las 4 caras horizontales del bloque base en contacto con el suelo deben tener Wolfsbane
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(base.relative(dir)).is(ModBlocks.WOLFSBANE.get())) {
                return false;
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || sl.dimension() != Level.OVERWORLD) {
            return;
        }
        long gameTime = sl.getGameTime();
        HunterStructuresSavedData data = getData(sl);

        // 1. Coto de Cazadores: chequeo cada 5s (100 ticks)
        if (gameTime % 100L == 0L && !data.outposts.isEmpty()) {
            tickOutposts(sl, data);
        }

        // 2. Cabañas de Cazadores: chequeo cada 6s (120 ticks -> máx 10/min)
        if (gameTime % 120L == 0L && !data.cabins.isEmpty()) {
            tickCabins(sl, data, gameTime);
        }

        // 3. Patrulla aleatoria de 4 Cazadores cada 2 minutos (2400 ticks)
        if (gameTime % 2400L == 0L && !sl.players().isEmpty()) {
            tickWorldPatrols(sl);
        }
    }

    private static void tickOutposts(ServerLevel sl, HunterStructuresSavedData data) {
        boolean dirty = false;
        Iterator<Long> it = data.outposts.iterator();
        while (it.hasNext()) {
            long packed = it.next();
            BlockPos base = BlockPos.of(packed);
            if (!sl.isLoaded(base)) {
                continue;
            }
            if (!isValidOutpost(sl, base)) {
                it.remove();
                dirty = true;
                continue;
            }
            AABB box = new AABB(base).inflate(OUTPOST_RADIUS);
            long count = sl.getEntitiesOfClass(HunterEntity.class, box,
                    h -> h.isAlive() && h.distanceToSqr(base.getX() + 0.5, base.getY(), base.getZ() + 0.5) <= OUTPOST_RADIUS * OUTPOST_RADIUS).size();
            if (count < OUTPOST_MAX_HUNTERS && sl.getRandom().nextFloat() < 0.65F) {
                spawnHunterNear(sl, base, 3, OUTPOST_RADIUS - 2);
            }
        }
        if (dirty) {
            data.setDirty();
        }
    }

    private static void tickCabins(ServerLevel sl, HunterStructuresSavedData data, long gameTime) {
        for (long packed : data.cabins) {
            BlockPos cabin = BlockPos.of(packed);
            if (!sl.isLoaded(cabin)) {
                continue;
            }
            MinuteWindow win = CABIN_MINUTE_LIMITS.computeIfAbsent(packed, k -> new MinuteWindow());
            if (gameTime - win.windowStartTick >= 1200L) {
                win.windowStartTick = gameTime;
                win.spawnsInWindow = 0;
            }
            if (win.spawnsInWindow >= CABIN_MAX_PER_MINUTE) {
                continue;
            }
            AABB box = new AABB(cabin).inflate(CABIN_RADIUS);
            long nearby = sl.getEntitiesOfClass(HunterEntity.class, box,
                    h -> h.isAlive() && h.distanceToSqr(cabin.getX() + 0.5, cabin.getY(), cabin.getZ() + 0.5) <= CABIN_RADIUS * CABIN_RADIUS).size();
            if (nearby >= CABIN_MAX_NEARBY) {
                continue;
            }
            if (sl.getRandom().nextFloat() < 0.30F) {
                if (spawnHunterNear(sl, cabin, 5, 18)) {
                    win.spawnsInWindow++;
                }
            }
        }
    }

    private static void tickWorldPatrols(ServerLevel sl) {
        RandomSource rng = sl.getRandom();
        if (rng.nextFloat() >= 0.22F) {
            return;
        }
        List<ServerPlayer> players = sl.players();
        ServerPlayer anchor = players.get(rng.nextInt(players.size()));
        if (anchor.isSpectator()) {
            return;
        }
        int dist = 28 + rng.nextInt(24);
        double angle = rng.nextDouble() * Math.PI * 2.0;
        int cx = (int) Math.floor(anchor.getX() + Math.cos(angle) * dist);
        int cz = (int) Math.floor(anchor.getZ() + Math.sin(angle) * dist);
        BlockPos center = new BlockPos(cx, anchor.getBlockY(), cz);
        if (!sl.isLoaded(center)) {
            return;
        }

        AABB checkBox = new AABB(center).inflate(60.0D);
        if (!sl.getEntitiesOfClass(HunterEntity.class, checkBox).isEmpty()) {
            return;
        }

        int[][] offsets = {{-2, -2}, {2, -2}, {-2, 2}, {2, 2}};
        for (int i = 0; i < PATROL_SIZE; i++) {
            int sx = cx + offsets[i][0];
            int sz = cz + offsets[i][1];
            int sy = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
            BlockPos spawnPos = new BlockPos(sx, sy, sz);
            if (sl.getBlockState(spawnPos.below()).isAir() || !sl.getBlockState(spawnPos).isAir()) {
                continue;
            }
            HunterEntity hunter = ModEntities.HUNTER.get().create(sl, EntitySpawnReason.NATURAL);
            if (hunter != null) {
                hunter.setPos(sx + 0.5, sy, sz + 0.5);
                sl.addFreshEntity(hunter);
            }
        }
    }

    private static boolean spawnHunterNear(ServerLevel sl, BlockPos center, int minR, int maxR) {
        RandomSource rng = sl.getRandom();
        for (int attempt = 0; attempt < 6; attempt++) {
            int dx = (rng.nextBoolean() ? 1 : -1) * (minR + rng.nextInt(Math.max(1, maxR - minR + 1)));
            int dz = (rng.nextBoolean() ? 1 : -1) * (minR + rng.nextInt(Math.max(1, maxR - minR + 1)));
            int sx = center.getX() + dx;
            int sz = center.getZ() + dz;
            int sy = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
            BlockPos spawnPos = new BlockPos(sx, sy, sz);
            if (Math.abs(sy - center.getY()) > 14) {
                continue;
            }
            if (!sl.getBlockState(spawnPos).isAir() || sl.getBlockState(spawnPos.below()).isAir()) {
                continue;
            }
            HunterEntity hunter = ModEntities.HUNTER.get().create(sl, EntitySpawnReason.EVENT);
            if (hunter != null) {
                hunter.setPos(sx + 0.5, sy, sz + 0.5);
                sl.addFreshEntity(hunter);
                return true;
            }
        }
        return false;
    }
}
