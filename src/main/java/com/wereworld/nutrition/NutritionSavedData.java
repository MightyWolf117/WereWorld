package com.wereworld.nutrition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wereworld.WereWorld;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Almacenamiento persistente del sistema de alimentación 50/50 y tabla de dieta por jugador.
 */
public class NutritionSavedData extends SavedData {

    public static class PlayerNutritionProfile {
        public final String playerUuid;
        public double hunger;
        public double saturation;
        public int animalCount;
        public int plantCount;
        public int mixedCount;
        public List<String> recentFoods;

        public transient int lastSyncedFood = -1;
        public transient float lastSyncedSat = -1.0F;

        public static final Codec<PlayerNutritionProfile> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.STRING.fieldOf("uuid").forGetter(p -> p.playerUuid),
                Codec.DOUBLE.optionalFieldOf("hunger", NutritionManager.MAX_HUNGER).forGetter(p -> p.hunger),
                Codec.DOUBLE.optionalFieldOf("saturation", 10.0).forGetter(p -> p.saturation),
                Codec.INT.optionalFieldOf("animal", 0).forGetter(p -> p.animalCount),
                Codec.INT.optionalFieldOf("plant", 0).forGetter(p -> p.plantCount),
                Codec.INT.optionalFieldOf("mixed", 0).forGetter(p -> p.mixedCount),
                Codec.STRING.listOf().optionalFieldOf("recent", List.of()).forGetter(p -> p.recentFoods)
        ).apply(inst, PlayerNutritionProfile::new));

        public PlayerNutritionProfile(String playerUuid, double hunger, double saturation,
                                      int animalCount, int plantCount, int mixedCount, List<String> recentFoods) {
            this.playerUuid = playerUuid;
            this.hunger = Math.clamp(hunger, 0.0, NutritionManager.MAX_HUNGER);
            this.saturation = Math.clamp(saturation, 0.0, NutritionManager.MAX_SATURATION);
            this.animalCount = Math.max(0, animalCount);
            this.plantCount = Math.max(0, plantCount);
            this.mixedCount = Math.max(0, mixedCount);
            this.recentFoods = new ArrayList<>(recentFoods);
        }

        public PlayerNutritionProfile(UUID uuid) {
            this(uuid.toString(), NutritionManager.MAX_HUNGER, 10.0, 0, 0, 0, List.of());
        }
    }

    private final Map<String, PlayerNutritionProfile> profiles = new HashMap<>();

    public static final Codec<NutritionSavedData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.unboundedMap(Codec.STRING, PlayerNutritionProfile.CODEC)
                    .optionalFieldOf("profiles", Map.of())
                    .forGetter(d -> d.profiles)
    ).apply(inst, NutritionSavedData::new));

    public static final SavedDataType<NutritionSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(WereWorld.MODID, "nutrition_v1"),
            NutritionSavedData::new,
            CODEC
    );

    public NutritionSavedData() {
    }

    public NutritionSavedData(Map<String, PlayerNutritionProfile> profiles) {
        this.profiles.putAll(profiles);
    }

    public static NutritionSavedData get(ServerLevel anyLevel) {
        return anyLevel.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public PlayerNutritionProfile getOrCreate(UUID uuid) {
        String key = uuid.toString();
        return profiles.computeIfAbsent(key, k -> {
            setDirty();
            return new PlayerNutritionProfile(uuid);
        });
    }
}
