package com.wereworld.rpg;

import com.mojang.serialization.Codec;
import com.wereworld.WereWorld;
import com.wereworld.network.SyncExplorationJournalPayload;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Registro persistente del Diario de Exploración por jugador:
 * almacena cada tipo de mob eliminado y su conteo para mostrarlo en la interfaz del diario.
 */
@EventBusSubscriber(modid = WereWorld.MODID)
public class ExplorationJournalData extends SavedData {

    private static final Codec<Map<String, Integer>> KILL_MAP_CODEC =
            Codec.unboundedMap(Codec.STRING, Codec.INT).xmap(LinkedHashMap::new, m -> m);

    private static final Codec<Map<String, Map<String, Integer>>> ROOT_CODEC =
            Codec.unboundedMap(Codec.STRING, KILL_MAP_CODEC).xmap(HashMap::new, m -> m);

    public static final SavedDataType<ExplorationJournalData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(WereWorld.MODID, "exploration_journal"),
            ExplorationJournalData::new,
            ROOT_CODEC.xmap(ExplorationJournalData::fromSerialized, ExplorationJournalData::toSerialized)
    );

    private final Map<UUID, Map<String, Integer>> playerKills = new HashMap<>();

    public ExplorationJournalData() {
    }

    private static ExplorationJournalData fromSerialized(Map<String, Map<String, Integer>> raw) {
        ExplorationJournalData data = new ExplorationJournalData();
        raw.forEach((uuidStr, kills) -> {
            try {
                data.playerKills.put(UUID.fromString(uuidStr), new LinkedHashMap<>(kills));
            } catch (IllegalArgumentException ignored) {}
        });
        return data;
    }

    private Map<String, Map<String, Integer>> toSerialized() {
        Map<String, Map<String, Integer>> out = new HashMap<>();
        this.playerKills.forEach((uuid, kills) -> out.put(uuid.toString(), kills));
        return out;
    }

    public static ExplorationJournalData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public Map<String, Integer> getKills(UUID playerId) {
        return this.playerKills.computeIfAbsent(playerId, k -> new LinkedHashMap<>());
    }

    public void recordKill(UUID playerId, String entityTypeId) {
        Map<String, Integer> kills = getKills(playerId);
        kills.merge(entityTypeId, 1, Integer::sum);
        setDirty();
    }

    public static void syncToPlayer(ServerPlayer player) {
        if (player.level() instanceof ServerLevel sl) {
            Map<String, Integer> kills = get(sl).getKills(player.getUUID());
            PacketDistributor.sendToPlayer(player, new SyncExplorationJournalPayload(Map.copyOf(kills)));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
            if (key != null && victim.level() instanceof ServerLevel sl) {
                get(sl).recordKill(player.getUUID(), key.toString());
                syncToPlayer(player);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncToPlayer(player);
        }
    }
}
