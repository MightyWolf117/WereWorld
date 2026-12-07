package com.wereworld.registry;

import com.wereworld.WereWorld;
import com.wereworld.effect.CanineCamouflageEffect;
import com.wereworld.effect.LycanthropyResistanceEffect;
import com.wereworld.effect.SilverPoisonEffect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, WereWorld.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> LYCANTHROPY_RESISTANCE = MOB_EFFECTS.register("lycanthropy_resistance",
            LycanthropyResistanceEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> SILVER_POISON = MOB_EFFECTS.register("silver_poison",
            SilverPoisonEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> CANINE_CAMOUFLAGE = MOB_EFFECTS.register("canine_camouflage",
            CanineCamouflageEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LYCANTHROPY_INFECTION = MOB_EFFECTS.register("lycanthropy_infection",
            com.wereworld.effect.LycanthropyInfectionEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> WOLFSBANE_STEW_EFFECT = MOB_EFFECTS.register("wolfsbane_stew_effect",
            com.wereworld.effect.WolfsbaneStewEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> SATIATED = MOB_EFFECTS.register("satiated",
            com.wereworld.effect.SatiatedEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> MEAD_DRUNKENNESS = MOB_EFFECTS.register("mead_drunkenness",
            com.wereworld.effect.MeadDrunkennessEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> ANTISEPTIC_PROTECTION = MOB_EFFECTS.register("antiseptic_protection",
            com.wereworld.effect.AntisepticProtectionEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> CANINE_CHANNELING = MOB_EFFECTS.register("canine_channeling",
            com.wereworld.effect.CanineChannelingEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> BURNING_PURIFICATION = MOB_EFFECTS.register("burning_purification",
            com.wereworld.effect.BurningPurificationEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> PURIFICATION_EXHAUSTION = MOB_EFFECTS.register("purification_exhaustion",
            com.wereworld.effect.PurificationExhaustionEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LUNAR_GODDESS_CONNECTION = MOB_EFFECTS.register("lunar_goddess_connection",
            com.wereworld.effect.LunarGoddessConnectionEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LUNAR_GODDESS_EXHAUSTION = MOB_EFFECTS.register("lunar_goddess_exhaustion",
            com.wereworld.effect.LunarGoddessExhaustionEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> BLEEDING = MOB_EFFECTS.register("bleeding",
            com.wereworld.effect.BleedingEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> APEX_PREDATOR = MOB_EFFECTS.register("apex_predator",
            com.wereworld.effect.ApexPredatorEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> ARCANE_OVERFLOW = MOB_EFFECTS.register("arcane_overflow",
            com.wereworld.effect.ArcaneOverflowEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> BLOODY_BATTLE = MOB_EFFECTS.register("bloody_battle",
            com.wereworld.effect.BloodyBattleEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LYCANTHROPIC_MAGIC = MOB_EFFECTS.register("lycanthropic_magic",
            com.wereworld.effect.LycanthropicMagicEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> FORTRESS = MOB_EFFECTS.register("fortress",
            com.wereworld.effect.FortressEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> OKAMI_NO_KAMI = MOB_EFFECTS.register("okami_no_kami",
            com.wereworld.effect.OkamiNoKamiEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> HEAT_VULNERABILITY = MOB_EFFECTS.register("heat_vulnerability",
            com.wereworld.effect.HeatVulnerabilityEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> DEEP_WOUNDS = MOB_EFFECTS.register("deep_wounds",
            com.wereworld.effect.DeepWoundsEffect::new);

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
