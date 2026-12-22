package mokiyoki.enhancedanimals.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mokiyoki.enhancedanimals.entity.EnhancedAxolotl;
import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.ModAnimators;
import mokiyoki.enhancedanimals.model.animation.ModelPartLinks;
import mokiyoki.enhancedanimals.model.animation.axolotl.AxolotlJoint;
import mokiyoki.enhancedanimals.model.animation.axolotl.AxolotlRig;
import mokiyoki.enhancedanimals.model.animation.debug.SkeletonRecorder;
import mokiyoki.enhancedanimals.model.modeldata.*;
import mokiyoki.enhancedanimals.model.util.ModelHelper;
import mokiyoki.enhancedanimals.model.modeldata.AnimalModelData;
import mokiyoki.enhancedanimals.model.modeldata.AxolotlModelData;
import mokiyoki.enhancedanimals.model.modeldata.AxolotlPhenotype;
import mokiyoki.enhancedanimals.model.modeldata.AxolotlTailLength;
import mokiyoki.enhancedanimals.model.modeldata.Phenotype;
import mokiyoki.enhancedanimals.model.util.WrappedModelPart;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@OnlyIn(Dist.CLIENT)
public class ModelEnhancedAxolotl<T extends EnhancedAxolotl> extends EnhancedAnimalModel<T> {
    protected WrappedModelPart theAxolotl;

    protected WrappedModelPart theHead;
    protected WrappedModelPart theGillsTop;
    protected WrappedModelPart theGillsLeft;
    protected WrappedModelPart theGillsRight;
    protected WrappedModelPart theBody;
    protected WrappedModelPart theLegFrontLeft;
    protected WrappedModelPart theLegFrontRight;
    protected WrappedModelPart theLegBackLeft;
    protected WrappedModelPart theLegBackRight;
    protected WrappedModelPart theTail;

    protected WrappedModelPart head;
    protected WrappedModelPart headLong;
    protected WrappedModelPart gillsTop;
    protected WrappedModelPart gillsLeft;
    protected WrappedModelPart gillsRight;
    protected WrappedModelPart body;
    protected WrappedModelPart bodyLong;
    protected WrappedModelPart bodyLongest;
    protected WrappedModelPart bodyFin;
    protected WrappedModelPart bodyFinLong;
    protected WrappedModelPart bodyFinLongest;
    protected WrappedModelPart tail12;
    protected WrappedModelPart tail13;
    protected WrappedModelPart tail14;
    protected WrappedModelPart tail15;
    protected WrappedModelPart tail16;
    protected WrappedModelPart legFrontRight;
    protected WrappedModelPart legFrontLeft;
    protected WrappedModelPart legBackLeft;
    protected WrappedModelPart legBackRight;
    protected WrappedModelPart collar;

    private AxolotlModelData axolotlModelData;
    private final ModelPartLinks partLinks;
    private int renderingEntityId = -1;

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition base = meshdefinition.getRoot().addOrReplaceChild("base", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition bHead = base.addOrReplaceChild("bHead", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
            base.addOrReplaceChild("bGillsT", CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, -1.0F));
            base.addOrReplaceChild("bGillsL", CubeListBuilder.create(), PartPose.offset(-4.0F, 2.0F, -1.0F));
            base.addOrReplaceChild("bGillsR", CubeListBuilder.create(), PartPose.offset(4.0F, 2.0F, -1.0F));
        PartDefinition bBody = base.addOrReplaceChild("bBody", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition bLegFrontLeft = base.addOrReplaceChild("bLegFL", CubeListBuilder.create(), PartPose.offset(-3.5F, 1.0F, -8.0F));
        PartDefinition bLegFrontRight = base.addOrReplaceChild("bLegFR", CubeListBuilder.create(), PartPose.offset(3.5F, 1.0F, -8.0F));
        PartDefinition bLegBackLeft = base.addOrReplaceChild("bLegBL", CubeListBuilder.create(), PartPose.offset(-3.5F, 1.0F, -1.0F));
        PartDefinition bLegBackRight = base.addOrReplaceChild("bLegBR", CubeListBuilder.create(), PartPose.offset(3.5F, 1.0F, -1.0F));
        PartDefinition bTail = base.addOrReplaceChild("bTail", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, 10.0F));

        bBody.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 12)
                .addBox(-4.0F, -4.0F, -2.0F, 8.0F, 4.0F, 4.0F)
                .texOffs(0, 22)
                .addBox(-4.0F, -10.0F, -2.0F, 8.0F, 6.0F, 4.0F),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bBody.addOrReplaceChild("bodyLong", CubeListBuilder.create()
                .texOffs(0, 12)
                .addBox(-4.0F, -6.0F, -2.0F, 8.0F, 6.0F, 4.0F)
                .texOffs(0, 22)
                .addBox(-4.0F, -12.0F, -2.0F, 8.0F, 6.0F, 4.0F),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bBody.addOrReplaceChild("bodyLongest", CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-4.0F, -6.0F, -2.0F, 8.0F, 6.0F, 4.0F)
                        .texOffs(0, 22)
                        .addBox(-4.0F, -14.0F, -2.0F, 8.0F, 8.0F, 4.0F),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );

