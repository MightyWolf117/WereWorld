package com.wereworld.client.model;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntPredicate;

import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import com.unlimited.client.handler.ModernItemHandler;
import com.unlimited.client.model.item.DisplayPose;
import com.unlimited.client.model.item.Pseudo3dAnimationChannel;
import com.unlimited.client.model.item.Pseudo3dMaterialMode;
import com.unlimited.client.model.item.Pseudo3dModelDefinition;
import com.unlimited.client.model.item.Pseudo3dPart;
import com.unlimited.client.model.item.Pseudo3dShape;
import com.unlimited.client.model.player.ItemInteractionPosePresets;
import com.unlimited.client.renderer.item.ModernItemRenderContext;
import com.unlimited.client.texture.ComplexTextureSpec;
import com.unlimited.client.texture.TextureAnimationEffect;
import com.wereworld.WereWorld;
import com.wereworld.registry.ModItems;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;

/**
 * Puente entre los modelos BlockBench (.bbmodel exportados a Java Block/Item JSON) y el renderizador
 * moderno {@link ModernItemHandler} de Unlimited API para todas las mesas de trabajo y armas únicas.
 * <p>
 * Plasma fielmente las texturas originales de cada arma, arco (incluyendo sus 4 etapas con flechas) y
 * garras blindadas en relieve 3D multi-capa libre de Z-fighting, con iluminación direccional y halos emisivos.
 */
public final class WereWorldModernModels {

    private static final Gson GSON = new GsonBuilder().create();
    private static final float BLOCK_UNIT = 1.0F / 16.0F;

