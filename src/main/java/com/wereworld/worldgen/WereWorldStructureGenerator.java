package com.wereworld.worldgen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import com.wereworld.entity.HunterEntity;
import com.wereworld.entity.NyxarBossEntity;
import com.wereworld.entity.WerewolfEntity;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModPotions;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Generador procedural de estructuras de WereWorld v1.1:
 * 1. Cabaña de Cazadores (Hunter Cabin): aparece en regiones de aldeas/bosques/llanuras con Cazadores equipados.
 * 2. Calabozo de Licántropos (5 niveles): 4 niveles con licántropos normales + 4 a 8 Alfas, y un 5º nivel
 *    con el Jefe Final "Nyxar, el Verdugo de Plata Maldita".
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class WereWorldStructureGenerator {

    private static final int CABIN_GRID = 18;   // 1 cabaña potencial cada 18x18 chunks
    private static final int DUNGEON_GRID = 34; // 1 calabozo potencial cada 34x34 chunks

    private record PendingStructure(BlockPos ground, boolean isDungeon) {}
    private static final Deque<PendingStructure> PENDING_STRUCTURES = new ArrayDeque<>();

    public static class StructureSavedData extends SavedData {
        public static final Codec<StructureSavedData> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(inst -> inst.group(
                Codec.LONG.listOf().optionalFieldOf("generated_regions", List.of()).forGetter(d -> new ArrayList<>(d.generatedRegions)),
                Codec.LONG.listOf().optionalFieldOf("cabin_positions", List.of()).forGetter(d -> new ArrayList<>(d.cabinPositions)),
                Codec.LONG.listOf().optionalFieldOf("dungeon_positions", List.of()).forGetter(d -> new ArrayList<>(d.dungeonPositions))
        ).apply(inst, StructureSavedData::new));

        public static final SavedDataType<StructureSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "structures_v1"),
                StructureSavedData::new,
                CODEC
        );

        private final Set<Long> generatedRegions = new HashSet<>();
        private final List<Long> cabinPositions = new ArrayList<>();
        private final List<Long> dungeonPositions = new ArrayList<>();

        public StructureSavedData() {}

        public StructureSavedData(List<Long> regions, List<Long> cabins, List<Long> dungeons) {
            this.generatedRegions.addAll(regions);
            this.cabinPositions.addAll(cabins);
            this.dungeonPositions.addAll(dungeons);
        }

        public boolean markIfAbsent(long key) {
            if (this.generatedRegions.add(key)) {
                this.setDirty();
                return true;
            }
            return false;
        }

        public void recordCabin(BlockPos pos) {
            cabinPositions.add(pos.asLong());
            setDirty();
        }

        public void recordDungeon(BlockPos pos) {
            dungeonPositions.add(pos.asLong());
            setDirty();
        }

        public BlockPos findNearestCabin(BlockPos from) {
            return findNearest(cabinPositions, from);
        }

        public BlockPos findNearestDungeon(BlockPos from) {
            return findNearest(dungeonPositions, from);
        }

        private static BlockPos findNearest(List<Long> packed, BlockPos from) {
            BlockPos best = null;
            double bestSq = Double.MAX_VALUE;
            for (long p : packed) {
                BlockPos pos = BlockPos.of(p);
                double d = pos.distSqr(from);
                if (d < bestSq) {
                    bestSq = d;
                    best = pos;
                }
            }
            return best;
        }
    }

    public static StructureSavedData getDataPublic(ServerLevel level) {
        return getData(level);
    }

    private static StructureSavedData getData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(StructureSavedData.TYPE);
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }

        ChunkPos pos = chunk.getPos();
        // Evitar el spawn exacto (radio 4 chunks) para no obstruir al jugador inicial
        if (Math.abs(pos.x()) < 4 && Math.abs(pos.z()) < 4) {
            return;
        }

        StructureSavedData data = getData(level);

        // 1. Cabaña de Cazadores
        if (Math.floorMod(pos.x(), CABIN_GRID) == 5 && Math.floorMod(pos.z(), CABIN_GRID) == 5) {
            long regionKey = (((long) pos.x()) << 32) ^ (pos.z() & 0xFFFFFFFFL) ^ 0x434142494EL;
            if (data.markIfAbsent(regionKey)) {
                int bx = pos.getMinBlockX() + 8;
                int bz = pos.getMinBlockZ() + 8;
                int by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                BlockPos ground = new BlockPos(bx, by, bz);
                BlockState below = level.getBlockState(ground.below());
                if (by >= 62 && below.isSolidRender() && !below.is(Blocks.WATER) && !below.is(Blocks.ICE)) {
                    PENDING_STRUCTURES.addLast(new PendingStructure(ground, false));
                }
            }
        }

        // 2. Calabozo de Licántropos (5 niveles)
        if (Math.floorMod(pos.x(), DUNGEON_GRID) == 13 && Math.floorMod(pos.z(), DUNGEON_GRID) == 13) {
            long regionKey = (((long) pos.x()) << 32) ^ (pos.z() & 0xFFFFFFFFL) ^ 0x44554E4745L;
            if (data.markIfAbsent(regionKey)) {
                int bx = pos.getMinBlockX() + 8;
                int bz = pos.getMinBlockZ() + 8;
                int by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                BlockPos ground = new BlockPos(bx, by, bz);
                BlockState below = level.getBlockState(ground.below());
                if (by >= 62 && below.isSolidRender() && !below.is(Blocks.WATER)) {
                    PENDING_STRUCTURES.addLast(new PendingStructure(ground, true));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (PENDING_STRUCTURES.isEmpty() || level.getGameTime() % 10 != 0) {
            return;
        }
        PendingStructure next = PENDING_STRUCTURES.pollFirst();
        if (next == null) {
            return;
        }
        if (!level.isLoaded(next.ground())) {
            return;
        }
        StructureSavedData data = getData(level);
        if (next.isDungeon()) {
            generateWerewolfDungeon(level, next.ground());
            data.recordDungeon(next.ground());
        } else {
            generateHunterCabin(level, next.ground());
            data.recordCabin(next.ground());
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PENDING_STRUCTURES.clear();
    }

    /**
     * Genera la Cabaña de Cazadores con equipamiento, cofre de suministros y 2 Cazadores.
     */
    public static void generateHunterCabin(ServerLevel level, BlockPos origin) {
        com.wereworld.event.HunterSpawnHandler.registerCabin(level, origin);
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState log = ModBlocks.DARK_PINE_LOG.get().defaultBlockState();
        BlockState planks = ModBlocks.DARK_PINE_PLANKS.get().defaultBlockState();
        BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
        BlockState lantern = ModBlocks.STEEL_LANTERN.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // Limpiar y crear base 9x9
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                // Rellenar cimientos hasta suelo firme
                for (int dy = -3; dy <= -1; dy++) {
                    BlockPos p = origin.offset(dx, dy, dz);
                    if (!level.getBlockState(p).isSolidRender()) {
                        level.setBlock(p, cobble, 2);
                    }
                }
                // Piso de tablones de pino oscuro
                level.setBlock(origin.offset(dx, 0, dz), (Math.abs(dx) == 4 || Math.abs(dz) == 4) ? cobble : planks, 2);
                // Vaciar interior
                for (int dy = 1; dy <= 5; dy++) {
                    level.setBlock(origin.offset(dx, dy, dz), air, 2);
                }
            }
        }

        // Paredes (altura 4)
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    boolean edgeX = Math.abs(dx) == 4;
                    boolean edgeZ = Math.abs(dz) == 4;
                    if (!edgeX && !edgeZ) continue;
                    // Puerta frontal en z = 4, dx = 0
                    if (dz == 4 && dx == 0 && (dy == 1 || dy == 2)) continue;

                    BlockPos p = origin.offset(dx, dy, dz);
                    if (edgeX && edgeZ) {
                        level.setBlock(p, log, 2);
                    } else if (dy == 2 && ((edgeX && Math.abs(dz) <= 1) || (edgeZ && Math.abs(dx) == 2))) {
                        level.setBlock(p, glass, 2);
                    } else {
                        level.setBlock(p, planks, 2);
                    }
                }
            }
        }

        // Techo a dos aguas
        for (int step = 0; step <= 4; step++) {
            int y = 5 + step;
            for (int dz = -5; dz <= 5; dz++) {
                level.setBlock(origin.offset(-4 + step, y, dz), log, 2);
                level.setBlock(origin.offset(4 - step, y, dz), log, 2);
                if (step < 4) {
                    for (int ix = -3 + step; ix <= 3 - step; ix++) {
                        if (Math.abs(dz) == 4) {
                            level.setBlock(origin.offset(ix, y, dz), planks, 2);
                        }
                    }
                }
            }
        }

        // Interior: Linternas de acero, Mesa de Extracción y Cofre de Cazador
        level.setBlock(origin.offset(-2, 4, -2), lantern, 2);
        level.setBlock(origin.offset(2, 4, 2), lantern, 2);
        level.setBlock(origin.offset(0, 3, 5), lantern, 2);
        level.setBlock(origin.offset(-3, 1, -3), ModBlocks.EXTRACTION_TABLE.get().defaultBlockState(), 2);
        level.setBlock(origin.offset(-2, 1, -3), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);

        BlockPos chestPos = origin.offset(3, 1, -3);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            RandomSource rng = level.getRandom();
            chest.setItem(0, new ItemStack(ModItems.SILVER_INGOT.get(), 4 + rng.nextInt(5)));
            chest.setItem(1, new ItemStack(ModItems.STEEL_INGOT.get(), 3 + rng.nextInt(4)));
            chest.setItem(2, new ItemStack(ModItems.WOLFSBANE.get(), 2 + rng.nextInt(4)));
            chest.setItem(3, PotionContents.createItemStack(Items.POTION, ModPotions.LYCANTHROPY_RESISTANCE));
            chest.setItem(4, new ItemStack(ModItems.ARTISAN_BREAD.get(), 3 + rng.nextInt(3)));
            chest.setItem(5, new ItemStack(ModItems.GUIDE_BOOK.get(), 1));
        }

        // Invocar 2 Cazadores (uno dentro, uno patrullando fuera)
        for (int i = 0; i < 2; i++) {
            HunterEntity hunter = ModEntities.HUNTER.get().create(level, EntitySpawnReason.STRUCTURE);
            if (hunter != null) {
                BlockPos spawn = (i == 0) ? origin.offset(0, 1, 0) : origin.offset(0, 1, 6);
                hunter.setPos(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
                hunter.equipHunterGear();
                hunter.setPersistenceRequired();
                level.addFreshEntity(hunter);
            }
        }
    }

    /**
     * Genera el Calabozo de Licántropos de 5 niveles subterráneos:
     * - Entrada de piedra ruinosa en superficie.
     * - Niveles 1 a 4: licántropos normales + entre 4 y 8 Alfas distribuidos + cofres de botín.
     * - Nivel 5 (Final): Gran Arena de Nyxar con "Nyxar, el Verdugo de Plata Maldita".
     */
    public static void generateWerewolfDungeon(ServerLevel level, BlockPos surfaceOrigin) {
        RandomSource rng = level.getRandom();
        BlockState stoneBricks = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState mossyBricks = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState crackedBricks = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState obsidian = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        BlockState redNether = Blocks.RED_NETHER_BRICKS.defaultBlockState();
        BlockState bars = ModBlocks.STEEL_BARS.get().defaultBlockState();
        BlockState lantern = ModBlocks.STEEL_LANTERN.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Entrada en superficie (arco de piedra despejado, visible y escalera descendente con respaldo)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 6; dz++) {
                // Cimiento sólido para evitar huecos en laderas
                for (int dy = -2; dy <= 0; dy++) {
                    if (dz <= 4 || dy == 0) {
                        level.setBlock(surfaceOrigin.offset(dx, dy, dz), stoneBricks, 2);
                    }
                }
                // Despejar aire sobre la entrada y camino frontal
                for (int dy = 1; dy <= 7; dy++) {
                    level.setBlock(surfaceOrigin.offset(dx, dy, dz), air, 2);
                }
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 1; dy <= 5; dy++) {
                    boolean border = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                    if (border && !(dz == 3 && Math.abs(dx) <= 1 && dy <= 4)) {
                        level.setBlock(surfaceOrigin.offset(dx, dy, dz), rng.nextBoolean() ? stoneBricks : mossyBricks, 2);
                    }
                }
            }
        }
        // Pilares baliza de entrada (6 bloques) y linternas visibles a distancia
        for (int px : new int[]{-3, 3}) {
            level.setBlock(surfaceOrigin.offset(px, 6, 3), obsidian, 2);
            level.setBlock(surfaceOrigin.offset(px, 7, 3), lantern, 2);
        }
        level.setBlock(surfaceOrigin.offset(-2, 4, 3), lantern, 2);
        level.setBlock(surfaceOrigin.offset(2, 4, 3), lantern, 2);

        // Decidir total de Alfas entre 4 y 8 (repartidos en los pisos 1 a 4)
        int totalAlphas = 4 + rng.nextInt(5); // 4..8
        int[] alphasPerFloor = new int[4];
        for (int i = 0; i < totalAlphas; i++) {
            alphasPerFloor[i % 4]++;
        }

        int floorHeight = 7;
        int topFloorY = Math.max(level.getMinY() + 45, surfaceOrigin.getY() - 8);

        // Pozo de conexión desde la superficie al nivel 1 (con respaldo sólido para la escalera)
        for (int y = surfaceOrigin.getY(); y >= topFloorY; y--) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    level.setBlock(new BlockPos(surfaceOrigin.getX() + dx, y, surfaceOrigin.getZ() + dz), air, 2);
                }
            }
            level.setBlock(new BlockPos(surfaceOrigin.getX(), y, surfaceOrigin.getZ() - 2), stoneBricks, 2);
            level.setBlock(new BlockPos(surfaceOrigin.getX(), y, surfaceOrigin.getZ() - 1),
                    Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, net.minecraft.core.Direction.SOUTH), 2);
        }

        // 2. Construir niveles 1 a 4
        for (int floor = 0; floor < 4; floor++) {
            int fy = topFloorY - (floor * floorHeight);
            int half = 8; // Sala 17x17
            BlockPos center = new BlockPos(surfaceOrigin.getX(), fy, surfaceOrigin.getZ());

            for (int dx = -half; dx <= half; dx++) {
                for (int dz = -half; dz <= half; dz++) {
                    for (int dy = 0; dy <= floorHeight - 1; dy++) {
                        boolean isWall = Math.abs(dx) == half || Math.abs(dz) == half;
                        boolean isFloorOrCeil = dy == 0 || dy == floorHeight - 1;
                        BlockPos p = center.offset(dx, dy, dz);
                        if (isWall || isFloorOrCeil) {
                            BlockState mat = (floor >= 2) ? deepslate : (rng.nextInt(4) == 0 ? crackedBricks : stoneBricks);
                            level.setBlock(p, mat, 2);
                        } else {
                            level.setBlock(p, air, 2);
                        }
                    }
                }
            }

            // Pilares y linternas de acero
            for (int px : new int[]{-4, 4}) {
                for (int pz : new int[]{-4, 4}) {
                    for (int dy = 1; dy <= floorHeight - 2; dy++) {
                        level.setBlock(center.offset(px, dy, pz), floor >= 2 ? deepslate : stoneBricks, 2);
                    }
                    level.setBlock(center.offset(px, floorHeight - 2, pz + (pz > 0 ? -1 : 1)), lantern, 2);
                }
            }

            // Jaula decorativa con barrotes de acero + cofre de tesoro
            for (int dy = 1; dy <= 3; dy++) {
                level.setBlock(center.offset(6, dy, 5), bars, 2);
                level.setBlock(center.offset(5, dy, 6), bars, 2);
            }
            BlockPos chestPos = center.offset(6, 1, 6);
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
            if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                chest.setItem(0, new ItemStack(ModItems.SILVER_INGOT.get(), 3 + rng.nextInt(5)));
                chest.setItem(1, new ItemStack(ModItems.STEEL_INGOT.get(), 2 + rng.nextInt(4)));
                chest.setItem(2, new ItemStack(ModItems.WOLFITE_INGOT.get(), 1 + rng.nextInt(2)));
                chest.setItem(3, new ItemStack(ModItems.WEREWOLF_REMAINS.get(), 2 + rng.nextInt(4)));
                chest.setItem(4, new ItemStack(Items.GOLDEN_APPLE, 1 + rng.nextInt(2)));
            }

            // Escalera hacia el siguiente nivel
            int stairX = (floor % 2 == 0) ? -6 : 6;
            for (int dy = 0; dy >= -floorHeight; dy--) {
                level.setBlock(center.offset(stairX, dy, -6), air, 2);
                level.setBlock(center.offset(stairX, dy, -5), air, 2);
                level.setBlock(center.offset(stairX, dy, -7), deepslate, 2);
                level.setBlock(center.offset(stairX, dy, -6), Blocks.LADDER.defaultBlockState(), 2);
            }

            // Poblar con licántropos normales (3 a 5 por piso)
            int normalCount = 3 + rng.nextInt(3);
            for (int i = 0; i < normalCount; i++) {
                WerewolfEntity ww = ModEntities.WEREWOLF.get().create(level, EntitySpawnReason.STRUCTURE);
                if (ww != null) {
                    ww.setPos(center.getX() + rng.nextInt(9) - 4 + 0.5, fy + 1.0, center.getZ() + rng.nextInt(9) - 4 + 0.5);
                    ww.setPersistenceRequired();
                    level.addFreshEntity(ww);
                }
            }

            // Poblar con Alfas asignados a este piso (total 4-8 en todo el calabozo)
            for (int i = 0; i < alphasPerFloor[floor]; i++) {
                AlphaWerewolfEntity alpha = ModEntities.ALPHA_WEREWOLF.get().create(level, EntitySpawnReason.STRUCTURE);
                if (alpha != null) {
                    alpha.setPos(center.getX() + rng.nextInt(7) - 3 + 0.5, fy + 1.0, center.getZ() + rng.nextInt(7) - 3 + 0.5);
                    alpha.setPersistenceRequired();
                    level.addFreshEntity(alpha);
                }
            }
        }

        // 3. Nivel 5 (Final): Gran Arena de Nyxar (23x23x9)
        int bossY = topFloorY - (4 * floorHeight) - 2;
        int bossHalf = 11;
        BlockPos bossCenter = new BlockPos(surfaceOrigin.getX(), bossY, surfaceOrigin.getZ());

        for (int dx = -bossHalf; dx <= bossHalf; dx++) {
            for (int dz = -bossHalf; dz <= bossHalf; dz++) {
                for (int dy = 0; dy <= 9; dy++) {
                    boolean isWall = Math.abs(dx) == bossHalf || Math.abs(dz) == bossHalf;
                    boolean isFloorOrCeil = dy == 0 || dy == 9;
                    BlockPos p = bossCenter.offset(dx, dy, dz);
                    if (isWall || isFloorOrCeil) {
                        boolean accent = (Math.abs(dx) % 4 == 0 && Math.abs(dz) % 4 == 0);
                        level.setBlock(p, accent ? obsidian : (dy == 0 && (Math.abs(dx) <= 3 && Math.abs(dz) <= 3) ? redNether : deepslate), 2);
                    } else {
                        level.setBlock(p, air, 2);
                    }
                }
            }
        }

        // Pilares carmesí e iluminación en la sala del jefe
        for (int px : new int[]{-7, 7}) {
            for (int pz : new int[]{-7, 7}) {
                for (int dy = 1; dy <= 8; dy++) {
                    level.setBlock(bossCenter.offset(px, dy, pz), (dy == 4 || dy == 5) ? obsidian : redNether, 2);
                }
                level.setBlock(bossCenter.offset(px, 6, pz > 0 ? pz - 1 : pz + 1), lantern, 2);
            }
        }

        // Conectar escalera del nivel 4 al nivel 5
        for (int y = bossY + 1; y <= topFloorY - (3 * floorHeight); y++) {
            level.setBlock(new BlockPos(surfaceOrigin.getX() + 6, y, surfaceOrigin.getZ() - 6), Blocks.LADDER.defaultBlockState(), 2);
            level.setBlock(new BlockPos(surfaceOrigin.getX() + 6, y, surfaceOrigin.getZ() - 5), air, 2);
        }

        // Invocar al Jefe Final: "Nyxar, el Verdugo de Plata Maldita"
        NyxarBossEntity nyxar = ModEntities.NYXAR_BOSS.get().create(level, EntitySpawnReason.STRUCTURE);
        if (nyxar != null) {
            nyxar.setPos(bossCenter.getX() + 0.5, bossY + 1.0, bossCenter.getZ() + 0.5);
            nyxar.setPersistenceRequired();
            level.addFreshEntity(nyxar);
        }

        // Registrar protección de la Cámara de Nyxar (indestructible mientras haya licántropos vivos en pisos 1-4)
        com.wereworld.dungeon.DungeonProtectionManager.registerRegion(
                level,
                "nyxar_chamber_" + bossCenter.asLong(),
                bossCenter.offset(-bossHalf, 0, -bossHalf),
                bossCenter.offset(bossHalf, 9, bossHalf)
        );
    }

    @SubscribeEvent
    public static void onPlayerTickCompass(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp)) return;
        if (sp.tickCount % 20 != 0) return;
        if (!(sp.level() instanceof ServerLevel sl) || !sl.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
            if (sp.getPersistentData().getBooleanOr("wereworld_nyxar_hud_active", false)) {
                sp.getPersistentData().putBoolean("wereworld_nyxar_hud_active", false);
                com.wereworld.network.SyncNyxarCompassPayload.send(sp, false, 0, 0, 0);
            }
            return;
        }
        BlockPos nearest = getData(sl).findNearestDungeon(sp.blockPosition());
        if (nearest != null && nearest.distSqr(sp.blockPosition()) <= 160.0 * 160.0) {
            sp.getPersistentData().putBoolean("wereworld_nyxar_hud_active", true);
            com.wereworld.network.SyncNyxarCompassPayload.send(sp, true, nearest.getX(), nearest.getY() + 1, nearest.getZ());
        } else if (sp.getPersistentData().getBooleanOr("wereworld_nyxar_hud_active", false)) {
            sp.getPersistentData().putBoolean("wereworld_nyxar_hud_active", false);
            com.wereworld.network.SyncNyxarCompassPayload.send(sp, false, 0, 0, 0);
        }
    }
}