        bHead.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-4.0F, -5.0F, -2.0F, 8.0F, 5.0F, 5.0F, new CubeDeformation(0.01F)),
                PartPose.rotation(Mth.HALF_PI, 0.0F, 0.0F)
        );
        bHead.addOrReplaceChild("headLong", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-4.0F, -6.0F, -2.0F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.01F)),
                PartPose.rotation(Mth.HALF_PI, 0.0F, 0.0F)
        );

        base.addOrReplaceChild("gillsT", CubeListBuilder.create()
                .texOffs(39, 0)
                .addBox(-5.0F, -5.0F, 0.0F, 10.0F, 5.0F, 0.0F),
                PartPose.ZERO
        );
        base.addOrReplaceChild("gillsL", CubeListBuilder.create()
                .texOffs(36, 0)
                .addBox(0.0F, -8.0F, 0.0F, 0.0F, 8.0F, 5.0F),
                PartPose.rotation(0.0F, -Mth.HALF_PI, 0.0F)
        );
        base.addOrReplaceChild("gillsR", CubeListBuilder.create()
                .texOffs(47, 0)
                .addBox(0.0F, -8.0F, -5.0F, 0.0F, 8.0F, 5.0F),
                PartPose.rotation(0.0F, -Mth.HALF_PI, 0.0F)
        );

        bLegFrontLeft.addOrReplaceChild("legFrontLeft", CubeListBuilder.create()
                        .texOffs(55, 2)
                        .addBox(-1.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F),
                PartPose.ZERO
        );
        bLegFrontRight.addOrReplaceChild("legFrontRight", CubeListBuilder.create()
                        .texOffs(55, 9)
                        .addBox(-2.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F),
                PartPose.ZERO
        );
        bLegBackLeft.addOrReplaceChild("legBackLeft", CubeListBuilder.create()
                        .texOffs(55, 16)
                        .addBox(-1.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F),
                PartPose.ZERO
        );
        bLegBackRight.addOrReplaceChild("legBackRight", CubeListBuilder.create()
                        .texOffs(55, 23)
                        .addBox(-2.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F),
                PartPose.ZERO
        );

        bBody.addOrReplaceChild("bodyFin", CubeListBuilder.create()
                        .mirror(true)
                        .texOffs(26, 9)
                        .addBox(0.01F, 0.0F, -5.0F, 0.0F, 9.0F, 5.0F)
                        .mirror(false)
                        .texOffs(26, 36)
                        .addBox(-0.01F, 0.0F, -5.0F, 0.0F, 9.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 10.0F, -Mth.HALF_PI, 0.0F, 0.0F)
        );

        bBody.addOrReplaceChild("bodyFinLong", CubeListBuilder.create()
                        .mirror(true)
                        .texOffs(26, 9)
                        .addBox(0.01F, 0.0F, -5.0F, 0.0F, 11.0F, 5.0F)
                        .mirror(false)
                        .texOffs(26, 36)
                        .addBox(-0.01F, 0.0F, -5.0F, 0.0F, 11.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 12.0F, -Mth.HALF_PI, 0.0F, 0.0F)
        );

        bBody.addOrReplaceChild("bodyFinLongest", CubeListBuilder.create()
                        .mirror(true)
                        .texOffs(26, 9)
                        .addBox(0.01F, 0.0F, -5.0F, 0.0F, 11.0F, 5.0F)
                        .addBox(0.01F, -2.0F, -5.0F, 0.0F, 2.0F, 5.0F)
                        .mirror(false)
                        .texOffs(26, 36)
                        .addBox(-0.01F, 0.0F, -5.0F, 0.0F, 11.0F, 5.0F)
                        .addBox(-0.01F, -2.0F, -5.0F, 0.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 12.0F, -Mth.HALF_PI, 0.0F, 0.0F)
        );

        bTail.addOrReplaceChild("tail12", CubeListBuilder.create()
                        .mirror(true)
                        .texOffs(26, -5)
                        .addBox(0.01F, -12.0F, -5.0F, 0.0F, 12.0F, 5.0F)
                        .mirror(false)
                        .texOffs(26, 20)
                        .addBox(-0.01F, -12.0F, -5.0F, 0.0F, 12.0F, 5.0F),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bTail.addOrReplaceChild("tail13", CubeListBuilder.create()
                        .mirror(true)
                        .texOffs(26, -5)
                        .addBox(0.01F, -13.0F, -5.0F, 0.0F, 13.0F, 5.0F)
                        .mirror(false)
                        .texOffs(26, 20)
                        .addBox(-0.01F, -13.0F, -5.0F, 0.0F, 13.0F, 5.0F),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bTail.addOrReplaceChild("tail14", CubeListBuilder.create()
                        .mirror(true)
                        .texOffs(26, -5)
                        .addBox(0.01F, -14.0F, -5.0F, 0.0F, 14.0F, 5.0F)
                        .mirror(false)
                        .texOffs(26, 20)
                        .addBox(-0.01F, -14.0F, -5.0F, 0.0F, 14.0F, 5.0F),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bTail.addOrReplaceChild("tail15", CubeListBuilder.create()
                        .mirror(true)
                        .texOffs(26, -5)
                        .addBox(0.01F, -15.0F, -5.0F, 0.0F, 15.0F, 5.0F)
                        .mirror(false)
                        .texOffs(26, 20)
                        .addBox(-0.01F, -15.0F, -5.0F, 0.0F, 15.0F, 5.0F),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bTail.addOrReplaceChild("tail16", CubeListBuilder.create()
                        .mirror(true)
                        .texOffs(26, -5)
                        .addBox(0.01F, -16.0F, -5.0F, 0.0F, 16.0F, 5.0F)
                        .mirror(false)
                        .texOffs(26, 20)
                        .addBox(-0.01F, -16.0F, -5.0F, 0.0F, 16.0F, 5.0F),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );

        base.addOrReplaceChild("collar", CubeListBuilder.create()
                        .texOffs(36, 57)
                        .addBox(-4.5F, -1.0F, -0.5F, 9, 2, 5)
                        .texOffs(35, 51)
                        .addBox(0.0F, -1.5F, 3.5F, 0,  3, 3)
                        .texOffs(12, 37)
                        .addBox(-1.5F, -1.5F, 5.0F, 3, 3, 3, new CubeDeformation(-0.5F)),
                PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -Mth.HALF_PI, 0.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    protected Function<ResourceLocation, RenderType> renderTypeFunction() {
        return RenderType::entityCutoutNoCull;
    }

    public ModelEnhancedAxolotl(ModelPart modelPart, Function<ResourceLocation, RenderType> renderType) {
        super(modelPart, renderType);
        ModelPart base = modelPart.getChild("base");
        this.theAxolotl = new WrappedModelPart(base, "base");
        ModelPart bHead = base.getChild("bHead");
        ModelPart bBody = base.getChild("bBody");
        ModelPart bLegFL = base.getChild("bLegFL");
        ModelPart bLegFR = base.getChild("bLegFR");
        ModelPart bLegBL = base.getChild("bLegBL");
        ModelPart bLegBR = base.getChild("bLegBR");
        ModelPart bTail = base.getChild("bTail");

        this.theHead = new WrappedModelPart(bHead, "bHead");
        this.theGillsTop = new WrappedModelPart("bGillsT", base);
        this.theGillsLeft = new WrappedModelPart("bGillsL", base);
        this.theGillsRight = new WrappedModelPart("bGillsR", base);
        this.theBody = new WrappedModelPart(bBody, "bBody");
        this.theLegFrontLeft = new WrappedModelPart(bLegFL, "bLegFL");
        this.theLegFrontRight = new WrappedModelPart(bLegFR, "bLegFR");
        this.theLegBackLeft = new WrappedModelPart(bLegBL, "bLegBL");
        this.theLegBackRight = new WrappedModelPart(bLegBR, "bLegBR");
        this.theTail = new WrappedModelPart(bTail, "bTail");

        this.head = new WrappedModelPart("head", bHead);
        this.headLong = new WrappedModelPart("headLong", bHead);
        this.gillsTop = new WrappedModelPart("gillsT", base);
        this.gillsLeft = new WrappedModelPart("gillsL", base);
        this.gillsRight = new WrappedModelPart("gillsR", base);
        this.body = new WrappedModelPart("body", bBody);
        this.bodyLong = new WrappedModelPart("bodyLong", bBody);
        this.bodyLongest = new WrappedModelPart("bodyLongest", bBody);
        this.bodyFin = new WrappedModelPart("bodyFin", bBody);
        this.bodyFinLong = new WrappedModelPart("bodyFinLong", bBody);
        this.bodyFinLongest = new WrappedModelPart("bodyFinLongest", bBody);
        this.tail12 = new WrappedModelPart("tail12", bTail);
        this.tail13 = new WrappedModelPart("tail13", bTail);
        this.tail14 = new WrappedModelPart("tail14", bTail);
        this.tail15 = new WrappedModelPart("tail15", bTail);
        this.tail16 = new WrappedModelPart("tail16", bTail);
        this.legFrontLeft = new WrappedModelPart("legFrontLeft", bLegFL);
        this.legFrontRight = new WrappedModelPart("legFrontRight", bLegFR);
        this.legBackLeft = new WrappedModelPart("legBackLeft", bLegBL);
        this.legBackRight = new WrappedModelPart("legBackRight", bLegBR);
        this.collar = new WrappedModelPart(base.getChild("collar"), "collar");

        this.theAxolotl.addChild(this.theBody);
        this.theBody.addChild(this.theHead);
        this.theAxolotl.addChild(this.theLegFrontLeft);
        this.theAxolotl.addChild(this.theLegFrontRight);
        this.theAxolotl.addChild(this.theLegBackLeft);
        this.theAxolotl.addChild(this.theLegBackRight);
        this.theBody.addChild(this.theTail);

        this.theHead.addChild(this.head);
        this.theHead.addChild(this.headLong);
        this.theHead.addChild(this.theGillsTop);
        this.theHead.addChild(this.theGillsLeft);
        this.theHead.addChild(this.theGillsRight);

        this.theGillsTop.addChild(this.gillsTop);
        this.theGillsLeft.addChild(this.gillsLeft);
        this.theGillsRight.addChild(this.gillsRight);

        this.theBody.addChild(this.body);
        this.theBody.addChild(this.bodyLong);
        this.theBody.addChild(this.bodyLongest);
        this.theBody.addChild(this.bodyFin);
        this.theBody.addChild(this.bodyFinLong);
        this.theBody.addChild(this.bodyFinLongest);

        this.theLegFrontLeft.addChild(this.legFrontLeft);
        this.theLegFrontRight.addChild(this.legFrontRight);
        this.theLegBackLeft.addChild(this.legBackLeft);
        this.theLegBackRight.addChild(this.legBackRight);

        this.theTail.addChild(this.tail12);
        this.theTail.addChild(this.tail13);
        this.theTail.addChild(this.tail14);
        this.theTail.addChild(this.tail15);
        this.theTail.addChild(this.tail16);

        this.theBody.addChild(this.collar);

        this.partLinks = new ModelPartLinks(AxolotlJoint.class)
                .bind(AxolotlJoint.ROOT, this.theAxolotl)
                .bind(AxolotlJoint.BODY, this.theBody)
                .bind(AxolotlJoint.HEAD, this.theHead)
                .bind(AxolotlJoint.GILLS_TOP, this.theGillsTop)
                .bind(AxolotlJoint.GILLS_LEFT, this.theGillsLeft)
                .bind(AxolotlJoint.GILLS_RIGHT, this.theGillsRight)
                .bind(AxolotlJoint.LEG_FRONT_LEFT, this.theLegFrontLeft)
                .bind(AxolotlJoint.LEG_FRONT_RIGHT, this.theLegFrontRight)
                .bind(AxolotlJoint.LEG_BACK_LEFT, this.theLegBackLeft)
                .bind(AxolotlJoint.LEG_BACK_RIGHT, this.theLegBackRight)
                .bind(AxolotlJoint.TAIL, this.theTail);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        if (this.axolotlModelData != null && this.axolotlModelData.getPhenotype()!=null) {
            AxolotlPhenotype axolotl = this.axolotlModelData.getPhenotype();

            for (WrappedModelPart part : this.theTail.children) {
                part.show(false);
            }

            this.tail12.modelPart.visible = false;
            this.tail13.modelPart.visible = false;
            this.tail14.modelPart.visible = false;
            this.tail15.modelPart.visible = false;
            this.tail16.modelPart.visible = false;

            if (axolotl.isLong) {
                this.head.modelPart.visible = false;
                this.body.modelPart.visible = false;
                this.bodyFin.modelPart.visible = false;
                this.headLong.modelPart.visible = true;
                switch (axolotl.tailLength) {
                    case EXTRALONG -> {
                        this.bodyFinLongest.modelPart.visible = true;
                        this.bodyLongest.modelPart.visible = true;
                        this.bodyFinLong.modelPart.visible = false;
                        this.bodyLong.modelPart.visible = false;
                        this.tail16.modelPart.visible = true;
                    }
                    case LONG -> {
                        this.bodyFinLong.modelPart.visible = true;
                        this.bodyLong.modelPart.visible = true;
                        this.bodyFinLongest.modelPart.visible = false;
                        this.bodyLongest.modelPart.visible = false;
                        this.tail15.modelPart.visible = true;
                    }
                    default -> {
                        this.bodyFinLong.modelPart.visible = true;
                        this.bodyLong.modelPart.visible = true;
                        this.bodyFinLongest.modelPart.visible = false;
                        this.bodyLongest.modelPart.visible = false;
                        this.tail14.modelPart.visible = true;
                    }
                }
            } else {
                this.head.modelPart.visible = true;
                this.body.modelPart.visible = true;
                this.bodyFin.modelPart.visible = true;
                this.headLong.modelPart.visible = false;
                this.bodyLong.modelPart.visible = false;
                this.bodyLongest.modelPart.visible = false;
                this.bodyFinLong.modelPart.visible = false;
                this.bodyFinLongest.modelPart.visible = false;
                switch (axolotl.tailLength) {
                    case EXTRALONG -> this.tail14.modelPart.visible = true;
                    case LONG -> this.tail13.modelPart.visible = true;
                    default -> this.tail12.modelPart.visible = true;
                }
            }

            this.theLegFrontLeft.show();
            this.theLegFrontRight.show();
            this.theLegBackLeft.show();
            this.theLegBackRight.show();

            if (axolotlModelData.growthAmount < 1.0F) {
                if (axolotlModelData.growthAmount < 0.3F) {
                    if (axolotlModelData.growthAmount < 0.15F) {
                        this.theLegFrontLeft.hide();
                        this.theLegFrontRight.hide();
                        this.theLegBackLeft.hide();
                        this.theLegBackRight.hide();
                    } else {
                        this.theLegBackLeft.hide();
                        this.theLegBackRight.hide();
                    }
                }
            }

            float size = ((1.0F + (axolotlModelData.growthAmount * 3.0F))*0.25F) * axolotlModelData.size;
            float headSize = 1.0F + (1.0F-axolotlModelData.growthAmount)*0.5F;

            Map<String, List<Float>> mapOfScale = new HashMap<>();
            mapOfScale.put("bHead", ModelHelper.createScalings(headSize, headSize, headSize, 0.0F, 0.0F, 0.0F));

            poseStack.pushPose();
            poseStack.scale(size, size, size);
            poseStack.translate(0.0F, -1.5F + 1.5F/(size), 0.0F);

            AnimationInstance<AxolotlRig> instance = this.axolotlModelData.animationInstance();
            if (instance != null) {
                SkeletonRecorder.begin(this.renderingEntityId, this.partLinks, instance.body());
            }
            gaRender(this.theAxolotl, axolotlModelData.growthAmount == 1.0F ? null : mapOfScale, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            SkeletonRecorder.end();

            poseStack.popPose();
        }
    }

    @Override
    public void setupAnim(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.axolotlModelData = getCreateAxolotlModelData(entityIn);
        if (this.axolotlModelData == null || this.axolotlModelData.getPhenotype() == null) {
            return;
        }

        AnimationInstance<AxolotlRig> instance = this.axolotlModelData.animationInstance();
        if (instance == null) {
            instance = new AnimationInstance<>(new AxolotlRig(), entityIn.getUUID().getLeastSignificantBits());
            this.axolotlModelData.setAnimationInstance(instance);
        }

        AxolotlRig body = instance.body();
        body.update(entityIn, this.axolotlModelData);
        ModAnimators.AXOLOTL.get().animate(instance, this.partLinks, entityIn, ageInTicks, limbSwing, limbSwingAmount, netHeadYaw, headPitch, !body.noAi);
        this.renderingEntityId = entityIn.getId();
    }

    private AxolotlModelData getCreateAxolotlModelData(T enhancedAxolotl) {
        return (AxolotlModelData) getCreateAnimalModelData(enhancedAxolotl);
    }

    @Override
    protected void setInitialModelData(T enhancedAxolotl) {
        AxolotlModelData axolotlModelData = new AxolotlModelData();
        setBaseInitialModelData(axolotlModelData, enhancedAxolotl);
    }

    @Override
    protected void additionalModelDataInfo(AnimalModelData animalModelData, T enhancedAxolotl) {
        ((AxolotlModelData)animalModelData).hasEggs = enhancedAxolotl.hasEgg();
    }

    @Override
    protected Phenotype createPhenotype(T enhancedAxolotl) {
        return new AxolotlPhenotype(enhancedAxolotl.getGenes());
    }




}
