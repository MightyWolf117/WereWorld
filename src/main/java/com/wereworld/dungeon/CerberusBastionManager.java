package com.wereworld.dungeon;

import com.wereworld.WereWorld;
import com.wereworld.entity.CerberusBossEntity;
import com.wereworld.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Bastión de Cerbero (Nether):
 * - Fortaleza horizontal indestructible (sin romper ni colocar bloques).
 * - 2 salas con compuertas selladas por oleadas de enemigos.
 * - Puente colapsable hacia la arena final con cinemática de emergencia de Cerbero desde la lava.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class CerberusBastionManager {

    private static final List<ActiveBastion> ACTIVE_BASTIONS = new ArrayList<>();

    public static class ActiveBastion {
        public final BlockPos origin;
        public boolean gate1Open = false;
        public boolean gate2Open = false;
        public int bridgeCollapseTimer = -1;
        public boolean bridgeCollapsed = false;
        public boolean cerberusSpawned = false;
        public boolean chamberEntered = false;
        public int currentLavaLevel = -1;
        public int lavaRiseTimer = 300;

        public ActiveBastion(BlockPos origin) {
            this.origin = origin;
        }
    }

    public static BlockPos generateBastion(ServerLevel level, BlockPos origin) {
        // Construir estructura horizontal (X: 0..64, Y: -4..12, Z: -12..12)
        BlockState wall = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState floor = Blocks.BLACKSTONE.defaultBlockState();
        BlockState trim = Blocks.GILDED_BLACKSTONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState lava = Blocks.LAVA.defaultBlockState();
        BlockState gate = Blocks.IRON_BARS.defaultBlockState();

        for (int x = 0; x <= 64; x++) {
            for (int z = -12; z <= 12; z++) {
                boolean isBridgeSection = (x >= 31 && x <= 42);
                int topY = (x >= 43) ? 13 : 10;
                // Base y foso de lava
                for (int y = -4; y <= topY; y++) {
                    BlockPos p = origin.offset(x, y, z);
                    if (y < 0) {
                        if (isBridgeSection && Math.abs(z) <= 10) {
                            level.setBlock(p, y == -4 ? floor : lava, 2);
                        } else {
                            level.setBlock(p, floor, 2);
                        }
                    } else if (y == 0) {
                        if (isBridgeSection) {
                            if (Math.abs(z) <= 2) {
                                level.setBlock(p, Blocks.NETHER_BRICKS.defaultBlockState(), 2);
                            } else {
                                level.setBlock(p, lava, 2);
                            }
                        } else {
                            level.setBlock(p, (x % 4 == 0 && Math.abs(z) % 4 == 0) ? trim : floor, 2);
                        }
                    } else if (y == topY) {
                        level.setBlock(p, wall, 2);
                    } else if (Math.abs(z) == 12 || x == 0 || x == 64) {
                        level.setBlock(p, (y == 5 || y == 9) ? trim : wall, 2);
                    } else {
                        level.setBlock(p, air, 2);
                    }
                }
            }
        }

        // Recámara de Cerbero (X: 43..63) - Varios Niveles y Pedestal Central
        // Pedestal central donde emerge Cerbero por encima de la lava (Y = 1..2)
        for (int x = 51; x <= 55; x++) {
            for (int z = -2; z <= 2; z++) {
                level.setBlock(origin.offset(x, 1, z), wall, 2);
                level.setBlock(origin.offset(x, 2, z), trim, 2);
            }
        }
        // Nivel 1 (Y = 3): Plataformas laterales con escalones de subida en X=44..46
        for (int side : new int[]{-1, 1}) {
            for (int x = 45; x <= 62; x++) {
                for (int z = 7; z <= 11; z++) {
                    level.setBlock(origin.offset(x, 3, side * z), Blocks.NETHER_BRICKS.defaultBlockState(), 2);
                }
            }
            for (int step = 1; step <= 3; step++) {
                for (int z = 8; z <= 10; z++) {
                    level.setBlock(origin.offset(42 + step, step, side * z), floor, 2);
                }
            }
            // Nivel 2 (Y = 6): Plataformas altas de fondo con escalones desde Nivel 1
            for (int x = 56; x <= 63; x++) {
                for (int z = 6; z <= 11; z++) {
                    level.setBlock(origin.offset(x, 6, side * z), trim, 2);
                }
            }
            for (int step = 1; step <= 3; step++) {
                for (int z = 8; z <= 10; z++) {
                    level.setBlock(origin.offset(52 + step, 3 + step, side * z), wall, 2);
                }
            }
        }

        // Entrada abierta en X=0, Z=-2..2, Y=1..4
        for (int z = -2; z <= 2; z++) {
            for (int y = 1; y <= 4; y++) {
                level.setBlock(origin.offset(0, y, z), air, 2);
            }
        }

        // Muros divisorios con compuertas en X=14 y X=30
        buildDividerGate(level, origin, 14, wall, gate);
        buildDividerGate(level, origin, 30, wall, gate);

        // Iluminación con Soul Lanterns / Shroomlight
        for (int x = 4; x <= 60; x += 8) {
            level.setBlock(origin.offset(x, 9, -8), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
            level.setBlock(origin.offset(x, 9, 8), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
        }

        // Registrar región protegida indestructible
        DungeonProtectionManager.registerRegion(
                level,
                "cerberus_bastion_" + origin.asLong(),
                origin.offset(-1, -5, -13),
                origin.offset(65, 14, 13)
        );

        // Oleada Sala 1 (X: 3..12)
        spawnGuardById(level, "wither_skeleton", origin.offset(7, 1, -4));
        spawnGuardById(level, "wither_skeleton", origin.offset(9, 1, 4));
        spawnGuardById(level, "blaze", origin.offset(11, 2, 0));

        // Oleada Sala 2 (X: 17..28)
        spawnGuardById(level, "piglin_brute", origin.offset(21, 1, -4));
        spawnGuardById(level, "piglin_brute", origin.offset(21, 1, 4));
        spawnGuardById(level, "wither_skeleton", origin.offset(26, 1, 0));
        spawnGuardById(level, "magma_cube", origin.offset(24, 1, 2));

        ACTIVE_BASTIONS.add(new ActiveBastion(origin));
        return origin;
    }

    @SubscribeEvent
    public static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
        ACTIVE_BASTIONS.clear();
        ServerLevel nether = event.getServer().getLevel(Level.NETHER);
        if (nether == null) return;
        for (var reg : DungeonProtectionSavedData.get(nether).getRegions()) {
            if (reg.id().startsWith("cerberus_bastion_")) {
                BlockPos origin = new BlockPos(reg.minX() + 1, reg.minY() + 5, reg.minZ() + 13);
                ACTIVE_BASTIONS.add(new ActiveBastion(origin));
            }
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(net.neoforged.neoforge.event.level.ChunkEvent.Load event) {
        if (!event.isNewChunk() || !(event.getLevel() instanceof ServerLevel sl)) return;
        if (sl.dimension() != Level.NETHER) return;

        var cpos = event.getChunk().getPos();
        if (Math.abs(cpos.x()) < 8 && Math.abs(cpos.z()) < 8) return;
        if (sl.getRandom().nextInt(320) != 0) return;

        BlockPos origin = new BlockPos(cpos.getMinBlockX(), 56, cpos.getMinBlockZ());
        for (var reg : DungeonProtectionSavedData.get(sl).getRegions()) {
            if (reg.id().startsWith("cerberus_bastion_")) {
                double dx = ((reg.minX() + reg.maxX()) * 0.5) - origin.getX();
                double dz = ((reg.minZ() + reg.maxZ()) * 0.5) - origin.getZ();
                if (dx * dx + dz * dz < 450.0 * 450.0) {
                    return;
                }
            }
        }
        generateBastion(sl, origin);
    }

    private static void buildDividerGate(ServerLevel level, BlockPos origin, int gx, BlockState wall, BlockState gate) {
        for (int z = -11; z <= 11; z++) {
            for (int y = 1; y <= 9; y++) {
                boolean isGateHole = Math.abs(z) <= 2 && y <= 4;
                level.setBlock(origin.offset(gx, y, z), isGateHole ? gate : wall, 2);
            }
        }
    }

    private static void openGate(ServerLevel level, BlockPos origin, int gx) {
        for (int z = -2; z <= 2; z++) {
            for (int y = 1; y <= 4; y++) {
                level.setBlock(origin.offset(gx, y, z), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        level.playSound(null, origin.offset(gx, 2, 0), SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.5F, 0.7F);
    }

    private static void spawnGuardById(ServerLevel level, String id, BlockPos pos) {
        EntityType<?> type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                .getValue(net.minecraft.resources.Identifier.withDefaultNamespace(id));
        var e = type.create(level, EntitySpawnReason.STRUCTURE);
        if (e instanceof Mob mob) {
            mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ServerLevel nether = event.getServer().getLevel(Level.NETHER);
        if (nether == null || ACTIVE_BASTIONS.isEmpty() || nether.players().isEmpty()) return;

        for (ActiveBastion b : ACTIVE_BASTIONS) {
            boolean playerNear = false;
            for (ServerPlayer sp : nether.players()) {
                double dx = sp.getX() - (b.origin.getX() + 32.0);
                double dz = sp.getZ() - b.origin.getZ();
                if (dx * dx + dz * dz <= 96.0 * 96.0) {
                    playerNear = true;
                    break;
                }
            }
            if (!playerNear || !nether.isLoaded(b.origin)) continue;

            // 1. Verificar oleada Sala 1
            if (!b.gate1Open && nether.getGameTime() % 20 == 0) {
                AABB room1 = AABB.encapsulatingFullBlocks(b.origin.offset(1, 0, -11), b.origin.offset(13, 9, 11));
                boolean alive = nether.getEntitiesOfClass(Mob.class, room1, Mob::isAlive).stream().anyMatch(m -> m.isAlive());
                if (!alive) {
                    b.gate1Open = true;
                    openGate(nether, b.origin, 14);
                    for (ServerPlayer sp : nether.getEntitiesOfClass(ServerPlayer.class, AABB.encapsulatingFullBlocks(b.origin, b.origin.offset(64, 10, 0)).inflate(24.0))) {
                        sp.sendSystemMessage(Component.translatable("message.wereworld.bastion_gate_opened", 1));
                    }
                }
            }

            // 2. Verificar oleada Sala 2
            if (b.gate1Open && !b.gate2Open && nether.getGameTime() % 20 == 0) {
                AABB room2 = AABB.encapsulatingFullBlocks(b.origin.offset(15, 0, -11), b.origin.offset(29, 9, 11));
                boolean alive = nether.getEntitiesOfClass(Mob.class, room2, Mob::isAlive).stream().anyMatch(m -> m.isAlive());
                if (!alive) {
                    b.gate2Open = true;
                    openGate(nether, b.origin, 30);
                    for (ServerPlayer sp : nether.getEntitiesOfClass(ServerPlayer.class, AABB.encapsulatingFullBlocks(b.origin, b.origin.offset(64, 10, 0)).inflate(24.0))) {
                        sp.sendSystemMessage(Component.translatable("message.wereworld.bastion_gate_opened", 2));
                    }
                }
            }

            // 3. Detectar entrada al puente colapsable
            if (b.gate2Open && !b.bridgeCollapsed && b.bridgeCollapseTimer < 0) {
                AABB bridgeBox = AABB.encapsulatingFullBlocks(b.origin.offset(32, 0, -3), b.origin.offset(41, 5, 3));
                List<ServerPlayer> onBridge = nether.getEntitiesOfClass(ServerPlayer.class, bridgeBox);
                if (!onBridge.isEmpty()) {
                    b.bridgeCollapseTimer = 45; // 2.25s de temblor antes de colapsar
                    for (ServerPlayer sp : onBridge) {
                        sp.sendSystemMessage(Component.translatable("message.wereworld.cerberus_bridge_collapse"));
                    }
                    nether.playSound(null, b.origin.offset(36, 1, 0), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.5F, 0.5F);
                }
            }

            // 4. Colapsar puente y emerger Cerbero de la lava
            if (b.bridgeCollapseTimer > 0) {
                b.bridgeCollapseTimer--;
                if (b.bridgeCollapseTimer == 0) {
                    b.bridgeCollapsed = true;
                    for (int x = 31; x <= 42; x++) {
                        for (int z = -2; z <= 2; z++) {
                            nether.setBlock(b.origin.offset(x, 0, z), Blocks.LAVA.defaultBlockState(), 3);
                        }
                    }
                    nether.playSound(null, b.origin.offset(36, 0, 0), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.4F, 0.7F);

                    if (!b.cerberusSpawned) {
                        b.cerberusSpawned = true;
                        CerberusBossEntity cerberus = ModEntities.CERBERUS_BOSS.get().create(nether, EntitySpawnReason.TRIGGERED);
                        if (cerberus != null) {
                            BlockPos spawnPos = b.origin.offset(53, 3, 0);
                            cerberus.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 90.0F, 0.0F);
                            nether.addFreshEntity(cerberus);
                            nether.sendParticles(ParticleTypes.LAVA, spawnPos.getX() + 0.5, spawnPos.getY() + 1.0, spawnPos.getZ() + 0.5,
                                    50, 2.0, 2.0, 2.0, 0.2);
                        }
                    }
                }
            }

            // 5. Detectar entrada del jugador a la recámara de Cerbero (X >= 43) y subir la lava por niveles
            AABB chamberBox = AABB.encapsulatingFullBlocks(b.origin.offset(43, 0, -11), b.origin.offset(63, 12, 11));
            List<ServerPlayer> playersInChamber = nether.getEntitiesOfClass(ServerPlayer.class, chamberBox);
            if (!b.chamberEntered && !playersInChamber.isEmpty()) {
                b.chamberEntered = true;
                b.lavaRiseTimer = 240;
                if (!b.cerberusSpawned) {
                    b.cerberusSpawned = true;
                    CerberusBossEntity cerberus = ModEntities.CERBERUS_BOSS.get().create(nether, EntitySpawnReason.TRIGGERED);
                    if (cerberus != null) {
                        BlockPos spawnPos = b.origin.offset(53, 3, 0);
                        cerberus.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 90.0F, 0.0F);
                        nether.addFreshEntity(cerberus);
                    }
                }
            }

            if (b.chamberEntered && b.currentLavaLevel < 4 && !playersInChamber.isEmpty()) {
                boolean cerberusAlive = !nether.getEntitiesOfClass(CerberusBossEntity.class, chamberBox.inflate(8.0), CerberusBossEntity::isAlive).isEmpty();
                if (cerberusAlive) {
                    b.lavaRiseTimer--;
                    if (b.lavaRiseTimer <= 0) {
                        b.lavaRiseTimer = 360; // Cada 18 segundos sube un nivel
                        b.currentLavaLevel++;
                        int ly = b.currentLavaLevel;
                        for (int x = 43; x <= 63; x++) {
                            for (int z = -11; z <= 11; z++) {
                                BlockPos lp = b.origin.offset(x, ly, z);
                                if (nether.getBlockState(lp).isAir()) {
                                    nether.setBlock(lp, Blocks.LAVA.defaultBlockState(), 3);
                                }
                            }
                        }
                        nether.playSound(null, b.origin.offset(53, ly, 0), SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.AMBIENT, 1.5F, 0.7F);
                        for (ServerPlayer sp : playersInChamber) {
                            sp.sendSystemMessage(Component.translatable("message.wereworld.cerberus_lava_rising", ly));
                        }
                    }
                }
            }
        }
    }
}
