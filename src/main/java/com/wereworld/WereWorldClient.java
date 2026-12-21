package com.wereworld;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wereworld.client.ModModelLayers;
import com.wereworld.client.gui.ExtractionTableScreen;
import com.wereworld.client.gui.FoodProcessingScreen;
import com.wereworld.client.gui.FoundryScreen;
import com.wereworld.client.gui.LycanthropeScreen;
import com.wereworld.client.model.WerewolfModel;
import com.wereworld.client.renderer.AlphaWerewolfRenderer;
import com.wereworld.client.renderer.WerewolfRenderState;
import com.wereworld.client.renderer.WerewolfRenderer;
import com.wereworld.item.weapons.ArmoredClawsItem;
import com.wereworld.lycanthropy.LycanthropyManager;
import com.wereworld.registry.ModEntities;
import com.wereworld.registry.ModItems;
import com.wereworld.registry.ModMenus;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = WereWorld.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = WereWorld.MODID, value = Dist.CLIENT)
public class WereWorldClient {
    public static final Identifier WEREWOLF_PLAYER_SKIN = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf_player_skin.png");
    public static final Identifier ALPHA_WEREWOLF_PLAYER_SKIN = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/alpha_werewolf_player_skin.png");
    public static final Identifier WEREWOLF_ENTITY_TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf.png");
    public static final Identifier ALPHA_WEREWOLF_ENTITY_TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/alpha_werewolf.png");
    public static final Identifier ALPHA_PLAYER_WEREWOLF_TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/alpha_player_werewolf.png");
    public static final Identifier NYXAR_BOSS_TEXTURE = Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/nyxar_boss.png");

    private static WerewolfModel playerWerewolfModel;
    private static WerewolfModel playerAlphaWerewolfModel;
    private static final ItemStackRenderState FIRST_PERSON_DUAL_CLAW_STATE = new ItemStackRenderState();

    public static final KeyMapping.Category CATEGORY_WEREWORLD = new KeyMapping.Category(Identifier.fromNamespaceAndPath(WereWorld.MODID, "keys"));

    public static final KeyMapping KEY_LYCANTHROPE_MENU = new KeyMapping(
            "key.wereworld.menu",
            InputConstants.KEY_H,
            CATEGORY_WEREWORLD
    );

    public static final KeyMapping KEY_TOGGLE_FORM = new KeyMapping(
            "key.wereworld.form",
            InputConstants.KEY_V,
            CATEGORY_WEREWORLD
    );

    public static final KeyMapping KEY_BRUTAL_SPRINT = new KeyMapping(
            "key.wereworld.brutal_sprint",
            InputConstants.KEY_B,
            CATEGORY_WEREWORLD
    );

    public static final KeyMapping KEY_FANG_STORM = new KeyMapping(
            "key.wereworld.fang_storm",
            InputConstants.KEY_X,
            CATEGORY_WEREWORLD
    );

    public static final KeyMapping KEY_CORRUPT_ESSENCE = new KeyMapping(
            "key.wereworld.corrupt_essence",
            InputConstants.KEY_G,
            CATEGORY_WEREWORLD
    );

