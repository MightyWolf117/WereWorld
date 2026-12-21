package com.wereworld;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ==========================================
    // SPAWN DENSITIES / WEIGHTS
    // ==========================================
    public static final ModConfigSpec.IntValue WEREWOLF_SPAWN_WEIGHT;
    public static final ModConfigSpec.IntValue WEREWOLF_MIN_GROUP;
    public static final ModConfigSpec.IntValue WEREWOLF_MAX_GROUP;
    public static final ModConfigSpec.IntValue ALPHA_WEREWOLF_SPAWN_WEIGHT;

    // ==========================================
    // WILDLIFE BOOST (FAUNA SILVESTRE)
    // ==========================================
    public static final ModConfigSpec.BooleanValue WILDLIFE_BOOST_ENABLED;
    public static final ModConfigSpec.DoubleValue WILDLIFE_DENSITY_MULTIPLIER;
    public static final ModConfigSpec.IntValue WILDLIFE_MAX_PER_AREA;
    public static final ModConfigSpec.IntValue WILDLIFE_SPAWN_RADIUS;

    // ==========================================
    // ORE GENERATION DENSITIES
    // ==========================================
    public static final ModConfigSpec.IntValue SILVER_ORE_VEIN_SIZE;
    public static final ModConfigSpec.IntValue SILVER_ORE_VEINS_PER_CHUNK;
    public static final ModConfigSpec.IntValue LEAD_ORE_VEIN_SIZE;
    public static final ModConfigSpec.IntValue LEAD_ORE_VEINS_PER_CHUNK;
    public static final ModConfigSpec.IntValue SULFUR_ORE_VEIN_SIZE;
    public static final ModConfigSpec.IntValue SULFUR_ORE_VEINS_PER_CHUNK;

    // ==========================================
    // LYCANTHROPY BALANCE & BEHAVIOR
    // ==========================================
    public static final ModConfigSpec.DoubleValue FIRE_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue WEREWOLF_REACH_BONUS;
    public static final ModConfigSpec.DoubleValue ALPHA_REACH_BONUS;
    public static final ModConfigSpec.BooleanValue HUNTER_SENSE_ENABLED;
    public static final ModConfigSpec.DoubleValue HUNTER_SENSE_RADIUS;
    public static final ModConfigSpec.EnumValue<PredatorFilterMode> HUNTER_SENSE_FILTER;
    public static final ModConfigSpec.IntValue HUNTER_SENSE_MAX_COUNT;

    // ==========================================
    // MASSIVE PERFORMANCE OPTIMIZATION
    // ==========================================
    public static final ModConfigSpec.BooleanValue MOB_OPTIMIZATION_ENABLED;
    public static final ModConfigSpec.IntValue MOB_HIBERNATION_DISTANCE;

    public enum PredatorFilterMode {
        ALL,
        HOSTILE,
        PASSIVE,
        NEUTRAL
    }

    // ==========================================
    // BIOME GENERATION
    // ==========================================
    public static final ModConfigSpec.IntValue DARK_PINE_FOREST_WEIGHT;
    public static final ModConfigSpec.DoubleValue DARK_PINE_MIN_CONTINENTALNESS;

    // ==========================================
    // RETROGENERACIÓN DE RECURSOS EN ZONAS EXPLORADAS
    // ==========================================
    public static final ModConfigSpec.BooleanValue RETROGEN_ENABLED;
    public static final ModConfigSpec.IntValue RETROGEN_VERSION;

    // ==========================================
    // CLIENT / HUD CONFIGURATION
    // ==========================================
    public static final ModConfigSpec.IntValue HUD_STATS_X;
    public static final ModConfigSpec.IntValue HUD_STATS_Y;
    public static final ModConfigSpec.ConfigValue<String> HUNTER_BANNER_MODE;
    public static final ModConfigSpec.IntValue HUNTER_BANNER_X;
    public static final ModConfigSpec.IntValue HUNTER_BANNER_Y;
    public static final ModConfigSpec.BooleanValue VITAL_HUD_ENABLED;
    public static final ModConfigSpec.ConfigValue<String> VITAL_HUD_ANCHOR;
    public static final ModConfigSpec.IntValue VITAL_HUD_OFFSET_X;
    public static final ModConfigSpec.IntValue VITAL_HUD_OFFSET_Y;
    public static final ModConfigSpec.DoubleValue HUD_SCALE;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_PROGRESSION;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_COMBAT;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_DURABILITY;
    public static final ModConfigSpec.ConfigValue<String> COMBAT_HUD_ANCHOR;
    public static final ModConfigSpec.IntValue COMBAT_HUD_OFFSET_X;
    public static final ModConfigSpec.IntValue COMBAT_HUD_OFFSET_Y;
    public static final ModConfigSpec.ConfigValue<String> DURABILITY_HUD_ANCHOR;
    public static final ModConfigSpec.IntValue DURABILITY_HUD_OFFSET_X;
    public static final ModConfigSpec.IntValue DURABILITY_HUD_OFFSET_Y;
    public static final ModConfigSpec.IntValue HUD_COLOR_HP;
    public static final ModConfigSpec.IntValue HUD_COLOR_DEFENSE;
    public static final ModConfigSpec.IntValue HUD_COLOR_HUNGER;
    public static final ModConfigSpec.BooleanValue HUD_SHOW_PINNED_STATS;
    public static final ModConfigSpec.ConfigValue<String> PINNED_STATS_ANCHOR;
    public static final ModConfigSpec.IntValue PINNED_STATS_OFFSET_X;
    public static final ModConfigSpec.IntValue PINNED_STATS_OFFSET_Y;
    public static final ModConfigSpec.ConfigValue<String> PINNED_STAT_1;
    public static final ModConfigSpec.ConfigValue<String> PINNED_STAT_2;
    public static final ModConfigSpec.ConfigValue<String> PINNED_STAT_3;

    static {
        BUILDER.push("spawning");
        WEREWOLF_SPAWN_WEIGHT = BUILDER
                .comment("Spawn weight for common Werewolf in Dark Pine Forest and Dark Forest")
                .defineInRange("werewolfSpawnWeight", 20, 0, 100);
        WEREWOLF_MIN_GROUP = BUILDER
                .comment("Minimum group size for Werewolf pack spawns")
                .defineInRange("werewolfMinGroup", 1, 1, 10);
        WEREWOLF_MAX_GROUP = BUILDER
                .comment("Maximum group size for Werewolf pack spawns")
                .defineInRange("werewolfMaxGroup", 3, 1, 10);
        ALPHA_WEREWOLF_SPAWN_WEIGHT = BUILDER
                .comment("Spawn weight for Alpha Werewolf")
                .defineInRange("alphaWerewolfSpawnWeight", 5, 0, 100);
        BUILDER.pop();

        BUILDER.push("wildlife");
        WILDLIFE_BOOST_ENABLED = BUILDER
                .comment("Enable extra passive wildlife spawning near players to compensate for werewolf predation")
                .define("wildlifeBoostEnabled", true);
        WILDLIFE_DENSITY_MULTIPLIER = BUILDER
                .comment("Density multiplier for extra wildlife spawns near players (1.0 = standard boost, 2.0 = double, 0.0 = off)")
                .defineInRange("wildlifeDensityMultiplier", 1.5, 0.0, 5.0);
        WILDLIFE_MAX_PER_AREA = BUILDER
                .comment("Maximum passive animals allowed within wildlifeSpawnRadius around a player before pausing extra spawns")
                .defineInRange("wildlifeMaxPerArea", 16, 4, 64);
        WILDLIFE_SPAWN_RADIUS = BUILDER
                .comment("Radius in blocks around players where extra wildlife can spawn")
                .defineInRange("wildlifeSpawnRadius", 48, 16, 96);
        BUILDER.pop();

        BUILDER.push("worldgen_ores");
        SILVER_ORE_VEIN_SIZE = BUILDER
                .comment("Size of Silver ore veins")
                .defineInRange("silverOreVeinSize", 8, 1, 64);
        SILVER_ORE_VEINS_PER_CHUNK = BUILDER
                .comment("Number of Silver ore veins per chunk")
                .defineInRange("silverOreVeinsPerChunk", 6, 0, 64);
        LEAD_ORE_VEIN_SIZE = BUILDER
                .comment("Size of Lead ore veins")
                .defineInRange("leadOreVeinSize", 8, 1, 64);
        LEAD_ORE_VEINS_PER_CHUNK = BUILDER
                .comment("Number of Lead ore veins per chunk")
                .defineInRange("leadOreVeinsPerChunk", 8, 0, 64);
        SULFUR_ORE_VEIN_SIZE = BUILDER
                .comment("Size of Sulfur ore veins in Nether")
                .defineInRange("sulfurOreVeinSize", 12, 1, 64);
        SULFUR_ORE_VEINS_PER_CHUNK = BUILDER
                .comment("Number of Sulfur ore veins per chunk")
                .defineInRange("sulfurOreVeinsPerChunk", 10, 0, 64);
        BUILDER.pop();

        BUILDER.push("lycanthropy");
        FIRE_DAMAGE_MULTIPLIER = BUILDER
                .comment("Fire damage vulnerability multiplier for werewolves and transformed players (2.0 = +100% fire damage)")
                .defineInRange("fireDamageMultiplier", 2.0, 1.0, 5.0);
        WEREWOLF_REACH_BONUS = BUILDER
                .comment("Extra block and entity interaction range bonus for transformed werewolves")
                .defineInRange("werewolfReachBonus", 3.0, 0.0, 10.0);
        ALPHA_REACH_BONUS = BUILDER
                .comment("Extra block and entity interaction range bonus for transformed Alpha werewolves")
                .defineInRange("alphaReachBonus", 5.0, 0.0, 15.0);
        HUNTER_SENSE_ENABLED = BUILDER
                .comment("Whether transformed werewolves grant Glowing effect to nearby mobs to simulate predator senses")
                .define("hunterSenseEnabled", true);
        HUNTER_SENSE_RADIUS = BUILDER
                .comment("Radius in blocks for predator scent / hunter sense glowing aura")
                .defineInRange("hunterSenseRadius", 200.0, 10.0, 300.0);
        HUNTER_SENSE_FILTER = BUILDER
                .comment("Entity filter for predator vision: ALL, HOSTILE, PASSIVE, NEUTRAL")
                .defineEnum("hunterSenseFilter", PredatorFilterMode.ALL);
        HUNTER_SENSE_MAX_COUNT = BUILDER
                .comment("Max highlighted entities for predator vision (0 = unlimited)")
                .defineInRange("hunterSenseMaxCount", 0, 0, 500);
        BUILDER.pop();

        BUILDER.push("biome_generation");
        DARK_PINE_FOREST_WEIGHT = BUILDER
                .comment("Relative spawn weight/frequency of Dark Pine Forest replacing other inland dark/taiga forests (1 to 10)")
                .defineInRange("darkPineForestWeight", 5, 1, 10);
        DARK_PINE_MIN_CONTINENTALNESS = BUILDER
                .comment("Minimum continentalness to spawn Dark Pine Forest (0.30 = strictly far inland mainland, never in oceans/coasts)")
                .defineInRange("darkPineMinContinentalness", 0.30, 0.0, 1.0);
        BUILDER.pop();

        BUILDER.push("retrogen");
        RETROGEN_ENABLED = BUILDER
                .comment("Enable automatic retrogeneration of WereWorld ores and Wolfsbane in already-explored chunks that lack them")
                .define("retrogenEnabled", true);
        RETROGEN_VERSION = BUILDER
                .comment("Retrogen version key; increment to re-scan chunks on next load")
                .defineInRange("retrogenVersion", 1, 1, 100);
        BUILDER.pop();

        BUILDER.push("hud");
        HUD_STATS_X = BUILDER
                .comment("X position for the Lycanthrope stats HUD box")
                .defineInRange("hudStatsX", 6, 0, 2000);
        HUD_STATS_Y = BUILDER
                .comment("Y position for the Lycanthrope stats HUD box")
                .defineInRange("hudStatsY", 6, 0, 2000);
        HUNTER_BANNER_MODE = BUILDER
                .comment("Display mode for the Olfato Feral banner: AUTO (prevents overlap), TOP_CENTER, BELOW_STATS, TOP_RIGHT, CUSTOM, or OFF")
                .define("hunterBannerMode", "AUTO");
        HUNTER_BANNER_X = BUILDER
                .comment("X position for the Olfato Feral banner when hunterBannerMode=CUSTOM")
                .defineInRange("hunterBannerX", 0, 0, 2000);
        HUNTER_BANNER_Y = BUILDER
                .comment("Y position for the Olfato Feral banner when not docked below stats")
                .defineInRange("hunterBannerY", 4, 0, 2000);
        VITAL_HUD_ENABLED = BUILDER
                .comment("Enable custom numeric RPG Health, Armor, and Food bars replacing vanilla icons")
                .define("vitalHudEnabled", true);
        VITAL_HUD_ANCHOR = BUILDER
                .comment("Anchor preset for RPG Vital Bars: TOP_LEFT, BOTTOM_CENTER, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, or CUSTOM")
                .define("vitalHudAnchor", "TOP_LEFT");
        VITAL_HUD_OFFSET_X = BUILDER
                .comment("Horizontal offset in pixels (or exact X when vitalHudAnchor=CUSTOM) for the RPG Vital Bars")
                .defineInRange("vitalHudOffsetX", 0, -2000, 2000);
        VITAL_HUD_OFFSET_Y = BUILDER
                .comment("Vertical offset in pixels (or exact Y when vitalHudAnchor=CUSTOM) for the RPG Vital Bars")
                .defineInRange("vitalHudOffsetY", 0, -2000, 2000);
        HUD_SCALE = BUILDER
                .comment("Global scale for the modern RPG HUD modules (0.65 to 1.50)")
                .defineInRange("hudScale", 1.0, 0.65, 1.50);
        HUD_SHOW_PROGRESSION = BUILDER
                .comment("Show Progression Level, XP micro-bar and Agility badge in the RPG Vital Frame")
                .define("hudShowProgression", true);
        HUD_SHOW_COMBAT = BUILDER
                .comment("Show Combat Indicators (Vengeance, Overwhelm, Snatch, Food Buffs) on the HUD")
                .define("hudShowCombat", true);
        HUD_SHOW_DURABILITY = BUILDER
                .comment("Show Equipment Durability strip on the HUD")
                .define("hudShowDurability", true);
        COMBAT_HUD_ANCHOR = BUILDER
                .comment("Anchor preset for Combat Indicators: BOTTOM_CENTER, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, or CUSTOM")
                .define("combatHudAnchor", "BOTTOM_CENTER");
        COMBAT_HUD_OFFSET_X = BUILDER
                .comment("Horizontal offset for Combat Indicators")
                .defineInRange("combatHudOffsetX", 0, -2000, 2000);
        COMBAT_HUD_OFFSET_Y = BUILDER
                .comment("Vertical offset for Combat Indicators")
                .defineInRange("combatHudOffsetY", 0, -2000, 2000);
        DURABILITY_HUD_ANCHOR = BUILDER
                .comment("Anchor preset for Durability Strip: BOTTOM_LEFT, TOP_LEFT, TOP_RIGHT, BOTTOM_RIGHT, BOTTOM_CENTER, or CUSTOM")
                .define("durabilityHudAnchor", "BOTTOM_LEFT");
        DURABILITY_HUD_OFFSET_X = BUILDER
                .comment("Horizontal offset for Durability Strip")
                .defineInRange("durabilityHudOffsetX", 0, -2000, 2000);
        DURABILITY_HUD_OFFSET_Y = BUILDER
                .comment("Vertical offset for Durability Strip")
                .defineInRange("durabilityHudOffsetY", 0, -2000, 2000);
        HUD_COLOR_HP = BUILDER
                .comment("RGB color (decimal) for the RPG Health Bar")
                .defineInRange("hudColorHp", 0xDC2626, 0, 0xFFFFFF);
        HUD_COLOR_DEFENSE = BUILDER
                .comment("RGB color (decimal) for the RPG Defense/Armor Bar")
                .defineInRange("hudColorDefense", 0xA39E9B, 0, 0xFFFFFF);
        HUD_COLOR_HUNGER = BUILDER
                .comment("RGB color (decimal) for the RPG Hunger Bar")
                .defineInRange("hudColorHunger", 0xD97706, 0, 0xFFFFFF);
        HUD_SHOW_PINNED_STATS = BUILDER
                .comment("Show customizable 3-Stat RPG monitor panel on the HUD")
                .define("hudShowPinnedStats", true);
        PINNED_STATS_ANCHOR = BUILDER
                .comment("Anchor preset for 3-Stat Monitor: TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, BOTTOM_CENTER, or CUSTOM")
                .define("pinnedStatsAnchor", "TOP_LEFT");
        PINNED_STATS_OFFSET_X = BUILDER
                .comment("Horizontal offset for 3-Stat Monitor")
                .defineInRange("pinnedStatsOffsetX", 6, -2000, 2000);
        PINNED_STATS_OFFSET_Y = BUILDER
                .comment("Vertical offset for 3-Stat Monitor")
                .defineInRange("pinnedStatsOffsetY", 74, -2000, 2000);
        PINNED_STAT_1 = BUILDER
                .comment("First pinned RPG stat key")
                .define("pinnedStat1", "attack");
        PINNED_STAT_2 = BUILDER
                .comment("Second pinned RPG stat key")
                .define("pinnedStat2", "defense");
        PINNED_STAT_3 = BUILDER
                .comment("Third pinned RPG stat key")
                .define("pinnedStat3", "crit_damage");
        BUILDER.pop();

        BUILDER.push("performance");
        MOB_OPTIMIZATION_ENABLED = BUILDER
                .comment("Enable smart AI, collision, animation, and low-detail render hibernation for distant mobs")
                .define("mobOptimizationEnabled", true);
        MOB_HIBERNATION_DISTANCE = BUILDER
                .comment("Distance in blocks beyond which mobs without active targets/effects enter hibernation")
                .defineInRange("mobHibernationDistance", 60, 24, 160);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();
}
