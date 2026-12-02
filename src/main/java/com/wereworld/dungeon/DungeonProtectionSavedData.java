package com.wereworld.dungeon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * Almacena las regiones protegidas de dungeons (Bastión de Cerbero y Foso de los Caídos)
 * para evitar que jugadores (salvo Creativo), entidades o explosiones destruyan o coloquen bloques.
 */
public class DungeonProtectionSavedData extends SavedData {

    public record ProtectedRegion(
            String id,
            String dimension,
            int minX, int minY, int minZ,
            int maxX, int maxY, int maxZ
    ) {
        public static final Codec<ProtectedRegion> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("id").forGetter(ProtectedRegion::id),
                Codec.STRING.fieldOf("dim").forGetter(ProtectedRegion::dimension),
                Codec.INT.fieldOf("minX").forGetter(ProtectedRegion::minX),
                Codec.INT.fieldOf("minY").forGetter(ProtectedRegion::minY),
                Codec.INT.fieldOf("minZ").forGetter(ProtectedRegion::minZ),
                Codec.INT.fieldOf("maxX").forGetter(ProtectedRegion::maxX),
                Codec.INT.fieldOf("maxY").forGetter(ProtectedRegion::maxY),
                Codec.INT.fieldOf("maxZ").forGetter(ProtectedRegion::maxZ)
        ).apply(inst, ProtectedRegion::new));

        public boolean contains(String dim, BlockPos pos) {
            return this.dimension.equals(dim)
                    && pos.getX() >= minX && pos.getX() <= maxX
                    && pos.getY() >= minY && pos.getY() <= maxY
                    && pos.getZ() >= minZ && pos.getZ() <= maxZ;
        }
    }

    private final List<ProtectedRegion> regions = new ArrayList<>();

    public static final Codec<DungeonProtectionSavedData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ProtectedRegion.CODEC.listOf().optionalFieldOf("regions", List.of()).forGetter(d -> d.regions)
    ).apply(inst, DungeonProtectionSavedData::new));

    public static final SavedDataType<DungeonProtectionSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(WereWorld.MODID, "dungeon_protection_v1"),
            DungeonProtectionSavedData::new,
            CODEC
    );

    public DungeonProtectionSavedData() {}

    public DungeonProtectionSavedData(List<ProtectedRegion> regions) {
        this.regions.addAll(regions);
    }

    public static DungeonProtectionSavedData get(ServerLevel anyLevel) {
        return anyLevel.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public void addRegion(ProtectedRegion region) {
        regions.removeIf(r -> r.id().equals(region.id()));
        regions.add(region);
        setDirty();
    }

    public boolean isProtected(ServerLevel level, BlockPos pos) {
        String dim = level.dimension().identifier().toString();
        for (ProtectedRegion r : regions) {
            if (r.contains(dim, pos)) {
                return true;
            }
        }
        return false;
    }

    public List<ProtectedRegion> getRegions() {
        return regions;
    }
}
