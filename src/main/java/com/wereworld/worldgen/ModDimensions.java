package com.wereworld.worldgen;

import com.wereworld.WereWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Claves de dimensión personalizada de WereWorld y utilidades de teletransporte hacia/desde Profundidades Lunares.
 */
public final class ModDimensions {

    public static final ResourceKey<Level> LUNAR_DEPTHS_LEVEL =
            ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(WereWorld.MODID, "lunar_depths"));

    public static final ResourceKey<DimensionType> LUNAR_DEPTHS_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "lunar_depths"));

    private ModDimensions() {}

    public static boolean teleportToLunarDepths(ServerPlayer player) {
        ServerLevel target = player.level().getServer().getLevel(LUNAR_DEPTHS_LEVEL);
        if (target == null) return false;

        // Guardar punto de retorno en Overworld
        var pd = player.getPersistentData();
        if (player.level().dimension() == Level.OVERWORLD) {
            pd.putDouble("wereworld_ret_x", player.getX());
            pd.putDouble("wereworld_ret_y", player.getY());
            pd.putDouble("wereworld_ret_z", player.getZ());
        }

        // Asegurar que el santuario con el portal único en (0, 0) exista siempre
        BlockPos sanctuary = LunarPortalManager.ensureOriginSanctuary(target);

        TeleportTransition transition = new TeleportTransition(
                target,
                new Vec3(sanctuary.getX() + 0.5, sanctuary.getY() + 1.0, sanctuary.getZ() + 4.5),
                Vec3.ZERO,
                player.getYRot(),
                player.getXRot(),
                TeleportTransition.DO_NOTHING
        );
        player.teleport(transition);
        return true;
    }

    public static boolean teleportToOverworld(ServerPlayer player) {
        ServerLevel overworld = player.level().getServer().overworld();
        if (overworld == null) return false;

        var pd = player.getPersistentData();
        double rx, ry, rz;
        if (pd.contains("wereworld_ret_x")) {
            rx = pd.getDoubleOr("wereworld_ret_x", 0.5);
            ry = pd.getDoubleOr("wereworld_ret_y", 70.0);
            rz = pd.getDoubleOr("wereworld_ret_z", 0.5);
        } else {
            BlockPos spawn = overworld.getRespawnData().pos();
            int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
            rx = spawn.getX() + 0.5;
            ry = Math.max(y, spawn.getY() + 1);
            rz = spawn.getZ() + 0.5;
        }

        TeleportTransition transition = new TeleportTransition(
                overworld,
                new Vec3(rx, ry, rz),
                Vec3.ZERO,
                player.getYRot(),
                player.getXRot(),
                TeleportTransition.DO_NOTHING
        );
        player.teleport(transition);
        return true;
    }
}
