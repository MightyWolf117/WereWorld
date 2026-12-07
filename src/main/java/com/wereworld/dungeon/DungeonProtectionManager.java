package com.wereworld.dungeon;

import com.wereworld.WereWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * Protección total de estructuras de Dungeon (Bastión de Cerbero y Foso de los Caídos):
 * Impide romper o colocar bloques por jugadores (salvo Creativo), entidades y explosiones.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class DungeonProtectionManager {

    public static boolean isProtected(ServerLevel level, BlockPos pos) {
        return DungeonProtectionSavedData.get(level).isProtected(level, pos);
    }

    public static void registerRegion(ServerLevel level, String id, BlockPos min, BlockPos max) {
        DungeonProtectionSavedData.get(level).addRegion(new DungeonProtectionSavedData.ProtectedRegion(
                id,
                level.dimension().identifier().toString(),
                Math.min(min.getX(), max.getX()),
                Math.min(min.getY(), max.getY()),
                Math.min(min.getZ(), max.getZ()),
                Math.max(min.getX(), max.getX()),
                Math.max(min.getY(), max.getY()),
                Math.max(min.getZ(), max.getZ())
        ));
    }

    private static boolean isCreativePlayer(Entity entity) {
        return entity instanceof ServerPlayer sp && sp.isCreative();
    }

    /**
     * Permite romper e interactuar con bloques de tumbas de otros mods (Gravestone, Tombstone, YIGD, Corpse, etc.)
     * y armas clavadas dentro de dungeons protegidas para que los jugadores nunca pierdan sus objetos.
     */
    public static boolean isGraveOrRecoveryBlock(BlockState state) {
        if (state == null || state.isAir()) return false;
        var key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String ns = key.getNamespace();
        String path = key.getPath();
        if ("wereworld".equals(ns)) {
            return path.startsWith("lodged_");
        }
        return ns.contains("grave") || ns.contains("tomb") || ns.contains("corpse") || ns.contains("yigd")
                || path.contains("grave") || path.contains("tomb") || path.contains("corpse")
                || path.contains("death_chest") || path.contains("memorial")
                || path.contains("coffin") || path.contains("casket") || path.contains("sepulcher");
    }

    @SubscribeEvent
    public static void onBlockBreak(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (event.getEntity().isCreative()) return;
        if (isGraveOrRecoveryBlock(sl.getBlockState(event.getPos()))) return;
        if (isProtected(sl, event.getPos())) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.dungeon_protected"), true);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockDrops(net.neoforged.neoforge.event.level.BlockDropsEvent event) {
        if (event.getLevel() instanceof ServerLevel sl && isProtected(sl, event.getPos())) {
            if (event.getBreaker() instanceof ServerPlayer sp && sp.isCreative()) return;
            if (isGraveOrRecoveryBlock(event.getState())) return;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (isCreativePlayer(event.getEntity())) return;
        if (isProtected(sl, event.getPos())) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.wereworld.dungeon_protected"), true);
            }
        }
    }

    @SubscribeEvent
    public static void onMultiPlace(BlockEvent.EntityMultiPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (isCreativePlayer(event.getEntity())) return;
        for (var snapshot : event.getReplacedBlockSnapshots()) {
            if (isProtected(sl, snapshot.getPos())) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        event.getAffectedBlocks().removeIf(pos -> isProtected(sl, pos));
    }

    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        Entity entity = event.getEntity();
        if (entity != null && entity.level() instanceof ServerLevel sl) {
            if (isProtected(sl, entity.blockPosition())) {
                event.setCanGrief(false);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (event.getEntity().isCreative()) return;
        if (isGraveOrRecoveryBlock(sl.getBlockState(event.getPos()))) return;
        // Permitir abrir cofres/puertas/palancas, pero bloquear uso de cubos o mechero en bloques protegidos
        var stack = event.getItemStack();
        if (stack.getItem() instanceof net.minecraft.world.item.BucketItem
                || stack.getItem() instanceof net.minecraft.world.item.FlintAndSteelItem
                || stack.getItem() instanceof net.minecraft.world.item.BlockItem) {
            BlockPos target = event.getPos().relative(event.getFace() != null ? event.getFace() : net.minecraft.core.Direction.UP);
            if (isProtected(sl, target) || isProtected(sl, event.getPos())) {
                event.setCanceled(true);
            }
        }
    }
}
