package com.wereworld.event;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.wereworld.WereWorld;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

@EventBusSubscriber(modid = WereWorld.MODID)
public class ModDiagnostics {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        LOGGER.info("[WereWorld-Diagnostics] === INICIANDO PREPARACIÓN DEL SERVIDOR/MUNDO ===");
        if (event.getServer() != null && event.getServer().getWorldData() != null) {
            LOGGER.info("[WereWorld-Diagnostics] Mundo: {}", event.getServer().getWorldData().getLevelName());
        }
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("[WereWorld-Diagnostics] === SERVIDOR ARRANCANDO (CARGA DE REGISTROS Y RECETAS COMPLETADA) ===");
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        LOGGER.info("[WereWorld-Diagnostics] === SERVIDOR INICIADO CON ÉXITO ===");
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() != null) {
            LOGGER.info("[WereWorld-Diagnostics] Nivel cargado: {}", event.getLevel());
        }
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        LOGGER.info("[WereWorld-Diagnostics] Tags de datapacks actualizados correctamente.");
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        LOGGER.info("[WereWorld-Diagnostics] Servidor deteniéndose.");
    }
}
