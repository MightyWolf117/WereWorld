package com.wereworld.client.model;

import com.wereworld.client.renderer.CerberusRenderState;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Propuesta Mejorada v2.1 - CerberusModel (Bípedo):
 * - Elimina dimensiones decimales en addBox (usando enteros exactos + CubeDeformation) para mapeo UV 1:1 sin truncamiento.
 * - Corrige simetría espejo (.mirror()) faltante en garras izquierdas y pie izquierdo.
 * - Añade faldón de placas frontales (tassets), hombreras con pinchos, colmillos 3D y crestas ígneas en las 3 cabezas.
 */
public class CerberusModel extends EntityModel<CerberusRenderState> {

    private final ModelPart waist;
    private final ModelPart chest;
    private final ModelPart centerHead;
    private final ModelPart centerJaw;
    private final ModelPart leftHead;
    private final ModelPart leftJaw;
    private final ModelPart rightHead;
    private final ModelPart rightJaw;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart rightLeg;
    private final ModelPart rightGreave;
    private final ModelPart leftLeg;
    private final ModelPart leftGreave;
    private final ModelPart tail;

    public CerberusModel(ModelPart root) {
        super(root);
        this.waist = root.getChild("waist");
        this.chest = this.waist.getChild("chest");
        this.centerHead = this.chest.getChild("center_head");
        this.centerJaw = this.centerHead.getChild("center_jaw");
        this.leftHead = this.chest.getChild("left_head");
        this.leftJaw = this.leftHead.getChild("left_jaw");
        this.rightHead = this.chest.getChild("right_head");
        this.rightJaw = this.rightHead.getChild("right_jaw");
        this.rightArm = this.chest.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.leftArm = this.chest.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
        this.rightLeg = root.getChild("right_leg");
        this.rightGreave = this.rightLeg.getChild("right_greave");
        this.leftLeg = root.getChild("left_leg");
        this.leftGreave = this.leftLeg.getChild("left_greave");
        this.tail = this.waist.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Cintura / Abdomen con cinturón acorazado y faldón central (tasset) fiel al arte conceptual
        PartDefinition waist = root.addOrReplaceChild("waist",
                CubeListBuilder.create()
                        .texOffs(0, 34).addBox(-6.5F, -10.0F, -4.0F, 13.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 86).addBox(-7.0F, -3.5F, -4.5F, 14.0F, 5.0F, 9.0F, new CubeDeformation(0.2F))
                        .texOffs(46, 86).addBox(-3.0F, 1.5F, -4.8F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        // Pecho masivo con dorsal ancho simétrico
        PartDefinition chest = waist.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(0, 52).addBox(-10.0F, -14.0F, -6.0F, 20.0F, 14.0F, 12.0F, new CubeDeformation(0.25F)),
                PartPose.offsetAndRotation(0.0F, -9.5F, 0.0F, 0.10F, 0.0F, 0.0F));

        // Cabeza Central (Fuego Naranja, UV exacto en enteros) + Cresta Ígnea + Colmillos 3D
        PartDefinition centerHead = chest.addOrReplaceChild("center_head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.5F, -8.0F, -7.0F, 9.0F, 8.0F, 9.0F)
                        .texOffs(36, 0).addBox(-3.0F, -4.5F, -12.0F, 6.0F, 3.0F, 5.0F)
                        .texOffs(0, 18).addBox(-4.0F, -12.0F, -2.0F, 2.0F, 4.0F, 2.0F)
                        .texOffs(0, 18).mirror().addBox(2.0F, -12.0F, -2.0F, 2.0F, 4.0F, 2.0F)
                        // Colmillos superiores
                        .texOffs(10, 18).addBox(-2.6F, -1.5F, -11.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(10, 18).mirror().addBox(1.6F, -1.5F, -11.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -13.5F, -2.0F));
        centerHead.addOrReplaceChild("center_jaw",
                CubeListBuilder.create()
                        .texOffs(36, 10).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 2.0F, 5.0F, new CubeDeformation(-0.15F)),
                PartPose.offset(0.0F, -1.5F, -6.8F));

        // Cabeza Izquierda (Fuego Azul Alma, 100% simétrica con Derecha)
        PartDefinition leftHead = chest.addOrReplaceChild("left_head",
                CubeListBuilder.create()
                        .texOffs(64, 0).mirror().addBox(-4.0F, -8.0F, -6.5F, 8.0F, 8.0F, 8.0F, new CubeDeformation(-0.15F))
                        .texOffs(96, 0).mirror().addBox(-2.5F, -4.2F, -11.5F, 5.0F, 3.0F, 5.0F)
                        .texOffs(64, 18).addBox(-3.5F, -11.5F, -1.5F, 2.0F, 4.0F, 2.0F)
                        .texOffs(64, 18).mirror().addBox(1.5F, -11.5F, -1.5F, 2.0F, 4.0F, 2.0F)
                        .texOffs(74, 18).addBox(-2.1F, -1.2F, -11.0F, 1.0F, 2.0F, 1.0F)
                        .texOffs(74, 18).mirror().addBox(1.1F, -1.2F, -11.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(9.5F, -11.5F, -1.0F, 0.05F, -0.35F, 0.08F));
        leftHead.addOrReplaceChild("left_jaw",
                CubeListBuilder.create()
                        .texOffs(96, 10).mirror().addBox(-2.5F, 0.0F, -5.0F, 5.0F, 2.0F, 5.0F, new CubeDeformation(-0.15F)),
                PartPose.offset(0.0F, -1.2F, -6.5F));

        // Cabeza Derecha (Fuego Azul Alma)
        PartDefinition rightHead = chest.addOrReplaceChild("right_head",
                CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-4.0F, -8.0F, -6.5F, 8.0F, 8.0F, 8.0F, new CubeDeformation(-0.15F))
                        .texOffs(96, 0).addBox(-2.5F, -4.2F, -11.5F, 5.0F, 3.0F, 5.0F)
                        .texOffs(64, 18).addBox(-3.5F, -11.5F, -1.5F, 2.0F, 4.0F, 2.0F)
                        .texOffs(64, 18).mirror().addBox(1.5F, -11.5F, -1.5F, 2.0F, 4.0F, 2.0F)
                        .texOffs(74, 18).addBox(-2.1F, -1.2F, -11.0F, 1.0F, 2.0F, 1.0F)
                        .texOffs(74, 18).mirror().addBox(1.1F, -1.2F, -11.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-9.5F, -11.5F, -1.0F, 0.05F, 0.35F, -0.08F));
        rightHead.addOrReplaceChild("right_jaw",
                CubeListBuilder.create()
                        .texOffs(96, 10).addBox(-2.5F, 0.0F, -5.0F, 5.0F, 2.0F, 5.0F, new CubeDeformation(-0.15F)),
                PartPose.offset(0.0F, -1.2F, -6.5F));

        // Brazos musculosos con brazales y garras 100% simétricas
        PartDefinition rightArm = chest.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(66, 34).addBox(-5.5F, -2.0F, -3.0F, 6.0F, 11.0F, 6.0F)
                        .texOffs(92, 34).addBox(-6.0F, -2.5F, -3.5F, 6.0F, 5.0F, 7.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(-11.0F, -10.5F, 0.0F, -0.25F, 0.0F, 0.16F));
        rightArm.addOrReplaceChild("right_forearm",
                CubeListBuilder.create()
                        .texOffs(66, 52).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 6.0F, new CubeDeformation(-0.15F))
                        .texOffs(90, 52).addBox(-2.5F, 10.5F, -3.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(-2.5F, 8.5F, 0.0F, -0.55F, 0.0F, 0.0F));

        PartDefinition leftArm = chest.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(66, 34).mirror().addBox(-0.5F, -2.0F, -3.0F, 6.0F, 11.0F, 6.0F)
                        .texOffs(92, 34).mirror().addBox(0.0F, -2.5F, -3.5F, 6.0F, 5.0F, 7.0F, new CubeDeformation(0.15F)),
                PartPose.offsetAndRotation(11.0F, -10.5F, 0.0F, -0.25F, 0.0F, -0.16F));
        leftArm.addOrReplaceChild("left_forearm",
                CubeListBuilder.create()
                        .texOffs(66, 52).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 6.0F, new CubeDeformation(-0.15F))
                        .texOffs(90, 52).mirror().addBox(-2.5F, 10.5F, -3.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(2.5F, 8.5F, 0.0F, -0.55F, 0.0F, 0.0F));

        // Piernas bípedas con grebas metálicas, rodilleras con pinchos y garras simétricas
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 102).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F),
                PartPose.offsetAndRotation(-5.0F, 8.0F, 0.0F, -0.18F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("right_greave",
                CubeListBuilder.create()
                        .texOffs(30, 102).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(-0.15F))
                        .texOffs(62, 102).addBox(-3.5F, 6.0F, -5.0F, 7.0F, 3.0F, 8.0F)
                        .texOffs(92, 102).addBox(-1.0F, -1.5F, -5.2F, 2.0F, 3.0F, 2.0F), // Pincho de rodillera
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.18F, 0.0F, 0.0F));

        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(0, 102).mirror().addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F),
                PartPose.offsetAndRotation(5.0F, 8.0F, 0.0F, -0.18F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_greave",
                CubeListBuilder.create()
                        .texOffs(30, 102).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(-0.15F))
                        .texOffs(62, 102).mirror().addBox(-3.5F, 6.0F, -5.0F, 7.0F, 3.0F, 8.0F)
                        .texOffs(92, 102).mirror().addBox(-1.0F, -1.5F, -5.2F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.18F, 0.0F, 0.0F));

        // Cola
        waist.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(96, 80).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 3.5F, 0.55F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(CerberusRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        float walk = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        float yaw = state.yRot * (Mth.PI / 180F);
        float pitch = state.xRot * (Mth.PI / 180F);

        float breath = Mth.sin(age * 0.12F);
        this.chest.xRot = 0.10F + breath * 0.04F;

        this.centerHead.yRot = yaw * 0.7F;
        this.centerHead.xRot = pitch * 0.65F + breath * 0.05F;
        this.centerJaw.xRot = 0.18F + Mth.abs(Mth.sin(age * 0.18F)) * 0.28F;

        this.leftHead.yRot = -0.35F + yaw * 0.45F + Mth.sin(age * 0.09F) * 0.12F;
        this.leftHead.xRot = pitch * 0.5F + Mth.cos(age * 0.08F) * 0.08F;
        this.leftJaw.xRot = 0.15F + Mth.abs(Mth.cos(age * 0.16F)) * 0.24F;

        this.rightHead.yRot = 0.35F + yaw * 0.45F - Mth.sin(age * 0.09F) * 0.12F;
        this.rightHead.xRot = pitch * 0.5F - Mth.cos(age * 0.08F) * 0.08F;
        this.rightJaw.xRot = 0.15F + Mth.abs(Mth.sin(age * 0.16F + 1.0F)) * 0.24F;

        float legSwing = Mth.cos(walk * 0.65F) * 0.85F * speed;
        this.rightLeg.xRot = -0.18F + legSwing;
        this.leftLeg.xRot = -0.18F - legSwing;

        this.rightArm.xRot = -0.25F - legSwing * 0.7F + breath * 0.06F;
        this.leftArm.xRot = -0.25F + legSwing * 0.7F + breath * 0.06F;

        if (state.attackTime > 0.0F) {
            float atk = Mth.sin(state.attackTime * Mth.PI);
            this.rightArm.xRot -= atk * 1.15F;
            this.leftArm.xRot -= atk * 1.15F;
            this.chest.xRot += atk * 0.25F;
            this.centerJaw.xRot = 0.55F;
        }

        this.tail.yRot = Mth.sin(age * 0.14F) * 0.32F;
    }
}