    public WereWorldClient(ModContainer container, IEventBus modEventBus) {
        com.wereworld.client.gui.WereWorldHudOverlays.init();
        com.wereworld.client.model.WereWorldModernModels.init(modEventBus);
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> new com.wereworld.client.gui.HudLayoutScreen(parent, new ConfigurationScreen(modContainer, parent)));
        modEventBus.addListener(this::registerScreens);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(this::registerLayerDefinitions);
        modEventBus.addListener(this::registerKeyMappings);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        WereWorld.LOGGER.info("HELLO FROM WEREWORLD CLIENT SETUP");
        WereWorld.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    private static WerewolfModel getOrBakePlayerWerewolfModel() {
        if (playerWerewolfModel == null) {
            playerWerewolfModel = new WerewolfModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.WEREWOLF));
        }
        return playerWerewolfModel;
    }

    private static WerewolfModel getOrBakePlayerAlphaWerewolfModel() {
        if (playerAlphaWerewolfModel == null) {
            playerAlphaWerewolfModel = new WerewolfModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelLayers.PLAYER_ALPHA_WEREWOLF));
        }
        return playerAlphaWerewolfModel;
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.FOUNDRY_MENU.get(), FoundryScreen::new);
        event.register(ModMenus.EXTRACTION_TABLE_MENU.get(), ExtractionTableScreen::new);
        event.register(ModMenus.LYCANTHROPE_MENU.get(), LycanthropeScreen::new);
        event.register(ModMenus.FOOD_PROCESSING_MENU.get(), FoodProcessingScreen::new);
        event.register(ModMenus.FERMENTATION_BARREL_MENU.get(), com.wereworld.client.gui.FermentationBarrelScreen::new);
        event.register(ModMenus.BREAD_OVEN_MENU.get(), com.wereworld.client.gui.BreadOvenScreen::new);
        event.register(ModMenus.COOKING_POT_MENU.get(), com.wereworld.client.gui.CookingPotScreen::new);
        event.register(ModMenus.LARGE_GLASS_JAR_MENU.get(), com.wereworld.client.gui.LargeGlassJarScreen::new);
        event.register(ModMenus.BEVERAGE_BARREL_MENU.get(), com.wereworld.client.gui.BeverageBarrelScreen::new);
        event.register(ModMenus.RPG_GEAR_MENU.get(), com.wereworld.client.gui.RpgGearScreen::new);
        event.register(ModMenus.RPG_SKILL_TREE_MENU.get(), com.wereworld.client.gui.RpgSkillTreeScreen::new);
        event.register(ModMenus.HUNTING_BAG_MENU.get(), com.wereworld.client.gui.HuntingBagScreen::new);
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(KEY_LYCANTHROPE_MENU);
        event.register(KEY_TOGGLE_FORM);
        event.register(KEY_BRUTAL_SPRINT);
        event.register(KEY_FANG_STORM);
        event.register(KEY_CORRUPT_ESSENCE);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (KEY_LYCANTHROPE_MENU.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.getConnection() != null) {
                mc.getConnection().sendCommand("wereworld menu");
            }
        }

        while (KEY_TOGGLE_FORM.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.getConnection() != null) {
                mc.getConnection().sendCommand("wereworld form");
            }
        }

        while (KEY_BRUTAL_SPRINT.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.getConnection() != null) {
                mc.getConnection().send(new net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket(
                        new com.wereworld.network.ToggleBrutalSprintPayload()));
            }
        }

        while (KEY_FANG_STORM.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.getConnection() != null) {
                mc.getConnection().send(new net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket(
                        new com.wereworld.network.ActivateFangStormPayload()));
            }
        }

        while (KEY_CORRUPT_ESSENCE.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.getConnection() != null) {
                mc.getConnection().send(new net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket(
                        new com.wereworld.network.ToggleCorruptEssencePayload()));
            }
        }
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre<?> event) {
        AvatarRenderState state = event.getRenderState();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && state != null) {
            var entity = mc.level.getEntity(state.id);
            if (entity instanceof Player player) {
                // Empuñadura dual visual para Garras Blindadas: si una mano lleva garras y la otra está vacía, equipa visualmente el par en ambas manos
                ItemStack rightHeld = player.getItemHeldByArm(HumanoidArm.RIGHT);
                ItemStack leftHeld = player.getItemHeldByArm(HumanoidArm.LEFT);
                if (rightHeld.getItem() instanceof ArmoredClawsItem && leftHeld.isEmpty() && state.leftHandItemState.isEmpty()) {
                    mc.getItemModelResolver().updateForLiving(
                            state.leftHandItemState, rightHeld, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, player);
                    state.leftHandItemStack = rightHeld;
                    state.leftArmPose = HumanoidModel.ArmPose.ITEM;
                } else if (leftHeld.getItem() instanceof ArmoredClawsItem && rightHeld.isEmpty() && state.rightHandItemState.isEmpty()) {
                    mc.getItemModelResolver().updateForLiving(
                            state.rightHandItemState, leftHeld, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, player);
                    state.rightHandItemStack = leftHeld;
                    state.rightArmPose = HumanoidModel.ArmPose.ITEM;
                }

                boolean transformed = false;
                boolean isAlpha = false;
                if (player == mc.player) {
                    transformed = com.wereworld.client.ClientLycanthropyData.isTransformed;
                    isAlpha = com.wereworld.client.ClientLycanthropyData.isAlpha;
                }
                var scaleAttr = player.getAttribute(Attributes.SCALE);
                if (scaleAttr != null && scaleAttr.hasModifier(LycanthropyManager.SCALE_MODIFIER_ID)) {
                    transformed = true;
                    var mod = scaleAttr.getModifier(LycanthropyManager.SCALE_MODIFIER_ID);
                    if (mod != null && mod.amount() > 1.5) {
                        isAlpha = true;
                    }
                }
                if (transformed) {
                    if (state.skin != null) {
                        Identifier skinLoc = isAlpha ? ALPHA_WEREWOLF_PLAYER_SKIN : WEREWOLF_PLAYER_SKIN;
                        state.skin = PlayerSkin.insecure(
                                new ClientAsset.ResourceTexture(skinLoc, skinLoc),
                                null,
                                null,
                                state.skin.model()
                        );
                    }

                    // Renderizar el modelo 3D multi-articulado completo del Licántropo (128x128) o Alfa Único con gabardina
                    event.setCanceled(true);
                    WerewolfModel model = isAlpha ? getOrBakePlayerAlphaWerewolfModel() : getOrBakePlayerWerewolfModel();
                    WerewolfRenderState wwState = new WerewolfRenderState();

                    float partialTick = event.getPartialTick();
                    wwState.ageInTicks = state.ageInTicks;
                    wwState.walkAnimationPos = state.walkAnimationPos;
                    wwState.walkAnimationSpeed = state.walkAnimationSpeed;
                    wwState.yRot = state.yRot;
                    wwState.xRot = state.xRot;
                    wwState.bodyRot = state.bodyRot;
                    wwState.lightCoords = state.lightCoords;
                    wwState.outlineColor = state.outlineColor;
                    wwState.hasRedOverlay = state.hasRedOverlay;
                    wwState.isCrouching = state.isCrouching;
                    wwState.isEating = player.isUsingItem() && player.getUseItemRemainingTicks() > 0;
                    wwState.eatTicks = wwState.isEating ? (player.getTicksUsingItem() + partialTick) : 0.0F;
                    wwState.attackTime = player.getSwingAnimation(partialTick);
                    wwState.hurtProgress = player.hurtTime > 0 ? Math.max(0.0F, (player.hurtTime - partialTick) / 10.0F) : 0.0F;
                    wwState.isFeralSprint = !wwState.isEating && (player.isSprinting() || state.walkAnimationSpeed > 0.62F
                            || (player == mc.player && com.wereworld.client.ClientCorruptionData.stage >= 5));
                    wwState.isBrutalSprint = (player == mc.player) && com.wereworld.client.ClientLycanthropyData.isBrutalSprint;
                    wwState.isAggressive = wwState.isFeralSprint || wwState.isBrutalSprint || wwState.attackTime > 0.0F;
                    wwState.isSwimming = player.isSwimming() || (player.isInWater() && !player.onGround());
                    wwState.isSleeping = player.isSleeping();
                    wwState.isDancing = com.wereworld.network.SyncDancePayload.isEntityDancingClient(
                            player.getId(), player.level().getGameTime());

                    boolean isArcaneBeast = (player == mc.player) && com.wereworld.client.ClientCorruptionData.arcaneBeast;
                    Identifier tex = isArcaneBeast ? NYXAR_BOSS_TEXTURE
                            : (isAlpha ? ALPHA_PLAYER_WEREWOLF_TEXTURE : WEREWOLF_ENTITY_TEXTURE);
                    var renderType = model.renderType(tex);
                    int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);

                    PoseStack poseStack = event.getPoseStack();
                    SubmitNodeCollector collector = event.getSubmitNodeCollector();

                    poseStack.pushPose();
                    float renderScale = isArcaneBeast ? 1.75F : (isAlpha ? 1.5F : 1.0F);
                    poseStack.scale(renderScale, renderScale, renderScale);
                    poseStack.rotateDegrees(Axis.YP, 180.0F - state.bodyRot);
                    if (state.deathTime > 0.0F) {
                        float deathFall = (state.deathTime - 1.0F) / 20.0F * 1.6F;
                        deathFall = net.minecraft.util.Mth.sqrt(deathFall);
                        if (deathFall > 1.0F) {
                            deathFall = 1.0F;
                        }
                        poseStack.rotateDegrees(Axis.ZP, deathFall * 90.0F);
                    }
                    poseStack.scale(-1.0F, -1.0F, 1.0F);
                    poseStack.translate(0.0F, -1.501F, 0.0F);

                    model.setupAnim(wwState);
                    collector.submitModel(model, wwState, poseStack, renderType, state.lightCoords, overlayCoords, -1, null, state.outlineColor);

                    // Renderizar Armaduras de Bestia (y Blindaje Ligero) visualmente en 3D sobre el modelo del Licántropo
                    Identifier beastArmorTex = resolveBeastArmorOverlay(player);
                    if (beastArmorTex != null) {
                        poseStack.pushPose();
                        poseStack.scale(1.045F, 1.035F, 1.045F);
                        collector.submitModel(model, wwState, poseStack, model.renderType(beastArmorTex), state.lightCoords, overlayCoords, -1, null, state.outlineColor);
                        poseStack.popPose();
                    }

                    // Renderizar objetos equipados en las manos con garras del licántropo (y Mazo 3D extendido en combo de caída)
                    boolean maceSlam = (player == mc.player) && com.wereworld.client.ClientProgressionData.maceSlamActive;
                    if (maceSlam && !state.rightHandItemState.isEmpty()) {
                        poseStack.pushPose();
                        poseStack.translate(0.0F, 0.25F, -0.35F);
                        poseStack.rotateDegrees(Axis.XP, 75.0F);
                        poseStack.scale(2.2F, 2.2F, 2.2F);
                        submitHeldItem(model, state.rightHandItemState, HumanoidArm.RIGHT, false, poseStack, collector, state.lightCoords, state.outlineColor);
                        poseStack.popPose();
                    } else {
                        submitHeldItem(model, state.rightHandItemState, HumanoidArm.RIGHT, wwState.isEating, poseStack, collector, state.lightCoords, state.outlineColor);
                    }
                    submitHeldItem(model, state.leftHandItemState, HumanoidArm.LEFT, wwState.isEating, poseStack, collector, state.lightCoords, state.outlineColor);

                    poseStack.popPose();
                    com.wereworld.client.AlphaCinematicClientHandler.submitLightBeams(poseStack, collector, state.ageInTicks, state.lightCoords);
                } else if (player == mc.player && com.wereworld.client.AlphaCinematicClientHandler.isActive()) {
                    com.wereworld.client.AlphaCinematicClientHandler.submitLightBeams(
                            event.getPoseStack(), event.getSubmitNodeCollector(), state.ageInTicks, state.lightCoords);
                }
            }
        }
    }

    private static Identifier resolveBeastArmorOverlay(net.minecraft.world.entity.player.Player player) {
        for (net.minecraft.world.entity.EquipmentSlot slot : new net.minecraft.world.entity.EquipmentSlot[]{
                net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.HEAD,
                net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.FEET}) {
            var stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            if (stack.is(ModItems.LUPINE_SAMURAI_HELMET.get()) || stack.is(ModItems.LUPINE_SAMURAI_CHESTPLATE.get())
                    || stack.is(ModItems.LUPINE_SAMURAI_LEGGINGS.get()) || stack.is(ModItems.LUPINE_SAMURAI_BOOTS.get())) {
                return Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf/armor_lupine_samurai.png");
            }
            if (stack.is(ModItems.INFERNAL_GUARDIAN_HELMET.get()) || stack.is(ModItems.INFERNAL_GUARDIAN_CHESTPLATE.get())
                    || stack.is(ModItems.INFERNAL_GUARDIAN_LEGGINGS.get()) || stack.is(ModItems.INFERNAL_GUARDIAN_BOOTS.get())) {
                return Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf/armor_infernal_guardian.png");
            }
            if (stack.is(ModItems.ICE_PHASE0_HELMET.get()) || stack.is(ModItems.ICE_PHASE0_CHESTPLATE.get())
                    || stack.is(ModItems.ICE_PHASE0_LEGGINGS.get()) || stack.is(ModItems.ICE_PHASE0_BOOTS.get())) {
                return Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf/armor_ice_phase0.png");
            }
            if (stack.is(ModItems.WEREWOLF_LIGHT_HELMET.get()) || stack.is(ModItems.WEREWOLF_LIGHT_CHESTPLATE.get())
                    || stack.is(ModItems.WEREWOLF_LIGHT_LEGGINGS.get()) || stack.is(ModItems.WEREWOLF_LIGHT_BOOTS.get())) {
                return Identifier.fromNamespaceAndPath(WereWorld.MODID, "textures/entity/werewolf/armor_werewolf_light.png");
            }
        }
        return null;
    }

    private static void submitHeldItem(
            WerewolfModel model,
            ItemStackRenderState itemState,
            HumanoidArm arm,
            boolean isEating,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int lightCoords,
            int outlineColor
    ) {
        if (itemState == null || itemState.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        model.translateToHand(arm, poseStack);
        poseStack.rotateDegrees(Axis.XP, -90.0F);
        poseStack.rotateDegrees(Axis.YP, 180.0F);
        boolean isLeft = arm == HumanoidArm.LEFT;
        if (isEating) {
            // Centra el alimento justo entre las dos zarpas frente a las fauces del licántropo
            poseStack.translate((isLeft ? -3.2F : 3.2F) / 16.0F, 0.16F, -0.18F);
        } else {
            poseStack.translate((isLeft ? -1.0F : 1.0F) / 16.0F, 0.125F, -0.35F);
        }
        itemState.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        if (com.wereworld.client.ClientLycanthropyData.isTransformed) {
            Identifier skinLoc = com.wereworld.client.ClientLycanthropyData.isAlpha ? ALPHA_WEREWOLF_PLAYER_SKIN : WEREWOLF_PLAYER_SKIN;
            event.setCanceled(true);
            var renderType = RenderTypes.entityTranslucent(skinLoc);
            event.getSubmitNodeCollector().submitModelPart(
                    event.getArmPart(),
                    event.getPoseStack(),
                    renderType,
                    event.getLightCoords(),
                    OverlayTexture.NO_OVERLAY,
                    null
            );
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isInvisible() || mc.player.isSpectator()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ArmoredClawsItem)) {
            return;
        }
        boolean fromMain = event.getHand() == InteractionHand.MAIN_HAND;
        ItemStack otherStack = fromMain ? mc.player.getOffhandItem() : mc.player.getMainHandItem();
        if (!otherStack.isEmpty()) {
            return;
        }

        // Renderizar la garra gemela en la mano opuesta en primera persona con animación de ataque sincronizada
        HumanoidArm companionArm = fromMain ? mc.player.getMainArm().getOpposite() : mc.player.getMainArm();
        boolean isRight = companionArm == HumanoidArm.RIGHT;
        float side = isRight ? 1.0F : -1.0F;
        float equip = event.getEquipProgress();
        float swing = event.getSwingProgress() * 0.72F;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        if (swing > 0.001F) {
            float sx = -0.4F * Mth.sin(Mth.sqrt(swing) * Mth.PI);
            float sy = 0.2F * Mth.sin(Mth.sqrt(swing) * (Mth.PI * 2.0F));
            float sz = -0.2F * Mth.sin(swing * Mth.PI);
            pose.translate(side * sx, sy, sz);
        }
        pose.translate(side * 0.56F, -0.52F + equip * -0.6F, -0.72F);
        if (swing > 0.001F) {
            float f = Mth.sin(swing * swing * Mth.PI);
            float f1 = Mth.sin(Mth.sqrt(swing) * Mth.PI);
            pose.rotateDegrees(Axis.YP, side * (45.0F + f * -20.0F));
            pose.rotateDegrees(Axis.ZP, side * f1 * -20.0F);
            pose.rotateDegrees(Axis.XP, f1 * -80.0F);
            pose.rotateDegrees(Axis.YP, side * -45.0F);
        }

        FIRST_PERSON_DUAL_CLAW_STATE.clear();
        mc.getItemModelResolver().updateForLiving(
                FIRST_PERSON_DUAL_CLAW_STATE,
                stack,
                isRight ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                mc.player
        );
        FIRST_PERSON_DUAL_CLAW_STATE.submit(
                pose,
                event.getSubmitNodeCollector(),
                event.getPackedLight(),
                OverlayTexture.NO_OVERLAY,
                0
        );
        pose.popPose();
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WEREWOLF.get(), WerewolfRenderer::new);
        event.registerEntityRenderer(ModEntities.ALPHA_WEREWOLF.get(), AlphaWerewolfRenderer::new);
        event.registerEntityRenderer(ModEntities.HUNTER.get(), com.wereworld.client.renderer.HunterRenderer::new);
        event.registerEntityRenderer(ModEntities.HUNTER_ARCHER.get(), com.wereworld.client.renderer.HunterRenderer::new);
        event.registerEntityRenderer(ModEntities.HUNTER_LEADER.get(), com.wereworld.client.renderer.HunterRenderer::new);
        event.registerEntityRenderer(ModEntities.TRUE_WEREWOLF.get(), com.wereworld.client.renderer.TrueWerewolfRenderer::new);
        event.registerEntityRenderer(ModEntities.OKCHAN.get(), com.wereworld.client.renderer.OkchanRenderer::new);
        event.registerEntityRenderer(ModEntities.NYXAR_BOSS.get(), com.wereworld.client.renderer.NyxarBossRenderer::new);
        event.registerEntityRenderer(ModEntities.DRUID_WEREWOLF.get(), com.wereworld.client.renderer.DruidWerewolfRenderer::new);
        event.registerEntityRenderer(ModEntities.CERBERUS_BOSS.get(), com.wereworld.client.renderer.CerberusRenderer::new);
        event.registerEntityRenderer(ModEntities.THROWN_GREATSWORD.get(), com.wereworld.client.renderer.ThrownWeaponRenderer::new);
        event.registerEntityRenderer(ModEntities.THROWN_CURSED_AXE.get(), com.wereworld.client.renderer.ThrownWeaponRenderer::new);
        event.registerEntityRenderer(ModEntities.THROWN_HARVESTER_SCYTHE.get(), com.wereworld.client.renderer.ThrownWeaponRenderer::new);
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.WEREWOLF, WerewolfModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.ALPHA_WEREWOLF, WerewolfModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.PLAYER_ALPHA_WEREWOLF, WerewolfModel::createPlayerAlphaBodyLayer);
        event.registerLayerDefinition(ModModelLayers.NYXAR_BOSS, WerewolfModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CERBERUS, com.wereworld.client.model.CerberusModel::createBodyLayer);
    }
}
