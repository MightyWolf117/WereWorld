package com.wereworld.registry;

import com.wereworld.WereWorld;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModPotions {
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, WereWorld.MODID);

    // Resistencia Licántropa
    // Nivel 1: 2:00 min = 2400 ticks
    public static final DeferredHolder<Potion, Potion> LYCANTHROPY_RESISTANCE = POTIONS.register("lycanthropy_resistance",
            () -> new Potion("lycanthropy_resistance", new MobEffectInstance(ModMobEffects.LYCANTHROPY_RESISTANCE, 2400, 0)));

    // Nivel 1 Extendido (Redstone): +4:00 min = 6:00 min = 7200 ticks
    public static final DeferredHolder<Potion, Potion> LONG_LYCANTHROPY_RESISTANCE = POTIONS.register("long_lycanthropy_resistance",
            () -> new Potion("lycanthropy_resistance", new MobEffectInstance(ModMobEffects.LYCANTHROPY_RESISTANCE, 7200, 0)));

    // Nivel 2 (Glowstone 1): +1:30 min = 3:30 min = 4200 ticks, Nivel 2
    public static final DeferredHolder<Potion, Potion> STRONG_LYCANTHROPY_RESISTANCE = POTIONS.register("strong_lycanthropy_resistance",
            () -> new Potion("lycanthropy_resistance", new MobEffectInstance(ModMobEffects.LYCANTHROPY_RESISTANCE, 4200, 1)));

    // Nivel 3 (Glowstone 2): +1:30 min = 5:00 min = 6000 ticks, Nivel 3
    public static final DeferredHolder<Potion, Potion> ULTRA_LYCANTHROPY_RESISTANCE = POTIONS.register("ultra_lycanthropy_resistance",
            () -> new Potion("lycanthropy_resistance", new MobEffectInstance(ModMobEffects.LYCANTHROPY_RESISTANCE, 6000, 2)));

    // Veneno de Plata
    // Nivel 1: 10s = 200 ticks
    public static final DeferredHolder<Potion, Potion> SILVER_POISON = POTIONS.register("silver_poison",
            () -> new Potion("silver_poison", new MobEffectInstance(ModMobEffects.SILVER_POISON, 200, 0)));

    // Nivel 1 Extendido (Redstone): +10s = 20s = 400 ticks
    public static final DeferredHolder<Potion, Potion> LONG_SILVER_POISON = POTIONS.register("long_silver_poison",
            () -> new Potion("silver_poison", new MobEffectInstance(ModMobEffects.SILVER_POISON, 400, 0)));

    // Nivel 2 (Glowstone 1): +2s = 12s = 240 ticks, Nivel 2
    public static final DeferredHolder<Potion, Potion> STRONG_SILVER_POISON = POTIONS.register("strong_silver_poison",
            () -> new Potion("silver_poison", new MobEffectInstance(ModMobEffects.SILVER_POISON, 240, 1)));

    // Nivel 3 (Glowstone 2): +2s = 14s = 280 ticks, Nivel 3
    public static final DeferredHolder<Potion, Potion> ULTRA_SILVER_POISON = POTIONS.register("ultra_silver_poison",
            () -> new Potion("silver_poison", new MobEffectInstance(ModMobEffects.SILVER_POISON, 280, 2)));

    // Camuflaje Canino
    // Nivel 1: 3:00 min = 3600 ticks
    public static final DeferredHolder<Potion, Potion> CANINE_CAMOUFLAGE = POTIONS.register("canine_camouflage",
            () -> new Potion("canine_camouflage", new MobEffectInstance(ModMobEffects.CANINE_CAMOUFLAGE, 3600, 0)));

    // Nivel 1 Extendido (Redstone): +2:00 min = 5:00 min = 6000 ticks
    public static final DeferredHolder<Potion, Potion> LONG_CANINE_CAMOUFLAGE = POTIONS.register("long_canine_camouflage",
            () -> new Potion("canine_camouflage", new MobEffectInstance(ModMobEffects.CANINE_CAMOUFLAGE, 6000, 0)));

    // Infección de Licantropía
    // Nivel 1 Estándar: 2:00 min = 2400 ticks hacia la transformación
    public static final DeferredHolder<Potion, Potion> LYCANTHROPY_INFECTION = POTIONS.register("lycanthropy_infection",
            () -> new Potion("lycanthropy_infection", new MobEffectInstance(ModMobEffects.LYCANTHROPY_INFECTION, 2400, 0)));

    // Nivel Rápido (Pruebas directas de desarrollo): 10 segundos = 200 ticks hacia la transformación inmediata
    public static final DeferredHolder<Potion, Potion> QUICK_LYCANTHROPY_INFECTION = POTIONS.register("quick_lycanthropy_infection",
            () -> new Potion("quick_lycanthropy_infection", new MobEffectInstance(ModMobEffects.LYCANTHROPY_INFECTION, 200, 0)));

    // Prisa Minera (Miel + Stack de Azúcar en Mesa de Extracción)
    // Paso intermedio: Infusión Azucarada (64 Azúcar + Botella de Agua)
    public static final DeferredHolder<Potion, Potion> SUGAR_INFUSION = POTIONS.register("sugar_infusion",
            () -> new Potion("sugar_infusion"));

    // Nivel 5 (amplificador 4) durante 5:00 min = 6000 ticks
    public static final DeferredHolder<Potion, Potion> MINING_HASTE = POTIONS.register("mining_haste",
            () -> new Potion("mining_haste", new MobEffectInstance(MobEffects.HASTE, 6000, 4)));

    // Extendida (Redstone, único modificador): +3:00 min = 8:00 min = 9600 ticks, Nivel 5
    public static final DeferredHolder<Potion, Potion> LONG_MINING_HASTE = POTIONS.register("long_mining_haste",
            () -> new Potion("mining_haste", new MobEffectInstance(MobEffects.HASTE, 9600, 4)));

    // Potenciada (Glowstone, único modificador): 3:50 min = 4600 ticks, Nivel 8 (amplificador 7)
    public static final DeferredHolder<Potion, Potion> STRONG_MINING_HASTE = POTIONS.register("strong_mining_haste",
            () -> new Potion("mining_haste", new MobEffectInstance(MobEffects.HASTE, 4600, 7)));

    // Suerte Mejorada (Infusión Azucarada + Pan Dulce cocinado en Mesa de Extracción)
    // Estándar: +3 Suerte (amplificador 2) durante 8:00 min = 9600 ticks
    public static final DeferredHolder<Potion, Potion> ENHANCED_LUCK = POTIONS.register("enhanced_luck",
            () -> new Potion("enhanced_luck", new MobEffectInstance(MobEffects.LUCK, 9600, 2)));

    // Extendida (Redstone, único modificador): +3 Suerte (amplificador 2) durante 16:00 min = 19200 ticks
    public static final DeferredHolder<Potion, Potion> LONG_ENHANCED_LUCK = POTIONS.register("long_enhanced_luck",
            () -> new Potion("enhanced_luck", new MobEffectInstance(MobEffects.LUCK, 19200, 2)));

    // Potenciada (Glowstone solo sobre estándar): +6 Suerte (amplificador 5) durante 6:00 min = 7200 ticks
    public static final DeferredHolder<Potion, Potion> STRONG_ENHANCED_LUCK = POTIONS.register("strong_enhanced_luck",
            () -> new Potion("enhanced_luck", new MobEffectInstance(MobEffects.LUCK, 7200, 5)));

    public static void register(IEventBus eventBus) {
        POTIONS.register(eventBus);
    }
}
