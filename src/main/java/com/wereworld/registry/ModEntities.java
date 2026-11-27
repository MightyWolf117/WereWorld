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

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
