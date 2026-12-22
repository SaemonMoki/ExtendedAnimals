package mokiyoki.enhancedanimals.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mokiyoki.enhancedanimals.entity.EnhancedLlama;
import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.ModAnimators;
import mokiyoki.enhancedanimals.model.animation.ModelPartLinks;
import mokiyoki.enhancedanimals.model.animation.debug.SkeletonRecorder;
import mokiyoki.enhancedanimals.model.animation.llama.LlamaJoint;
import mokiyoki.enhancedanimals.model.animation.llama.LlamaRig;
import mokiyoki.enhancedanimals.model.animation.llama.LlamaState;
import mokiyoki.enhancedanimals.model.modeldata.AnimalModelData;
import mokiyoki.enhancedanimals.model.modeldata.LlamaModelData;
import mokiyoki.enhancedanimals.model.modeldata.LlamaPhenotype;
import mokiyoki.enhancedanimals.model.modeldata.Phenotype;
import mokiyoki.enhancedanimals.model.modeldata.SaddleType;
import mokiyoki.enhancedanimals.model.util.ModelHelper;
import mokiyoki.enhancedanimals.model.util.WrappedModelPart;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class ModelEnhancedLlama<T extends EnhancedLlama> extends EnhancedAnimalModel<T> {
    private static final List<Float> SADDLE_SCALE = ModelHelper.createScalings(0.875F, 0.875F, 0.875F, 0.0F, -0.00875F, -0.005F);
    private static final List<Float>[] COLLAR_SCALE = new List[] {
            ModelHelper.createScalings(1.0F, 1.0F, 0.9F, 0.0F, 0.0F, 0.005F),
            ModelHelper.createScalings(1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F),
            ModelHelper.createScalings(1.125F, 1.0F, 1.125F, 0.0F, 0.0F, -0.00625F),
            ModelHelper.createScalings(1.125F, 1.0F, 1.25F, 0.0F, 0.0F, -0.0125F),
            ModelHelper.createScalings(1.25F, 1.0F, 1.3F, 0.0F, 0.0F, -0.015F)
    };
    private static final List<Float>[] COLLAR_HARDWARE_SCALE = new List[] {
            ModelHelper.createScalings(1.0F, 1.0F, 1.111111F, 0.0F, 0.0F, 0.02F),
            ModelHelper.createScalings(1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F),
            ModelHelper.createScalings(0.888888F, 1.0F, 0.892857F, 0.0F, 0.0F, -0.02F),
            ModelHelper.createScalings(0.888888F, 1.0F, 0.869565F, 0.0F, 0.0F, -0.029F),
            ModelHelper.createScalings(0.8F, 1.0F, 0.769231F, 0.0F, 0.0F, -0.0565F)
    };
    protected WrappedModelPart theLlama;

    protected WrappedModelPart theHead;
    protected WrappedModelPart theEarLeft;
    protected WrappedModelPart theEarRight;
    protected WrappedModelPart theNeck;
    protected WrappedModelPart theBody;
    protected WrappedModelPart theShoulderFrontLeft;
    protected WrappedModelPart theShoulderFrontRight;
    protected WrappedModelPart theHipBackLeft;
    protected WrappedModelPart theHipBackRight;
    protected WrappedModelPart theLegFrontLeft;
    protected WrappedModelPart theLegBottomFrontLeft;
    protected WrappedModelPart theToeFrontLeft;
    protected WrappedModelPart theLegFrontRight;
    protected WrappedModelPart theLegBottomFrontRight;
    protected WrappedModelPart theToeFrontRight;
    protected WrappedModelPart theLegBackLeft;
    protected WrappedModelPart theLegBottomBackLeft;
    protected WrappedModelPart theToeBackLeft;
    protected WrappedModelPart theLegBackRight;
    protected WrappedModelPart theLegBottomBackRight;
    protected WrappedModelPart theToeBackRight;
    protected WrappedModelPart theTail;

    protected WrappedModelPart head;
    protected WrappedModelPart nose;
    protected WrappedModelPart jaw;

    protected WrappedModelPart earLeft;
    protected WrappedModelPart earTopLeft;

    protected WrappedModelPart earRight;
    protected WrappedModelPart earTopRight;

    protected WrappedModelPart neck;
    protected WrappedModelPart neckWool1;
    protected WrappedModelPart neckWool2;
    protected WrappedModelPart neckWool3;
    protected WrappedModelPart neckWool4;
    protected WrappedModelPart neckWool5;

    protected WrappedModelPart body;
    protected WrappedModelPart bodyWool1;
    protected WrappedModelPart bodyWool2;
    protected WrappedModelPart bodyWool3;
    protected WrappedModelPart bodyWool4;
    protected WrappedModelPart bodyWool5;

    private WrappedModelPart legFrontLeft;
    private WrappedModelPart legFrontRight;
    private WrappedModelPart legBackLeft;
    private WrappedModelPart legBackRight;

    private WrappedModelPart legBottomFrontLeft;
    private WrappedModelPart legBottomFrontRight;
    private WrappedModelPart legBottomBackLeft;
    private WrappedModelPart legBottomBackRight;

    private WrappedModelPart legWool1FrontLeft;
    private WrappedModelPart legWool1FrontRight;
    private WrappedModelPart legWool1BackLeft;
    private WrappedModelPart legWool1BackRight;
    private WrappedModelPart legWool2FrontLeft;
    private WrappedModelPart legWool2FrontRight;
    private WrappedModelPart legWool2BackLeft;
    private WrappedModelPart legWool2BackRight;
    private WrappedModelPart legWool3FrontLeft;
    private WrappedModelPart legWool3FrontRight;
    private WrappedModelPart legWool3BackLeft;
    private WrappedModelPart legWool3BackRight;
    private WrappedModelPart legWool4FrontLeft;
    private WrappedModelPart legWool4FrontRight;
    private WrappedModelPart legWool4BackLeft;
    private WrappedModelPart legWool4BackRight;

    private WrappedModelPart toeFrontLeftInner;
    private WrappedModelPart toeFrontLeftOuter;
    private WrappedModelPart toeFrontRightInner;
    private WrappedModelPart toeFrontRightOuter;
    private WrappedModelPart toeBackLeftInner;
    private WrappedModelPart toeBackLeftOuter;
    private WrappedModelPart toeBackRightInner;
    private WrappedModelPart toeBackRightOuter;

    private WrappedModelPart tail0;
    private WrappedModelPart tail1;
    private WrappedModelPart tail2;
    private WrappedModelPart tail3;
    private WrappedModelPart tail4;

    private WrappedModelPart blanketH;
    private WrappedModelPart blanket0;
    private WrappedModelPart blanket1;
    private WrappedModelPart blanket2;
    private WrappedModelPart blanket3;
    private WrappedModelPart blanket4;
    private WrappedModelPart blanket5;

    private LlamaModelData llamaModelData;
    private final ModelPartLinks partLinks;
    private int renderingEntityId = -1;

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition base = meshdefinition.getRoot().addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition bLlama = base.addOrReplaceChild("bLlama", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, -6.0F));
        PartDefinition bBody = bLlama.addOrReplaceChild("bBody", CubeListBuilder.create(), PartPose.offset(0.0F, -10.0F, 0.0F));
        PartDefinition bNeck = bBody.addOrReplaceChild("bNeck", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, -1.0F));
        PartDefinition bHead = bNeck.addOrReplaceChild("bHead", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, 0.0F));
        PartDefinition bEarLeft = bHead.addOrReplaceChild("bEarL", CubeListBuilder.create(), PartPose.offset(-1.0F, -6.0F, 1.0F));
        PartDefinition bEarRight = bHead.addOrReplaceChild("bEarR", CubeListBuilder.create(), PartPose.offset(1.0F, -6.0F, 1.0F));
        bLlama.addOrReplaceChild("bShoulderFL", CubeListBuilder.create(), PartPose.offset(4.5F, -6.0F, 1.5F));
        bLlama.addOrReplaceChild("bShoulderFR", CubeListBuilder.create(), PartPose.offset(-4.5F, -6.0F, 1.5F));
        bLlama.addOrReplaceChild("bHipBL", CubeListBuilder.create(), PartPose.offset(4.5F, -4.0F, 16.5F));
        bLlama.addOrReplaceChild("bHipBR", CubeListBuilder.create(), PartPose.offset(-4.5F, -4.0F, 16.5F));
        PartDefinition bLegFrontLeft = bLlama.addOrReplaceChild("bLegFL", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
            bLlama.addOrReplaceChild("bLegBFL", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition bLegFrontRight = bLlama.addOrReplaceChild( "bLegFR", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
            bLlama.addOrReplaceChild( "bLegBFR", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition bLegBackLeft = bLlama.addOrReplaceChild("bLegBL", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.0F));
            bLlama.addOrReplaceChild("bLegBBL", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition bLegBackRight = bLlama.addOrReplaceChild("bLegBR", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.0F));
            bLlama.addOrReplaceChild("bLegBBR", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition bToeFrontLeft = bLegFrontLeft.addOrReplaceChild("bToeFL", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.5F));
        PartDefinition bToeFrontRight = bLegFrontRight.addOrReplaceChild("bToeFR", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.5F));
        PartDefinition bToeBackLeft = bLegBackLeft.addOrReplaceChild("bToeBL", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.5F));
        PartDefinition bToeBackRight = bLegBackRight.addOrReplaceChild("bToeBR", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.5F));
        PartDefinition bTail = bBody.addOrReplaceChild("bTail", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 16.0F));

        bHead.addOrReplaceChild("eyes", CubeListBuilder.create()
                        .texOffs(22, 3)
                        .addBox(2.0F, -1.0F, -6.0F, 2, 2, 1, new CubeDeformation(0.01F))
                        .texOffs(0, 3)
                        .addBox(-4.0F, -1.0F, -6.0F, 2, 2, 1, new CubeDeformation(0.01F)),
                PartPose.offset(0.0F, -4.0F, 3.0F)
        );
        bHead.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -6.0F, -3.0F, 8, 6, 6),
                PartPose.ZERO
        );
        bHead.addOrReplaceChild("nose", CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-2.0F, -4.0F, -7.0F, 4, 4, 4),
                PartPose.ZERO
        );

        bEarLeft.addOrReplaceChild("earL", CubeListBuilder.create()
                        .texOffs(54, 0)
                        .addBox(-3.0F, -3.0F, -2.0F, 3, 3, 2),
                PartPose.ZERO
        );
        bEarLeft.addOrReplaceChild("earTL", CubeListBuilder.create()
                        .texOffs(74, 0)
                        .addBox(-3.0F, -1.0F, -2.0F, 3, 1, 2),
                PartPose.offset(0.0F, -3.0F, 0.0F)
        );

        bEarRight.addOrReplaceChild("earR", CubeListBuilder.create()
                        .texOffs(44, 0)
                        .addBox(0.0F, -3.0F, -2.0F, 3, 3, 2),
                PartPose.ZERO
        );
        bEarRight.addOrReplaceChild("earTR", CubeListBuilder.create()
                        .texOffs(64, 0)
                        .addBox(0.0F, -1.0F, -2.0F, 3, 1, 2),
                PartPose.offset(0.0F, -3.0F, 0.0F)
        );

        bNeck.addOrReplaceChild("neck0", CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-4.0F, -9.0F, -1.1F, 8, 12, 6, new CubeDeformation(-1.0F)),
                PartPose.ZERO
        );
        bNeck.addOrReplaceChild("neck1", CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-4.0F, -8.0F, -2.0F, 8, 12, 6),
                PartPose.ZERO
        );
        bNeck.addOrReplaceChild("neck2", CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-4.0F, -8.5F, -2.0F, 8, 12, 6, new CubeDeformation(0.5F)),
                PartPose.ZERO
        );
        bNeck.addOrReplaceChild("neck3", CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-4.0F, -7.5F, -2.0F, 8, 12, 6, new CubeDeformation(1.0F)),
                PartPose.ZERO
        );
        bNeck.addOrReplaceChild("neck4", CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-4.0F, -7.0F, -2.0F, 8, 12, 6, new CubeDeformation(1.5F)),
                PartPose.ZERO
        );
        bNeck.addOrReplaceChild("neck5", CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-4.0F, -6.5F, -2.0F, 8, 12, 6, new CubeDeformation(2.0F)),
                PartPose.ZERO
        );

        bBody.addOrReplaceChild("body0", CubeListBuilder.create()
                        .texOffs(0, 39)
                        .addBox(-6.0F, 1.0F, 0.0F, 12, 10, 18, new CubeDeformation(-1.0F)),
                PartPose.ZERO
        );
        bBody.addOrReplaceChild("body1", CubeListBuilder.create()
                        .texOffs(0, 39)
                        .addBox(-6.0F, 0.0F, 0.0F, 12, 10, 18),
                PartPose.ZERO
        );
        bBody.addOrReplaceChild("body2", CubeListBuilder.create()
                        .texOffs(0, 39)
                        .addBox(-6.0F, 0.0F, 0.0F, 12, 10, 18, new CubeDeformation(0.501F)),
                PartPose.ZERO
        );
        bBody.addOrReplaceChild("body3", CubeListBuilder.create()
                        .texOffs(0, 39)
                        .addBox(-6.0F, 0.0F, 0.0F, 12, 10, 18, new CubeDeformation(1.001F)),
                PartPose.ZERO
        );
        bBody.addOrReplaceChild("body4", CubeListBuilder.create()
                        .texOffs(0, 39)
                        .addBox(-6.0F, 0.0F, 0.0F, 12, 10, 18, new CubeDeformation(1.501F)),
                PartPose.ZERO
        );
        bBody.addOrReplaceChild("body5", CubeListBuilder.create()
                        .texOffs(0, 39)
                        .addBox(-6.0F, 0.0F, 0.0F, 12, 10, 18, new CubeDeformation(2.001F)),
                PartPose.ZERO
        );

        bLegFrontLeft.addOrReplaceChild("legFL", CubeListBuilder.create()
                        .texOffs(0, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 6, 3, new CubeDeformation(0.01F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );
        bLegFrontLeft.addOrReplaceChild("legBFL", CubeListBuilder.create()
                        .texOffs(0, 88)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegFrontLeft.addOrReplaceChild("legFL1", CubeListBuilder.create()
                        .texOffs(0, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 7, 3, new CubeDeformation(0.5F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );
        bLegFrontLeft.addOrReplaceChild("legFL2", CubeListBuilder.create()
                        .texOffs(0, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 7, 3, new CubeDeformation(1.0F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );
        bLegFrontLeft.addOrReplaceChild("legFL3", CubeListBuilder.create()
                        .texOffs(0, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 7, 3, new CubeDeformation(1.5F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );
        bLegFrontLeft.addOrReplaceChild("legFL4", CubeListBuilder.create()
                        .texOffs(0, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 7, 3, new CubeDeformation(2.0F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );

        bLegFrontRight.addOrReplaceChild("legFR", CubeListBuilder.create()
                        .texOffs(12, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 6, 3, new CubeDeformation(0.01F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );
        bLegFrontRight.addOrReplaceChild("legBFR", CubeListBuilder.create()
                        .texOffs(12, 88)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegFrontRight.addOrReplaceChild("legFR1", CubeListBuilder.create()
                        .texOffs(12, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 7, 3, new CubeDeformation(0.5F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );
        bLegFrontRight.addOrReplaceChild("legFR2", CubeListBuilder.create()
                        .texOffs(12, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 7, 3, new CubeDeformation(1.0F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );
        bLegFrontRight.addOrReplaceChild("legFR3", CubeListBuilder.create()
                        .texOffs(12, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 7, 3, new CubeDeformation(1.5F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );
        bLegFrontRight.addOrReplaceChild("legFR4", CubeListBuilder.create()
                        .texOffs(12, 68)
                        .addBox(0.0F, 0.0F, -3.0F, 3, 7, 3, new CubeDeformation(2.0F)),
                PartPose.offset(-1.5F, 0.0F, 1.5F)
        );

        bLegBackLeft.addOrReplaceChild("legBL", CubeListBuilder.create()
                        .texOffs(0, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 6, 3, new CubeDeformation(0.01F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackLeft.addOrReplaceChild("legBBL", CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackLeft.addOrReplaceChild("legBL1", CubeListBuilder.create()
                        .texOffs(0, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 7, 3, new CubeDeformation(0.5F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackLeft.addOrReplaceChild("legBL2", CubeListBuilder.create()
                        .texOffs(0, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 7, 3, new CubeDeformation(1.0F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackLeft.addOrReplaceChild("legBL3", CubeListBuilder.create()
                        .texOffs(0, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 7, 3, new CubeDeformation(1.5F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackLeft.addOrReplaceChild("legBL4", CubeListBuilder.create()
                        .texOffs(0, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 7, 3, new CubeDeformation(2.0F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );

        bLegBackRight.addOrReplaceChild("legBR", CubeListBuilder.create()
                        .texOffs(12, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 6, 3, new CubeDeformation(0.01F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackRight.addOrReplaceChild("legBBR", CubeListBuilder.create()
                        .texOffs(12, 96)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackRight.addOrReplaceChild("legBR1", CubeListBuilder.create()
                        .texOffs(12, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 7, 3, new CubeDeformation(0.5F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackRight.addOrReplaceChild("legBR2", CubeListBuilder.create()
                        .texOffs(12, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 7, 3, new CubeDeformation(1.0F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackRight.addOrReplaceChild("legBR3", CubeListBuilder.create()
                        .texOffs(12, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 7, 3, new CubeDeformation(1.5F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );
        bLegBackRight.addOrReplaceChild("legBR4", CubeListBuilder.create()
                        .texOffs(12, 78)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 7, 3, new CubeDeformation(2.0F)),
                PartPose.offset(-1.5F, 0.0F, -1.5F)
        );

        bToeFrontLeft.addOrReplaceChild("toeOFL", CubeListBuilder.create()
                        .texOffs(62, 70)
                        .addBox(-3.0F, 0.0F, -4.0F, 3, 3, 4, new CubeDeformation(-0.75F)),
                PartPose.offset(0.5F, 0.0F, 0.0F)
        );
        bToeFrontLeft.addOrReplaceChild("toeIFL", CubeListBuilder.create()
                        .texOffs(80, 70)
                        .addBox(0.0F, 0.0F, -4.0F, 3, 3, 4, new CubeDeformation(-0.75F)),
                PartPose.offset(-0.5F, 0.0F, 0.0F)
        );

        bToeFrontRight.addOrReplaceChild("toeOFR", CubeListBuilder.create()
                        .texOffs(26, 70)
                        .addBox(0.0F, 0.0F, -4.0F, 3, 3, 4, new CubeDeformation(-0.75F)),
                PartPose.offset(-0.5F, 0.0F, 0.0F)
        );
        bToeFrontRight.addOrReplaceChild("toeIFR", CubeListBuilder.create()
                        .texOffs(44, 70)
                        .addBox(-3.0F, 0.0F, -4.0F, 3, 3, 4, new CubeDeformation(-0.75F)),
                PartPose.offset(0.5F, 0.0F, 0.0F)
        );

        bToeBackLeft.addOrReplaceChild("toeOBL", CubeListBuilder.create()
                        .texOffs(62, 84)
                        .addBox(-3.0F, 0.0F, -4.0F, 3, 3, 4, new CubeDeformation(-0.75F)),
                PartPose.offset(0.5F, 0.0F, 0.0F)
        );
        bToeBackLeft.addOrReplaceChild("toeIBL", CubeListBuilder.create()
                        .texOffs(80, 84)
                        .addBox(0.0F, 0.0F, -4.0F, 3, 3, 4, new CubeDeformation(-0.75F)),
                PartPose.offset(-0.5F, 0.0F, 0.0F)
        );

        bToeBackRight.addOrReplaceChild("toeOBR", CubeListBuilder.create()
                        .texOffs(26, 84)
                        .addBox(0.0F, 0.0F, -4.0F, 3, 3, 4, new CubeDeformation(-0.75F)),
                PartPose.offset(-0.5F, 0.0F, 0.0F)
        );
        bToeBackRight.addOrReplaceChild("toeIBR", CubeListBuilder.create()
                        .texOffs(44, 84)
                        .addBox(-3.0F, 0.0F, -4.0F, 3, 3, 4, new CubeDeformation(-0.75F)),
                PartPose.offset(0.5F, 0.0F, 0.0F)
        );

        bTail.addOrReplaceChild("tail0", CubeListBuilder.create()
                        .texOffs(42, 39)
                        .addBox(-3.0F, -2.0F, 0.0F, 6, 6, 6),
                PartPose.ZERO
        );
        bTail.addOrReplaceChild("tail1", CubeListBuilder.create()
                        .texOffs(42, 39)
                        .addBox(-3.0F, -1.75F, 0.25F, 6, 6, 6, new CubeDeformation(0.25F)),
                PartPose.ZERO
        );
        bTail.addOrReplaceChild("tail2", CubeListBuilder.create()
                        .texOffs(42, 39)
                        .addBox(-3.0F, -1.5F, 0.5F, 6, 6, 6, new CubeDeformation(0.5F)),
                PartPose.ZERO
        );
        bTail.addOrReplaceChild("tail3", CubeListBuilder.create()
                        .texOffs(42, 39)
                        .addBox(-3.0F, -1.25F, 0.75F, 6, 6, 6, new CubeDeformation(0.75F)),
                PartPose.ZERO
        );
        bTail.addOrReplaceChild("tail4", CubeListBuilder.create()
                        .texOffs(42, 39)
                        .addBox(-3.0F, -0.75F, 1.25F, 6, 6, 6, new CubeDeformation(1.25F)),
                PartPose.ZERO
        );


        /**
         * Equipment stuff
         */

        PartDefinition bBlanket = base.addOrReplaceChild("bBlanket", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        bBlanket.addOrReplaceChild("blanketH", CubeListBuilder.create()
                        .texOffs(28, 8)
                        .addBox(-4.0F, -6.0F, -3.0F, 8, 10, 6, new CubeDeformation(0.505F)),
                PartPose.ZERO
        );
        bBlanket.addOrReplaceChild("blanket0", CubeListBuilder.create()
                        .texOffs(28, 23)
                        .addBox(-4.0F, -2.0F, -1.1F, 8, 10, 6, new CubeDeformation(0.01F)),
                PartPose.ZERO
        );
        bBlanket.addOrReplaceChild("blanket1", CubeListBuilder.create()
                        .texOffs(28, 23)
                        .addBox(-4.0F, -3.75F, -2.0F, 8, 10, 6, new CubeDeformation(0.51F)),
                PartPose.ZERO
        );
        bBlanket.addOrReplaceChild("blanket2", CubeListBuilder.create()
                        .texOffs(28, 23)
                        .addBox(-4.0F, -2.25F, -2.0F, 8, 10, 6, new CubeDeformation(0.75F)),
                PartPose.ZERO
        );
        bBlanket.addOrReplaceChild("blanket3", CubeListBuilder.create()
                        .texOffs(28, 23)
                        .addBox(-4.0F, -3.7F, -2.0F, 8, 10, 6, new CubeDeformation(1.2F)),
                PartPose.ZERO
        );
        bBlanket.addOrReplaceChild("blanket4", CubeListBuilder.create()
                        .texOffs(28, 23)
                        .addBox(-4.0F, -3.1F, -2.0F, 8, 10, 6, new CubeDeformation(1.6F)),
                PartPose.ZERO
        );
        bBlanket.addOrReplaceChild("blanket5", CubeListBuilder.create()
                        .texOffs(28,23)
                        .addBox(-4.0F, -2.55F, -2.0F, 8, 10, 6, new CubeDeformation(2.05F)),
                PartPose.ZERO
        );

        base.addOrReplaceChild("chestL", CubeListBuilder.create()
                        .texOffs(74, 44)
                        .addBox(0.0F, 0.0F, 0.0F, 8, 8, 3),
                PartPose.offsetAndRotation(-8.0F, -8.0F, 16.0F, 0.0F, Mth.HALF_PI, 0.0F)
        );
        base.addOrReplaceChild("chestR", CubeListBuilder.create()
                        .texOffs(74, 57)
                        .addBox(0.0F, 0.0F, -3.0F, 8, 8, 3),
                PartPose.offset(0.0F, 0.0F, 16.0F)
        );

        base.addOrReplaceChild("collar", CubeListBuilder.create()
                        .texOffs(88, 84)
                        .addBox(-5.0F, -4.5F, -3.0F, 10, 2, 8),
                PartPose.ZERO
        );
        base.addOrReplaceChild("collarH", CubeListBuilder.create()
                        .texOffs(127, 88)
                        .addBox(0.0F, -5.0F, -5.0F, 0, 3, 3)
                        .texOffs(116, 84)
                        .addBox(-1.5F, -2.5F, -5.75F, 3, 3, 3),
                PartPose.ZERO
        );
        base.addOrReplaceChild("bridle", CubeListBuilder.create()
                        .texOffs(0, 112)
                        .addBox(-8.0F, -9.05F, -6.0F, 16, 12, 12, new CubeDeformation(-3.8F, -2.8F, -2.8F)),
                PartPose.ZERO
        );
        base.addOrReplaceChild("bridleN", CubeListBuilder.create()
                        .texOffs(0, 96)
                        .addBox(-4.0F, -6.0F, -9.0F, 8, 8, 8, new CubeDeformation(-1.8F)),
                PartPose.ZERO
        );

        base.addOrReplaceChild("saddle", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 8.0F));
        base.addOrReplaceChild("saddleW", CubeListBuilder.create()
                        .texOffs(146, 0)
                        .addBox(-5.0F, -2.0F, -5.0F, 10, 2, 13)
                        .texOffs(146, 15)
                        .addBox(-4.0F, -3.0F, 5.0F, 8, 2, 4)
                        .texOffs(222, 15)
                        .addBox(-3.5F, -4.0F, 8.0F, 7, 2, 2),
                PartPose.offset(0.0F, 0.0F, 8.0F)
        );
        base.addOrReplaceChild("saddleE", CubeListBuilder.create()
                        .texOffs(147, 1)
                        .addBox(-5.0F, -1.0F, -4.0F, 10, 2, 12)
                        .texOffs(146, 15)
                        .addBox(-4.0F, -1.5F, 5.0F, 8, 2, 4)
                        .texOffs(222, 15)
                        .addBox(-3.5F, -2.0F, 7.5F, 7, 2, 2),
                PartPose.offset(0.0F, 0.0F, 8.0F)
        );
        base.addOrReplaceChild("saddleH", CubeListBuilder.create()
                        .texOffs(170, 19)
                        .addBox(-4.0F, -2.0F, -3.0F, 8, 2, 3),
                PartPose.ZERO
        );
        base.addOrReplaceChild("saddleP", CubeListBuilder.create()
                        .texOffs(179, 0)
                        .addBox(-1.0F, -3.0F, -2.0F, 2, 4, 2, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0.0F, -1.5F, -0.5F, -0.2F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("saddleL", CubeListBuilder.create()
                        .texOffs(170, 49)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 4, 8),
                PartPose.ZERO
        );
        base.addOrReplaceChild("saddleR", CubeListBuilder.create()
                        .texOffs(170, 61)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 4, 8),
                PartPose.ZERO
        );
        base.addOrReplaceChild("stirrupWL", CubeListBuilder.create()
                        .texOffs(184, 24)
                        .addBox(0.0F, 0.0F, 0.0F, 0, 10, 4),
                PartPose.offset(0.0F, 0.0F, -3.5F)
        );
        base.addOrReplaceChild("stirrupWR", CubeListBuilder.create()
                        .texOffs(184, 24)
                        .addBox(0.0F, 0.0F, 0.0F, 0, 10, 4),
                PartPose.offset(0.0F, 0.0F, -3.5F)
        );
        base.addOrReplaceChild("stirrupNL", CubeListBuilder.create()
                        .texOffs(185, 27)
                        .addBox(-1.0F, 0.0F, 0.0F, 1, 10, 1),
                PartPose.ZERO
        );
        base.addOrReplaceChild("stirrupNR", CubeListBuilder.create()
                        .texOffs(187, 27)
                        .addBox(0.0F, 0.0F, 0.0F, 1, 10, 1),
                PartPose.ZERO
        );
        base.addOrReplaceChild("stirrup", CubeListBuilder.create()
                        .texOffs(146, 0)
                        .addBox(-0.5F, 9.5F, -1.0F, 1, 1, 1)
                        .texOffs(150, 0)
                        .addBox(-0.5F, 9.5F, 1.0F, 1, 1, 1)
                        .texOffs(146, 2)
                        .addBox(-0.5F, 10.5F, -1.5F, 1, 3, 1)
                        .texOffs(150, 2)
                        .addBox(-0.5F, 10.5F, 1.5F, 1, 3, 1)
                        .texOffs(147, 7)
                        .addBox(-0.5F, 12.5F, -0.5F, 1, 1, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("saddlePad", CubeListBuilder.create()
                        .texOffs(130, 24)
                        .addBox(-8.0F, -1.0F, -6.0F, 16, 10, 15, new CubeDeformation(-1.0F)),
                PartPose.ZERO
        );

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public ModelEnhancedLlama(ModelPart modelPart) {
        super(modelPart);
        ModelPart base = modelPart.getChild("base");
        ModelPart bLlama = base.getChild("bLlama");
        ModelPart bBody = bLlama.getChild("bBody");
        ModelPart bNeck = bBody.getChild("bNeck");
        ModelPart bHead = bNeck.getChild("bHead");
        ModelPart bEarLeft = bHead.getChild("bEarL");
        ModelPart bEarRight = bHead.getChild("bEarR");
        ModelPart bLegFL = bLlama.getChild("bLegFL");
        ModelPart bLegFR = bLlama.getChild("bLegFR");
        ModelPart bLegBL = bLlama.getChild("bLegBL");
        ModelPart bLegBR = bLlama.getChild("bLegBR");
        ModelPart bToeBL = bLegBL.getChild("bToeBL");
        ModelPart bToeFL = bLegFL.getChild("bToeFL");
        ModelPart bToeFR = bLegFR.getChild("bToeFR");
        ModelPart bToeBR = bLegBR.getChild("bToeBR");
        ModelPart bTail = bBody.getChild("bTail");

        this.theLlama = new WrappedModelPart(bLlama, "bLlama");
        this.theBody = new WrappedModelPart(bBody, "bBody");
        this.theShoulderFrontLeft = new WrappedModelPart("bShoulderFL", bLlama);
        this.theShoulderFrontRight = new WrappedModelPart("bShoulderFR", bLlama);
        this.theHipBackLeft = new WrappedModelPart("bHipBL", bLlama);
        this.theHipBackRight = new WrappedModelPart("bHipBR", bLlama);
        this.theNeck = new WrappedModelPart(bNeck, "bNeck");
        this.theHead = new WrappedModelPart(bHead, "bHead");
        this.theEarLeft = new WrappedModelPart(bEarLeft, "bEarL");
        this.theEarRight = new WrappedModelPart(bEarRight, "bEarR");
        this.theLegFrontLeft = new WrappedModelPart(bLegFL, "bLegFL");
        this.theLegBottomFrontLeft = new WrappedModelPart("bLegBFL", bLlama);
        this.theLegBottomFrontRight = new WrappedModelPart("bLegBFR", bLlama);
        this.theLegBottomBackLeft = new WrappedModelPart("bLegBBL", bLlama);
        this.theLegBottomBackRight = new WrappedModelPart("bLegBBR", bLlama);
        this.theLegFrontRight = new WrappedModelPart(bLegFR, "bLegFR");
        this.theLegBackLeft = new WrappedModelPart(bLegBL, "bLegBL");
        this.theLegBackRight = new WrappedModelPart(bLegBR, "bLegBR");
        this.theToeFrontLeft = new WrappedModelPart(bToeFL, "bToeFL");
        this.theToeFrontRight = new WrappedModelPart(bToeFR, "bToeFR");
        this.theToeBackLeft = new WrappedModelPart(bToeBL, "bToeBL");
        this.theToeBackRight = new WrappedModelPart(bToeBR, "bToeBR");
        this.theTail = new WrappedModelPart(bTail, "bTail");

        this.eyes = new WrappedModelPart("eyes", bHead);
        this.head = new WrappedModelPart("head", bHead);
        this.nose = new WrappedModelPart("nose", bHead);

        this.earLeft = new WrappedModelPart("earL", bEarLeft);
        this.earTopLeft = new WrappedModelPart("earTL", bEarLeft);

        this.earRight = new WrappedModelPart("earR", bEarRight);
        this.earTopRight = new WrappedModelPart("earTR", bEarRight);

        this.neck = new WrappedModelPart("neck0", bNeck);
        this.neckWool1 = new WrappedModelPart("neck1", bNeck);
        this.neckWool2 = new WrappedModelPart("neck2", bNeck);
        this.neckWool3 = new WrappedModelPart("neck3", bNeck);
        this.neckWool4 = new WrappedModelPart("neck4", bNeck);
        this.neckWool5 = new WrappedModelPart("neck5", bNeck);

        this.body = new WrappedModelPart("body0", bBody);
        this.bodyWool1 = new WrappedModelPart("body1", bBody);
        this.bodyWool2 = new WrappedModelPart("body2", bBody);
        this.bodyWool3 = new WrappedModelPart("body3", bBody);
        this.bodyWool4 = new WrappedModelPart("body4", bBody);
        this.bodyWool5 = new WrappedModelPart("body5", bBody);

        this.legFrontLeft = new WrappedModelPart("legFL", bLegFL);
        this.legWool1FrontLeft = new WrappedModelPart("legFL1", bLegFL);
        this.legWool2FrontLeft = new WrappedModelPart("legFL2", bLegFL);
        this.legWool3FrontLeft = new WrappedModelPart("legFL3", bLegFL);
        this.legWool4FrontLeft = new WrappedModelPart("legFL4", bLegFL);
        this.legFrontRight = new WrappedModelPart("legFR", bLegFR);
        this.legWool1FrontRight = new WrappedModelPart("legFR1", bLegFR);
        this.legWool2FrontRight = new WrappedModelPart("legFR2", bLegFR);
        this.legWool3FrontRight = new WrappedModelPart("legFR3", bLegFR);
        this.legWool4FrontRight = new WrappedModelPart("legFR4", bLegFR);
        this.legBackLeft = new WrappedModelPart("legBL", bLegBL);
        this.legWool1BackLeft = new WrappedModelPart("legBL1", bLegBL);
        this.legWool2BackLeft = new WrappedModelPart("legBL2", bLegBL);
        this.legWool3BackLeft = new WrappedModelPart("legBL3", bLegBL);
        this.legWool4BackLeft = new WrappedModelPart("legBL4", bLegBL);
        this.legBackRight = new WrappedModelPart("legBR", bLegBR);
        this.legWool1BackRight = new WrappedModelPart("legBR1", bLegBR);
        this.legWool2BackRight = new WrappedModelPart("legBR2", bLegBR);
        this.legWool3BackRight = new WrappedModelPart("legBR3", bLegBR);
        this.legWool4BackRight = new WrappedModelPart("legBR4", bLegBR);

        this.legBottomFrontLeft = new WrappedModelPart("legBFL", bLegFL);
        this.legBottomFrontRight = new WrappedModelPart("legBFR", bLegFR);
        this.legBottomBackLeft = new WrappedModelPart("legBBL", bLegBL);
        this.legBottomBackRight = new WrappedModelPart("legBBR", bLegBR);

        this.toeFrontLeftInner = new WrappedModelPart("toeIFL", bToeFL);
        this.toeFrontLeftOuter = new WrappedModelPart("toeOFL", bToeFL);
        this.toeFrontRightInner = new WrappedModelPart("toeIFR", bToeFR);
        this.toeFrontRightOuter = new WrappedModelPart("toeOFR", bToeFR);
        this.toeBackLeftInner = new WrappedModelPart("toeIBL", bToeBL);
        this.toeBackLeftOuter = new WrappedModelPart("toeOBL", bToeBL);
        this.toeBackRightInner = new WrappedModelPart("toeIBR", bToeBR);
        this.toeBackRightOuter = new WrappedModelPart("toeOBR", bToeBR);

        this.tail0 = new WrappedModelPart("tail0", bTail);
        this.tail1 = new WrappedModelPart("tail1", bTail);
        this.tail2 = new WrappedModelPart("tail2", bTail);
        this.tail3 = new WrappedModelPart("tail3", bTail);
        this.tail4 = new WrappedModelPart("tail4", bTail);

        this.theLlama.addChild(this.theBody);
        this.theBody.addChild(this.theNeck);
        this.theNeck.addChild(this.theHead);
        this.theHead.addChild(this.theEarLeft);
        this.theHead.addChild(this.theEarRight);
        this.theLlama.addChild(this.theShoulderFrontLeft);
        this.theLlama.addChild(this.theShoulderFrontRight);
        this.theLlama.addChild(this.theHipBackLeft);
        this.theLlama.addChild(this.theHipBackRight);
        this.theShoulderFrontLeft.addChild(this.theLegFrontLeft);
        this.theShoulderFrontRight.addChild(this.theLegFrontRight);
        this.theHipBackLeft.addChild(this.theLegBackLeft);
        this.theHipBackRight.addChild(this.theLegBackRight);
        this.theLegFrontLeft.addChild(this.theLegBottomFrontLeft);
        this.theLegFrontRight.addChild(this.theLegBottomFrontRight);
        this.theLegBackLeft.addChild(this.theLegBottomBackLeft);
        this.theLegBackRight.addChild(this.theLegBottomBackRight);
        this.theLegBottomFrontLeft.addChild(this.theToeFrontLeft);
        this.theLegBottomFrontRight.addChild(this.theToeFrontRight);
        this.theLegBottomBackLeft.addChild(this.theToeBackLeft);
        this.theLegBottomBackRight.addChild(this.theToeBackRight);
        this.theBody.addChild(this.theTail);

        this.theHead.addChild(this.head);
        this.theHead.addChild(this.eyes);
        this.theHead.addChild(this.nose);

        this.theEarLeft.addChild(this.earLeft);
        this.earLeft.addChild(this.earTopLeft);
        this.theEarRight.addChild(this.earRight);
        this.earRight.addChild(this.earTopRight);

        this.theNeck.addChild(this.neck);
        this.theNeck.addChild(this.neckWool1);
        this.theNeck.addChild(this.neckWool2);
        this.theNeck.addChild(this.neckWool3);
        this.theNeck.addChild(this.neckWool4);
        this.theNeck.addChild(this.neckWool5);

//        this.theBody.addChild(this.body);
        this.theBody.addChild(this.bodyWool1);
        this.theBody.addChild(this.bodyWool2);
        this.theBody.addChild(this.bodyWool3);
        this.theBody.addChild(this.bodyWool4);
        this.theBody.addChild(this.bodyWool5);

        this.theLegFrontLeft.addChild(this.legFrontLeft);
        this.theLegFrontLeft.addChild(this.legWool1FrontLeft);
        this.theLegFrontLeft.addChild(this.legWool2FrontLeft);
        this.theLegFrontLeft.addChild(this.legWool3FrontLeft);
        this.theLegFrontLeft.addChild(this.legWool4FrontLeft);

        this.theLegFrontRight.addChild(this.legFrontRight);
        this.theLegFrontRight.addChild(this.legWool1FrontRight);
        this.theLegFrontRight.addChild(this.legWool2FrontRight);
        this.theLegFrontRight.addChild(this.legWool3FrontRight);
        this.theLegFrontRight.addChild(this.legWool4FrontRight);

        this.theLegBackLeft.addChild(this.legBackLeft);
        this.theLegBackLeft.addChild(this.legWool1BackLeft);
        this.theLegBackLeft.addChild(this.legWool2BackLeft);
        this.theLegBackLeft.addChild(this.legWool3BackLeft);
        this.theLegBackLeft.addChild(this.legWool4BackLeft);

        this.theLegBackRight.addChild(this.legBackRight);
        this.theLegBackRight.addChild(this.legWool1BackRight);
        this.theLegBackRight.addChild(this.legWool2BackRight);
        this.theLegBackRight.addChild(this.legWool3BackRight);
        this.theLegBackRight.addChild(this.legWool4BackRight);

        this.theLegBottomFrontLeft.addChild(this.legBottomFrontLeft);
        this.theLegBottomFrontRight.addChild(this.legBottomFrontRight);
        this.theLegBottomBackLeft.addChild(this.legBottomBackLeft);
        this.theLegBottomBackRight.addChild(this.legBottomBackRight);

        this.theToeFrontLeft.addChild(this.toeFrontLeftInner);
        this.theToeFrontLeft.addChild(this.toeFrontLeftOuter);
        this.theToeFrontRight.addChild(this.toeFrontRightInner);
        this.theToeFrontRight.addChild(this.toeFrontRightOuter);
        this.theToeBackLeft.addChild(this.toeBackLeftInner);
        this.theToeBackLeft.addChild(this.toeBackLeftOuter);
        this.theToeBackRight.addChild(this.toeBackRightInner);
        this.theToeBackRight.addChild(this.toeBackRightOuter);

        this.theTail.addChild(this.tail0);
        this.theTail.addChild(this.tail1);
        this.theTail.addChild(this.tail2);
        this.theTail.addChild(this.tail3);
        this.theTail.addChild(this.tail4);

        /**
         *      Equipment
         */
        ModelPart bBlanket = base.getChild("bBlanket");

        this.blanket = new WrappedModelPart("bBlanket", base);

        this.blanketH = new WrappedModelPart("blanketH", bBlanket);
        this.blanket0 = new WrappedModelPart("blanket0", bBlanket);
        this.blanket1 = new WrappedModelPart("blanket1", bBlanket);
        this.blanket2 = new WrappedModelPart("blanket2", bBlanket);
        this.blanket3 = new WrappedModelPart("blanket3", bBlanket);
        this.blanket4 = new WrappedModelPart("blanket4", bBlanket);
        this.blanket5 = new WrappedModelPart("blanket5", bBlanket);
        this.blanket.addChild(this.blanket0, this.blanket1, this.blanket2, this.blanket3, this.blanket4, this.blanket5);

        this.chests = new WrappedModelPart("chestL", base);
        this.chestsR = new WrappedModelPart("chestR", base);

        this.collar = new WrappedModelPart("collar", base);
        this.collarHardware = new WrappedModelPart("collarH", base);

        this.bridle = new WrappedModelPart("bridle", base);
        this.bridleNose = new WrappedModelPart("bridleN", base);

        this.saddleWestern = new WrappedModelPart("saddleW", base);
        this.saddleEnglish = new WrappedModelPart("saddleE", base);
        this.saddleVanilla = new WrappedModelPart("saddle", base);
        this.saddleSideLeft = new WrappedModelPart("saddleL", base);
        this.saddleSideRight = new WrappedModelPart("saddleR", base);
        this.saddlePad = new WrappedModelPart("saddlePad", base);
        this.saddleHorn = new WrappedModelPart("saddleH", base);
        this.saddlePomel = new WrappedModelPart("saddleP", base);
        this.stirrupWideLeft = new WrappedModelPart("stirrupWL", base);
        this.stirrupWideRight = new WrappedModelPart("stirrupWR", base);
        this.stirrupNarrowLeft = new WrappedModelPart("stirrupNL", base);
        this.stirrupNarrowRight = new WrappedModelPart("stirrupNR", base);
        this.stirrup = new WrappedModelPart("stirrup", base);

        this.theLlama.addChild(this.chests);
        this.theBody.addChild(this.saddleVanilla);
        this.theBody.addChild(this.saddleWestern);
        this.theBody.addChild(this.saddleEnglish);
        this.theNeck.addChild(this.blanket);
        this.theNeck.addChild(this.collar);
        this.theHead.addChild(this.blanketH);
        this.theHead.addChild(this.bridle);

        this.chests.addChild(this.chestsR);
        this.nose.addChild(this.bridleNose);

        this.saddleVanilla.addChild(this.saddlePad);
        this.saddleVanilla.addChild(this.stirrupNarrowLeft);
        this.saddleVanilla.addChild(this.stirrupNarrowRight);

        this.saddleWestern.addChild(this.saddleHorn);
        this.saddleWestern.addChild(this.saddlePad);
        this.saddleWestern.addChild(this.stirrupWideLeft);
        this.saddleWestern.addChild(this.stirrupWideRight);

        this.saddleEnglish.addChild(this.saddleHorn);
        this.saddleEnglish.addChild(this.saddlePad);
        this.saddleEnglish.addChild(this.stirrupNarrowLeft);
        this.saddleEnglish.addChild(this.stirrupNarrowRight);

        this.saddleHorn.addChild(this.saddlePomel);
        this.saddlePad.addChild(this.saddleSideLeft);
        this.saddlePad.addChild(this.saddleSideRight);
        this.stirrupWideLeft.addChild(this.stirrup);
        this.stirrupWideRight.addChild(this.stirrup);
        this.stirrupNarrowLeft.addChild(this.stirrup);
        this.stirrupNarrowRight.addChild(this.stirrup);
        this.collar.addChild(this.collarHardware);

        this.partLinks = new ModelPartLinks(LlamaJoint.class)
                .bind(LlamaJoint.ROOT, this.theLlama)
                .bind(LlamaJoint.BODY, this.theBody)
                .bind(LlamaJoint.NECK, this.theNeck)
                .bind(LlamaJoint.HEAD, this.theHead)
                .bind(LlamaJoint.EAR_LEFT, this.theEarLeft)
                .bind(LlamaJoint.EAR_RIGHT, this.theEarRight)
                .bind(LlamaJoint.SHOULDER_FRONT_LEFT, this.theShoulderFrontLeft)
                .bind(LlamaJoint.SHOULDER_FRONT_RIGHT, this.theShoulderFrontRight)
                .bind(LlamaJoint.HIP_BACK_LEFT, this.theHipBackLeft)
                .bind(LlamaJoint.HIP_BACK_RIGHT, this.theHipBackRight)
                .bind(LlamaJoint.UPPER_LEG_FRONT_LEFT, this.theLegFrontLeft)
                .bind(LlamaJoint.UPPER_LEG_FRONT_RIGHT, this.theLegFrontRight)
                .bind(LlamaJoint.UPPER_LEG_BACK_LEFT, this.theLegBackLeft)
                .bind(LlamaJoint.UPPER_LEG_BACK_RIGHT, this.theLegBackRight)
                .bind(LlamaJoint.LOWER_LEG_FRONT_LEFT, this.theLegBottomFrontLeft)
                .bind(LlamaJoint.LOWER_LEG_FRONT_RIGHT, this.theLegBottomFrontRight)
                .bind(LlamaJoint.LOWER_LEG_BACK_LEFT, this.theLegBottomBackLeft)
                .bind(LlamaJoint.LOWER_LEG_BACK_RIGHT, this.theLegBottomBackRight)
                .bind(LlamaJoint.TOE_FRONT_LEFT, this.theToeFrontLeft)
                .bind(LlamaJoint.TOE_FRONT_RIGHT, this.theToeFrontRight)
                .bind(LlamaJoint.TOE_BACK_LEFT, this.theToeBackLeft)
                .bind(LlamaJoint.TOE_BACK_RIGHT, this.theToeBackRight);
    }

    private void resetCubes() {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        if (this.llamaModelData!=null && this.llamaModelData.getPhenotype() != null) {
            LlamaPhenotype llama =this.llamaModelData.getPhenotype();

            resetCubes();
            super.renderToBuffer(this.llamaModelData, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            Map<String, List<Float>> mapOfScale = new HashMap<>();

            if (llamaModelData.isWet || llamaModelData.dryness < 0.5F) {
                red *= WET;
                green *= WET;
                blue *= WET;
            } else if (llamaModelData.dryness != 1.0F) {
                if (llamaModelData.dryness >= 0.5F) {
                    red = llamaModelData.dryness;
                    green = llamaModelData.dryness;
                    blue = llamaModelData.dryness;
                }
            }

            int maxCoatLength =this.llamaModelData.growthAmount == 1.0F ? llama.maxCoat : (int)(llama.maxCoat*this.llamaModelData.growthAmount);

            this.neck.show(this.llamaModelData.coatlength == -1);
            this.neckWool1.show(this.llamaModelData.coatlength == 0);
            this.neckWool2.show(this.llamaModelData.coatlength == 1);
            this.neckWool3.show(this.llamaModelData.coatlength == 2);
            this.neckWool4.show(this.llamaModelData.coatlength == 3);
            this.neckWool5.show(this.llamaModelData.coatlength >= 4);

            this.bodyWool1.show(this.llamaModelData.coatlength == 0 ||this.llamaModelData.coatlength == -1);
            this.bodyWool2.show(this.llamaModelData.coatlength == 1);
            this.bodyWool3.show(this.llamaModelData.coatlength == 2);
            this.bodyWool4.show(this.llamaModelData.coatlength == 3);
            this.bodyWool5.show(this.llamaModelData.coatlength >= 4);

            this.legWool1FrontLeft.show(maxCoatLength == 1);
            this.legWool2FrontLeft.show(maxCoatLength == 2);
            this.legWool3FrontLeft.show(maxCoatLength == 3);
            this.legWool4FrontLeft.show(maxCoatLength >= 4);
            this.legWool1FrontRight.show(maxCoatLength == 1);
            this.legWool2FrontRight.show(maxCoatLength == 2);
            this.legWool3FrontRight.show(maxCoatLength == 3);
            this.legWool4FrontRight.show(maxCoatLength >= 4);
            this.legWool1BackLeft.show(maxCoatLength == 1);
            this.legWool2BackLeft.show(maxCoatLength == 2);
            this.legWool3BackLeft.show(maxCoatLength == 3);
            this.legWool4BackLeft.show(maxCoatLength >= 4);
            this.legWool1BackRight.show(maxCoatLength == 1);
            this.legWool2BackRight.show(maxCoatLength == 2);
            this.legWool3BackRight.show(maxCoatLength == 3);
            this.legWool4BackRight.show(maxCoatLength >= 4);

            this.tail0.show(llama.maxCoat == 0);
            this.tail1.show(llama.maxCoat == 1);
            this.tail2.show(llama.maxCoat == 2);
            this.tail3.show(llama.maxCoat == 3);
            this.tail4.show(llama.maxCoat >= 4);

            this.blanket0.show(this.llamaModelData.coatlength == -1);
            this.blanket1.show(this.llamaModelData.coatlength == 0);
            this.blanket2.show(this.llamaModelData.coatlength == 1);
            this.blanket3.show(this.llamaModelData.coatlength == 2);
            this.blanket4.show(this.llamaModelData.coatlength == 3);
            this.blanket5.show(this.llamaModelData.coatlength == 4);

            if (this.llamaModelData.collar) {
                int i = Math.max(this.llamaModelData.coatlength, 0);
                mapOfScale.put("collar", COLLAR_SCALE[i]);
                mapOfScale.put("collarH", COLLAR_HARDWARE_SCALE[i]);
            }

            if (this.llamaModelData.saddle != SaddleType.NONE) {
                float coatMod = 1.0F;

                switch (this.llamaModelData.coatlength) {
                    case 1 -> coatMod = 1.0625F;
                    case 2 -> coatMod = 1.15F;
                    case 3 -> coatMod = 1.25F;
                    case 4 -> coatMod = 1.375F;
                }

                mapOfScale.put(this.llamaModelData.saddle.getName(), SADDLE_SCALE);
                mapOfScale.put("saddlePad", ModelHelper.createScalings(coatMod, 0.875F, 0.875F, 0.0F, -0.00875F, -0.005F));
                this.saddlePomel.show(this.llamaModelData.saddle == SaddleType.WESTERN);
                this.saddleSideLeft.show(this.llamaModelData.saddle != SaddleType.VANILLA);
                this.saddleSideRight.show(this.llamaModelData.saddle != SaddleType.VANILLA);
            }

            /**
             *      Growth scaling
             */
            float llamaSize = ((2.0F *this.llamaModelData.size *this.llamaModelData.growthAmount) +this.llamaModelData.size) / 3.0F;
            float d = 0.0F;
            if (!this.llamaModelData.sleeping &&this.llamaModelData.growthAmount != 1.0F) {
                float babySize = (3.0F -this.llamaModelData.growthAmount) * 0.5F;
                d = 0.33333F * (1.0F -this.llamaModelData.growthAmount);
                mapOfScale.put("bNose", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegFL", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegFR", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegBL", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegBR", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
            }

            poseStack.pushPose();
            poseStack.scale(llamaSize, llamaSize, llamaSize);
            poseStack.translate(0.0F, (-1.45F + 1.45F / (llamaSize))-d, 0.0F);

            AnimationInstance<LlamaRig> instance = this.llamaModelData.animationInstance();
            if (instance != null) {
                SkeletonRecorder.begin(this.renderingEntityId, this.partLinks, instance.body());
            }
            gaRender(this.theLlama, mapOfScale, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            SkeletonRecorder.end();

            poseStack.popPose();
        }
    }

    @Override
    public void setupAnim(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.llamaModelData = getCreateLlamaModelData(entityIn);
        if (this.llamaModelData == null || this.llamaModelData.getPhenotype() == null) {
            return;
        }

        AnimationInstance<LlamaRig> instance = this.llamaModelData.animationInstance();
        if (instance == null) {
            instance = new AnimationInstance<>(new LlamaRig(), entityIn.getUUID().getLeastSignificantBits());
            this.llamaModelData.setAnimationInstance(instance);
        }

        LlamaRig body = instance.body();
        body.update(entityIn, this.llamaModelData);
        ModAnimators.LLAMA.get().animate(instance, this.partLinks, entityIn, ageInTicks, limbSwing, limbSwingAmount, netHeadYaw, headPitch, !body.noAi);
        shapeFixedParts(this.llamaModelData, this.llamaModelData.getPhenotype());

        boolean settlingToSleep = body.sleeping && !instance.status().isMoving();
        this.llamaModelData.sleepDelay = settlingToSleep ? (instance.state() == LlamaState.STANDING ? 1 : 0) : -1;
        this.renderingEntityId = entityIn.getId();

        if (this.llamaModelData.saddle != SaddleType.NONE) {
            orientateSaddle(this.llamaModelData.coatlength >= 1 ? this.llamaModelData.coatlength / 1.825F : this.llamaModelData.coatlength, this.llamaModelData.saddle);
        }

        handleWetness(this.llamaModelData);
    }

    private void shapeFixedParts(LlamaModelData data, LlamaPhenotype llama) {
        this.chests.setY(-8.0F - Math.max(data.coatlength, 0));
        float earTip = llama.banana ? 0.5F : 0.0F;
        this.earTopLeft.setX(earTip);
        this.earTopRight.setX(-earTip);
        this.nose.setPos(0.0F, llama.nosePlacement, 1.0F - data.growthAmount);
    }

    private void orientateSaddle(float coatLength, SaddleType saddleType) {
        switch (saddleType) {
            case VANILLA -> {
                this.saddleVanilla.setY(-0.1F -coatLength);
                this.stirrupNarrowLeft.setPos(7.5F + coatLength, 0.0F, 0.0F);
                this.stirrupNarrowRight.setPos(-7.5F - coatLength, 0.0F, 0.0F);
            }
            case ENGLISH -> {
                this.saddleEnglish.setY(-0.1F -coatLength);
                this.saddleSideLeft.setPos(3.25F, -0.5F, -4.0F);
                this.saddleSideRight.setPos(-3.25F, -0.5F, -4.0F);
                this.saddleHorn.setPos(0.0F, -1.0F, -1.0F);
                this.saddleHorn.setXRot(Mth.PI / 4.5F);
                this.stirrupNarrowLeft.setPos(7.25F + coatLength, -0.25F, -1.5F);
                this.stirrupNarrowRight.setPos(-7.25F - coatLength, -0.25F, -1.5F);
            }
            case WESTERN -> {
                this.saddleWestern.setY(-0.1F - coatLength);
                this.saddleSideLeft.setPos(4.75F, -1.0F, -5.25F);
                this.saddleSideRight.setPos(-4.75F, -1.0F, -5.25F);
                this.saddleHorn.setPos(0.0F, -2.0F, -2.0F);
                this.saddleHorn.setXRot(Mth.PI * 0.125F);
                this.stirrupWideLeft.setX(7.5F + coatLength);
                this.stirrupWideRight.setX(-7.5F - coatLength);
            }
        }
    }

    private LlamaModelData getCreateLlamaModelData(T enhancedLlama) {
        return (LlamaModelData) getCreateAnimalModelData(enhancedLlama);
    }

    @Override
    protected void setInitialModelData(T enhancedLlama) {
        LlamaModelData llamaModelData = new LlamaModelData();
        additionalModelDataInfo(llamaModelData, enhancedLlama);
        setBaseInitialModelData(llamaModelData, enhancedLlama);
    }

    @Override
    protected void additionalUpdateModelDataInfo(AnimalModelData animalModelData, T enhancedAnimal) {
        ((LlamaModelData) animalModelData).coatlength = enhancedAnimal.getCoatLength();
        animalModelData.chests = enhancedAnimal.hasChest();
        animalModelData.blanket = enhancedAnimal.hasBlanket();
        animalModelData.bridle = enhancedAnimal.hasBridle();
        animalModelData.saddle = getSaddle(enhancedAnimal.getEnhancedInventory());
    }

    @Override
    protected Phenotype createPhenotype(T enhancedAnimal) {
        return new LlamaPhenotype(enhancedAnimal.getGenes().getAutosomalGenes());
    }
}