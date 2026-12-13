package com.wereworld.registry;

import com.wereworld.WereWorld;
import com.wereworld.entity.AlphaWerewolfEntity;
import com.wereworld.entity.WerewolfEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, WereWorld.MODID);

    public static final ResourceKey<EntityType<?>> WEREWOLF_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "werewolf"));
    public static final ResourceKey<EntityType<?>> ALPHA_WEREWOLF_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "alpha_werewolf"));
    public static final ResourceKey<EntityType<?>> HUNTER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "hunter"));
    public static final ResourceKey<EntityType<?>> NYXAR_BOSS_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "nyxar_boss"));
    public static final ResourceKey<EntityType<?>> DRUID_WEREWOLF_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "druid_werewolf"));
    public static final ResourceKey<EntityType<?>> CERBERUS_BOSS_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "cerberus_boss"));
    public static final ResourceKey<EntityType<?>> HUNTER_ARCHER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "hunter_archer"));
    public static final ResourceKey<EntityType<?>> HUNTER_LEADER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "hunter_leader"));
    public static final ResourceKey<EntityType<?>> TRUE_WEREWOLF_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "true_werewolf"));
    public static final ResourceKey<EntityType<?>> OKCHAN_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "okchan"));
    public static final ResourceKey<EntityType<?>> THROWN_GREATSWORD_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "thrown_greatsword"));
    public static final ResourceKey<EntityType<?>> THROWN_CURSED_AXE_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "thrown_cursed_axe"));
    public static final ResourceKey<EntityType<?>> THROWN_HARVESTER_SCYTHE_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(WereWorld.MODID, "thrown_harvester_scythe"));

    public static final DeferredHolder<EntityType<?>, EntityType<WerewolfEntity>> WEREWOLF =
            ENTITIES.register("werewolf", () ->
                    EntityType.Builder.of(WerewolfEntity::new, MobCategory.MONSTER)
                            .sized(1.4F, 3.5F)
                            .clientTrackingRange(10)
                            .build(WEREWOLF_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<AlphaWerewolfEntity>> ALPHA_WEREWOLF =
            ENTITIES.register("alpha_werewolf", () ->
                    EntityType.Builder.of(AlphaWerewolfEntity::new, MobCategory.MONSTER)
                            .sized(2.1F, 5.25F)
                            .clientTrackingRange(10)
                            .build(ALPHA_WEREWOLF_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.HunterEntity>> HUNTER =
            ENTITIES.register("hunter", () ->
                    EntityType.Builder.of(com.wereworld.entity.HunterEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.95F)
                            .clientTrackingRange(10)
                            .build(HUNTER_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.NyxarBossEntity>> NYXAR_BOSS =
            ENTITIES.register("nyxar_boss", () ->
                    EntityType.Builder.of(com.wereworld.entity.NyxarBossEntity::new, MobCategory.MONSTER)
                            .sized(2.5F, 5.8F)
                            .fireImmune()
                            .clientTrackingRange(16)
                            .build(NYXAR_BOSS_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.DruidWerewolfEntity>> DRUID_WEREWOLF =
            ENTITIES.register("druid_werewolf", () ->
                    EntityType.Builder.of(com.wereworld.entity.DruidWerewolfEntity::new, MobCategory.MONSTER)
                            .sized(1.4F, 3.5F)
                            .clientTrackingRange(10)
                            .build(DRUID_WEREWOLF_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.CerberusBossEntity>> CERBERUS_BOSS =
            ENTITIES.register("cerberus_boss", () ->
                    EntityType.Builder.of(com.wereworld.entity.CerberusBossEntity::new, MobCategory.MONSTER)
                            .sized(2.2F, 4.4F)
                            .fireImmune()
                            .clientTrackingRange(16)
                            .build(CERBERUS_BOSS_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.HunterArcherEntity>> HUNTER_ARCHER =
            ENTITIES.register("hunter_archer", () ->
                    EntityType.Builder.of(com.wereworld.entity.HunterArcherEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.95F)
                            .clientTrackingRange(10)
                            .build(HUNTER_ARCHER_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.HunterLeaderEntity>> HUNTER_LEADER =
            ENTITIES.register("hunter_leader", () ->
                    EntityType.Builder.of(com.wereworld.entity.HunterLeaderEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.95F)
                            .clientTrackingRange(10)
                            .build(HUNTER_LEADER_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.TrueWerewolfEntity>> TRUE_WEREWOLF =
            ENTITIES.register("true_werewolf", () ->
                    EntityType.Builder.of(com.wereworld.entity.TrueWerewolfEntity::new, MobCategory.CREATURE)
                            .sized(1.4F, 3.5F)
                            .clientTrackingRange(10)
                            .build(TRUE_WEREWOLF_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.OkchanEntity>> OKCHAN =
            ENTITIES.register("okchan", () ->
                    EntityType.Builder.of(com.wereworld.entity.OkchanEntity::new, MobCategory.CREATURE)
                            .sized(1.85F, 4.4F)
                            .clientTrackingRange(12)
                            .build(OKCHAN_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.ThrownGreatswordEntity>> THROWN_GREATSWORD =
            ENTITIES.register("thrown_greatsword", () ->
                    EntityType.Builder.<com.wereworld.entity.ThrownGreatswordEntity>of(com.wereworld.entity.ThrownGreatswordEntity::new, MobCategory.MISC)
                            .sized(0.75F, 0.75F)
                            .clientTrackingRange(8)
                            .updateInterval(10)
                            .build(THROWN_GREATSWORD_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.ThrownCursedAxeEntity>> THROWN_CURSED_AXE =
            ENTITIES.register("thrown_cursed_axe", () ->
                    EntityType.Builder.<com.wereworld.entity.ThrownCursedAxeEntity>of(com.wereworld.entity.ThrownCursedAxeEntity::new, MobCategory.MISC)
                            .sized(0.75F, 0.75F)
                            .clientTrackingRange(8)
                            .updateInterval(10)
                            .build(THROWN_CURSED_AXE_KEY));

    public static final DeferredHolder<EntityType<?>, EntityType<com.wereworld.entity.ThrownHarvesterScytheEntity>> THROWN_HARVESTER_SCYTHE =
            ENTITIES.register("thrown_harvester_scythe", () ->
                    EntityType.Builder.<com.wereworld.entity.ThrownHarvesterScytheEntity>of(com.wereworld.entity.ThrownHarvesterScytheEntity::new, MobCategory.MISC)
                            .sized(1.15F, 0.75F)
                            .clientTrackingRange(10)
                            .updateInterval(2)
                            .build(THROWN_HARVESTER_SCYTHE_KEY));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
