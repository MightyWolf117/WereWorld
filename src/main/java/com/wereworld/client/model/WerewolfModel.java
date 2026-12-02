package com.wereworld.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wereworld.client.renderer.WerewolfRenderState;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class WerewolfModel extends EntityModel<WerewolfRenderState> {
    private final ModelPart body;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart santaHat;
    private final ModelPart jaw;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart rightHand;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart leftHand;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;
    private final ModelPart rightFoot;
    private final ModelPart leftLeg;
    private final ModelPart leftShin;
    private final ModelPart leftFoot;
    private final ModelPart tail;
    private final ModelPart tailTip;

    public WerewolfModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.chest = this.body.getChild("chest");
        this.head = this.chest.getChild("head");
        this.santaHat = this.head.getChild("santa_hat");
        this.jaw = this.head.getChild("jaw");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar = this.head.getChild("left_ear");

        this.rightArm = this.chest.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.rightHand = this.rightForearm.getChild("right_hand");

        this.leftArm = this.chest.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
        this.leftHand = this.leftForearm.getChild("left_hand");

        this.rightLeg = root.getChild("right_leg");
        this.rightShin = this.rightLeg.getChild("right_shin");
        this.rightFoot = this.rightShin.getChild("right_foot");

        this.leftLeg = root.getChild("left_leg");
        this.leftShin = this.leftLeg.getChild("left_shin");
        this.leftFoot = this.leftShin.getChild("left_foot");

        this.tail = this.body.getChild("tail");
        this.tailTip = this.tail.getChild("tail_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // 1. Abdomen / Cintura Muscular (Base del Torso en V)
        PartDefinition body = partdefinition.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 56).addBox(-5.5F, -10.0F, -3.5F, 11.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 9.5F, 1.0F, 0.12F, 0.0F, 0.0F));

        // 2. Pecho Masivo, Joroba Lupina (Hunch Mane) y Melena de Cuello
        PartDefinition chest = body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-8.5F, -13.0F, -5.5F, 17.0F, 13.0F, 11.0F, new CubeDeformation(0.0F))
                        .texOffs(56, 22).addBox(-7.5F, -16.5F, -2.5F, 15.0F, 12.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 46).addBox(-6.5F, -13.5F, -6.8F, 13.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -9.5F, 0.0F, 0.22F, 0.0F, 0.0F));

        // 3. Cabeza Lupina Adelantada con Mechones Laterales, Mandíbula Articulada y Orejas
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -5.5F, -6.5F, 9.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(34, 0).addBox(-6.0F, -2.5F, -5.5F, 12.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(70, 0).addBox(-2.5F, -2.0F, -12.5F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -11.5F, -5.0F, -0.24F, 0.0F, 0.0F));

        head.addOrReplaceChild("santa_hat",
                CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-5.0F, -7.2F, -7.0F, 10.0F, 2.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(100, 11).addBox(-3.5F, -11.0F, -5.5F, 7.0F, 4.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(100, 21).addBox(-2.0F, -13.5F, -3.5F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(116, 21).addBox(-1.5F, -14.5F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(92, 0).addBox(-2.0F, -0.5F, -6.0F, 4.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 2.0F, -6.0F, 0.14F, 0.0F, 0.0F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-1.5F, -5.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-3.5F, -5.0F, -1.5F, -0.28F, -0.15F, -0.22F));

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(112, 8).addBox(-1.5F, -5.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(3.5F, -5.0F, -1.5F, -0.28F, 0.15F, 0.22F));

        // 4. Brazos Articulados en 3 Segmentos (Hombro/Bíceps -> Antebrazo con Grillete -> Mano con Garras)
        PartDefinition rightArm = chest.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 74).addBox(-5.5F, -3.5F, -4.0F, 7.0F, 7.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(30, 74).addBox(-5.0F, 2.5F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-9.0F, -10.5F, -1.0F, 0.12F, 0.0F, 0.10F));

        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_forearm",
                CubeListBuilder.create()
                        .texOffs(54, 74).addBox(-3.0F, 0.0F, -3.5F, 6.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-2.0F, 11.0F, 0.0F, -0.48F, 0.0F, 0.0F));

        rightForearm.addOrReplaceChild("right_hand",
                CubeListBuilder.create()
                        .texOffs(80, 74).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 9.5F, -0.5F, 0.18F, 0.0F, 0.08F));

        PartDefinition leftArm = chest.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 74).mirror().addBox(-1.5F, -3.5F, -4.0F, 7.0F, 7.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(30, 74).mirror().addBox(-1.0F, 2.5F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(9.0F, -10.5F, -1.0F, 0.12F, 0.0F, -0.10F));

        PartDefinition leftForearm = leftArm.addOrReplaceChild("left_forearm",
                CubeListBuilder.create()
                        .texOffs(54, 74).mirror().addBox(-3.0F, 0.0F, -3.5F, 6.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(2.0F, 11.0F, 0.0F, -0.48F, 0.0F, 0.0F));

        leftForearm.addOrReplaceChild("left_hand",
                CubeListBuilder.create()
                        .texOffs(80, 74).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 9.5F, -0.5F, 0.18F, 0.0F, -0.08F));

        // 5. Piernas Digitígradas en 3 Segmentos (Muslo con Vendas -> Canilla/Corvejón -> Zarpa con Garras)
        PartDefinition rightLeg = partdefinition.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 96).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-4.8F, 9.5F, 1.0F, -0.38F, 0.06F, 0.04F));

        PartDefinition rightShin = rightLeg.addOrReplaceChild("right_shin",
                CubeListBuilder.create()
                        .texOffs(28, 96).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 7.2F, -1.5F, 0.76F, 0.0F, 0.0F));

        rightShin.addOrReplaceChild("right_foot",
                CubeListBuilder.create()
                        .texOffs(48, 96).addBox(-3.0F, 0.0F, -4.5F, 6.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 5.2F, 0.5F, -0.38F, 0.0F, 0.0F));

        PartDefinition leftLeg = partdefinition.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 112).mirror().addBox(-3.5F, -1.0F, -4.0F, 7.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(4.8F, 9.5F, 1.0F, -0.38F, -0.06F, -0.04F));

        PartDefinition leftShin = leftLeg.addOrReplaceChild("left_shin",
                CubeListBuilder.create()
                        .texOffs(28, 96).mirror().addBox(-2.5F, 0.0F, -2.0F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 7.2F, -1.5F, 0.76F, 0.0F, 0.0F));

        leftShin.addOrReplaceChild("left_foot",
                CubeListBuilder.create()
                        .texOffs(48, 96).mirror().addBox(-3.0F, 0.0F, -4.5F, 6.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 5.2F, 0.5F, -0.38F, 0.0F, 0.0F));

        // 6. Cola Tupida Articulada en 2 Segmentos
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(96, 46).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, -1.5F, 3.0F, 0.68F, 0.0F, 0.0F));

        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(84, 59).addBox(-3.0F, 0.0F, -2.5F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.32F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        this.body.translateAndRotate(poseStack);
        this.chest.translateAndRotate(poseStack);
        if (arm == HumanoidArm.RIGHT) {
            this.rightArm.translateAndRotate(poseStack);
            this.rightForearm.translateAndRotate(poseStack);
            this.rightHand.translateAndRotate(poseStack);
        } else {
            this.leftArm.translateAndRotate(poseStack);
            this.leftForearm.translateAndRotate(poseStack);
            this.leftHand.translateAndRotate(poseStack);
        }
    }

    public ModelPart getArmPart(HumanoidArm arm) {
        return arm == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;
    }

    @Override
    public void setupAnim(WerewolfRenderState state) {
        super.setupAnim(state);
        this.santaHat.visible = state.isFestive;
        this.body.zRot = 0.0F;
        this.head.yRot = 0.0F;

        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;
        float age = state.ageInTicks;

        // =========================================================================
        // 1. RESPIRACIÓN EN REPOSO (Expansión y contracción física del pecho en 3D)
        // =========================================================================
        float breathRate = state.isAggressive ? 0.14F : 0.085F;
        float breath = Mth.sin(age * breathRate); // -1.0 a 1.0
        float breathExpand = (breath + 1.0F) * 0.5F; // 0.0 a 1.0
        float diaphragmBreath = Mth.sin(age * breathRate - 0.65F);

        // El tórax se expande y contrae físicamente en los 3 ejes al inhalar/exhalar
        this.chest.xScale = 1.0F + breath * 0.048F;
        this.chest.yScale = 1.0F + breath * 0.036F;
        this.chest.zScale = 1.0F + breath * 0.072F;

        // El abdomen/diafragma acompaña con un ligero desfase orgánico
        this.body.xScale = 1.0F + diaphragmBreath * 0.025F;
        this.body.zScale = 1.0F + diaphragmBreath * 0.035F;

        // Factor de carrera cuadrúpeda (apoyándose en las 4 extremidades al perseguir o esprintar; nunca al agacharse/nadar/dormir/bailar)
        boolean wantsQuadGallop = !state.isEating && !state.isCrouching && !state.isSwimming && !state.isSleeping && !state.isDancing
                && (state.isFeralSprint || (state.isAggressive && limbSwingAmount > 0.12F));
        float quadFactor = wantsQuadGallop ? Mth.clamp((limbSwingAmount - 0.08F) * 2.2F, 0.0F, 1.0F) : 0.0F;
        if (state.attackTime > 0.0F) {
            // Al lanzar un zarpazo, se incorpora parcialmente sobre las patas traseras para desgarrar
            quadFactor *= (1.0F - Mth.sin(state.attackTime * Mth.PI) * 0.75F);
        }
        float crouchFactor = (state.isCrouching || state.isEating) ? 1.0F : 0.0F;

        // =========================================================================
        // 2. POSTURA DEL TORSO Y COLUMNA (Bípedo en reposo vs. Galope en 4 extremidades)
        // =========================================================================
        float gallopFreq = 0.62F;
        float gallopPhase = limbSwing * gallopFreq;
        float spineFlex = Mth.sin(gallopPhase) * limbSwingAmount;
        float spineBounce = Mth.cos(gallopPhase) * limbSwingAmount;

        // Bípedo (reposo / caminata lenta)
        float bipedBodyY = 9.5F + Mth.abs(Mth.cos(limbSwing * 0.55F)) * 0.8F * limbSwingAmount + crouchFactor * 2.2F;
        float bipedBodyZ = 1.0F + crouchFactor * 1.5F;
        float bipedBodyXRot = 0.12F + diaphragmBreath * 0.025F + crouchFactor * 0.28F + Mth.cos(limbSwing * 1.1F) * 0.06F * limbSwingAmount;
        float bipedChestXRot = 0.22F - breath * 0.055F + crouchFactor * 0.18F;

        // Cuadrúpedo (persecución apoyado en las 4 extremidades con flexión espinal)
        float quadBodyY = 14.2F + spineBounce * 1.65F;
        float quadBodyZ = 3.8F;
        float quadBodyXRot = 0.78F + spineFlex * 0.18F;
        float quadChestXRot = 0.48F + Mth.cos(gallopPhase - 0.4F) * 0.18F * limbSwingAmount;

        this.body.y = Mth.lerp(quadFactor, bipedBodyY, quadBodyY);
        this.body.z = Mth.lerp(quadFactor, bipedBodyZ, quadBodyZ);
        this.body.xRot = Mth.lerp(quadFactor, bipedBodyXRot, quadBodyXRot);
        this.body.yRot = Mth.cos(limbSwing * 0.55F) * 0.08F * limbSwingAmount * (1.0F - quadFactor * 0.6F);

        this.chest.xRot = Mth.lerp(quadFactor, bipedChestXRot, quadChestXRot);
        this.chest.yRot = -Mth.cos(limbSwing * 0.55F) * 0.10F * limbSwingAmount * (1.0F - quadFactor * 0.5F);

        // =========================================================================
        // 3. CABEZA, MANDÍBULA Y OREJAS (Movimiento sutil en reposo + compensación en carrera)
        // =========================================================================
        float headYaw = state.yRot * (Mth.PI / 180F);
        float headPitch = state.xRot * (Mth.PI / 180F);
        float idleHeadSwayY = Mth.sin(age * 0.042F) * 0.05F * (1.0F - limbSwingAmount);
        float idleHeadSwayZ = Mth.cos(age * 0.055F) * 0.038F * (1.0F - limbSwingAmount);

        // En carrera a 4 patas, el cuello se eleva para mirar al frente hacia la presa
        this.head.y = -11.5F + quadFactor * 2.2F;
        this.head.z = -5.0F - quadFactor * 1.6F;
        this.head.yRot = headYaw * 0.85F + idleHeadSwayY;
        this.head.xRot = -0.24F + headPitch * 0.80F - breath * 0.048F - quadFactor * 0.98F - spineFlex * 0.12F * quadFactor;
        this.head.zRot = idleHeadSwayZ;

        // Mandíbula: jadeo rítmico con la respiración en reposo, gruñido feroz al perseguir o atacar
        float aggressiveFactor = (state.isAggressive || quadFactor > 0.2F) ? 1.0F : 0.0F;
        float jawOpen = 0.12F + breathExpand * 0.11F + aggressiveFactor * (0.18F + Mth.sin(age * 0.25F) * 0.06F);
        if (state.attackTime > 0.0F) {
            jawOpen += Mth.sin(state.attackTime * Mth.PI) * 0.48F;
        }
        this.jaw.xRot = jawOpen;

        // Orejas: movimiento reactivo independiente
        float earTwitchR = Mth.sin(age * 0.13F) * 0.045F + Mth.sin(age * 0.31F) * 0.025F;
        float earTwitchL = Mth.cos(age * 0.11F) * 0.045F - Mth.sin(age * 0.27F) * 0.025F;
        this.rightEar.xRot = -0.28F - aggressiveFactor * 0.30F - quadFactor * 0.18F + earTwitchR;
        this.leftEar.xRot = -0.28F - aggressiveFactor * 0.30F - quadFactor * 0.18F + earTwitchL;
        this.rightEar.zRot = -0.22F - aggressiveFactor * 0.12F;
        this.leftEar.zRot = 0.22F + aggressiveFactor * 0.12F;

        // =========================================================================
        // 4. EXTREMIDADES DELANTERAS (Respiración en reposo vs. Apoyo frontal en carrera)
        // =========================================================================
        // Elevación de hombros al inhalar
        this.rightArm.y = -10.5F - breath * 0.42F;
        this.leftArm.y = -10.5F - breath * 0.42F;

        // Fase bípeda (balanceo alternado de caminata)
        float bipedRightArmSwing = Mth.cos(limbSwing * 0.55F + Mth.PI) * limbSwingAmount;
        float bipedLeftArmSwing = Mth.cos(limbSwing * 0.55F) * limbSwingAmount;
        float idleArmPendulum = Mth.cos(age * breathRate - 0.45F) * 0.055F;

        float bipedRArmX = 0.12F + idleArmPendulum + bipedRightArmSwing * 0.85F;
        float bipedLArmX = 0.12F + idleArmPendulum + bipedLeftArmSwing * 0.85F;
        float bipedRArmZ = 0.10F + breathExpand * 0.075F;
        float bipedLArmZ = -0.10F - breathExpand * 0.075F;
        float bipedRForeX = -0.48F - breathExpand * 0.08F - Math.max(0.0F, -bipedRightArmSwing) * 0.45F;
        float bipedLForeX = -0.48F - breathExpand * 0.08F - Math.max(0.0F, -bipedLeftArmSwing) * 0.45F;
        float bipedRHandX = 0.18F + breath * 0.06F;
        float bipedLHandX = 0.18F + breath * 0.06F;

        // Fase cuadrúpeda (zancada de galope apoyando brazos y manos en el suelo)
        // En galope lupino rotatorio, los dos brazos delanteros avanzan con ligero desfase (0.55 rad)
        float quadRightArmWave = Mth.cos(gallopPhase);
        float quadLeftArmWave = Mth.cos(gallopPhase + 0.55F);
        float quadRightArmLift = Math.max(0.0F, -Mth.sin(gallopPhase));
        float quadLeftArmLift = Math.max(0.0F, -Mth.sin(gallopPhase + 0.55F));

        // Como el torso+pecho están inclinados ~1.26 rad hacia adelante, xRot = -1.22F apunta los brazos directo al suelo
        float quadRArmX = -1.22F + quadRightArmWave * 0.88F * limbSwingAmount;
        float quadLArmX = -1.22F + quadLeftArmWave * 0.88F * limbSwingAmount;
        float quadRArmZ = 0.14F;
        float quadLArmZ = -0.14F;
        // Flexión de codo al levantar la zarpa delantera y extensión al apoyar en tierra
        float quadRForeX = -0.42F - quadRightArmLift * 0.65F * limbSwingAmount;
        float quadLForeX = -0.42F - quadLeftArmLift * 0.65F * limbSwingAmount;
        // Las manos se apoyan planas con las garras sobre el terreno al empujar
        float quadRHandX = 0.48F - quadRightArmWave * 0.35F * limbSwingAmount;
        float quadLHandX = 0.48F - quadLeftArmWave * 0.35F * limbSwingAmount;

        this.rightArm.xRot = Mth.lerp(quadFactor, bipedRArmX, quadRArmX);
        this.leftArm.xRot = Mth.lerp(quadFactor, bipedLArmX, quadLArmX);
        this.rightArm.zRot = Mth.lerp(quadFactor, bipedRArmZ, quadRArmZ);
        this.leftArm.zRot = Mth.lerp(quadFactor, bipedLArmZ, quadLArmZ);
        this.rightArm.yRot = -0.08F * (1.0F - quadFactor);
        this.leftArm.yRot = 0.08F * (1.0F - quadFactor);

        this.rightForearm.xRot = Mth.lerp(quadFactor, bipedRForeX, quadRForeX);
        this.leftForearm.xRot = Mth.lerp(quadFactor, bipedLForeX, quadLForeX);

        this.rightHand.xRot = Mth.lerp(quadFactor, bipedRHandX, quadRHandX);
        this.leftHand.xRot = Mth.lerp(quadFactor, bipedLHandX, quadLHandX);
        this.rightHand.zRot = 0.08F * (1.0F - quadFactor);
        this.leftHand.zRot = -0.08F * (1.0F - quadFactor);

        // =========================================================================
        // 5. EXTREMIDADES TRASERAS DIGITÍGRADAS (Caminata vs. Impulso de Galope)
        // =========================================================================
        // Alinear la cadera con la pelvis cuando baja a postura cuadrúpeda
        float hipY = Mth.lerp(quadFactor, 9.5F + crouchFactor * 2.0F, 12.2F + spineBounce * 1.2F);
        float hipZ = Mth.lerp(quadFactor, 1.0F + crouchFactor * 1.5F, 4.2F);
        this.rightLeg.y = hipY;
        this.leftLeg.y = hipY;
        this.rightLeg.z = hipZ;
        this.leftLeg.z = hipZ;

        // Caminata bípeda alternada
        float bipedRLegPhase = Mth.cos(limbSwing * 0.55F) * limbSwingAmount;
        float bipedLLegPhase = Mth.cos(limbSwing * 0.55F + Mth.PI) * limbSwingAmount;
        float bipedRKneeLift = Math.max(0.0F, Mth.sin(limbSwing * 0.55F)) * limbSwingAmount;
        float bipedLKneeLift = Math.max(0.0F, Mth.sin(limbSwing * 0.55F + Mth.PI)) * limbSwingAmount;

        // Impulso trasero en galope cuadrúpedo (en oposición de fase a los brazos delanteros)
        float quadRLegPhase = Mth.cos(gallopPhase + Mth.PI) * limbSwingAmount;
        float quadLLegPhase = Mth.cos(gallopPhase + Mth.PI + 0.55F) * limbSwingAmount;
        float quadRKneeLift = Math.max(0.0F, Mth.sin(gallopPhase + Mth.PI)) * limbSwingAmount;
        float quadLKneeLift = Math.max(0.0F, Mth.sin(gallopPhase + Mth.PI + 0.55F)) * limbSwingAmount;

        float rLegPhase = Mth.lerp(quadFactor, bipedRLegPhase, quadRLegPhase * 1.15F);
        float lLegPhase = Mth.lerp(quadFactor, bipedLLegPhase, quadLLegPhase * 1.15F);
        float rKneeLift = Mth.lerp(quadFactor, bipedRKneeLift, quadRKneeLift * 1.15F);
        float lKneeLift = Mth.lerp(quadFactor, bipedLKneeLift, quadLKneeLift * 1.15F);

        this.rightLeg.xRot = -0.38F - breath * 0.015F + rLegPhase * 0.95F;
        this.rightShin.xRot = 0.76F + rKneeLift * 0.65F - rLegPhase * 0.25F;
        this.rightFoot.xRot = -0.38F - rLegPhase * 0.45F + rKneeLift * 0.25F;

        this.leftLeg.xRot = -0.38F - breath * 0.015F + lLegPhase * 0.95F;
        this.leftShin.xRot = 0.76F + lKneeLift * 0.65F - lLegPhase * 0.25F;
        this.leftFoot.xRot = -0.38F - lLegPhase * 0.45F + lKneeLift * 0.25F;

        // =========================================================================
        // 6. ANIMACIÓN DE COMER (Sujeta la comida entre ambas manos y mastica)
        // =========================================================================
        if (state.isEating) {
            float eatTime = state.eatTicks > 0.0F ? state.eatTicks : age;
            float chewWave = Mth.sin(eatTime * 1.25F); // Ciclo rápido de mordida y masticación
            float chewSnap = (chewWave + 1.0F) * 0.5F; // 0.0 (cerrado) a 1.0 (abierto)
            float tearSide = Mth.sin(eatTime * 0.625F); // Desgarre lateral con el hocico

            // El pecho se encorva ligeramente sobre las garras
            this.chest.xRot = 0.34F + chewWave * 0.045F;
            this.chest.yRot = tearSide * 0.04F;

            // La cabeza baja hacia las manos y hace el movimiento de morder/masticar
            this.head.y = -11.0F;
            this.head.z = -5.5F;
            this.head.xRot = 0.22F + chewWave * 0.14F;
            this.head.yRot = headYaw * 0.35F + tearSide * 0.08F;
            this.head.zRot = Mth.cos(eatTime * 0.625F) * 0.075F;

            // La mandíbula inferior se abre y cierra vigorosamente masticando la comida
            this.jaw.xRot = 0.05F + chewSnap * 0.52F;

            // Las orejas se relajan hacia los lados mientras mastica
            this.rightEar.xRot = -0.35F + chewWave * 0.05F;
            this.leftEar.xRot = -0.35F - chewWave * 0.05F;
            this.rightEar.zRot = -0.30F;
            this.leftEar.zRot = 0.30F;

            // Ambos brazos, antebrazos y manos con garras se juntan frente al hocico sujetando la comida
            this.rightArm.xRot = -0.92F - chewWave * 0.06F;
            this.rightArm.yRot = -0.56F;
            this.rightArm.zRot = -0.24F;
            this.rightForearm.xRot = -1.18F + chewWave * 0.08F;
            this.rightForearm.yRot = -0.32F;
            this.rightHand.xRot = -0.22F - chewWave * 0.09F;
            this.rightHand.yRot = -0.20F;
            this.rightHand.zRot = -0.45F;

            this.leftArm.xRot = -0.92F - chewWave * 0.06F;
            this.leftArm.yRot = 0.56F;
            this.leftArm.zRot = 0.24F;
            this.leftForearm.xRot = -1.18F + chewWave * 0.08F;
            this.leftForearm.yRot = 0.32F;
            this.leftHand.xRot = -0.22F - chewWave * 0.09F;
            this.leftHand.yRot = 0.20F;
            this.leftHand.zRot = 0.45F;
        }

        // =========================================================================
        // 7. ATAQUE DE ZARPAZO Y REACCIÓN AL DAÑO
        // =========================================================================
        if (state.attackTime > 0.0F) {
            float atk = state.attackTime;
            float windup = Mth.sin(atk * Mth.PI);
            float strike = Mth.sin(Mth.sqrt(atk) * Mth.PI);

            this.chest.xRot += strike * 0.28F - windup * 0.12F;
            this.chest.yRot += Mth.sin(atk * Mth.TWO_PI) * 0.22F;

            this.rightArm.xRot = -1.35F * windup + 0.95F * strike;
            this.rightArm.yRot = -0.45F * windup + 0.55F * strike;
            this.rightArm.zRot = 0.35F * windup;
            this.rightForearm.xRot = -0.85F + 0.55F * strike;
            this.rightHand.xRot = 0.45F * strike;

            this.leftArm.xRot = -1.15F * windup + 0.85F * strike;
            this.leftArm.yRot = 0.45F * windup - 0.55F * strike;
            this.leftArm.zRot = -0.35F * windup;
            this.leftForearm.xRot = -0.85F + 0.55F * strike;
            this.leftHand.xRot = 0.45F * strike;
        }

        if (state.hurtProgress > 0.0F) {
            float hurt = Mth.sin(state.hurtProgress * Mth.PI);
            this.chest.xRot -= hurt * 0.22F;
            this.head.xRot -= hurt * 0.30F;
            this.jaw.xRot += hurt * 0.35F;
        }

        // =========================================================================
        // 7. COLA ARTICULADA (Ondulación suave en reposo + Timón horizontal en carrera)
        // =========================================================================
        // En carrera cuadrúpeda, dado que el abdomen se inclina hacia adelante, la cola se alinea horizontalmente hacia atrás
        float baseTailX = Mth.lerp(quadFactor, 0.68F, 0.32F - spineFlex * 0.22F);
        this.tail.xRot = baseTailX + Mth.sin(age * 0.075F) * 0.075F;
        this.tail.yRot = Mth.sin(age * 0.055F) * 0.16F + Mth.cos(limbSwing * 0.55F) * 0.35F * limbSwingAmount;

        this.tailTip.xRot = 0.32F * (1.0F - quadFactor * 0.5F) + Mth.sin(age * 0.075F - 0.85F) * 0.10F;
        this.tailTip.yRot = Mth.sin(age * 0.055F - 0.75F) * 0.22F + Mth.cos(limbSwing * 0.55F - 0.7F) * 0.28F * limbSwingAmount;

        // =========================================================================
        // 8. AGACHARSE Y CAMINAR AGACHADO (Sigilo de depredador)
        // =========================================================================
        if (state.isCrouching && !state.isSwimming && !state.isSleeping) {
            float sneakStride = Mth.sin(limbSwing * 0.65F) * limbSwingAmount;
            this.body.y = 13.8F + Mth.abs(sneakStride) * 0.6F;
            this.body.xRot = 0.45F;
            this.chest.xRot = 0.36F;
            this.head.y = -11.0F;
            this.head.xRot = -0.58F + headPitch * 0.6F;
            this.rightLeg.y = 14.5F;
            this.leftLeg.y = 14.5F;
            this.rightLeg.xRot = -0.78F + sneakStride * 0.55F;
            this.leftLeg.xRot = -0.78F - sneakStride * 0.55F;
            this.rightShin.xRot = 1.25F;
            this.leftShin.xRot = 1.25F;
            this.rightFoot.xRot = -0.45F;
            this.leftFoot.xRot = -0.45F;
            this.rightArm.xRot = -0.55F - sneakStride * 0.45F;
            this.leftArm.xRot = -0.55F + sneakStride * 0.45F;
            this.rightForearm.xRot = -0.85F;
            this.leftForearm.xRot = -0.85F;
        } else {
            this.rightLeg.y = 12.0F;
            this.leftLeg.y = 12.0F;
        }

        // =========================================================================
        // 9. ANIMACIÓN DE NADAR (Nado horizontal con brazada rítmica)
        // =========================================================================
        if (state.isSwimming && !state.isSleeping) {
            float swimPhase = age * 0.26F + limbSwing * 0.4F;
            float strokeR = Mth.sin(swimPhase);
            float strokeL = Mth.sin(swimPhase + Mth.PI);
            this.body.y = 14.5F + Mth.sin(swimPhase * 0.5F) * 0.6F;
            this.body.xRot = 1.38F;
            this.chest.xRot = 0.22F;
            this.head.xRot = -1.25F + headPitch * 0.4F;
            this.rightArm.xRot = -1.65F + strokeR * 0.85F;
            this.leftArm.xRot = -1.65F + strokeL * 0.85F;
            this.rightArm.zRot = 0.35F;
            this.leftArm.zRot = -0.35F;
            this.rightForearm.xRot = -0.35F + Math.max(0.0F, strokeR) * 0.45F;
            this.leftForearm.xRot = -0.35F + Math.max(0.0F, strokeL) * 0.45F;
            this.rightLeg.xRot = 0.85F + strokeL * 0.55F;
            this.leftLeg.xRot = 0.85F + strokeR * 0.55F;
            this.rightShin.xRot = 0.35F;
            this.leftShin.xRot = 0.35F;
            this.tail.xRot = 0.15F;
            this.tail.yRot = Mth.sin(swimPhase * 1.4F) * 0.38F;
        }

        // =========================================================================
        // 10. ANIMACIÓN DE DORMIR (Acurrucado con respiración lenta)
        // =========================================================================
        if (state.isSleeping) {
            float sleepBreath = Mth.sin(age * 0.04F);
            this.body.y = 19.8F;
            this.body.z = 2.0F;
            this.body.xRot = 1.46F;
            this.chest.xRot = 0.24F + sleepBreath * 0.03F;
            this.head.xRot = -0.45F;
            this.head.yRot = 0.32F;
            this.head.zRot = 0.42F;
            this.jaw.xRot = 0.03F;
            this.rightArm.xRot = -1.15F;
            this.leftArm.xRot = -1.15F;
            this.rightForearm.xRot = -0.55F;
            this.leftForearm.xRot = -0.55F;
            this.rightLeg.y = 19.5F;
            this.leftLeg.y = 19.5F;
            this.rightLeg.xRot = -1.25F;
            this.leftLeg.xRot = -1.25F;
            this.rightShin.xRot = 1.65F;
            this.leftShin.xRot = 1.65F;
            this.tail.xRot = 0.25F;
            this.tail.yRot = 0.72F + sleepBreath * 0.08F;
        }

        // =========================================================================
        // 11. ANIMACIÓN DE BAILE DE MANADA (/bailar, /dance, tocadiscos o aleatorio)
        // =========================================================================
        if (state.isDancing && !state.isSleeping && !state.isSwimming) {
            float beat = age * 0.36F;
            float bounce = Math.abs(Mth.sin(beat));
            float sway = Mth.sin(beat * 0.5F);
            this.body.y = 9.5F + bounce * 1.6F;
            this.body.xRot = 0.08F + Mth.cos(beat) * 0.10F;
            this.body.yRot = sway * 0.35F;
            this.body.zRot = sway * 0.14F;
            this.chest.xRot = 0.12F - bounce * 0.12F;
            this.chest.yRot = -sway * 0.25F;
            this.head.xRot = -0.18F + Mth.sin(beat * 2.0F) * 0.16F;
            this.head.zRot = -sway * 0.22F;
            this.jaw.xRot = 0.18F + bounce * 0.22F;

            this.rightArm.xRot = -1.25F + Mth.sin(beat) * 0.55F;
            this.leftArm.xRot = -1.25F - Mth.sin(beat) * 0.55F;
            this.rightArm.zRot = 0.45F + sway * 0.25F;
            this.leftArm.zRot = -0.45F + sway * 0.25F;
            this.rightForearm.xRot = -0.95F + Mth.cos(beat) * 0.35F;
            this.leftForearm.xRot = -0.95F - Mth.cos(beat) * 0.35F;

            this.rightLeg.xRot = -0.45F + Math.max(0.0F, Mth.sin(beat)) * 0.55F;
            this.leftLeg.xRot = -0.45F + Math.max(0.0F, -Mth.sin(beat)) * 0.55F;
            this.rightShin.xRot = 0.85F + Math.max(0.0F, Mth.sin(beat)) * 0.45F;
            this.leftShin.xRot = 0.85F + Math.max(0.0F, -Mth.sin(beat)) * 0.45F;

            this.tail.xRot = 0.55F;
            this.tail.yRot = Mth.sin(beat * 1.5F) * 0.65F;
            this.tailTip.yRot = Mth.cos(beat * 1.5F) * 0.55F;
        }

        // =========================================================================
        // 12. LICÁNTROPO DRUIDA (Sostiene báculo mágico y canaliza hechizos)
        // =========================================================================
        if (state.isDruid && !state.isSleeping && !state.isDancing) {
            if (state.isDruidCasting) {
                float castWave = Mth.sin(age * 0.35F);
                this.rightArm.xRot = -1.65F + castWave * 0.25F;
                this.rightArm.zRot = 0.25F;
                this.rightForearm.xRot = -0.35F;
                this.leftArm.xRot = -1.45F - castWave * 0.25F;
                this.leftArm.zRot = -0.35F;
                this.leftForearm.xRot = -0.45F;
            } else {
                this.rightArm.xRot = -0.75F + Mth.sin(age * 0.08F) * 0.06F;
                this.rightForearm.xRot = -0.45F;
            }
        }
    }
}
