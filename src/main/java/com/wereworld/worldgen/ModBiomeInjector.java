package com.wereworld.worldgen;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.wereworld.WereWorld;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class ModBiomeInjector {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceKey<Biome> DARK_PINE_FOREST_KEY =
            ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(WereWorld.MODID, "dark_pine_forest"));

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        try {
            Registry<Biome> biomeRegistry = server.registryAccess().lookupOrThrow(Registries.BIOME);
            Holder<Biome> darkPineHolder = biomeRegistry.get(DARK_PINE_FOREST_KEY).orElse(null);

            if (darkPineHolder == null) {
                LOGGER.warn("[WereWorld] No se encontró el bioma {} en el registro de biomas.", DARK_PINE_FOREST_KEY);
                return;
            }

            Registry<MultiNoiseBiomeSourceParameterList> paramListRegistry =
                    server.registryAccess().lookupOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
            MultiNoiseBiomeSourceParameterList overworldParamList =
                    paramListRegistry.get(MultiNoiseBiomeSourceParameterLists.OVERWORLD)
                            .map(Holder::value)
                            .orElse(null);

            if (overworldParamList == null) {
                LOGGER.warn("[WereWorld] No se encontró la lista de parámetros del Overworld.");
                return;
            }

            Climate.ParameterList<Holder<Biome>> currentList = overworldParamList.parameters();
            List<Pair<Climate.ParameterPoint, Holder<Biome>>> newValues = new ArrayList<>(currentList.values());

            float minContinentalnessThreshold = com.wereworld.Config.DARK_PINE_MIN_CONTINENTALNESS.get().floatValue();
            int weight = Math.clamp(com.wereworld.Config.DARK_PINE_FOREST_WEIGHT.get(), 1, 10);
            int modulo = Math.max(2, 11 - weight);

            int replacedCount = replaceClimatePoints(newValues, darkPineHolder, minContinentalnessThreshold, modulo);
            if (replacedCount == 0) {
                // Fallback si el umbral de continentalidad era demasiado alto
                replacedCount = replaceClimatePoints(newValues, darkPineHolder, -0.11F, modulo);
            }

            Climate.ParameterList<Holder<Biome>> updatedList = new Climate.ParameterList<>(newValues);

            Field paramsField = null;
            for (Field f : MultiNoiseBiomeSourceParameterList.class.getDeclaredFields()) {
                if (Climate.ParameterList.class.isAssignableFrom(f.getType())) {
                    paramsField = f;
                    break;
                }
            }
            if (paramsField == null) {
                paramsField = MultiNoiseBiomeSourceParameterList.class.getDeclaredField("parameters");
            }
            paramsField.setAccessible(true);
            paramsField.set(overworldParamList, updatedList);

            LOGGER.info("[WereWorld] Bioma {} inyectado exitosamente en el Overworld reemplazando {} puntos climáticos.",
                    DARK_PINE_FOREST_KEY.identifier(), replacedCount);
        } catch (Exception e) {
            LOGGER.error("[WereWorld] Error al inyectar el bioma dark_pine_forest en el Overworld: ", e);
        }
    }

    private static int replaceClimatePoints(List<Pair<Climate.ParameterPoint, Holder<Biome>>> list,
                                            Holder<Biome> darkPineHolder,
                                            float minContinentalnessThreshold,
                                            int modulo) {
        int candidateIdx = 0;
        int replaced = 0;
        for (int i = 0; i < list.size(); i++) {
            Pair<Climate.ParameterPoint, Holder<Biome>> pair = list.get(i);
            Holder<Biome> targetHolder = pair.getSecond();
            if (targetHolder.is(Biomes.DARK_FOREST) || targetHolder.is(Biomes.OLD_GROWTH_PINE_TAIGA)
                    || targetHolder.is(Biomes.TAIGA) || targetHolder.is(Biomes.FOREST)) {
                float minContinentalness = Climate.unquantizeCoord(pair.getFirst().continentalness().min());
                float minDepth = Climate.unquantizeCoord(pair.getFirst().depth().min());
                if (minContinentalness >= minContinentalnessThreshold && minDepth <= 0.0F) {
                    if (candidateIdx % modulo == 0) {
                        list.set(i, Pair.of(pair.getFirst(), darkPineHolder));
                        replaced++;
                    }
                    candidateIdx++;
                }
            }
        }
        return replaced;
    }
}