    private WereWorldModernModels() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener((FMLClientSetupEvent event) ->
                event.enqueueWork(() -> registerAll(Minecraft.getInstance().getResourceManager())));
        modEventBus.addListener((AddClientReloadListenersEvent event) ->
                event.addListener(
                        Identifier.fromNamespaceAndPath(WereWorld.MODID, "modern_models"),
                        (ResourceManagerReloadListener) WereWorldModernModels::registerAll
                ));
    }

    public static void registerAll(@Nullable ResourceManager rm) {
        if (rm == null) {
            rm = Minecraft.getInstance().getResourceManager();
        }
        if (rm == null) {
            return;
        }

        registerWorkstations(rm);
        registerUniqueWeapons(rm);
    }

    // =========================================================================
    // 1. Mesas de Trabajo (8 Estaciones BlockBench -> Unlimited ModernItemHandler)
    // =========================================================================

    private static void registerWorkstations(ResourceManager rm) {
        registerCompoundFoundry(rm);

        registerBlockItemModel(rm, "bread_oven", "models/block/bread_oven.json", false, Map.of());
        registerBlockItemModel(rm, "fermentation_barrel", "models/block/fermentation_barrel.json", false, Map.of());
        registerBlockItemModel(rm, "beverage_barrel", "models/block/beverage_barrel.json", false, Map.of());
        registerBlockItemModel(rm, "food_processing_table", "models/block/food_processing_table.json", false, Map.of());
        registerBlockItemModel(rm, "cooking_pot", "models/block/cooking_pot_supported.json", false, Map.of());
        registerBlockItemModel(rm, "large_glass_jar", "models/block/large_glass_jar_empty.json", true, Map.of());

        ComplexTextureSpec alchemyGlow = ComplexTextureSpec
                .builder(id("dyn/extraction_alembic_glow"))
                .resolution(64, 64)
                .baseTexture(id("textures/block/extraction_table_top.png"))
                .targetFps(20.0F)
                .addEffect(TextureAnimationEffect.energyPulse("radial", 1.8F, 3.0F, 0.35F, false, 0xFFC084FC))
                .build();
        registerBlockItemModel(rm, "extraction_table", "models/block/extraction_table.json", false,
                Map.of("top", alchemyGlow));
    }

    private static void registerCompoundFoundry(ResourceManager rm) {
        JsonObject left = readJson(rm, id("models/block/foundry_left_lit.json"));
        JsonObject right = readJson(rm, id("models/block/foundry_right_lit.json"));
        if (left == null && right == null) {
            return;
        }
        List<Pseudo3dPart> parts = new ArrayList<>();
        if (left != null) {
            collectMergedBlockParts(left, "left_", 0.0F, false, Map.of("north", "forge_glow"), parts);
        }
        if (right != null) {
            collectMergedBlockParts(right, "right_", 1.0F, false, Map.of(), parts);
        }
        float maxSpan = computeMaxSpan(parts);

        Identifier modelId = id("foundry");
        Pseudo3dModelDefinition.Builder b = Pseudo3dModelDefinition.builder(modelId)
                .archetype(Pseudo3dModelDefinition.Archetype.TOOL)
                .preferredSpan(maxSpan)
                .gripAnchor(1.0F, 0.5F, 0.5F)
                .enableFirstPersonSway(false)
                .autoFitDisplayPoses(false);

        ComplexTextureSpec forgeGlow = ComplexTextureSpec
                .builder(id("dyn/foundry_forge_glow"))
                .resolution(64, 64)
                .baseTexture(id("textures/block/foundry_left_front_lit.png"))
                .targetFps(18.0F)
                .addEffect(TextureAnimationEffect.energyPulse("v", 2.0F, 2.0F, 0.32F, false, 0xFFFF6D00))
                .build();
        b.putTextureSlot("forge_glow", forgeGlow);

        applyBlockItemPoses(b, 0.44F);
        for (Pseudo3dPart p : parts) {
            b.addPart(p);
        }
        ModernItemHandler.registerModel(b.build());
    }

    private static void registerBlockItemModel(
            ResourceManager rm,
            String name,
            String relativeJsonPath,
            boolean glassTranslucent,
            Map<String, ComplexTextureSpec> animatedSlotSpecs
    ) {
        JsonObject root = readJson(rm, id(relativeJsonPath));
        if (root == null) {
            return;
        }
        Map<String, String> keyToAnimSlot = new LinkedHashMap<>();
        for (String k : animatedSlotSpecs.keySet()) {
            keyToAnimSlot.put(k, "anim_" + k);
        }

        List<Pseudo3dPart> parts = new ArrayList<>();
        collectMergedBlockParts(root, "", 0.0F, glassTranslucent, keyToAnimSlot, parts);
        float maxSpan = computeMaxSpan(parts);

        Identifier modelId = id(name);
        Pseudo3dModelDefinition.Builder b = Pseudo3dModelDefinition.builder(modelId)
                .archetype(Pseudo3dModelDefinition.Archetype.TOOL)
                .preferredSpan(maxSpan)
                .gripAnchor(0.5F, 0.5F, 0.5F)
                .enableFirstPersonSway(false)
                .autoFitDisplayPoses(false);

        for (Map.Entry<String, ComplexTextureSpec> entry : animatedSlotSpecs.entrySet()) {
            b.putTextureSlot("anim_" + entry.getKey(), entry.getValue());
        }

        applyBlockItemPoses(b, 0.625F);
        for (Pseudo3dPart p : parts) {
            b.addPart(p);
        }
        ModernItemHandler.registerModel(b.build());
    }

    private static void applyBlockItemPoses(Pseudo3dModelDefinition.Builder b, float guiScale) {
        b.overrideDisplayPose(ItemDisplayContext.GUI,
                DisplayPose.of(30.0F, 225.0F, 0.0F, 0.0F, 0.0F, 0.0F, guiScale));
        b.overrideDisplayPose(ItemDisplayContext.GROUND,
                DisplayPose.of(0.0F, 0.0F, 0.0F, 0.0F, 0.1875F, 0.0F, guiScale * 0.42F));
        b.overrideDisplayPose(ItemDisplayContext.FIXED,
                DisplayPose.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, guiScale * 0.80F));
        b.overrideDisplayPose(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                DisplayPose.of(75.0F, 45.0F, 0.0F, 0.0F, 0.15625F, 0.0F, guiScale * 0.60F));
        b.overrideDisplayPose(ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                DisplayPose.of(75.0F, 225.0F, 0.0F, 0.0F, 0.15625F, 0.0F, guiScale * 0.60F));
        b.overrideDisplayPose(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                DisplayPose.of(0.0F, 45.0F, 0.0F, 0.0F, 0.0F, 0.0F, guiScale * 0.64F));
        b.overrideDisplayPose(ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                DisplayPose.of(0.0F, 225.0F, 0.0F, 0.0F, 0.0F, 0.0F, guiScale * 0.64F));
        b.overrideDisplayPose(ItemDisplayContext.HEAD, DisplayPose.IDENTITY);
    }

    // =========================================================================
    // 2. Armas Únicas, Arcos con Flechas Animadas y Garras Blindadas en Relieve 3D
    // =========================================================================

    private static void registerUniqueWeapons(ResourceManager rm) {
        // 1. Colmillo de Lobo Primordial (textura 64x64 original + runas gélidas emisivas)
        registerReliefWeapon(
                rm,
                "primordial_wolf_fang",
                "models/item/primordial_wolf_fang_3d.json",
                "textures/item/primordial_wolf_fang.png",
                ItemInteractionPosePresets.Preset.NONE,
                buildHandheldPoses(0.85F, 0.68F, 55.0F, 4.0F, 0.5F),
                argb -> {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, bl = argb & 0xFF;
                    return bl > 210 && g > 185 && (bl - r) > 35;
                },
                0xFF7DD3FC,
                0.28F
        );

        // 2. Espadón Lupino (Dos manos, escala 1.85x fiel a su textura original 64x64)
        registerReliefWeapon(
                rm,
                "lupine_greatsword",
                "models/item/lupine_greatsword_3d.json",
                "textures/item/lupine_greatsword.png",
                ItemInteractionPosePresets.Preset.TWO_HANDED_MELEE,
                buildHandheldPoses(1.85F, 1.38F, 55.0F, 6.0F, 1.5F),
                null,
                0,
                0.0F
        );

        // 3. Hoja Depredadora Infernal (Cerbero - Dos manos + filamentos de magma emisivos de su PNG)
        registerReliefWeapon(
                rm,
                "infernal_predator_blade",
                "models/item/infernal_predator_blade_3d.json",
                "textures/item/infernal_predator_blade.png",
                ItemInteractionPosePresets.Preset.TWO_HANDED_MELEE,
                buildHandheldPoses(1.85F, 1.38F, 55.0F, 6.0F, 1.5F),
                argb -> {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, bl = argb & 0xFF;
                    return r > 210 && g > 110 && bl < 90;
                },
                0xFFFF6D00,
                0.42F
        );
        bindAccentProvider(ModItems.INFERNAL_PREDATOR_BLADE.get(), 0xFFFF5722, 0xFFFACC15, 0.85F);

        // 4. Hacha de Guerrero Maldito (Dos manos + runas carmesí emisivas de su textura 64x64)
        registerReliefWeapon(
                rm,
                "cursed_warrior_axe",
                "models/item/cursed_warrior_axe_3d.json",
                "textures/item/cursed_warrior_axe.png",
                ItemInteractionPosePresets.Preset.TWO_HANDED_MELEE,
                buildHandheldPoses(1.85F, 1.38F, 55.0F, 6.0F, 1.5F),
                argb -> {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, bl = argb & 0xFF;
                    return r > 145 && (r - g) > 55 && (r - bl) > 40;
                },
                0xFFEF4444,
                0.38F
        );
        bindAccentProvider(ModItems.CURSED_WARRIOR_AXE.get(), 0xFFE11D48, 0xFFF97316, 0.45F);

        // 5. Guadaña Cosechadora (Dos manos + filo dentado curvo original 32x32 con brillo amatista)
        registerReliefWeapon(
                rm,
                "harvester_scythe",
                "models/item/harvester_scythe_3d.json",
                "textures/item/harvester_scythe.png",
                ItemInteractionPosePresets.Preset.TWO_HANDED_MELEE,
                buildHandheldPoses(1.55F, 1.15F, 45.0F, 4.5F, 1.0F),
                argb -> {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, bl = argb & 0xFF;
                    return bl > 150 && r > 110 && (bl - g) > 40;
                },
                0xFFD946EF,
                0.35F
        );

        // 6. Báculo Druida (Textura original 64x64 + cristal esmeralda vivo emisivo)
        registerReliefWeapon(
                rm,
                "druid_staff",
                "models/item/druid_staff_3d.json",
                "textures/item/druid_staff.png",
                ItemInteractionPosePresets.Preset.TWO_HANDED_MELEE,
                buildHandheldPoses(1.15F, 0.85F, 55.0F, 4.5F, 0.8F),
                argb -> {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, bl = argb & 0xFF;
                    return g > 140 && (g - r) > 45;
                },
                0xFF4ADE80,
                0.42F
        );

        // 7. Arco de Plata (4 etapas 3D con flechas completas y cuerda tensada)
        Map<ItemDisplayContext, DisplayPose> bowPoses = buildBowPoses();
        for (String stage : List.of("silver_bow", "silver_bow_pulling_0", "silver_bow_pulling_1", "silver_bow_pulling_2")) {
            registerReliefBowStage(rm, stage, "models/item/" + stage + "_3d.json", "textures/item/" + stage + ".png",
                    bowPoses, null, 0, 0.0F);
        }
        bindBowProvider(ModItems.SILVER_BOW.get(), 20.0F, 0xFFE2E8F0, 0xFF94A3B8);

        // 8. Arco de Cazador Ascendido (4 etapas 3D con flecha luminosa y filamentos celestes emisivos)
        IntPredicate ascendedGlow = argb -> {
            int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, bl = argb & 0xFF;
            return bl > 180 && g > 140 && (bl - r) > 50;
        };
        for (String stage : List.of(
                "ascended_hunter_bow",
                "ascended_hunter_bow_pulling_0",
                "ascended_hunter_bow_pulling_1",
                "ascended_hunter_bow_pulling_2")) {
            registerReliefBowStage(rm, stage, "models/item/" + stage + "_3d.json", "textures/item/" + stage + ".png",
                    bowPoses, ascendedGlow, 0xFF38BDF8, 0.36F);
        }
        bindBowProvider(ModItems.ASCENDED_HUNTER_BOW.get(), 20.0F, 0xFF38BDF8, 0xFFFDE047);

        // 9..13. Garras Blindadas (5 Tiers con guantelete sobre nudillos + 3 hojas paralelas orientadas con la mano)
        registerClawsTier(rm, ModItems.SILVER_ARMORED_CLAWS.get(), "silver_armored_claws",
                0xFFE2E8F0, 0xFF94A3B8, 0.0F, null);
        registerClawsTier(rm, ModItems.STEEL_ARMORED_CLAWS.get(), "steel_armored_claws",
                0xFF94A3B8, 0xFFCBD5E1, 0.0F, null);
        registerClawsTier(rm, ModItems.GALENA_ARMORED_CLAWS.get(), "galena_armored_claws",
                0xFF64748B, 0xFFA855F7, 0.25F, null);
        registerClawsTier(rm, ModItems.WOLFITE_ARMORED_CLAWS.get(), "wolfite_armored_claws",
                0xFFDC2626, 0xFFF59E0B, 0.35F,
                argb -> ((argb >>> 16) & 0xFF) > 175 && (((argb >>> 16) & 0xFF) - (argb & 0xFF)) > 75);
        registerClawsTier(rm, ModItems.TRUE_WOLFITE_ARMORED_CLAWS.get(), "true_wolfite_armored_claws",
                0xFF7C3AED, 0xFFC084FC, 0.40F,
                argb -> (argb & 0xFF) > 165 && (((argb) & 0xFF) - ((argb >>> 8) & 0xFF)) > 45);
    }

    private static Map<ItemDisplayContext, DisplayPose> buildHandheldPoses(
            float thirdScale,
            float firstScale,
            float thirdRollDeg,
            float thirdTransYpx,
            float thirdTransZpx
    ) {
        Map<ItemDisplayContext, DisplayPose> m = new EnumMap<>(ItemDisplayContext.class);
        m.put(ItemDisplayContext.GUI, DisplayPose.IDENTITY);
        m.put(ItemDisplayContext.GROUND, DisplayPose.of(0.0F, 0.0F, 0.0F, 0.0F, 2.0F / 16.0F, 0.0F,
                Math.min(0.85F, 0.50F * Math.max(1.0F, thirdScale * 0.72F))));
        m.put(ItemDisplayContext.FIXED, DisplayPose.of(0.0F, 180.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
        m.put(ItemDisplayContext.HEAD, DisplayPose.IDENTITY);

        m.put(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, new DisplayPose(
                new Vector3f(0.0F, -90.0F, thirdRollDeg),
                new Vector3f(0.0F, thirdTransYpx / 16.0F, thirdTransZpx / 16.0F),
                new Vector3f(thirdScale, thirdScale, 0.95F)
        ));
        m.put(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, new DisplayPose(
                new Vector3f(0.0F, 90.0F, -thirdRollDeg),
                new Vector3f(0.0F, thirdTransYpx / 16.0F, thirdTransZpx / 16.0F),
                new Vector3f(thirdScale, thirdScale, 0.95F)
        ));
        m.put(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, new DisplayPose(
                new Vector3f(0.0F, -90.0F, 25.0F),
                new Vector3f(1.13F / 16.0F, 3.2F / 16.0F, 1.13F / 16.0F),
                new Vector3f(firstScale, firstScale, 0.90F)
        ));
        m.put(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, new DisplayPose(
                new Vector3f(0.0F, 90.0F, -25.0F),
                new Vector3f(1.13F / 16.0F, 3.2F / 16.0F, 1.13F / 16.0F),
                new Vector3f(firstScale, firstScale, 0.90F)
        ));
        return m;
    }

    private static Map<ItemDisplayContext, DisplayPose> buildBowPoses() {
        Map<ItemDisplayContext, DisplayPose> m = new EnumMap<>(ItemDisplayContext.class);
        m.put(ItemDisplayContext.GUI, DisplayPose.IDENTITY);
        m.put(ItemDisplayContext.GROUND, DisplayPose.of(0.0F, 0.0F, 0.0F, 0.0F, 2.0F / 16.0F, 0.0F, 0.65F));
        m.put(ItemDisplayContext.FIXED, DisplayPose.of(0.0F, 180.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
        m.put(ItemDisplayContext.HEAD, DisplayPose.IDENTITY);

        m.put(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, new DisplayPose(
                new Vector3f(-80.0F, 260.0F, -40.0F),
                new Vector3f(-1.0F / 16.0F, -2.0F / 16.0F, 2.5F / 16.0F),
                new Vector3f(1.55F, 1.55F, 1.0F)
        ));
        m.put(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, new DisplayPose(
                new Vector3f(-80.0F, -280.0F, 40.0F),
                new Vector3f(-1.0F / 16.0F, -2.0F / 16.0F, 2.5F / 16.0F),
                new Vector3f(1.55F, 1.55F, 1.0F)
        ));
        m.put(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, new DisplayPose(
                new Vector3f(0.0F, -90.0F, 25.0F),
                new Vector3f(1.13F / 16.0F, 3.2F / 16.0F, 1.13F / 16.0F),
                new Vector3f(1.25F, 1.25F, 0.95F)
        ));
        m.put(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, new DisplayPose(
                new Vector3f(0.0F, 90.0F, -25.0F),
                new Vector3f(1.13F / 16.0F, 3.2F / 16.0F, 1.13F / 16.0F),
                new Vector3f(1.25F, 1.25F, 0.95F)
        ));
        return m;
    }

    private static Map<ItemDisplayContext, DisplayPose> buildClawPoses() {
        Map<ItemDisplayContext, DisplayPose> m = new EnumMap<>(ItemDisplayContext.class);
        m.put(ItemDisplayContext.GUI, DisplayPose.IDENTITY);
        m.put(ItemDisplayContext.GROUND, DisplayPose.of(0.0F, 0.0F, 0.0F, 0.0F, 2.0F / 16.0F, 0.0F, 0.55F));
        m.put(ItemDisplayContext.FIXED, DisplayPose.of(0.0F, 180.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
        m.put(ItemDisplayContext.HEAD, DisplayPose.IDENTITY);

        // En 3ra persona: el brazalete envuelve el puño/zarpa y las 3 hojas se proyectan hacia adelante (-Z_hand = +Y_arm)
        m.put(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, new DisplayPose(
                new Vector3f(0.0F, 90.0F, -38.0F),
                new Vector3f(0.0F, -1.5F / 16.0F, -2.2F / 16.0F),
                new Vector3f(0.95F, 0.95F, 0.95F)
        ));
        m.put(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, new DisplayPose(
                new Vector3f(0.0F, -90.0F, 38.0F),
                new Vector3f(0.0F, -1.5F / 16.0F, -2.2F / 16.0F),
                new Vector3f(0.95F, 0.95F, 0.95F)
        ));

        // En 1ra persona: ambas manos proyectan las 3 garras hacia adelante y ligeramente hacia la mira central
        m.put(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, new DisplayPose(
                new Vector3f(0.0F, 96.0F, -20.0F),
                new Vector3f(0.65F / 16.0F, 1.4F / 16.0F, 0.65F / 16.0F),
                new Vector3f(0.88F, 0.88F, 0.88F)
        ));
        m.put(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, new DisplayPose(
                new Vector3f(0.0F, -84.0F, 20.0F),
                new Vector3f(0.65F / 16.0F, 1.4F / 16.0F, 0.65F / 16.0F),
                new Vector3f(0.88F, 0.88F, 0.88F)
        ));
        return m;
    }

    private static void registerReliefWeapon(
            ResourceManager rm,
            String modelName,
            String jsonPath,
            String pngPath,
            ItemInteractionPosePresets.Preset posePreset,
            Map<ItemDisplayContext, DisplayPose> poses,
            @Nullable IntPredicate emissivePixelTest,
            int pulseColorArgb,
            float pulseIntensity
    ) {
        registerReliefItemInternal(rm, modelName, jsonPath, pngPath, posePreset, true, poses,
                emissivePixelTest, pulseColorArgb, pulseIntensity, List.of());
    }

    private static void registerReliefBowStage(
            ResourceManager rm,
            String modelName,
            String jsonPath,
            String pngPath,
            Map<ItemDisplayContext, DisplayPose> poses,
            @Nullable IntPredicate emissivePixelTest,
            int pulseColorArgb,
            float pulseIntensity
    ) {
        registerReliefItemInternal(rm, modelName, jsonPath, pngPath, ItemInteractionPosePresets.Preset.NONE, false, poses,
                emissivePixelTest, pulseColorArgb, pulseIntensity, List.of());
    }

    private static void registerClawsTier(
            ResourceManager rm,
            Item item,
            String modelName,
            int primaryArgb,
            int secondaryArgb,
            float glowIntensity,
            @Nullable IntPredicate emissivePixelTest
    ) {
        Pseudo3dAnimationChannel clawThrust = Pseudo3dAnimationChannel.of(
                Pseudo3dAnimationChannel.Driver.SWING, Pseudo3dAnimationChannel.Target.TRANSLATE_X, 0.08F, 0.0F);
        registerReliefItemInternal(
                rm,
                modelName,
                "models/item/" + modelName + "_3d.json",
                "textures/item/" + modelName + ".png",
                ItemInteractionPosePresets.Preset.NONE,
                true,
                buildClawPoses(),
                emissivePixelTest,
                secondaryArgb,
                glowIntensity,
                List.of(clawThrust)
        );
        bindAccentProvider(item, primaryArgb, secondaryArgb, glowIntensity);
    }

    private static void registerReliefItemInternal(
            ResourceManager rm,
            String modelName,
            String jsonPath,
            String pngPath,
            ItemInteractionPosePresets.Preset posePreset,
            boolean enableSway,
            Map<ItemDisplayContext, DisplayPose> poses,
            @Nullable IntPredicate emissivePixelTest,
            int pulseColorArgb,
            float pulseIntensity,
            List<Pseudo3dAnimationChannel> clawAnims
    ) {
        JsonObject root = readJson(rm, id(jsonPath));
        if (root == null) {
            return;
        }
        String directTexLoc = "wereworld:" + pngPath;
        List<Pseudo3dPart> parts = new ArrayList<>();

        Pseudo3dPart.Builder mainBuilder = Pseudo3dPart.builder("body_relief")
                .material(Pseudo3dMaterialMode.CUTOUT)
                .textureSlot(directTexLoc);
        Pseudo3dPart.Builder clawTalonBuilder = !clawAnims.isEmpty()
                ? Pseudo3dPart.builder("claw_talons").material(Pseudo3dMaterialMode.CUTOUT).textureSlot(directTexLoc)
                : null;
        if (clawTalonBuilder != null) {
            for (Pseudo3dAnimationChannel ch : clawAnims) {
                clawTalonBuilder.addAnimation(ch);
            }
        }

        boolean hasMainShapes = false;
        boolean hasClawShapes = false;
        if (root.has("elements") && root.get("elements").isJsonArray()) {
            for (JsonElement elem : root.getAsJsonArray("elements")) {
                if (!elem.isJsonObject()) continue;
                JsonObject cube = elem.getAsJsonObject();
                if (!cube.has("from") || !cube.has("to") || !cube.has("faces")) continue;
                String cubeName = cube.has("name") ? cube.get("name").getAsString() : "";
                boolean isAnimatedTalon = clawTalonBuilder != null && cubeName.startsWith("claw_");

                Vector3f from = readBlockVec(cube.getAsJsonArray("from"), 0.0F);
                Vector3f to = readBlockVec(cube.getAsJsonArray("to"), 0.0F);
                JsonObject faces = cube.getAsJsonObject("faces");
                for (Map.Entry<String, JsonElement> fe : faces.entrySet()) {
                    if (!fe.getValue().isJsonObject()) continue;
                    JsonObject fObj = fe.getValue().getAsJsonObject();
                    if (fObj.has("texture") && fObj.get("texture").isJsonNull()) continue;
                    float[] uv = readFaceUv(fObj);
                    Pseudo3dShape q = buildFaceQuad(fe.getKey(), from, to, uv[0], uv[1], uv[2], uv[3]);
                    if (q != null) {
                        if (isAnimatedTalon) {
                            clawTalonBuilder.addShape(q);
                            hasClawShapes = true;
                        } else {
                            mainBuilder.addShape(q);
                            hasMainShapes = true;
                        }
                    }
                }
            }
        }
        if (hasMainShapes) {
            parts.add(mainBuilder.build());
        }
        if (hasClawShapes) {
            parts.add(clawTalonBuilder.build());
        }

        // Capa emisiva opcional extraída píxel a píxel de la propia textura PNG del arma
        ComplexTextureSpec glowSpec = null;
        if (emissivePixelTest != null && pulseIntensity > 0.01F) {
            Pseudo3dPart glowPart = buildEmissiveOverlayFromPng(rm, id(pngPath), "glow_slot", emissivePixelTest);
            if (glowPart != null) {
                parts.add(glowPart);
                glowSpec = ComplexTextureSpec
                        .builder(id("dyn/" + modelName + "_glow"))
                        .resolution(64, 64)
                        .baseTexture(id(pngPath))
                        .targetFps(20.0F)
                        .addEffect(TextureAnimationEffect.energyPulse("diagonal", 2.2F, 3.5F, pulseIntensity, false, pulseColorArgb))
                        .build();
            }
        }

        float maxSpan = computeMaxSpan(parts);
        Identifier modelId = id(modelName);
        Pseudo3dModelDefinition.Builder b = Pseudo3dModelDefinition.builder(modelId)
                .archetype(Pseudo3dModelDefinition.Archetype.TOOL)
                .playerPosePreset(posePreset)
                .preferredSpan(maxSpan)
                .gripAnchor(0.5F, 0.5F, 0.5F)
                .enableFirstPersonSway(enableSway)
                .autoFitDisplayPoses(false);

        if (glowSpec != null) {
            b.putTextureSlot("glow_slot", glowSpec);
        }
        for (Map.Entry<ItemDisplayContext, DisplayPose> pe : poses.entrySet()) {
            b.overrideDisplayPose(pe.getKey(), pe.getValue());
        }
        for (Pseudo3dPart p : parts) {
            b.addPart(p);
        }
        ModernItemHandler.registerModel(b.build());
    }

    private static @Nullable Pseudo3dPart buildEmissiveOverlayFromPng(
            ResourceManager rm,
            Identifier pngLocation,
            String glowSlot,
            IntPredicate emissiveTest
    ) {
        Optional<Resource> res = rm.getResource(pngLocation);
        if (res.isEmpty()) {
            return null;
        }
        try (InputStream in = res.get().open();
             NativeImage img = NativeImage.read(in)) {
            int w = img.getWidth();
            int h = img.getHeight();
            boolean[][] glowMask = new boolean[h][w];
            boolean any = false;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = img.getPixel(x, y);
                    if (((argb >>> 24) & 0xFF) >= 48 && emissiveTest.test(argb)) {
                        glowMask[y][x] = true;
                        any = true;
                    }
                }
            }
            if (!any) {
                return null;
            }
            Pseudo3dPart.Builder pb = Pseudo3dPart.builder("emissive_overlay")
                    .material(Pseudo3dMaterialMode.EMISSIVE)
                    .textureSlot(glowSlot)
                    .includeInAutoFit(false);

            boolean[][] used = new boolean[h][w];
            float zFront = 9.32F * BLOCK_UNIT;
            float zBack = 6.68F * BLOCK_UNIT;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    if (!glowMask[y][x] || used[y][x]) continue;
                    int x2 = x;
                    while (x2 + 1 < w && glowMask[y][x2 + 1] && !used[y][x2 + 1]) {
                        x2++;
                    }
                    int y2 = y;
                    outer:
                    while (y2 + 1 < h) {
                        for (int xx = x; xx <= x2; xx++) {
                            if (!glowMask[y2 + 1][xx] || used[y2 + 1][xx]) break outer;
                        }
                        y2++;
                    }
                    for (int yy = y; yy <= y2; yy++) {
                        for (int xx = x; xx <= x2; xx++) {
                            used[yy][xx] = true;
                        }
                    }
                    float fx0 = x / (float) w;
                    float fx1 = (x2 + 1) / (float) w;
                    float fy1 = 1.0F - (y / (float) h);
                    float fy0 = 1.0F - ((y2 + 1) / (float) h);
                    float u0 = fx0, u1 = fx1;
                    float v0 = y / (float) h, v1 = (y2 + 1) / (float) h;

                    pb.addShape(Pseudo3dShape.quadPanel(
                            new Vector3f(fx0, fy0, zFront), new Vector3f(fx1, fy0, zFront),
                            new Vector3f(fx1, fy1, zFront), new Vector3f(fx0, fy1, zFront),
                            u0, v0, u1, v1, false));
                    pb.addShape(Pseudo3dShape.quadPanel(
                            new Vector3f(fx1, fy0, zBack), new Vector3f(fx0, fy0, zBack),
                            new Vector3f(fx0, fy1, zBack), new Vector3f(fx1, fy1, zBack),
                            u1, v0, u0, v1, false));
                }
            }
            return pb.build();
        } catch (Exception ex) {
            return null;
        }
    }

    // =========================================================================
    // Conversor Optimizado BlockBench Java Block/Item -> Pseudo3dPart
    // =========================================================================

    private static void collectMergedBlockParts(
            JsonObject root,
            String idPrefix,
            float offsetXBlocks,
            boolean glassTranslucent,
            Map<String, String> keyToAnimSlot,
            List<Pseudo3dPart> outParts
    ) {
        Map<String, String> textureMap = parseTextureMap(root);
        if (!root.has("elements") || !root.get("elements").isJsonArray()) {
            return;
        }
        Map<String, List<Pseudo3dShape>> staticByTex = new LinkedHashMap<>();
        int idx = 0;
        for (JsonElement elem : root.getAsJsonArray("elements")) {
            if (!elem.isJsonObject()) continue;
            JsonObject cube = elem.getAsJsonObject();
            boolean hasRot = hasNonZeroRotation(cube);
            Map<String, List<Pseudo3dShape>> cubeFaces = collectFacesByTexture(cube, textureMap, keyToAnimSlot, offsetXBlocks);

            if (hasRot) {
                String baseName = cube.has("name") ? cube.get("name").getAsString() : ("cube_" + idx);
                int sub = 0;
                for (Map.Entry<String, List<Pseudo3dShape>> e : cubeFaces.entrySet()) {
                    String texSlot = e.getKey();
                    Pseudo3dMaterialMode mode = (glassTranslucent && texSlot.contains("large_glass_jar_glass"))
                            ? Pseudo3dMaterialMode.TRANSLUCENT
                            : Pseudo3dMaterialMode.CUTOUT;
                    Pseudo3dPart.Builder pb = Pseudo3dPart.builder(idPrefix + baseName + "_" + idx + "_" + sub++)
                            .material(mode)
                            .textureSlot(texSlot);
                    applyRotation(cube, offsetXBlocks, pb);
                    for (Pseudo3dShape s : e.getValue()) {
                        pb.addShape(s);
                    }
                    outParts.add(pb.build());
                }
            } else {
                for (Map.Entry<String, List<Pseudo3dShape>> e : cubeFaces.entrySet()) {
                    staticByTex.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).addAll(e.getValue());
                }
            }
            idx++;
        }

        int groupIdx = 0;
        for (Map.Entry<String, List<Pseudo3dShape>> e : staticByTex.entrySet()) {
            String texSlot = e.getKey();
            Pseudo3dMaterialMode mode = (glassTranslucent && texSlot.contains("large_glass_jar_glass"))
                    ? Pseudo3dMaterialMode.TRANSLUCENT
                    : Pseudo3dMaterialMode.CUTOUT;
            Pseudo3dPart.Builder pb = Pseudo3dPart.builder(idPrefix + "merged_" + groupIdx++)
                    .material(mode)
                    .textureSlot(texSlot);
            for (Pseudo3dShape s : e.getValue()) {
                pb.addShape(s);
            }
            outParts.add(pb.build());
        }
    }

    private static float computeMaxSpan(List<Pseudo3dPart> parts) {
        Vector3f min = new Vector3f(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY);
        Vector3f max = new Vector3f(Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY);
        for (Pseudo3dPart p : parts) {
            if (!p.includeInAutoFit()) continue;
            for (Pseudo3dShape s : p.shapes()) {
                s.visitVertices(v -> {
                    min.min(v);
                    max.max(v);
                });
            }
        }
        if (!Float.isFinite(min.x())) {
            return 1.0F;
        }
        float sx = Math.max(1.0E-4F, max.x() - min.x());
        float sy = Math.max(1.0E-4F, max.y() - min.y());
        float sz = Math.max(1.0E-4F, max.z() - min.z());
        return Math.clamp(Math.max(sx, Math.max(sy, sz)), 0.25F, 2.25F);
    }

    private static boolean hasNonZeroRotation(JsonObject cube) {
        if (!cube.has("rotation") || !cube.get("rotation").isJsonObject()) {
            return false;
        }
        JsonObject rot = cube.getAsJsonObject("rotation");
        if (rot.has("angle")) {
            return Math.abs(rot.get("angle").getAsFloat()) > 0.001F;
        }
        float rx = rot.has("x") ? Math.abs(rot.get("x").getAsFloat()) : 0.0F;
        float ry = rot.has("y") ? Math.abs(rot.get("y").getAsFloat()) : 0.0F;
        float rz = rot.has("z") ? Math.abs(rot.get("z").getAsFloat()) : 0.0F;
        return (rx + ry + rz) > 0.001F;
    }

    private static Map<String, List<Pseudo3dShape>> collectFacesByTexture(
            JsonObject cube,
            Map<String, String> textureMap,
            Map<String, String> keyToAnimSlot,
            float offsetXBlocks
    ) {
        Map<String, List<Pseudo3dShape>> grouped = new LinkedHashMap<>();
        if (!cube.has("from") || !cube.has("to") || !cube.has("faces")) {
            return grouped;
        }
        Vector3f from = readBlockVec(cube.getAsJsonArray("from"), offsetXBlocks);
        Vector3f to = readBlockVec(cube.getAsJsonArray("to"), offsetXBlocks);
        JsonObject faces = cube.getAsJsonObject("faces");

        for (Map.Entry<String, JsonElement> entry : faces.entrySet()) {
            if (!entry.getValue().isJsonObject()) continue;
            JsonObject faceObj = entry.getValue().getAsJsonObject();
            if (faceObj.has("texture") && faceObj.get("texture").isJsonNull()) continue;
            String rawKey = faceObj.has("texture") ? faceObj.get("texture").getAsString() : "";
            String cleanKey = rawKey.startsWith("#") ? rawKey.substring(1) : rawKey;

            String resolvedSlot;
            if (keyToAnimSlot.containsKey(cleanKey)) {
                resolvedSlot = keyToAnimSlot.get(cleanKey);
            } else {
                String texPath = textureMap.getOrDefault(cleanKey, "wereworld:block/foundry_bottom");
                resolvedSlot = toFullTextureLocation(texPath);
            }

            float[] uv = readFaceUv(faceObj);
            Pseudo3dShape quad = buildFaceQuad(entry.getKey(), from, to, uv[0], uv[1], uv[2], uv[3]);
            if (quad != null) {
                grouped.computeIfAbsent(resolvedSlot, k -> new ArrayList<>()).add(quad);
            }
        }
        return grouped;
    }

    private static @Nullable Pseudo3dShape buildFaceQuad(
            String dir, Vector3f from, Vector3f to, float u0, float v0, float u1, float v1
    ) {
        float x0 = from.x(), y0 = from.y(), z0 = from.z();
        float x1 = to.x(), y1 = to.y(), z1 = to.z();
        return switch (dir) {
            case "north" -> Pseudo3dShape.quadPanel(
                    new Vector3f(x1, y0, z0), new Vector3f(x0, y0, z0),
                    new Vector3f(x0, y1, z0), new Vector3f(x1, y1, z0), u0, v0, u1, v1, false);
            case "south" -> Pseudo3dShape.quadPanel(
                    new Vector3f(x0, y0, z1), new Vector3f(x1, y0, z1),
                    new Vector3f(x1, y1, z1), new Vector3f(x0, y1, z1), u0, v0, u1, v1, false);
            case "east" -> Pseudo3dShape.quadPanel(
                    new Vector3f(x1, y0, z1), new Vector3f(x1, y0, z0),
                    new Vector3f(x1, y1, z0), new Vector3f(x1, y1, z1), u0, v0, u1, v1, false);
            case "west" -> Pseudo3dShape.quadPanel(
                    new Vector3f(x0, y0, z0), new Vector3f(x0, y0, z1),
                    new Vector3f(x0, y1, z1), new Vector3f(x0, y1, z0), u0, v0, u1, v1, false);
            case "up" -> Pseudo3dShape.quadPanel(
                    new Vector3f(x0, y1, z1), new Vector3f(x1, y1, z1),
                    new Vector3f(x1, y1, z0), new Vector3f(x0, y1, z0), u0, v0, u1, v1, false);
            case "down" -> Pseudo3dShape.quadPanel(
                    new Vector3f(x0, y0, z0), new Vector3f(x1, y0, z0),
                    new Vector3f(x1, y0, z1), new Vector3f(x0, y0, z1), u0, v0, u1, v1, false);
            default -> null;
        };
    }

    private static void applyRotation(JsonObject cube, float offsetXBlocks, Pseudo3dPart.Builder pb) {
        if (!cube.has("rotation") || !cube.get("rotation").isJsonObject()) {
            return;
        }
        JsonObject rot = cube.getAsJsonObject("rotation");
        if (rot.has("origin") && rot.get("origin").isJsonArray()) {
            Vector3f piv = readBlockVec(rot.getAsJsonArray("origin"), offsetXBlocks);
            pb.pivot(piv.x(), piv.y(), piv.z());
        }
        if (rot.has("x") || rot.has("y") || rot.has("z")) {
            float rx = rot.has("x") ? rot.get("x").getAsFloat() : 0.0F;
            float ry = rot.has("y") ? rot.get("y").getAsFloat() : 0.0F;
            float rz = rot.has("z") ? rot.get("z").getAsFloat() : 0.0F;
            pb.rotation(rx, ry, rz);
        } else if (rot.has("angle") && rot.has("axis")) {
            float angle = rot.get("angle").getAsFloat();
            String axis = rot.get("axis").getAsString();
            switch (axis) {
                case "x" -> pb.rotation(angle, 0.0F, 0.0F);
                case "y" -> pb.rotation(0.0F, angle, 0.0F);
                case "z" -> pb.rotation(0.0F, 0.0F, angle);
                default -> {}
            }
        }
    }

    private static Map<String, String> parseTextureMap(JsonObject root) {
        Map<String, String> map = new LinkedHashMap<>();
        if (root.has("textures") && root.get("textures").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("textures").entrySet()) {
                if (e.getValue().isJsonPrimitive()) {
                    map.put(e.getKey(), e.getValue().getAsString());
                }
            }
        }
        return map;
    }

    private static String toFullTextureLocation(String rawTex) {
        if (rawTex.contains(".png")) {
            return rawTex.contains(":") ? rawTex : ("wereworld:" + rawTex);
        }
        if (rawTex.contains(":")) {
            String[] split = rawTex.split(":", 2);
            return split[0] + ":textures/" + split[1] + ".png";
        }
        return "wereworld:textures/" + rawTex + ".png";
    }

    private static float[] readFaceUv(JsonObject faceObj) {
        if (!faceObj.has("uv") || !faceObj.get("uv").isJsonArray()) {
            return new float[]{0.0F, 0.0F, 1.0F, 1.0F};
        }
        JsonArray arr = faceObj.getAsJsonArray("uv");
        if (arr.size() < 4) {
            return new float[]{0.0F, 0.0F, 1.0F, 1.0F};
        }
        float u0 = Math.clamp(arr.get(0).getAsFloat() / 16.0F, 0.0F, 1.0F);
        float v0 = Math.clamp(arr.get(1).getAsFloat() / 16.0F, 0.0F, 1.0F);
        float u1 = Math.clamp(arr.get(2).getAsFloat() / 16.0F, 0.0F, 1.0F);
        float v1 = Math.clamp(arr.get(3).getAsFloat() / 16.0F, 0.0F, 1.0F);
        if (Math.abs(u1 - u0) < 1.0E-5F) {
            u1 = Math.min(1.0F, u0 + 0.002F);
        }
        if (Math.abs(v1 - v0) < 1.0E-5F) {
            v1 = Math.min(1.0F, v0 + 0.002F);
        }
        return new float[]{u0, v0, u1, v1};
    }

    private static Vector3f readBlockVec(JsonArray arr, float offsetXBlocks) {
        if (arr.size() < 3) {
            return new Vector3f(offsetXBlocks, 0.0F, 0.0F);
        }
        return new Vector3f(
                arr.get(0).getAsFloat() * BLOCK_UNIT + offsetXBlocks,
                arr.get(1).getAsFloat() * BLOCK_UNIT,
                arr.get(2).getAsFloat() * BLOCK_UNIT
        );
    }

    private static @Nullable JsonObject readJson(ResourceManager rm, Identifier location) {
        Optional<Resource> res = rm.getResource(location);
        if (res.isEmpty()) {
            WereWorld.LOGGER.warn("No se encontró el recurso JSON de modelo moderno: {}", location);
            return null;
        }
        try (Reader reader = new InputStreamReader(res.get().open(), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, JsonObject.class);
        } catch (Exception ex) {
            WereWorld.LOGGER.error("Error leyendo modelo moderno {}: {}", location, ex.getMessage());
            return null;
        }
    }

    // =========================================================================
    // Proveedores Dinámicos de Animación (Arcos y Armas con Calor/Acento)
    // =========================================================================

    private static void bindBowProvider(Item bowItem, float fullDrawTicks, int primaryArgb, int secondaryArgb) {
        ModernItemHandler.registerItemAnimationProvider(bowItem, (stack, ctx, level, owner, t) -> {
            float swing = 0.0F;
            float aim = 0.0F;
            float charge = 0.0F;
            float heading = 0.0F;
            if (owner != null && owner.asLivingEntity() instanceof LivingEntity living) {
                swing = living.getSwingAnimation(1.0F);
                heading = (living.getYRot() % 360.0F + 360.0F) % 360.0F;
                if (living.isUsingItem() && living.getUseItem() == stack) {
                    aim = 1.0F;
                    int elapsed = stack.getUseDuration(living) - living.getUseItemRemainingTicks();
                    charge = Math.clamp(elapsed / fullDrawTicks, 0.0F, 1.0F);
                }
            }
            int maxDmg = Math.max(1, stack.getMaxDamage());
            int rem = Math.max(0, maxDmg - stack.getDamageValue());
            return new ModernItemRenderContext(
                    stack, ctx, level, owner, t,
                    0.0F, 0.0F, charge, rem, maxDmg,
                    charge, aim, swing, primaryArgb, secondaryArgb, "", heading
            );
        });
    }

    private static void bindAccentProvider(Item item, int primaryArgb, int secondaryArgb, float baseHeat) {
        ModernItemHandler.registerItemAnimationProvider(item, (stack, ctx, level, owner, t) -> {
            float swing = 0.0F;
            float aim = 0.0F;
            float heading = 0.0F;
            if (owner != null && owner.asLivingEntity() instanceof LivingEntity living) {
                swing = living.getSwingAnimation(1.0F);
                heading = (living.getYRot() % 360.0F + 360.0F) % 360.0F;
                if (living.isUsingItem() && living.getUseItem() == stack) {
                    aim = 1.0F;
                }
            }
            int maxDmg = Math.max(1, stack.getMaxDamage());
            int rem = Math.max(0, maxDmg - stack.getDamageValue());
            return new ModernItemRenderContext(
                    stack, ctx, level, owner, t,
                    0.0F, 0.0F, baseHeat, rem, maxDmg,
                    1.0F, aim, swing, primaryArgb, secondaryArgb, "", heading
            );
        });
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(WereWorld.MODID, path);
    }
}
