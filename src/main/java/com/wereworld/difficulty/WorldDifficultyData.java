package com.wereworld.difficulty;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;
import com.wereworld.network.SyncWorldDifficultyPayload;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Datos persistentes por mundo de Dificultad Modular.
 * Permite personalizar independientemente la vida, ataque, perforación,
 * drops y tasa de spawn de los mobs en cualquier dificultad base (incluido Fácil hasta 9999 HP).
 */
public class WorldDifficultyData extends SavedData {

    public static final double MAX_ENTITY_HP_CAP = 9999.0;

    // Estado espejado en cliente para las pantallas GUI
    public static boolean clientCustomEnabled = false;
    public static double clientHpMultiplier = 1.0;
    public static double clientAttackMultiplier = 1.0;
    public static double clientMobPiercingPercent = 25.0;
    public static double clientDropMultiplier = 1.0;
    public static double clientSpawnMultiplier = 1.0;

    private boolean customEnabled;
    private double hpMultiplier;
    private double attackMultiplier;
    private double mobPiercingPercent;
    private double dropMultiplier;
    private double spawnMultiplier;

    public static final Codec<WorldDifficultyData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("customEnabled", false).forGetter(d -> d.customEnabled),
            Codec.DOUBLE.optionalFieldOf("hpMultiplier", 1.0).forGetter(d -> d.hpMultiplier),
            Codec.DOUBLE.optionalFieldOf("attackMultiplier", 1.0).forGetter(d -> d.attackMultiplier),
            Codec.DOUBLE.optionalFieldOf("mobPiercingPercent", 25.0).forGetter(d -> d.mobPiercingPercent),
            Codec.DOUBLE.optionalFieldOf("dropMultiplier", 1.0).forGetter(d -> d.dropMultiplier),
            Codec.DOUBLE.optionalFieldOf("spawnMultiplier", 1.0).forGetter(d -> d.spawnMultiplier)
    ).apply(instance, WorldDifficultyData::new));

    public static final SavedDataType<WorldDifficultyData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(WereWorld.MODID, "world_difficulty_v1"),
            WorldDifficultyData::new,
            CODEC
    );

    public WorldDifficultyData() {
        this(false, 1.0, 1.0, 25.0, 1.0, 1.0);
    }

    public WorldDifficultyData(boolean customEnabled, double hpMultiplier, double attackMultiplier,
                               double mobPiercingPercent, double dropMultiplier, double spawnMultiplier) {
        this.customEnabled = customEnabled;
        this.hpMultiplier = Math.clamp(hpMultiplier, 0.1, 500.0);
        this.attackMultiplier = Math.clamp(attackMultiplier, 0.1, 100.0);
        this.mobPiercingPercent = Math.clamp(mobPiercingPercent, 0.0, 100.0);
        this.dropMultiplier = Math.clamp(dropMultiplier, 0.1, 20.0);
        this.spawnMultiplier = Math.clamp(spawnMultiplier, 0.1, 10.0);
    }

    public static WorldDifficultyData get(ServerLevel anyLevel) {
        ServerLevel overworld = anyLevel.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean isCustomEnabled() {
        return customEnabled;
    }

    public double getHpMultiplier() {
        return hpMultiplier;
    }

    public double getAttackMultiplier() {
        return attackMultiplier;
    }

    public double getMobPiercingPercent() {
        return mobPiercingPercent;
    }

    public double getDropMultiplier() {
        return dropMultiplier;
    }

    public double getSpawnMultiplier() {
        return spawnMultiplier;
    }

    public void update(boolean customEnabled, double hpMultiplier, double attackMultiplier,
                       double mobPiercingPercent, double dropMultiplier, double spawnMultiplier) {
        this.customEnabled = customEnabled;
        this.hpMultiplier = Math.clamp(hpMultiplier, 0.1, 500.0);
        this.attackMultiplier = Math.clamp(attackMultiplier, 0.1, 100.0);
        this.mobPiercingPercent = Math.clamp(mobPiercingPercent, 0.0, 100.0);
        this.dropMultiplier = Math.clamp(dropMultiplier, 0.1, 20.0);
        this.spawnMultiplier = Math.clamp(spawnMultiplier, 0.1, 10.0);
        this.setDirty();
    }

    public static double getEffectivePiercing(Level level) {
        if (level instanceof ServerLevel sl) {
            WorldDifficultyData data = get(sl);
            if (data.isCustomEnabled()) {
                return data.getMobPiercingPercent();
            }
        } else if (clientCustomEnabled) {
            return clientMobPiercingPercent;
        }

        if (level.getLevelData().isHardcore()) {
            return 40.0;
        }
        Difficulty diff = level.getDifficulty();
        return switch (diff) {
            case PEACEFUL -> 0.0;
            case EASY -> 10.0;
            case NORMAL -> 25.0;
            case HARD -> 40.0;
        };
    }

    public SyncWorldDifficultyPayload toPayload() {
        return new SyncWorldDifficultyPayload(
                customEnabled,
                hpMultiplier,
                attackMultiplier,
                mobPiercingPercent,
                dropMultiplier,
                spawnMultiplier
        );
    }

    public void syncTo(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, toPayload());
    }

    public void syncAll(ServerLevel anyLevel) {
        SyncWorldDifficultyPayload payload = toPayload();
        for (ServerPlayer sp : anyLevel.getServer().getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(sp, payload);
        }
    }
}
