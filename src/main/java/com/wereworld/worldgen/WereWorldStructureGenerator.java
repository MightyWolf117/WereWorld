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
    private static final int HUNTER_VILLAGE_GRID = 20; // Pueblo de Cazadores
    private static final int WOLF_NATION_GRID = 22;    // La Nación de los Lobos
    private static final int WILD_DEN_GRID = 19;       // Guarida de Licántropos Salvajes

    private enum StructureKind { CABIN, DUNGEON, HUNTER_VILLAGE, WOLF_NATION, WILD_DEN }
    private record PendingStructure(BlockPos ground, StructureKind kind) {}
    private static final Deque<PendingStructure> PENDING_STRUCTURES = new ArrayDeque<>();

    public static class StructureSavedData extends SavedData {
        public static final Codec<StructureSavedData> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(inst -> inst.group(
                Codec.LONG.listOf().optionalFieldOf("generated_regions", List.of()).forGetter(d -> new ArrayList<>(d.generatedRegions)),
                Codec.LONG.listOf().optionalFieldOf("cabin_positions", List.of()).forGetter(d -> new ArrayList<>(d.cabinPositions)),
                Codec.LONG.listOf().optionalFieldOf("dungeon_positions", List.of()).forGetter(d -> new ArrayList<>(d.dungeonPositions)),
                Codec.LONG.listOf().optionalFieldOf("hunter_village_positions", List.of()).forGetter(d -> new ArrayList<>(d.hunterVillagePositions)),
                Codec.LONG.listOf().optionalFieldOf("wolf_nation_positions", List.of()).forGetter(d -> new ArrayList<>(d.wolfNationPositions)),
                Codec.LONG.listOf().optionalFieldOf("wild_den_positions", List.of()).forGetter(d -> new ArrayList<>(d.wildDenPositions))
        ).apply(inst, StructureSavedData::new));

        public static final SavedDataType<StructureSavedData> TYPE = new SavedDataType<>(
                Identifier.fromNamespaceAndPath(WereWorld.MODID, "structures_v1"),
                StructureSavedData::new,
                CODEC
        );

        private final Set<Long> generatedRegions = new HashSet<>();
        private final List<Long> cabinPositions = new ArrayList<>();
        private final List<Long> dungeonPositions = new ArrayList<>();
        private final List<Long> hunterVillagePositions = new ArrayList<>();
        private final List<Long> wolfNationPositions = new ArrayList<>();
        private final List<Long> wildDenPositions = new ArrayList<>();

        public StructureSavedData() {}

        public StructureSavedData(List<Long> regions, List<Long> cabins, List<Long> dungeons,
                                  List<Long> hunterVillages, List<Long> wolfNations, List<Long> wildDens) {
            this.generatedRegions.addAll(regions);
            this.cabinPositions.addAll(cabins);
            this.dungeonPositions.addAll(dungeons);
            this.hunterVillagePositions.addAll(hunterVillages);
            this.wolfNationPositions.addAll(wolfNations);
            this.wildDenPositions.addAll(wildDens);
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

        public void recordHunterVillage(BlockPos pos) {
            hunterVillagePositions.add(pos.asLong());
            setDirty();
        }

        public void recordWolfNation(BlockPos pos) {
            wolfNationPositions.add(pos.asLong());
            setDirty();
        }

        public void recordWildDen(BlockPos pos) {
            wildDenPositions.add(pos.asLong());
            setDirty();
        }

        public BlockPos findNearestCabin(BlockPos from) {
            return findNearest(cabinPositions, from);
        }

        public BlockPos findNearestDungeon(BlockPos from) {
            return findNearest(dungeonPositions, from);
        }

        public BlockPos findNearestHunterVillage(BlockPos from) {
            return findNearest(hunterVillagePositions, from);
        }

        public BlockPos findNearestWolfNation(BlockPos from) {
            return findNearest(wolfNationPositions, from);
        }

        public BlockPos findNearestWildDen(BlockPos from) {
            return findNearest(wildDenPositions, from);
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
                    PENDING_STRUCTURES.addLast(new PendingStructure(ground, StructureKind.CABIN));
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
                    PENDING_STRUCTURES.addLast(new PendingStructure(ground, StructureKind.DUNGEON));
                }
            }
        }

        // 3. Pueblo de Cazadores (murallas de plata, arqueros, cultivos de wolfsbane y Líder)
        if (Math.floorMod(pos.x(), HUNTER_VILLAGE_GRID) == 6 && Math.floorMod(pos.z(), HUNTER_VILLAGE_GRID) == 6) {
            long regionKey = (((long) pos.x()) << 32) ^ (pos.z() & 0xFFFFFFFFL) ^ 0x4856494C4CL;
            if (data.markIfAbsent(regionKey)) {
                int bx = pos.getMinBlockX() + 8;
                int bz = pos.getMinBlockZ() + 8;
                int by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                BlockPos ground = new BlockPos(bx, by, bz);
                BlockState below = level.getBlockState(ground.below());
                if (by >= 62 && below.isSolidRender() && !below.is(Blocks.WATER) && !below.is(Blocks.ICE)) {
                    PENDING_STRUCTURES.addLast(new PendingStructure(ground, StructureKind.HUNTER_VILLAGE));
                }
            }
        }

        // 4. La Nación de los Lobos (murallas altas, casas altas con camas dobles, corrales, redstone, altar lunar y Okchan)
        if (Math.floorMod(pos.x(), WOLF_NATION_GRID) == 15 && Math.floorMod(pos.z(), WOLF_NATION_GRID) == 15) {
            long regionKey = (((long) pos.x()) << 32) ^ (pos.z() & 0xFFFFFFFFL) ^ 0x574E415449L;
            if (data.markIfAbsent(regionKey)) {
                int bx = pos.getMinBlockX() + 8;
                int bz = pos.getMinBlockZ() + 8;
                int by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                BlockPos ground = new BlockPos(bx, by, bz);
                BlockState below = level.getBlockState(ground.below());
                if (by >= 62 && below.isSolidRender() && !below.is(Blocks.WATER) && !below.is(Blocks.ICE)) {
                    PENDING_STRUCTURES.addLast(new PendingStructure(ground, StructureKind.WOLF_NATION));
                }
            }
        }

        // 5. Guarida de Licántropos Salvajes (estilo templo de jungla, piedra musgosa, camas de paja y fogatas)
        if (Math.floorMod(pos.x(), WILD_DEN_GRID) == 10 && Math.floorMod(pos.z(), WILD_DEN_GRID) == 10) {
            long regionKey = (((long) pos.x()) << 32) ^ (pos.z() & 0xFFFFFFFFL) ^ 0x57494C4444L;
            if (data.markIfAbsent(regionKey)) {
                int bx = pos.getMinBlockX() + 8;
                int bz = pos.getMinBlockZ() + 8;
                int by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                BlockPos ground = new BlockPos(bx, by, bz);
                BlockState below = level.getBlockState(ground.below());
                if (by >= 62 && below.isSolidRender() && !below.is(Blocks.WATER) && !below.is(Blocks.ICE)) {
                    PENDING_STRUCTURES.addLast(new PendingStructure(ground, StructureKind.WILD_DEN));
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
        switch (next.kind()) {
            case DUNGEON -> {
                generateWerewolfDungeon(level, next.ground());
                data.recordDungeon(next.ground());
            }
            case CABIN -> {
                generateHunterCabin(level, next.ground());
                data.recordCabin(next.ground());
            }
            case HUNTER_VILLAGE -> {
                generateHunterVillage(level, next.ground());
                data.recordHunterVillage(next.ground());
            }
            case WOLF_NATION -> {
                generateWolfNationVillage(level, next.ground());
                data.recordWolfNation(next.ground());
            }
            case WILD_DEN -> {
                generateWildWerewolfDen(level, next.ground());
                data.recordWildDen(next.ground());
            }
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

    // =========================================================================
    // HELPERS ARQUITECTÓNICOS (Camas Dobles, Farolas Nocturnas, Casas con Techo)
    // =========================================================================
    private static void placeDoubleBed(ServerLevel level, BlockPos footLeft, net.minecraft.core.Direction facing, String color) {
        var bedBlock = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getValue(Identifier.withDefaultNamespace(color + "_bed"));
        for (int i = 0; i < 2; i++) {
            BlockPos footPos = footLeft.offset(i, 0, 0);
            BlockPos headPos = footPos.relative(facing);
            BlockState footState = bedBlock.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.BedBlock.FACING, facing)
                    .setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT);
            BlockState headState = bedBlock.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.BedBlock.FACING, facing)
                    .setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD);
            level.setBlock(footPos, footState, 2);
            level.setBlock(headPos, headState, 2);
        }
    }

    private static void placeNightLamp(ServerLevel level, BlockPos lampPos) {
        level.setBlock(lampPos, Blocks.REDSTONE_LAMP.defaultBlockState(), 2);
        level.setBlock(lampPos.above(), Blocks.DAYLIGHT_DETECTOR.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DaylightDetectorBlock.INVERTED, true), 2);
    }

    private static void prepareOctagonPlatform(ServerLevel level, BlockPos center, int r, int bevelSum, BlockState floorMat, BlockState subMat) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > bevelSum) continue;
                BlockPos p = center.offset(dx, 0, dz);
                level.setBlock(p.below(), floorMat, 2);
                for (int d = 2; d <= 5; d++) {
                    if (!level.getBlockState(p.below(d)).isSolidRender()) {
                        level.setBlock(p.below(d), subMat, 2);
                    }
                }
                for (int y = 0; y <= 12; y++) {
                    level.setBlock(p.above(y), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static void buildPitchedHouse(ServerLevel level, BlockPos origin, int halfX, int halfZ, int wallH, int doorHeight,
                                          BlockState floorMat, BlockState wallMat, BlockState pillarMat,
                                          BlockState roofPlank, BlockState roofStair, BlockState windowMat, boolean southDoor) {
        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                level.setBlock(origin.offset(dx, -1, dz), floorMat, 2);
                boolean isCorner = Math.abs(dx) == halfX && Math.abs(dz) == halfZ;
                boolean isWall = Math.abs(dx) == halfX || Math.abs(dz) == halfZ;
                boolean isDoor = (southDoor ? dz == halfZ : dz == -halfZ) && (dx == 0 || dx == 1);
                boolean isWindow = isWall && !isCorner && !isDoor && ((Math.abs(dx) == halfX && dz == 0) || (Math.abs(dz) == halfZ && Math.abs(dx) == 2));

                for (int y = 0; y < wallH; y++) {
                    if (isDoor && y < doorHeight) {
                        level.setBlock(origin.offset(dx, y, dz), Blocks.AIR.defaultBlockState(), 2);
                    } else if (isWindow && y == 2) {
                        level.setBlock(origin.offset(dx, y, dz), windowMat, 2);
                    } else if (isCorner) {
                        level.setBlock(origin.offset(dx, y, dz), pillarMat, 2);
                    } else if (isWall) {
                        level.setBlock(origin.offset(dx, y, dz), wallMat, 2);
                    }
                }
            }
        }
        // Techo a dos aguas con escaleras
        for (int step = 0; step <= halfX + 1; step++) {
            int ry = wallH + step;
            for (int dz = -halfZ - 1; dz <= halfZ + 1; dz++) {
                int lx = -halfX - 1 + step;
                int rx = halfX + 1 - step;
                if (lx > rx) break;
                if (lx == rx) {
                    level.setBlock(origin.offset(lx, ry, dz), roofPlank, 2);
                } else {
                    level.setBlock(origin.offset(lx, ry, dz), roofStair.setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.EAST), 2);
                    level.setBlock(origin.offset(rx, ry, dz), roofStair.setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.WEST), 2);
                    // Relleno de frontón
                    if (Math.abs(dz) == halfZ) {
                        for (int fx = lx + 1; fx < rx; fx++) {
                            level.setBlock(origin.offset(fx, ry, dz), roofPlank, 2);
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // 3. PUEBLO DE CAZADORES (45x45 Octagonal, Murallas de Plata, 4 Torres,
    //    Salón del Líder, Cuartel/Armería, Cultivos de Wolfsbane, Farolas Nocturnas)
    // =========================================================================
    public static void generateHunterVillage(ServerLevel level, BlockPos center) {
        int r = 22;
        int bevel = 36;
        BlockState silver = ModBlocks.SILVER_BLOCK.get().defaultBlockState();
        BlockState stoneBrick = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState mossy = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();

        prepareOctagonPlatform(level, center, r, bevel, Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState());

        // Caminos empedrados en cruz + plaza central
        for (int i = -r + 1; i <= r - 1; i++) {
            for (int w = -1; w <= 1; w++) {
                level.setBlock(center.offset(i, -1, w), (i % 3 == 0) ? mossy : Blocks.COBBLESTONE.defaultBlockState(), 2);
                level.setBlock(center.offset(w, -1, i), (i % 3 == 0) ? mossy : Blocks.COBBLESTONE.defaultBlockState(), 2);
            }
        }

        // Murallas octagonales con Bloques de Plata + 4 Portones con farolas nocturnas
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                int manh = Math.abs(dx) + Math.abs(dz);
                if (manh > bevel) continue;
                boolean onWall = (Math.abs(dx) == r || Math.abs(dz) == r || manh == bevel);
                if (!onWall) continue;
                boolean isGate = (Math.abs(dx) <= 1 && Math.abs(dz) == r) || (Math.abs(dz) <= 1 && Math.abs(dx) == r);
                for (int y = 0; y <= 4; y++) {
                    if (isGate && y <= 3) continue;
                    level.setBlock(center.offset(dx, y, dz), (y == 1 || y == 2) ? silver : stoneBrick, 2);
                }
                if (!isGate && ((dx + dz) & 1) == 0) {
                    level.setBlock(center.offset(dx, 5, dz), stoneBrick, 2);
                }
            }
        }
        // Farolas de redstone nocturnas en las 4 esquinas de la plaza
        for (int sx : new int[]{-4, 4}) {
            for (int sz : new int[]{-4, 4}) {
                level.setBlock(center.offset(sx, 0, sz), stoneBrick, 2);
                level.setBlock(center.offset(sx, 1, sz), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
                level.setBlock(center.offset(sx, 2, sz), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
                placeNightLamp(level, center.offset(sx, 3, sz));
            }
        }

        // Fuente central de la plaza
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                level.setBlock(center.offset(dx, 0, dz), edge ? stoneBrick : Blocks.WATER.defaultBlockState(), 2);
            }
        }
        level.setBlock(center.offset(0, 0, 0), stoneBrick, 2);
        level.setBlock(center.offset(0, 1, 0), silver, 2);
        level.setBlock(center.offset(0, 2, 0), Blocks.LANTERN.defaultBlockState(), 2);

        // 4 Torres de vigilancia altas con Arqueros Cazadores (Arco de Plata)
        int[][] towers = {{-14, -14}, {14, -14}, {-14, 14}, {14, 14}};
        for (int[] c : towers) {
            BlockPos tp = center.offset(c[0], 0, c[1]);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int y = 0; y <= 6; y++) {
                        boolean edge = Math.abs(dx) == 1 || Math.abs(dz) == 1;
                        if (y < 6 && edge && !(dx == 0 && dz == 0)) {
                            level.setBlock(tp.offset(dx, y, dz), (y == 3) ? silver : stoneBrick, 2);
                        } else if (y == 6) {
                            level.setBlock(tp.offset(dx, y, dz), Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
                        }
                    }
                    if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                        level.setBlock(tp.offset(dx, 7, dz), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
                    }
                }
            }
            var archer = ModEntities.HUNTER_ARCHER.get().create(level, EntitySpawnReason.STRUCTURE);
            if (archer != null) {
                archer.snapTo(tp.getX() + 0.5, tp.getY() + 7.0, tp.getZ() + 0.5, 0.0F, 0.0F);
                level.addFreshEntity(archer);
            }
        }

        // Salón del Líder Cazador (Norte)
        BlockPos hall = center.offset(0, 0, -10);
        buildPitchedHouse(level, hall, 5, 4, 4, 3,
                Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), Blocks.DARK_OAK_LOG.defaultBlockState(),
                Blocks.DARK_OAK_PLANKS.defaultBlockState(), Blocks.DARK_OAK_STAIRS.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState(), true);
        placeDoubleBed(level, hall.offset(-4, 0, -3), net.minecraft.core.Direction.SOUTH, "blue");
        level.setBlock(hall.offset(3, 0, -2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        level.setBlock(hall.offset(3, 0, -1), Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(hall.offset(3, 0, -1)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.SILVER_INGOT.get(), 14));
            chest.setItem(1, new ItemStack(Items.ARROW, 48));
            chest.setItem(2, PotionContents.createItemStack(Items.POTION, ModPotions.LYCANTHROPY_RESISTANCE));
        }
        var leader = ModEntities.HUNTER_LEADER.get().create(level, EntitySpawnReason.STRUCTURE);
        if (leader != null) {
            leader.snapTo(hall.getX() + 0.5, hall.getY(), hall.getZ() + 0.5, 0.0F, 0.0F);
            level.addFreshEntity(leader);
        }

        // Cuartel y Armería de Cazadores (Sur)
        BlockPos barracks = center.offset(0, 0, 10);
        buildPitchedHouse(level, barracks, 4, 3, 4, 3,
                Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.SPRUCE_LOG.defaultBlockState(),
                Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.SPRUCE_STAIRS.defaultBlockState(), Blocks.IRON_BARS.defaultBlockState(), false);
        placeDoubleBed(level, barracks.offset(-3, 0, 1), net.minecraft.core.Direction.NORTH, "gray");
        level.setBlock(barracks.offset(2, 0, 1), Blocks.ANVIL.defaultBlockState(), 2);
        level.setBlock(barracks.offset(2, 0, 2), Blocks.BLAST_FURNACE.defaultBlockState(), 2);

        // 2 Grandes Parcelas Irrigadas de Wolfsbane (Este y Oeste)
        for (int side : new int[]{-1, 1}) {
            BlockPos farm = center.offset(side * 10, 0, 0);
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    boolean border = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                    if (border) {
                        level.setBlock(farm.offset(dx, 0, dz), (Math.abs(dx) == 3 && Math.abs(dz) == 3) ? Blocks.SPRUCE_LOG.defaultBlockState() : Blocks.OAK_FENCE.defaultBlockState(), 2);
                    } else if (dx == 0 && dz == 0) {
                        level.setBlock(farm.offset(dx, -1, dz), Blocks.WATER.defaultBlockState(), 2);
                        level.setBlock(farm.offset(dx, 0, dz), Blocks.OAK_FENCE.defaultBlockState(), 2);
                        level.setBlock(farm.offset(dx, 1, dz), Blocks.LANTERN.defaultBlockState(), 2);
                    } else {
                        level.setBlock(farm.offset(dx, -1, dz), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                        level.setBlock(farm.offset(dx, 0, dz), ModBlocks.WOLFSBANE.get().defaultBlockState(), 2);
                    }
                }
            }
        }

        // Patrulla de Cazadores
        for (int i = -2; i <= 2; i++) {
            if (i == 0) continue;
            var guard = ModEntities.HUNTER.get().create(level, EntitySpawnReason.STRUCTURE);
            if (guard != null) {
                guard.snapTo(center.getX() + i * 3 + 0.5, center.getY(), center.getZ() + (i % 2 == 0 ? 5 : -5) + 0.5, 0.0F, 0.0F);
                level.addFreshEntity(guard);
            }
        }
    }

    // =========================================================================
    // 4. LA NACIÓN DE LOS LOBOS (49x49 Octagonal, Murallas Altas, 4 Mansiones Altas
    //    con Camas Dobles válidas, Mercado, Corrales, Redstone Nocturno, Altar Lunar y Okchan)
    // =========================================================================
    public static void generateWolfNationVillage(ServerLevel level, BlockPos center) {
        int r = 24;
        int bevel = 40;
        BlockState wallMat = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState trimMat = ModBlocks.SILVER_BLOCK.get().defaultBlockState();

        prepareOctagonPlatform(level, center, r, bevel, Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState());

        // Caminos de adoquín de pizarra profunda
        for (int i = -r + 1; i <= r - 1; i++) {
            for (int w = -1; w <= 1; w++) {
                level.setBlock(center.offset(i, -1, w), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
                level.setBlock(center.offset(w, -1, i), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
            }
        }

        // Murallas altas (6 bloques de alto) con banda de Plata y almenas
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                int manh = Math.abs(dx) + Math.abs(dz);
                if (manh > bevel) continue;
                boolean onWall = (Math.abs(dx) == r || Math.abs(dz) == r || manh == bevel);
                if (!onWall) continue;
                boolean isGate = (Math.abs(dx) <= 1 && Math.abs(dz) == r) || (Math.abs(dz) <= 1 && Math.abs(dx) == r);
                for (int y = 0; y <= 5; y++) {
                    if (isGate && y <= 4) continue;
                    level.setBlock(center.offset(dx, y, dz), (y == 3) ? trimMat : wallMat, 2);
                }
                if (!isGate && ((dx + dz) & 1) == 0) {
                    level.setBlock(center.offset(dx, 6, dz), wallMat, 2);
                }
            }
        }

        // 4 Casas/Mansiones Altas para hitbox de Licántropo (techo alto, puerta 2x4, SIEMPRE con camas dobles 2x2)
        int[][] houses = {{-12, -12}, {12, -12}, {-12, 12}, {12, 12}};
        for (int idx = 0; idx < houses.length; idx++) {
            BlockPos house = center.offset(houses[idx][0], 0, houses[idx][1]);
            boolean southDoor = (idx < 2);
            buildPitchedHouse(level, house, 4, 4, 6, 4,
                    Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), Blocks.DARK_OAK_LOG.defaultBlockState(),
                    Blocks.DARK_OAK_PLANKS.defaultBlockState(), Blocks.DARK_OAK_STAIRS.defaultBlockState(), Blocks.TINTED_GLASS.defaultBlockState(), southDoor);
            // Camas dobles completas (2 camas lado a lado = 4 bloques válidos dentro de la habitación)
            placeDoubleBed(level, house.offset(-3, 0, southDoor ? -3 : 3),
                    southDoor ? net.minecraft.core.Direction.SOUTH : net.minecraft.core.Direction.NORTH,
                    (idx % 2 == 0) ? "red" : "blue");
            // Iluminación automática nocturna con Detector de Luz invertido
            placeNightLamp(level, house.offset(0, 5, 0));
            level.setBlock(house.offset(3, 0, 0), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(house.offset(3, 1, 0), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(house.offset(3, 0, 1), Blocks.BARREL.defaultBlockState(), 2);
        }

        // 2 Puestos de Mercado para Comerciantes Licántropos Verdaderos (Norte y Sur de la plaza)
        BlockState whiteWool = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace("white_wool")).defaultBlockState();
        BlockState blueWool = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace("blue_wool")).defaultBlockState();
        for (int side : new int[]{-1, 1}) {
            BlockPos stall = center.offset(side * 6, 0, -5);
            for (int dx = -1; dx <= 1; dx++) {
                level.setBlock(stall.offset(dx, 0, -1), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
                level.setBlock(stall.offset(dx, 1, -1), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
                level.setBlock(stall.offset(dx, 2, -1), (dx == 0) ? whiteWool : blueWool, 2);
                level.setBlock(stall.offset(dx, 2, 0), (dx == 0) ? whiteWool : blueWool, 2);
            }
            level.setBlock(stall.offset(0, 0, 0), Blocks.BARREL.defaultBlockState(), 2);
        }

        // Corral Grande con Animales (Vacas y Ovejas)
        BlockPos pen = center.offset(0, 0, 12);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                level.setBlock(pen.offset(dx, -1, dz), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                if (Math.abs(dx) == 4 || Math.abs(dz) == 3) {
                    level.setBlock(pen.offset(dx, 0, dz), (dx == 0 && dz == -3) ? Blocks.OAK_FENCE_GATE.defaultBlockState() : Blocks.OAK_FENCE.defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(pen.offset(-2, 0, 0), Blocks.HAY_BLOCK.defaultBlockState(), 2);
        level.setBlock(pen.offset(2, -1, 0), Blocks.WATER.defaultBlockState(), 2);
        var cowType = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("cow"));
        var sheepType = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("sheep"));
        for (int a = 0; a < 2; a++) {
            var cow = cowType.create(level, EntitySpawnReason.STRUCTURE);
            if (cow != null) {
                cow.snapTo(pen.getX() - 1 + a * 2, pen.getY(), pen.getZ() + 1, 0.0F, 0.0F);
                level.addFreshEntity(cow);
            }
            var sheep = sheepType.create(level, EntitySpawnReason.STRUCTURE);
            if (sheep != null) {
                sheep.snapTo(pen.getX() - 1 + a * 2, pen.getY(), pen.getZ() - 1, 0.0F, 0.0F);
                level.addFreshEntity(sheep);
            }
        }

        // Farolas de Redstone con Sensores de Luz Solar invertidos (se encienden DE NOCHE)
        for (int sx : new int[]{-5, 5}) {
            for (int sz : new int[]{-5, 5}) {
                level.setBlock(center.offset(sx, 0, sz), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(), 2);
                level.setBlock(center.offset(sx, 1, sz), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(), 2);
                level.setBlock(center.offset(sx, 2, sz), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(), 2);
                placeNightLamp(level, center.offset(sx, 3, sz));
            }
        }

        // Santuario / Altar a la Luna elevado (centro)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) == 3 && Math.abs(dz) == 3) continue;
                boolean ring = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                level.setBlock(center.offset(dx, 0, dz), ring ? trimMat : Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 2);
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    level.setBlock(center.offset(dx, 1, dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(center.offset(0, 2, 0), Blocks.LODESTONE.defaultBlockState(), 2);
        level.setBlock(center.offset(0, 3, 0), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        for (int px : new int[]{-2, 2}) {
            for (int pz : new int[]{-2, 2}) {
                level.setBlock(center.offset(px, 1, pz), wallMat, 2);
                level.setBlock(center.offset(px, 2, pz), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
            }
        }

        // Cofre de provisiones (saqueable si el jugador tiene Karma negativo, vigilado por Guardias)
        level.setBlock(center.offset(6, 0, 3), Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(center.offset(6, 0, 3)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.WOLFITE_INGOT.get(), 4));
            chest.setItem(1, new ItemStack(ModItems.SILVER_INGOT.get(), 12));
            chest.setItem(2, new ItemStack(Items.EMERALD, 16));
        }

        // Líder: Okchan, el Alfa Verdadero
        var okchan = ModEntities.OKCHAN.get().create(level, EntitySpawnReason.STRUCTURE);
        if (okchan != null) {
            okchan.snapTo(center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 3.5, 0.0F, 0.0F);
            level.addFreshEntity(okchan);
        }
        // 3 Comerciantes + 6 Guardias Licántropos Verdaderos
        for (int i = 0; i < 3; i++) {
            var trader = ModEntities.TRUE_WEREWOLF.get().create(level, EntitySpawnReason.STRUCTURE);
            if (trader != null) {
                trader.setGuard(false);
                trader.snapTo(center.getX() - 6 + i * 6 + 0.5, center.getY(), center.getZ() - 4 + 0.5, 0.0F, 0.0F);
                level.addFreshEntity(trader);
            }
        }
        for (int i = 0; i < 6; i++) {
            var guard = ModEntities.TRUE_WEREWOLF.get().create(level, EntitySpawnReason.STRUCTURE);
            if (guard != null) {
                guard.setGuard(true);
                int gx = (i % 2 == 0) ? -16 : 16;
                int gz = (i < 2) ? -16 : (i < 4 ? 0 : 16);
                guard.snapTo(center.getX() + gx + 0.5, center.getY(), center.getZ() + gz + 0.5, 0.0F, 0.0F);
                level.addFreshEntity(guard);
            }
        }
    }

    /**
     * Guarida de Licántropos Salvajes:
     * Estética tipo templo de jungla con piedra musgosa, lianas, camas de paja y fogatas.
     */
    public static void generateWildWerewolfDen(ServerLevel level, BlockPos origin) {
        RandomSource rand = level.getRandom();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState mossyBrick = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState stoneBrick = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState chiseled = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        BlockState hay = Blocks.HAY_BLOCK.defaultBlockState();
        BlockState campfire = Blocks.CAMPFIRE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // Plataforma base y despeje aéreo (17x17)
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                BlockPos floor = origin.offset(dx, -1, dz);
                level.setBlock(floor, rand.nextFloat() < 0.65F ? mossyCobble : mossyBrick, 2);
                for (int dy = 0; dy <= 7; dy++) {
                    level.setBlock(origin.offset(dx, dy, dz), air, 2);
                }
            }
        }

        // Ruinas y muros estilo templo de la jungla
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                boolean border = Math.abs(dx) == 7 || Math.abs(dz) == 7;
                boolean entrance = (dz == 7 && Math.abs(dx) <= 2) || (dx == 0 && Math.abs(dz) <= 1);
                if (border && !entrance) {
                    int h = (Math.abs(dx) == 7 && Math.abs(dz) == 7) ? 5 : (2 + rand.nextInt(3));
                    for (int dy = 0; dy < h; dy++) {
                        BlockState wall = (dy == h - 1 && h >= 4) ? chiseled : (rand.nextBoolean() ? mossyBrick : mossyCobble);
                        level.setBlock(origin.offset(dx, dy, dz), wall, 2);
                    }
                }
            }
        }

        // Pilares interiores musgosos y techo parcial de ruina
        int[][] pillars = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        for (int[] p : pillars) {
            for (int dy = 0; dy <= 4; dy++) {
                level.setBlock(origin.offset(p[0], dy, p[1]), dy == 4 ? chiseled : stoneBrick, 2);
            }
        }
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= -2; dz++) {
                level.setBlock(origin.offset(dx, 5, dz), rand.nextFloat() < 0.7F ? mossyBrick : mossyCobble, 2);
            }
        }

        // Fogatas encendidas
        level.setBlock(origin.offset(0, 0, 0), campfire, 2);
        level.setBlock(origin.offset(-5, 0, 5), campfire, 2);
        level.setBlock(origin.offset(5, 0, 5), campfire, 2);

        // Camas de paja (bloques de heno con capa de heno/musgo)
        for (int bx : new int[]{-5, 4}) {
            level.setBlock(origin.offset(bx, 0, -5), hay, 2);
            level.setBlock(origin.offset(bx + 1, 0, -5), hay, 2);
            level.setBlock(origin.offset(bx, 1, -5), Blocks.MOSS_CARPET.defaultBlockState(), 2);
            level.setBlock(origin.offset(bx + 1, 1, -5), Blocks.MOSS_CARPET.defaultBlockState(), 2);
        }

        // Cofre salvaje en el santuario norte
        BlockPos chestPos = origin.offset(0, 0, -5);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.BONE, 12));
            chest.setItem(1, new ItemStack(Items.COOKED_BEEF, 8));
            chest.setItem(2, new ItemStack(ModBlocks.WOLFSBANE.get().asItem(), 4));
            chest.setItem(3, new ItemStack(ModItems.WOLFITE_INGOT.get(), 1));
        }

        // Manada salvaje (4 Licántropos Salvajes + 1 Alfa Salvaje)
        for (int i = 0; i < 4; i++) {
            WerewolfEntity ww = ModEntities.WEREWOLF.get().create(level, EntitySpawnReason.STRUCTURE);
            if (ww != null) {
                ww.snapTo(origin.getX() - 3 + i * 2 + 0.5, origin.getY(), origin.getZ() + 2.5, 0.0F, 0.0F);
                level.addFreshEntity(ww);
            }
        }
        AlphaWerewolfEntity alpha = ModEntities.ALPHA_WEREWOLF.get().create(level, EntitySpawnReason.STRUCTURE);
        if (alpha != null) {
            alpha.snapTo(origin.getX() + 0.5, origin.getY(), origin.getZ() - 2.5, 0.0F, 0.0F);
            level.addFreshEntity(alpha);
        }
    }
}
