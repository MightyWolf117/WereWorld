package com.wereworld;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.wereworld.registry.ModBlockEntities;
import com.wereworld.registry.ModBlocks;
import com.wereworld.registry.ModCreativeModeTabs;
import com.wereworld.registry.ModDataComponents;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMenus;
import com.wereworld.registry.ModMobEffects;
import com.wereworld.registry.ModPotions;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(WereWorld.MODID)
public class WereWorld {
    public static final String MODID = "wereworld";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WereWorld(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        // Registros modulares del mod
        ModDataComponents.register(modEventBus);
        ModEntities.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModMobEffects.register(modEventBus);
        ModPotions.register(modEventBus);
        com.wereworld.registry.ModSounds.register(modEventBus);
        com.wereworld.registry.ModRecipeSerializers.register(modEventBus);

        modEventBus.addListener(this::registerEntityAttributes);
        modEventBus.addListener(this::registerSpawnPlacements);
        modEventBus.addListener(this::registerPayloads);

        NeoForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::addCreative);

        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(com.wereworld.integration.UnlimitedBridge::init);
        LOGGER.info("WereWorld: Inicializando configuración y registros comunes.");
    }

    private void registerEntityAttributes(net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) {
        event.put(ModEntities.WEREWOLF.get(), com.wereworld.entity.WerewolfEntity.createAttributes().build());
        event.put(ModEntities.ALPHA_WEREWOLF.get(), com.wereworld.entity.AlphaWerewolfEntity.createAlphaAttributes().build());
        event.put(ModEntities.HUNTER.get(), com.wereworld.entity.HunterEntity.createAttributes().build());
        event.put(ModEntities.NYXAR_BOSS.get(), com.wereworld.entity.NyxarBossEntity.createNyxarAttributes().build());
        event.put(ModEntities.DRUID_WEREWOLF.get(), com.wereworld.entity.DruidWerewolfEntity.createDruidAttributes().build());
        event.put(ModEntities.CERBERUS_BOSS.get(), com.wereworld.entity.CerberusBossEntity.createCerberusAttributes().build());
        event.put(ModEntities.HUNTER_ARCHER.get(), com.wereworld.entity.HunterArcherEntity.createArcherAttributes().build());
        event.put(ModEntities.HUNTER_LEADER.get(), com.wereworld.entity.HunterLeaderEntity.createLeaderAttributes().build());
        event.put(ModEntities.TRUE_WEREWOLF.get(), com.wereworld.entity.TrueWerewolfEntity.createTrueWerewolfAttributes().build());
        event.put(ModEntities.OKCHAN.get(), com.wereworld.entity.OkchanEntity.createOkchanAttributes().build());
    }

    private void registerSpawnPlacements(net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) {
        event.register(
                ModEntities.WEREWOLF.get(),
                net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.minecraft.world.entity.monster.Monster::checkMonsterSpawnRules,
                net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                ModEntities.ALPHA_WEREWOLF.get(),
                net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.minecraft.world.entity.monster.Monster::checkMonsterSpawnRules,
                net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }

    private void registerPayloads(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(
                com.wereworld.network.SyncLycanthropyPayload.TYPE,
                com.wereworld.network.SyncLycanthropyPayload.STREAM_CODEC,
                com.wereworld.network.SyncLycanthropyPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncRedMoonPayload.TYPE,
                com.wereworld.network.SyncRedMoonPayload.STREAM_CODEC,
                com.wereworld.network.SyncRedMoonPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncRpgStatsPayload.TYPE,
                com.wereworld.network.SyncRpgStatsPayload.STREAM_CODEC,
                com.wereworld.network.SyncRpgStatsPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncExplorationJournalPayload.TYPE,
                com.wereworld.network.SyncExplorationJournalPayload.STREAM_CODEC,
                com.wereworld.network.SyncExplorationJournalPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.DamageIndicatorPayload.TYPE,
                com.wereworld.network.DamageIndicatorPayload.STREAM_CODEC,
                com.wereworld.network.DamageIndicatorPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.StatusAlertPayload.TYPE,
                com.wereworld.network.StatusAlertPayload.STREAM_CODEC,
                com.wereworld.network.StatusAlertPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncCombatIndicatorsPayload.TYPE,
                com.wereworld.network.SyncCombatIndicatorsPayload.STREAM_CODEC,
                com.wereworld.network.SyncCombatIndicatorsPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncNyxarCompassPayload.TYPE,
                com.wereworld.network.SyncNyxarCompassPayload.STREAM_CODEC,
                com.wereworld.network.SyncNyxarCompassPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.AlphaCinematicPayload.TYPE,
                com.wereworld.network.AlphaCinematicPayload.STREAM_CODEC,
                com.wereworld.network.AlphaCinematicPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.ActivateFangStormPayload.TYPE,
                com.wereworld.network.ActivateFangStormPayload.STREAM_CODEC,
                com.wereworld.network.ActivateFangStormPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.OpenFangStormFilterPayload.TYPE,
                com.wereworld.network.OpenFangStormFilterPayload.STREAM_CODEC,
                com.wereworld.network.OpenFangStormFilterPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.StartFangStormPayload.TYPE,
                com.wereworld.network.StartFangStormPayload.STREAM_CODEC,
                com.wereworld.network.StartFangStormPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.CancelFangStormPayload.TYPE,
                com.wereworld.network.CancelFangStormPayload.STREAM_CODEC,
                com.wereworld.network.CancelFangStormPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.FangStormCinematicPayload.TYPE,
                com.wereworld.network.FangStormCinematicPayload.STREAM_CODEC,
                com.wereworld.network.FangStormCinematicPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncProgressionPayload.TYPE,
                com.wereworld.network.SyncProgressionPayload.STREAM_CODEC,
                com.wereworld.network.SyncProgressionPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncFactionPayload.TYPE,
                com.wereworld.network.SyncFactionPayload.STREAM_CODEC,
                com.wereworld.network.SyncFactionPayload::handleOnClient
        );
        registrar.playToClient(
                com.wereworld.network.OpenHunterAmbushPayload.TYPE,
                com.wereworld.network.OpenHunterAmbushPayload.STREAM_CODEC,
                com.wereworld.network.OpenHunterAmbushPayload::handleOnClient
        );
        registrar.playToServer(
                com.wereworld.network.HunterAmbushChoicePayload.TYPE,
                com.wereworld.network.HunterAmbushChoicePayload.STREAM_CODEC,
                com.wereworld.network.HunterAmbushChoicePayload::handleOnServer
        );
        registrar.playToServer(
                com.wereworld.network.DiamondReachAttackPayload.TYPE,
                com.wereworld.network.DiamondReachAttackPayload.STREAM_CODEC,
                com.wereworld.network.DiamondReachAttackPayload::handleOnServer
        );
        registrar.playToClient(
                com.wereworld.network.SyncCorruptionPayload.TYPE,
                com.wereworld.network.SyncCorruptionPayload.STREAM_CODEC,
                com.wereworld.network.SyncCorruptionPayload::handleOnClient
        );
        registrar.playToClient(
                com.wereworld.network.SyncContainerXpPayload.TYPE,
                com.wereworld.network.SyncContainerXpPayload.STREAM_CODEC,
                com.wereworld.network.SyncContainerXpPayload::handleOnClient
        );
        registrar.playToServer(
                com.wereworld.network.CollectContainerXpPayload.TYPE,
                com.wereworld.network.CollectContainerXpPayload.STREAM_CODEC,
                com.wereworld.network.CollectContainerXpPayload::handleOnServer
        );
        registrar.playToServer(
                com.wereworld.network.InvestSkillPointPayload.TYPE,
                com.wereworld.network.InvestSkillPointPayload.STREAM_CODEC,
                com.wereworld.network.InvestSkillPointPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.ResetBuildPayload.TYPE,
                com.wereworld.network.ResetBuildPayload.STREAM_CODEC,
                com.wereworld.network.ResetBuildPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.CreativeProgressionBoostPayload.TYPE,
                com.wereworld.network.CreativeProgressionBoostPayload.STREAM_CODEC,
                com.wereworld.network.CreativeProgressionBoostPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncEnchantRerollPayload.TYPE,
                com.wereworld.network.SyncEnchantRerollPayload.STREAM_CODEC,
                com.wereworld.network.SyncEnchantRerollPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.RerollEnchantmentPayload.TYPE,
                com.wereworld.network.RerollEnchantmentPayload.STREAM_CODEC,
                com.wereworld.network.RerollEnchantmentPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.OpenGuaranteedEnchantPayload.TYPE,
                com.wereworld.network.OpenGuaranteedEnchantPayload.STREAM_CODEC,
                com.wereworld.network.OpenGuaranteedEnchantPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.ApplyGuaranteedEnchantPayload.TYPE,
                com.wereworld.network.ApplyGuaranteedEnchantPayload.STREAM_CODEC,
                com.wereworld.network.ApplyGuaranteedEnchantPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.BossRoarEffectPayload.TYPE,
                com.wereworld.network.BossRoarEffectPayload.STREAM_CODEC,
                com.wereworld.network.BossRoarEffectPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.ToggleBrutalSprintPayload.TYPE,
                com.wereworld.network.ToggleBrutalSprintPayload.STREAM_CODEC,
                com.wereworld.network.ToggleBrutalSprintPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.ToggleCorruptEssencePayload.TYPE,
                com.wereworld.network.ToggleCorruptEssencePayload.STREAM_CODEC,
                com.wereworld.network.ToggleCorruptEssencePayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncCorruptEssencePayload.TYPE,
                com.wereworld.network.SyncCorruptEssencePayload.STREAM_CODEC,
                com.wereworld.network.SyncCorruptEssencePayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.UpdateCreativeStatsPayload.TYPE,
                com.wereworld.network.UpdateCreativeStatsPayload.STREAM_CODEC,
                com.wereworld.network.UpdateCreativeStatsPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncWorldDifficultyPayload.TYPE,
                com.wereworld.network.SyncWorldDifficultyPayload.STREAM_CODEC,
                com.wereworld.network.SyncWorldDifficultyPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.UpdateWorldDifficultyPayload.TYPE,
                com.wereworld.network.UpdateWorldDifficultyPayload.STREAM_CODEC,
                com.wereworld.network.UpdateWorldDifficultyPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncNutritionPayload.TYPE,
                com.wereworld.network.SyncNutritionPayload.STREAM_CODEC,
                com.wereworld.network.SyncNutritionPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncDancePayload.TYPE,
                com.wereworld.network.SyncDancePayload.STREAM_CODEC,
                com.wereworld.network.SyncDancePayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.SyncAchievementsPayload.TYPE,
                com.wereworld.network.SyncAchievementsPayload.STREAM_CODEC,
                com.wereworld.network.SyncAchievementsPayload::handle
        );
        registrar.playToClient(
                com.wereworld.network.OpenPitTimerPayload.TYPE,
                com.wereworld.network.OpenPitTimerPayload.STREAM_CODEC,
                com.wereworld.network.OpenPitTimerPayload::handle
        );
        registrar.playToServer(
                com.wereworld.network.StartPitRunPayload.TYPE,
                com.wereworld.network.StartPitRunPayload.STREAM_CODEC,
                com.wereworld.network.StartPitRunPayload::handle
        );
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModBlocks.CHARCOAL_BLOCK.get());
            event.accept(ModBlocks.SYNTHETIC_SLIME_BLOCK.get());
            event.accept(ModBlocks.RAW_SILVER_BLOCK.get());
            event.accept(ModBlocks.SILVER_BLOCK.get());
            event.accept(ModBlocks.RAW_LEAD_BLOCK.get());
            event.accept(ModBlocks.LEAD_BLOCK.get());
            event.accept(ModBlocks.SULFUR_BLOCK.get());
            event.accept(ModBlocks.STEEL_BLOCK.get());
            event.accept(ModBlocks.STEEL_BARS.get());
            event.accept(ModBlocks.STEEL_DOOR.get());
            event.accept(ModBlocks.STEEL_TRAPDOOR.get());
            event.accept(ModBlocks.DARK_PINE_PLANKS.get());
            event.accept(ModBlocks.DARK_PINE_LOG.get());
            event.accept(ModBlocks.STRIPPED_DARK_PINE_LOG.get());
            event.accept(ModBlocks.DARK_PINE_WOOD.get());
            event.accept(ModBlocks.STRIPPED_DARK_PINE_WOOD.get());
            event.accept(ModBlocks.DARK_PINE_STAIRS.get());
            event.accept(ModBlocks.DARK_PINE_SLAB.get());
            event.accept(ModBlocks.DARK_PINE_FENCE.get());
            event.accept(ModBlocks.DARK_PINE_FENCE_GATE.get());
            event.accept(ModBlocks.DARK_PINE_DOOR.get());
            event.accept(ModBlocks.DARK_PINE_TRAPDOOR.get());
            event.accept(ModBlocks.DARK_PINE_PRESSURE_PLATE.get());
            event.accept(ModBlocks.DARK_PINE_BUTTON.get());
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModBlocks.SILVER_ORE.get());
            event.accept(ModBlocks.DEEPSLATE_SILVER_ORE.get());
            event.accept(ModBlocks.RAW_SILVER_BLOCK.get());
            event.accept(ModBlocks.LEAD_ORE.get());
            event.accept(ModBlocks.DEEPSLATE_LEAD_ORE.get());
            event.accept(ModBlocks.RAW_LEAD_BLOCK.get());
            event.accept(ModBlocks.SULFUR_ORE.get());
            event.accept(ModItems.RICE_SEEDS.get());
            event.accept(ModBlocks.DARK_PINE_LOG.get());
            event.accept(ModBlocks.DARK_PINE_LEAVES.get());
            event.accept(ModBlocks.DARK_PINE_SAPLING.get());
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModBlocks.STEEL_BARS.get());
            event.accept(ModBlocks.STEEL_DOOR.get());
            event.accept(ModBlocks.STEEL_TRAPDOOR.get());
            event.accept(ModBlocks.STEEL_LANTERN.get());
            event.accept(ModBlocks.FOOD_PROCESSING_TABLE.get());
        }
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModBlocks.STEEL_DOOR.get());
            event.accept(ModBlocks.STEEL_TRAPDOOR.get());
            event.accept(ModBlocks.STEEL_PRESSURE_PLATE.get());
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.RAW_SILVER.get());
            event.accept(ModItems.SILVER_INGOT.get());
            event.accept(ModItems.SILVER_NUGGET.get());
            event.accept(ModItems.RAW_LEAD.get());
            event.accept(ModItems.LEAD_INGOT.get());
            event.accept(ModItems.LEAD_NUGGET.get());
            event.accept(ModItems.SULFUR_DUST.get());
            event.accept(ModItems.STEEL_INGOT.get());
            event.accept(ModItems.STEEL_NUGGET.get());
            event.accept(ModItems.HARVESTED_RICE.get());
            event.accept(ModItems.RICE.get());
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("WereWorld: Servidor iniciando.");
    }

    @SubscribeEvent
    public void registerCommands(net.neoforged.neoforge.event.RegisterCommandsEvent event) {
        com.wereworld.command.ModCommands.register(event.getDispatcher());
    }
}
