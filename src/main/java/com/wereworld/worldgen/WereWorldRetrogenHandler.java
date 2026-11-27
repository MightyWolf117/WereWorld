package com.wereworld.worldgen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.wereworld.Config;
import com.wereworld.WereWorld;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class WereWorldRetrogenHandler {

    private static final TagKey<Biome> HAS_WOLFSBANE_TAG =
            TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(WereWorld.MODID, "has_wolfsbane"));

    private static final Map<ResourceKey<Level>, Deque<ChunkPos>> PENDING_CHUNKS = new HashMap<>();

    public static class RetrogenSavedData extends SavedData {
        public static final Codec<RetrogenSavedData> CODEC = Codec.LONG.listOf()
                .fieldOf("processed_chunks")
                .xmap(RetrogenSavedData::new, data -> new ArrayList<>(data.processedChunks))
                .codec();

        public static final SavedDataType<RetrogenSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "retrogen_v1"),
                RetrogenSavedData::new,
                CODEC
        );

        private final Set<Long> processedChunks = new HashSet<>();

        public RetrogenSavedData() {}

        public RetrogenSavedData(List<Long> chunks) {
            this.processedChunks.addAll(chunks);
        }

        public boolean isProcessed(long chunkKey) {
            return this.processedChunks.contains(chunkKey);
        }

        public void markProcessed(long chunkKey) {
            if (this.processedChunks.add(chunkKey)) {
                this.setDirty();
            }
        }
    }

    public static RetrogenSavedData getData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(RetrogenSavedData.TYPE);
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!Config.RETROGEN_ENABLED.get()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }

        ResourceKey<Level> dim = serverLevel.dimension();
        if (dim != Level.OVERWORLD && dim != Level.NETHER) {
            return;
        }

        ChunkPos pos = chunk.getPos();
        RetrogenSavedData data = getData(serverLevel);
        if (!data.isProcessed(pos.pack())) {
            PENDING_CHUNKS.computeIfAbsent(dim, k -> new ArrayDeque<>()).addLast(pos);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!Config.RETROGEN_ENABLED.get()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        Deque<ChunkPos> queue = PENDING_CHUNKS.get(serverLevel.dimension());
        if (queue == null || queue.isEmpty()) {
            return;
        }

        RetrogenSavedData data = getData(serverLevel);
        int processedThisTick = 0;
        while (!queue.isEmpty() && processedThisTick < 2) {
            ChunkPos pos = queue.pollFirst();
            if (pos == null || data.isProcessed(pos.pack())) {
                continue;
            }
            if (!serverLevel.hasChunk(pos.x(), pos.z())) {
                continue;
            }
            LevelChunk chunk = serverLevel.getChunk(pos.x(), pos.z());
            retrogenerateChunk(serverLevel, chunk, false);
            data.markProcessed(pos.pack());
            processedThisTick++;
        }
    }

    /**
     * Retrogenera minerales (Plata, Plomo, Azufre) y plantas (Wolfsbane) en un chunk ya explorado
     * solo si no existen previamente (o si force == true). Nunca sobrescribe bloques construidos por jugadores.
     *
     * @return arreglo [vetasDeMineralColocadas, floresWolfsbaneColocadas]
     */
    public static int[] retrogenerateChunk(ServerLevel level, LevelChunk chunk, boolean force) {
        ChunkPos cpos = chunk.getPos();
        int minX = cpos.getMinBlockX();
        int minZ = cpos.getMinBlockZ();
        int oresPlaced = 0;
        int plantsPlaced = 0;

        long seed = level.getSeed() ^ (cpos.x() * 341873128712L) ^ (cpos.z() * 132897987541L) ^ 0x57455245L;
        Random rng = new Random(seed);

        if (level.dimension() == Level.OVERWORLD) {
            boolean alreadyHasOres = !force && chunkContainsWereWorldOres(chunk);
            if (!alreadyHasOres) {
                int silverVeins = Config.SILVER_ORE_VEINS_PER_CHUNK.get();
                int silverSize = Config.SILVER_ORE_VEIN_SIZE.get();
                int leadVeins = Config.LEAD_ORE_VEINS_PER_CHUNK.get();
                int leadSize = Config.LEAD_ORE_VEIN_SIZE.get();
                int sulfurVeins = Math.max(4, Config.SULFUR_ORE_VEINS_PER_CHUNK.get() - 2);
                int sulfurSize = Math.min(10, Config.SULFUR_ORE_VEIN_SIZE.get());

                for (int i = 0; i < silverVeins; i++) {
                    int x = minX + rng.nextInt(16);
                    int z = minZ + rng.nextInt(16);
                    int y = -48 + rng.nextInt(96);
                    oresPlaced += placeVein(level, x, y, z, silverSize, rng,
                            ModBlocks.SILVER_ORE.get().defaultBlockState(),
                            ModBlocks.DEEPSLATE_SILVER_ORE.get().defaultBlockState(), false);
                }

                for (int i = 0; i < leadVeins; i++) {
                    int x = minX + rng.nextInt(16);
                    int z = minZ + rng.nextInt(16);
                    int y = -56 + rng.nextInt(112);
                    oresPlaced += placeVein(level, x, y, z, leadSize, rng,
                            ModBlocks.LEAD_ORE.get().defaultBlockState(),
                            ModBlocks.DEEPSLATE_LEAD_ORE.get().defaultBlockState(), false);
                }

                for (int i = 0; i < sulfurVeins; i++) {
                    int x = minX + rng.nextInt(16);
                    int z = minZ + rng.nextInt(16);
                    int y = -60 + rng.nextInt(92);
                    oresPlaced += placeVein(level, x, y, z, sulfurSize, rng,
                            ModBlocks.SULFUR_ORE.get().defaultBlockState(),
                            ModBlocks.SULFUR_ORE.get().defaultBlockState(), false);
                }
            }

            // Retrogenerar flores de Wolfsbane en biomas forestales / templados si no existen en superficie
            BlockPos centerSurface = new BlockPos(minX + 8, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, minX + 8, minZ + 8), minZ + 8);
            if (level.getBiome(centerSurface).is(HAS_WOLFSBANE_TAG)) {
                if ((force || rng.nextFloat() < 0.25F) && !chunkContainsWolfsbane(chunk)) {
                    int count = 2 + rng.nextInt(4);
                    BlockState wolfsbaneState = ModBlocks.WOLFSBANE.get().defaultBlockState();
                    for (int i = 0; i < count; i++) {
                        int x = minX + 2 + rng.nextInt(12);
                        int z = minZ + 2 + rng.nextInt(12);
                        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockPos below = pos.below();
                        BlockState belowState = level.getBlockState(below);
                        if (level.getBlockState(pos).isAir()
                                && (belowState.is(Blocks.GRASS_BLOCK) || belowState.is(Blocks.PODZOL) || belowState.is(Blocks.DIRT) || belowState.is(Blocks.COARSE_DIRT))) {
                            level.setBlock(pos, wolfsbaneState, 2);
                            plantsPlaced++;
                        }
                    }
                }
            }
        } else if (level.dimension() == Level.NETHER) {
            boolean alreadyHasSulfur = !force && chunkContainsWereWorldOres(chunk);
            if (!alreadyHasSulfur) {
                int sulfurVeins = Config.SULFUR_ORE_VEINS_PER_CHUNK.get();
                int sulfurSize = Config.SULFUR_ORE_VEIN_SIZE.get();
                for (int i = 0; i < sulfurVeins; i++) {
                    int x = minX + rng.nextInt(16);
                    int z = minZ + rng.nextInt(16);
                    int y = 10 + rng.nextInt(107);
                    oresPlaced += placeVein(level, x, y, z, sulfurSize, rng,
                            ModBlocks.SULFUR_ORE.get().defaultBlockState(),
                            ModBlocks.SULFUR_ORE.get().defaultBlockState(), true);
                }
            }
        }

        return new int[]{oresPlaced, plantsPlaced};
    }

    private static boolean chunkContainsWereWorldOres(LevelChunk chunk) {
        Block silver = ModBlocks.SILVER_ORE.get();
        Block deepSilver = ModBlocks.DEEPSLATE_SILVER_ORE.get();
        Block lead = ModBlocks.LEAD_ORE.get();
        Block deepLead = ModBlocks.DEEPSLATE_LEAD_ORE.get();
        Block sulfur = ModBlocks.SULFUR_ORE.get();

        for (var section : chunk.getSections()) {
            if (section == null || section.hasOnlyAir()) {
                continue;
            }
            if (section.maybeHas(state -> state.is(silver) || state.is(deepSilver) || state.is(lead) || state.is(deepLead) || state.is(sulfur))) {
                return true;
            }
        }
        return false;
    }

    private static boolean chunkContainsWolfsbane(LevelChunk chunk) {
        Block wolfsbane = ModBlocks.WOLFSBANE.get();
        for (var section : chunk.getSections()) {
            if (section == null || section.hasOnlyAir()) {
                continue;
            }
            if (section.maybeHas(state -> state.is(wolfsbane))) {
                return true;
            }
        }
        return false;
    }

    private static int placeVein(
            ServerLevel level,
            int startX,
            int startY,
            int startZ,
            int size,
            Random rng,
            BlockState stoneOre,
            BlockState deepslateOre,
            boolean isNether
    ) {
        int placed = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(startX, startY, startZ);
        for (int i = 0; i < size; i++) {
            BlockState current = level.getBlockState(cursor);
            if (isNether) {
                if (current.is(Blocks.NETHERRACK)) {
                    level.setBlock(cursor, stoneOre, 2);
                    placed++;
                }
            } else {
                if (current.is(BlockTags.STONE_ORE_REPLACEABLES)) {
                    level.setBlock(cursor, stoneOre, 2);
                    placed++;
                } else if (current.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) {
                    level.setBlock(cursor, deepslateOre, 2);
                    placed++;
                }
            }

            // Caminata aleatoria compacta para formar vetas naturales
            cursor.move(rng.nextInt(3) - 1, rng.nextInt(3) - 1, rng.nextInt(3) - 1);
            if (cursor.getY() < level.getMinY() + 4 || cursor.getY() > level.getMaxY() - 4) {
                break;
            }
        }
        return placed;
    }

    // =========================================================================
    // OBTENCIÓN NATURAL DE SEMILLAS DE ARROZ AL CORTAR HIERBA SILVESTRE
    // =========================================================================
    @SubscribeEvent
    public static void onGrassDrops(BlockDropsEvent event) {
        ServerLevel level = event.getLevel();
        BlockState state = event.getState();
        if (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)) {
            ItemStack tool = event.getTool();
            if (tool.is(Items.SHEARS)) {
                return;
            }
            if (level.getRandom().nextFloat() < 0.08F) {
                BlockPos pos = event.getPos();
                event.getDrops().add(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5,
                        new ItemStack(ModItems.RICE_SEEDS.get(), 1)));
            }
        }
    }
}
