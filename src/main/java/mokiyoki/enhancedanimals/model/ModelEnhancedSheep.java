package mokiyoki.enhancedanimals.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mokiyoki.enhancedanimals.entity.EnhancedSheep;
import mokiyoki.enhancedanimals.entity.EntityState;
import mokiyoki.enhancedanimals.entity.EnvironmentEffect;
import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.ModAnimators;
import mokiyoki.enhancedanimals.model.animation.ModelPartLinks;
import mokiyoki.enhancedanimals.model.animation.debug.SkeletonRecorder;
import mokiyoki.enhancedanimals.model.animation.sheep.SheepJoint;
import mokiyoki.enhancedanimals.model.animation.sheep.SheepRig;
import mokiyoki.enhancedanimals.model.animation.sheep.SheepState;
import mokiyoki.enhancedanimals.model.modeldata.AnimalModelData;
import mokiyoki.enhancedanimals.model.modeldata.HornType;
import mokiyoki.enhancedanimals.model.modeldata.Phenotype;
import mokiyoki.enhancedanimals.model.modeldata.SheepModelData;
import mokiyoki.enhancedanimals.model.modeldata.SheepPhenotype;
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
public class ModelEnhancedSheep<T extends EnhancedSheep> extends EnhancedAnimalModel<T> {
    protected WrappedModelPart theSheep;

    protected WrappedModelPart theHead;
    protected WrappedModelPart theHornLeft;
    protected WrappedModelPart theHornPolyLeft;
    protected WrappedModelPart theHornRight;
    protected WrappedModelPart theHornPolyRight;
    protected WrappedModelPart theEarLeft;
    protected WrappedModelPart theEarRight;
    protected WrappedModelPart theNeck;
    protected WrappedModelPart theBody;
    protected WrappedModelPart theShoulderFrontLeft;
    protected WrappedModelPart theShoulderFrontRight;
    protected WrappedModelPart theHipBackLeft;
    protected WrappedModelPart theHipBackRight;
    protected WrappedModelPart theLegFrontLeft;
    protected WrappedModelPart theLegFrontRight;
    protected WrappedModelPart theLegBackLeft;
    protected WrappedModelPart theLegBackRight;
    protected WrappedModelPart theLegBottomFrontLeft;
    protected WrappedModelPart theLegBottomFrontRight;
    protected WrappedModelPart theLegBottomBackLeft;
    protected WrappedModelPart theLegBottomBackRight;
    protected WrappedModelPart theTail;

    protected WrappedModelPart jaw;

    protected WrappedModelPart head;
    protected WrappedModelPart nose;

    protected WrappedModelPart earLeft;

    protected WrappedModelPart earRight;

    protected WrappedModelPart neck;

    protected WrappedModelPart body;
    protected WrappedModelPart bodyLongHair;

    protected WrappedModelPart udder;
    protected WrappedModelPart nippleLeft;
    protected WrappedModelPart nippleRight;

    private WrappedModelPart legFrontLeft;
    private WrappedModelPart legFrontRight;
    private WrappedModelPart legBackLeft;
    private WrappedModelPart legBackRight;

    private WrappedModelPart legFrontLeftBottom;
    private WrappedModelPart legFrontRightBottom;
    private WrappedModelPart legBackLeftBottom;
    private WrappedModelPart legBackRightBottom;

    protected WrappedModelPart headWool;
    protected WrappedModelPart noseWool;
    protected WrappedModelPart cheekWool;

    protected WrappedModelPart tail[] = new WrappedModelPart[4];
    protected WrappedModelPart neckWool[] = new WrappedModelPart[7];

    private WrappedModelPart hornLeft[] = new WrappedModelPart[19];
    private WrappedModelPart hornRight[] = new WrappedModelPart[19];

    private SheepModelData sheepModelData;
    private final ModelPartLinks partLinks;
    private int renderingEntityId = -1;


    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition base = meshdefinition.getRoot().addOrReplaceChild("base", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition bSheep = base.addOrReplaceChild("bSheep", CubeListBuilder.create(), PartPose.offset(0.0F, 11.0F, 0.0F));
        PartDefinition bBody = bSheep.addOrReplaceChild("bBody", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition bNeck = bSheep.addOrReplaceChild("bNeck", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -7.0F));
        PartDefinition bHead = bSheep.addOrReplaceChild("bHead", CubeListBuilder.create(), PartPose.offset(0.0F, -10.0F, 1.0F));
        PartDefinition bEarLeft = bSheep.addOrReplaceChild("bEarL", CubeListBuilder.create(), PartPose.offset(2.5F, 2.0F, -1.0F));
        PartDefinition bEarRight = bSheep.addOrReplaceChild("bEarR", CubeListBuilder.create(), PartPose.offset(-2.5F, 2.0F, -1.0F));
        bSheep.addOrReplaceChild("bShoulderFL", CubeListBuilder.create(), PartPose.offset(2.51F, -2.0F, -6.5F));
        bSheep.addOrReplaceChild("bShoulderFR", CubeListBuilder.create(), PartPose.offset(-2.51F, -2.0F, -6.5F));
        bSheep.addOrReplaceChild("bHipBL", CubeListBuilder.create(), PartPose.offset(2.51F, 0.0F, 6.5F));
        bSheep.addOrReplaceChild("bHipBR", CubeListBuilder.create(), PartPose.offset(-2.51F, 0.0F, 6.5F));
        PartDefinition bLegFrontLeft = bSheep.addOrReplaceChild("bLegFL", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
            bSheep.addOrReplaceChild("bLegBFL", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
        PartDefinition bLegFrontRight = bSheep.addOrReplaceChild("bLegFR", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
            bSheep.addOrReplaceChild("bLegBFR", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
        PartDefinition bLegBackLeft = bSheep.addOrReplaceChild("bLegBL", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, 0.0F));
            bSheep.addOrReplaceChild("bLegBBL", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
        PartDefinition bLegBackRight = bSheep.addOrReplaceChild("bLegBR", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, 0.0F));
            bSheep.addOrReplaceChild("bLegBBR", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
        PartDefinition bTail = bSheep.addOrReplaceChild("bTail", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, 8.0F));
        PartDefinition bHornLeft = bSheep.addOrReplaceChild("bHornL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, -1.0F));
        PartDefinition bHornRight = bSheep.addOrReplaceChild("bHornR", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, -1.0F));
            bSheep.addOrReplaceChild("bHornPL", CubeListBuilder.create(), PartPose.offsetAndRotation(2.0F, -1.0F, -1.0F, -((Mth.PI * 0.9F) + 0.2F), -0.1F,-Mth.HALF_PI * 0.3F));
            bSheep.addOrReplaceChild("bHornPR", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.0F, -1.0F, -1.0F, -((Mth.PI * 0.9F) + 0.2F), 0.1F,Mth.HALF_PI * 0.3F));

        bHead.addOrReplaceChild("eyes", CubeListBuilder.create()
                        .texOffs(12, 10)
                        .addBox(1.5F, 1.0F, -4.0F, 1, 1, 2, new CubeDeformation(0.01F))
                        .texOffs( 0, 10)
                        .addBox(-2.5F, 1.0F, -4.0F, 1, 1, 2, new CubeDeformation(0.01F)),
                PartPose.ZERO
        );

        bHead.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.5F, 0.0F, -4.0F, 5, 4, 4),
                PartPose.ZERO
        );
        bHead.addOrReplaceChild("nose", CubeListBuilder.create()
                        .texOffs(0, 9)
                        .addBox(-2.5F, 0.0F, -3.5F, 5, 3, 4, new CubeDeformation(-0.5F)),
                PartPose.offset(0.0F, 0.0F, -4.0F)
        );
        bHead.addOrReplaceChild("headW", CubeListBuilder.create()
                        .texOffs(0, 55)
                        .addBox(-2.5F, 0.0F, 0.0F, 5, 5, 4, new CubeDeformation(0.51F, 0.51F, 0.51F)),
                PartPose.offsetAndRotation(0.0F, 4.0F, -4.0F, Mth.HALF_PI, 0.0F, 0.0F)
        );
        bHead.addOrReplaceChild("cheekW", CubeListBuilder.create()
                        .texOffs(14, 50)
                        .addBox(-2.5F, 0.0F, 0.0F, 5, 2, 2, new CubeDeformation(0.511F, 0.51F, 0.5F)),
                PartPose.offset(0.0F, 2.5F, -4.5F)
        );
        bHead.addOrReplaceChild("noseW", CubeListBuilder.create()
                        .texOffs(0, 50)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 2, 3, new CubeDeformation(0.505F)),
                PartPose.offset(0.0F, 0.25F, -2.0F)
        );

        bHead.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(50, 1)
                        .addBox(-1.5F, 2.0F, -3.0F, 3, 2, 4)
                        .texOffs(30, 58)
                        .addBox(-1.5F, 3.0F, -3.0F, 3, 1, 4, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 0.0F, -2.75F)
        );

        bEarLeft.addOrReplaceChild("earL", CubeListBuilder.create()
                        .texOffs(18, 54)
                        .addBox(0.0F, 0.0F, 0.0F, 2, 3, 1, new CubeDeformation(0.01F)),
                PartPose.rotation(0.0F, 0.0F, -Mth.HALF_PI)
        );

        bEarRight.addOrReplaceChild("earR", CubeListBuilder.create()
                        .texOffs(24, 54)
                        .addBox(-2.0F, 0.0F, 0.0F, 2, 3, 1, new CubeDeformation(0.01F)),
                PartPose.rotation(0.0F, 0.0F, Mth.HALF_PI)
        );

        bNeck.addOrReplaceChild("neck", CubeListBuilder.create()
                        .texOffs(34, 0)
                        .addBox(-2.0F, -9.0F, -2.0F, 4, 9, 4),
                PartPose.ZERO
        );

        bBody.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(2,0)
                        .addBox(-4.0F, -3.0F, -8.0F, 8, 7, 16)
                        .texOffs(70, 48)
                        .addBox(-4.0F, 4.0F, -8.0F, 8, 0, 16),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );
        bBody.addOrReplaceChild("bodyL", CubeListBuilder.create()
                        .texOffs(2,0)
                        .addBox(-4.0F, -3.0F, -8.0F, 8, 13, 16, new CubeDeformation(0.2F))
                        .texOffs(70, 48)
                        .addBox(-4.0F, 4.0F, -8.0F, 8, 0, 16, new CubeDeformation(0.2F)),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        bLegFrontLeft.addOrReplaceChild("legFL", CubeListBuilder.create()
                        .texOffs( 0, 32)
                        .addBox(0.0F, -5.0F, -3.0F, 3, 5, 3, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(-1.5F, 0.0F, -1.5F, Mth.PI, 0.0F, 0.0F)
        );
        bLegFrontRight.addOrReplaceChild("legFR", CubeListBuilder.create()
                        .texOffs(12, 32)
                        .addBox(0.0F, -5.0F, -3.0F, 3, 5, 3, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(-1.5F, 0.0F, -1.5F, Mth.PI, 0.0F, 0.0F)
        );
        bLegBackLeft.addOrReplaceChild("legBL", CubeListBuilder.create()
                        .texOffs(24, 32)
                        .addBox(0.0F, -5.0F, 0.0F, 3, 5, 3, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(-1.5F, 0.0F, 1.5F, Mth.PI, 0.0F, 0.0F)
        );
        bLegBackRight.addOrReplaceChild("legBR", CubeListBuilder.create()
                        .texOffs(36, 32)
                        .addBox(0.0F, -5.0F, 0.0F, 3, 5, 3, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(-1.5F, 0.0F, 1.5F, Mth.PI, 0.0F, 0.0F)
        );

        bLegFrontLeft.addOrReplaceChild("legBFL", CubeListBuilder.create()
                        .texOffs( 0, 41)
                        .addBox(0.0F, -5.0F, 0.0F, 3, 5, 3),
                PartPose.offsetAndRotation(-1.505F, 0.0F, 1.5F, Mth.PI, 0.0F, 0.0F)
        );
        bLegFrontRight.addOrReplaceChild("legBFR", CubeListBuilder.create()
                        .texOffs(12, 41)
                        .addBox(0.0F, -5.0F, 0.0F, 3, 5, 3),
                PartPose.offsetAndRotation(-1.495F, 0.0F, 1.5F, Mth.PI, 0.0F, 0.0F)
        );
        bLegBackLeft.addOrReplaceChild("legBBL", CubeListBuilder.create()
                        .texOffs(24, 41)
                        .addBox(0.0F, -5.0F, 0.0F, 3, 5, 3),
                PartPose.offsetAndRotation(-1.505F, 0.0F, 1.5F, Mth.PI, 0.0F, 0.0F)
        );
        bLegBackRight.addOrReplaceChild("legBBR", CubeListBuilder.create()
                        .texOffs(36, 41)
                        .addBox(0.0F, -5.0F, 0.0F, 3, 5, 3),
                PartPose.offsetAndRotation(-1.495F, 0.0F, 1.5F, Mth.PI, 0.0F, 0.0F)
        );

        bTail.addOrReplaceChild("tail0", CubeListBuilder.create()
                        .texOffs(86, 43)
                        .addBox(-1.0F, 0.0F, 0.0F, 2, 3, 2),
                PartPose.ZERO
        );
        bTail.addOrReplaceChild("tail1", CubeListBuilder.create()
                        .texOffs(94, 43)
                        .addBox(-1.0F, 0.0F, 0.0F, 2, 3, 2),
                PartPose.offset(0.0F, 3.0F, 0.0F)
        );
        bTail.addOrReplaceChild("tail2", CubeListBuilder.create()
                        .texOffs(102, 43)
                        .addBox(-1.0F, 0.0F, 0.0F, 2, 3, 2),
                PartPose.offset(0.0F, 3.0F, 0.0F)
        );
        bTail.addOrReplaceChild("tail3", CubeListBuilder.create()
                        .texOffs(110, 43)
                        .addBox(-1.0F, 0.0F, 0.0F, 2, 3, 2),
                PartPose.offset(0.0F, 3.0F, 0.0F)
        );

        bBody.addOrReplaceChild("udder", CubeListBuilder.create()
                        .texOffs(46, 55)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 4, 5),
                PartPose.offset(0.0F, 1.0F, 3.5F)
        );
        bBody.addOrReplaceChild("nippleL", CubeListBuilder.create()
                        .texOffs(46, 55)
                        .addBox(-2.0F, 0.0F, 0.0F, 1, 3, 1),
                PartPose.offset(0.0F, 3.0F, 0.0F)
        );
        bBody.addOrReplaceChild("nippleR", CubeListBuilder.create()
                        .texOffs(60, 55)
                        .addBox(1.0F, 0.0F, 0.0F, 1, 3, 1),
                PartPose.offset(0.0F, 3.0F, 0.0F)
        );

        for (int i = 0; i < 7; i++) {
            float[] f = {0.4F, 0.75F, 1.1F, 1.5F, 2.0F, 2.5F, 3.0F};
            CubeListBuilder neckWool = CubeListBuilder.create()
                    .texOffs(34, 0)
                    .addBox(-2.0F, -5.0F, -2.0F, 4, 9-i, 4, new CubeDeformation(f[i]));
            bNeck.addOrReplaceChild("neckW"+i, neckWool, PartPose.ZERO);
        }

        for (int i = 0; i < 19; i++) {
            float scale = i < 10 ? -0.5F : -(0.5F + (((float)(i-10)*0.75F)/9F));
            CubeListBuilder hornBitL = CubeListBuilder.create()
                    .texOffs(50, 12)
                    .addBox(-3.0F, -3.0F, -1.5F, 3, 3, 3, new CubeDeformation(scale));
            CubeListBuilder hornBitR = CubeListBuilder.create()
                    .texOffs(50, 12)
                    .addBox(0.0F, -3.0F, -1.5F, 3, 3, 3, new CubeDeformation(scale));
            bHornLeft.addOrReplaceChild("hornL"+i, hornBitL, PartPose.ZERO);
            bHornRight.addOrReplaceChild("hornR"+i, hornBitR, PartPose.ZERO);
        }

        /**
         *      Equipment
         */

        base.addOrReplaceChild("chestL", CubeListBuilder.create()
                        .texOffs(64, 42)
                        .addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3, new CubeDeformation(0.01F)),
                PartPose.offsetAndRotation(-7.0F, -2.0F, 4.0F, 0.0F, Mth.HALF_PI, 0.0F)
        );
        base.addOrReplaceChild("chestR", CubeListBuilder.create()
                        .texOffs(64, 53)
                        .addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3, new CubeDeformation(0.01F)),
                PartPose.offset(0.0F, 0.0F, 11.0F)
        );

        base.addOrReplaceChild("collar", CubeListBuilder.create()
                        .texOffs(54, 0)
                        .addBox(-5.0F, 0.0F, -9.0F, 10, 2, 10, new CubeDeformation(-2.5F, -0.5F, -2.5F))
                        .texOffs(86, 2)
                        .addBox(0.0F, -0.75F, -8.25F, 0, 4, 4, new CubeDeformation(0.0F, -1.0F, -1.0F)),
                PartPose.offset(0.0F, -5.0F, 4.0F)
        );
        base.addOrReplaceChild("collarH", CubeListBuilder.create()
                        .texOffs(94, 0)
                        .addBox(-1.5F, 0.375F, -1.5F, 3, 3, 3, new CubeDeformation(-0.75F, -0.75F, -0.75F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -6.5F, -Mth.HALF_PI * 0.5F, 0.0F, 0.0F)
        );

        base.addOrReplaceChild("bridle", CubeListBuilder.create()
                        .texOffs(48, 24)
                        .addBox(-5.0F, 0.0F, -10.0F, 10, 8, 8, new CubeDeformation(-2.4F, -1.9F, -1.9F)),
                PartPose.offset(0.0F, -2.0F, 4.0F)
        );
        base.addOrReplaceChild("bridleN", CubeListBuilder.create()
                        .texOffs(56, 12)
                        .addBox(-4.0F, 0.0F, -14.0F, 8, 6, 6, new CubeDeformation(-1.9F, -1.4F, -1.4F)),
                PartPose.offset(0.0F, 1.0F, 2.0F)
        );

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    public ModelEnhancedSheep(ModelPart modelPart) {
        super(modelPart);
        ModelPart base = modelPart.getChild("base");
        ModelPart bSheep = base.getChild("bSheep");
        ModelPart bBody = bSheep.getChild("bBody");
        ModelPart bNeck = bSheep.getChild("bNeck");
        ModelPart bHead = bSheep.getChild("bHead");
        ModelPart bEarLeft = bSheep.getChild("bEarL");
        ModelPart bEarRight = bSheep.getChild("bEarR");
        ModelPart bLegFL = bSheep.getChild("bLegFL");
        ModelPart bLegFR = bSheep.getChild("bLegFR");
        ModelPart bLegBL = bSheep.getChild("bLegBL");
        ModelPart bLegBR = bSheep.getChild("bLegBR");
        ModelPart bLegBFL = bSheep.getChild("bLegBFL");
        ModelPart bLegBFR = bSheep.getChild("bLegBFR");
        ModelPart bLegBBL = bSheep.getChild("bLegBBL");
        ModelPart bLegBBR = bSheep.getChild("bLegBBR");
        ModelPart bTail = bSheep.getChild("bTail");
        ModelPart bHornL = bSheep.getChild("bHornL");
        ModelPart bHornR = bSheep.getChild("bHornR");
        ModelPart bHornPL = bSheep.getChild("bHornPL");
        ModelPart bHornPR = bSheep.getChild("bHornPR");

        this.theSheep = new WrappedModelPart(bSheep, "bSheep");
        this.theBody = new WrappedModelPart(bBody, "bBody");
        this.theShoulderFrontLeft = new WrappedModelPart("bShoulderFL", bSheep);
        this.theShoulderFrontRight = new WrappedModelPart("bShoulderFR", bSheep);
        this.theHipBackLeft = new WrappedModelPart("bHipBL", bSheep);
        this.theHipBackRight = new WrappedModelPart("bHipBR", bSheep);
        this.theNeck = new WrappedModelPart(bNeck, "bNeck");
        this.theHead = new WrappedModelPart(bHead, "bHead");
        this.theEarLeft = new WrappedModelPart(bEarLeft, "bEarL");
        this.theEarRight = new WrappedModelPart(bEarRight, "bEarR");
        this.theLegFrontLeft = new WrappedModelPart(bLegFL, "bLegFL");
        this.theLegBottomFrontLeft = new WrappedModelPart(bLegBFL, "bLegFLB");
        this.theLegFrontRight = new WrappedModelPart(bLegFR, "bLegFR");
        this.theLegBottomFrontRight = new WrappedModelPart(bLegBFR, "bLegFRB");
        this.theLegBackLeft = new WrappedModelPart(bLegBL, "bLegBL");
        this.theLegBottomBackLeft = new WrappedModelPart(bLegBBL, "bLegBLB");
        this.theLegBackRight = new WrappedModelPart(bLegBR, "bLegBR");
        this.theLegBottomBackRight = new WrappedModelPart(bLegBBR, "bLegBRB");
        this.theTail = new WrappedModelPart(bTail, "bTail");
        this.theHornLeft = new WrappedModelPart(bHornL, "bHornL");
        this.theHornPolyLeft = new WrappedModelPart(bHornPL, "bHornPL");
        this.theHornRight = new WrappedModelPart(bHornR, "bHornR");
        this.theHornPolyRight = new WrappedModelPart(bHornPR, "bHornR");

        this.jaw = new WrappedModelPart("jaw", bHead);

        this.eyes = new WrappedModelPart("eyes", bHead);

        this.head = new WrappedModelPart("head", bHead);

        this.nose = new WrappedModelPart("nose", bHead);

        this.earLeft = new WrappedModelPart("earL", bEarLeft);

        this.earRight = new WrappedModelPart("earR", bEarRight);

        this.neck = new WrappedModelPart("neck", bNeck);

        this.body = new WrappedModelPart("body", bBody);
//        this.bodyLongHair = new WrappedModelPart("bodyL", bBody);

        this.headWool = new WrappedModelPart("headW", bHead);
        this.cheekWool = new WrappedModelPart("cheekW", bHead);
        this.noseWool = new WrappedModelPart("noseW", bHead);

        this.udder = new WrappedModelPart("udder", bBody);
        this.nippleLeft = new WrappedModelPart("nippleL", bBody);
        this.nippleRight = new WrappedModelPart("nippleR", bBody);
        
        this.legFrontLeft = new WrappedModelPart("legFL", bLegFL);
        this.legFrontRight = new WrappedModelPart("legFR", bLegFR);
        this.legBackLeft = new WrappedModelPart("legBL", bLegBL);
        this.legBackRight = new WrappedModelPart("legBR", bLegBR);

        this.legFrontLeftBottom = new WrappedModelPart("legBFL", bLegFL);
        this.legFrontRightBottom = new WrappedModelPart("legBFR", bLegFR);
        this.legBackLeftBottom = new WrappedModelPart("legBBL", bLegBL);
        this.legBackRightBottom = new WrappedModelPart("legBBR", bLegBR);

        for (int i = 0; i < 4; i++) {
            this.tail[i] = new WrappedModelPart("tail"+i, bTail);
        }

        for (int i = 0; i < 7; i++) {
            this.neckWool[i] = new WrappedModelPart("neckW"+i, bNeck);
        }

        for (int i = 0; i < 19; i++) {
            this.hornLeft[i] = new WrappedModelPart("hornL"+i, bHornL);
            this.hornRight[i] = new WrappedModelPart("hornR"+i, bHornR);
        }

        this.theSheep.addChild(this.theBody);

        this.theSheep.addChild(this.theShoulderFrontLeft);
        this.theSheep.addChild(this.theShoulderFrontRight);
        this.theSheep.addChild(this.theHipBackLeft);
        this.theSheep.addChild(this.theHipBackRight);
        this.theShoulderFrontLeft.addChild(this.theLegFrontLeft);
        this.theLegFrontLeft.addChild(this.theLegBottomFrontLeft);
        this.theShoulderFrontRight.addChild(this.theLegFrontRight);
        this.theLegFrontRight.addChild(this.theLegBottomFrontRight);
        this.theHipBackLeft.addChild(this.theLegBackLeft);
        this.theLegBackLeft.addChild(this.theLegBottomBackLeft);
        this.theHipBackRight.addChild(this.theLegBackRight);
        this.theLegBackRight.addChild(this.theLegBottomBackRight);
        this.theBody.addChild(this.theNeck);
        this.theBody.addChild(this.theTail);
        this.theNeck.addChild(this.theHead);
        this.theHead.addChild(this.theEarLeft);
        this.theHead.addChild(this.theEarRight);
        this.theHead.addChild(this.theHornLeft);
        this.theHead.addChild(this.theHornRight);
        this.theHead.addChild(this.theHornPolyLeft);
        this.theHead.addChild(this.theHornPolyRight);

        this.theHead.addChild(this.jaw);
        this.theHead.addChild(this.head);
        this.theHead.addChild(this.eyes);
        this.theHead.addChild(this.nose);
        this.theHead.addChild(this.headWool);
        this.theHead.addChild(this.cheekWool);
        this.nose.addChild(this.noseWool);

        this.theEarLeft.addChild(this.earLeft);
        this.theEarRight.addChild(this.earRight);

        this.theNeck.addChild(this.neck);

        this.theBody.addChild(this.body);
//        this.theBody.addChild(this.bodyLongHair);

        this.theBody.addChild(this.udder);
        this.udder.addChild(this.nippleLeft);
        this.udder.addChild(this.nippleRight);

        this.theTail.addChild(this.tail[0]);
        this.tail[0].addChild(this.tail[1]);
        this.tail[1].addChild(this.tail[2]);
        this.tail[2].addChild(this.tail[3]);

        this.theLegFrontLeft.addChild(this.legFrontLeft);
        
        this.theLegBottomFrontLeft.addChild(this.legFrontLeftBottom);

        this.theLegFrontRight.addChild(this.legFrontRight);

        this.theLegBottomFrontRight.addChild(this.legFrontRightBottom);

        this.theLegBackLeft.addChild(this.legBackLeft);

        this.theLegBottomBackLeft.addChild(this.legBackLeftBottom);

        this.theLegBackRight.addChild(this.legBackRight);

        this.theLegBottomBackRight.addChild(this.legBackRightBottom);

        for (int i = 0; i < 7; i++) {
            this.theNeck.addChild(this.neckWool[i]);
        }

        this.theHornLeft.addChild(this.hornLeft[0]);
        this.theHornRight.addChild(this.hornRight[0]);
        this.theHornPolyLeft.addChild(this.hornLeft[10]);
        this.theHornPolyRight.addChild(this.hornRight[10]);

        for (int i = 0; i < 18; i++) {
            this.hornLeft[i].addChild(this.hornLeft[i+1]);
            this.hornRight[i].addChild(this.hornRight[i+1]);
        }

        /**
         *      Equipment
         */
        this.chests = new WrappedModelPart("chestL", base);
        this.chestsR = new WrappedModelPart("chestR", base);
        this.collar = new WrappedModelPart("collar", base);
        this.collarHardware = new WrappedModelPart("collarH", base);
        this.bridle = new WrappedModelPart("bridle", base);
        this.bridleNose = new WrappedModelPart("bridleN", base);

        this.theBody.addChild(this.chests);
        this.chests.addChild(this.chestsR);
        this.theNeck.addChild(this.collar);
        this.collar.addChild(this.collarHardware);
        this.theHead.addChild(this.bridle);
        this.bridle.addChild(this.bridleNose);

        this.partLinks = new ModelPartLinks(SheepJoint.class)
                .bind(SheepJoint.ROOT, this.theSheep)
                .bind(SheepJoint.BODY, this.theBody)
                .bind(SheepJoint.NECK, this.theNeck)
                .bind(SheepJoint.HEAD, this.theHead)
                .bind(SheepJoint.JAW, this.jaw)
                .bind(SheepJoint.EAR_LEFT, this.theEarLeft)
                .bind(SheepJoint.EAR_RIGHT, this.theEarRight)
                .bind(SheepJoint.SHOULDER_FRONT_LEFT, this.theShoulderFrontLeft)
                .bind(SheepJoint.SHOULDER_FRONT_RIGHT, this.theShoulderFrontRight)
                .bind(SheepJoint.HIP_BACK_LEFT, this.theHipBackLeft)
                .bind(SheepJoint.HIP_BACK_RIGHT, this.theHipBackRight)
                .bind(SheepJoint.UPPER_LEG_FRONT_LEFT, this.theLegFrontLeft)
                .bind(SheepJoint.UPPER_LEG_FRONT_RIGHT, this.theLegFrontRight)
                .bind(SheepJoint.UPPER_LEG_BACK_LEFT, this.theLegBackLeft)
                .bind(SheepJoint.UPPER_LEG_BACK_RIGHT, this.theLegBackRight)
                .bind(SheepJoint.LOWER_LEG_FRONT_LEFT, this.theLegBottomFrontLeft)
                .bind(SheepJoint.LOWER_LEG_FRONT_RIGHT, this.theLegBottomFrontRight)
                .bind(SheepJoint.LOWER_LEG_BACK_LEFT, this.theLegBottomBackLeft)
                .bind(SheepJoint.LOWER_LEG_BACK_RIGHT, this.theLegBottomBackRight)
                .bind(SheepJoint.TAIL_ROOT, this.theTail)
                .bind(SheepJoint.TAIL_BASE, this.tail[0])
                .bind(SheepJoint.TAIL_MID, this.tail[1])
                .bind(SheepJoint.TAIL, this.tail[2])
                .bind(SheepJoint.TAIL_TIP, this.tail[3]);
    }

    private void resetCubes() {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        if (this.sheepModelData !=null && this.sheepModelData.getPhenotype() != null) {
            SheepPhenotype sheep = this.sheepModelData.getPhenotype();
            resetCubes();

            super.renderToBuffer(this.sheepModelData, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            Map<String, List<Float>> mapOfScale = new HashMap<>();

            if (sheepModelData.isWet || sheepModelData.dryness < 0.5F) {
                red *= WET;
                green *= WET;
                blue *= WET;
            } else if (sheepModelData.dryness != 1.0F) {
                if (sheepModelData.dryness >= 0.5F) {
                    red = sheepModelData.dryness;
                    green = sheepModelData.dryness;
                    blue = sheepModelData.dryness;
                }
            }

            /**
             *      Wool
             */

            float woolScale = 1.0F + (this.sheepModelData.coatLength/22.5F);
            float woolScale2 = 1.0F + (this.sheepModelData.coatLength/45F);
            mapOfScale.put("body", ModelHelper.createScalings(woolScale, woolScale, woolScale2, 0.0F, 0.0F, 0.0F));

            for (int i = 0, l = neckWool.length; i < l; i++) {
                this.neckWool[i].hide();
            }

            //{0.4F, 0.75F, 1.1F, 1.5F, 2.0F, 2.5F, 3.0F}
            switch (this.sheepModelData.coatLength) {
                case 1, 2 -> {
                    this.neckWool[0].show();
                    mapOfScale.put("collar", ModelHelper.createScalings(1.01F, 0.0F, 0.0F, 0.008F));
                }
                case 3, 4 -> {
                    this.neckWool[1].show();
                    mapOfScale.put("collar", ModelHelper.createScalings(1.2F, 0.0F, 0.0F, 0.03F));
                }
                case 5, 6 -> {
                    this.neckWool[2].show();
                    mapOfScale.put("collar", ModelHelper.createScalings(1.35F, 0.0F, 0.0F, 0.06F));
                }
                case 7, 8 -> {
                    this.neckWool[3].show();
                    mapOfScale.put("collar", ModelHelper.createScalings(1.5F, 0.0F, 0.0F, 0.085F));
                }
                case 9, 10 -> {
                    this.neckWool[4].show();
                    mapOfScale.put("collar", ModelHelper.createScalings(1.675F, 0.0F, 0.0F, 0.1F));
                }
                case 11, 12 -> {
                    this.neckWool[5].show();
                    mapOfScale.put("collar", ModelHelper.createScalings(1.9F, 0.0F, 0.0F, 0.12F));
                }
                case 13, 14, 15 -> {
                    this.neckWool[6].show();
                    mapOfScale.put("collar", ModelHelper.createScalings(2.1F, 0.0F, 0.0F, 0.13F));
                }
            }

            if (this.sheepModelData.coatLength > 2 && sheep.faceWool >= 1) {
                this.headWool.show();
                this.cheekWool.show(sheep.faceWool >= 2);
                mapOfScale.put("bridle", ModelHelper.createScalings(1.2F, 1.2F, 1.5F, 0.0F, -0.05F, 0.14F));
                if (sheep.faceWool >= 3) {
                    this.noseWool.show();
                    mapOfScale.put("bridleN", ModelHelper.createScalings(1.0F, 1.0F, 0.6F, 0.0F, -0.01F, -0.35F));
                } else {
                    mapOfScale.put("bridleN", ModelHelper.createScalings(0.833333F, 0.833333F, 0.666666F, 0.0F, 0.05F, -0.25F));
                    this.noseWool.hide();
                }
            } else {
                this.headWool.hide();
                this.cheekWool.hide();
                this.noseWool.hide();
            }

            /**
             *      Udder
             */
            if (this.sheepModelData.bagSize != -1.0F) {
                this.udder.show();
                float bagthickness = this.sheepModelData.bagSize * this.sheepModelData.bagSize;
                mapOfScale.put("Udder", ModelHelper.createScalings(bagthickness, this.sheepModelData.bagSize, bagthickness, 0.0F, 0.0F, 0.0F));
                if (bagthickness != 0.0F) {
                    mapOfScale.put("NippleL", ModelHelper.createScalings(1.0F / bagthickness, -this.sheepModelData.bagSize, 1.0F / bagthickness, 0.0F, 0.0F, 0.0F));
                    mapOfScale.put("NippleR", ModelHelper.createScalings(1.0F / bagthickness, -this.sheepModelData.bagSize, 1.0F / bagthickness, 0.0F, 0.0F, 0.0F));
                }
            } else {
                this.udder.hide();
            }

            /**
             *      Horns
             */
            shapeHorns(sheep, this.sheepModelData.hornGrowth);

            /**
             *      Tail
             */
            this.tail[0].show(true);
            this.tail[1].show(sheep.tailLength >= 2);
            this.tail[2].show(sheep.tailLength >= 3);
            this.tail[3].show(sheep.tailLength == 4);


            if (sheep.tailFat > 0.0F) {
                float tailFat = (sheep.tailFat * 3.5F) + 1.0F;
                mapOfScale.put("bTail", ModelHelper.createScalings(tailFat, (sheep.tailFat * 0.5F) + 1.0F, (sheep.tailFat * 0.75F) + 1.0F, 0.0F, 0.0F, 0.0F));
            }

            /**
             *      Growth scaling
             */
            float sheepSize = ((2.0F * this.sheepModelData.size * this.sheepModelData.growthAmount) + this.sheepModelData.size) / 3.0F;
            float d = 0.0F;
            if (!this.sheepModelData.sleeping && this.sheepModelData.growthAmount != 1.0F) {
                float babySize = (3.0F - this.sheepModelData.growthAmount) * 0.5F;
                d = 0.33333F * (1.0F - this.sheepModelData.growthAmount);
                mapOfScale.put("bLegFL", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegFR", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegBL", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegBR", ModelHelper.createScalings(1.0F, babySize,1.0F,0.0F, 0.0F, 0.0F));
            }

            poseStack.pushPose();
            poseStack.scale(sheepSize, sheepSize, sheepSize);
            poseStack.translate(0.0F, (-1.5F + 1.5F / (sheepSize))-d, 0.0F);

            AnimationInstance<SheepRig> instance = this.sheepModelData.animationInstance();
            if (instance != null) {
                SkeletonRecorder.begin(this.renderingEntityId, this.partLinks, instance.body());
            }
            gaRender(this.theSheep, mapOfScale, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            SkeletonRecorder.end();

            poseStack.popPose();
        }
    }

    @Override
    protected void showEnviromentalCubes() {
        this.bridle.show();
        this.bridleNose.show();
    }

    @Override
    protected void hideEnviromentalCubes() {
        if (!this.sheepModelData.bridle) {
            this.bridle.hide();
            this.bridleNose.hide();
        }
    }

    @Override
    public void setupAnim(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.sheepModelData = getCreateSheepModelData(entityIn);
        if (this.sheepModelData == null || this.sheepModelData.getPhenotype() == null) {
            return;
        }

        AnimationInstance<SheepRig> instance = this.sheepModelData.animationInstance();
        if (instance == null) {
            instance = new AnimationInstance<>(new SheepRig(), entityIn.getUUID().getLeastSignificantBits());
            this.sheepModelData.setAnimationInstance(instance);
        }

        SheepRig body = instance.body();
        body.update(entityIn, this.sheepModelData);
        ModAnimators.SHEEP.get().animate(instance, this.partLinks, entityIn, ageInTicks, limbSwing, limbSwingAmount, netHeadYaw, headPitch, !body.noAi);

        boolean settlingToSleep = body.sleeping && !instance.status().isMoving();
        this.sheepModelData.sleepDelay = settlingToSleep ? (instance.state() == SheepState.STANDING ? 1 : 0) : -1;
        this.renderingEntityId = entityIn.getId();

        handleWetness(this.sheepModelData);
    }

    private void shapeHorns(SheepPhenotype sheep, float hornGrowth) {
        boolean horned = sheep.hornType != HornType.POLLED;
        this.theHornLeft.show(horned);
        this.theHornRight.show(horned);
        this.theHornPolyLeft.show(horned && sheep.polyHorns);
        this.theHornPolyRight.show(horned && sheep.polyHorns);
        if (!horned) {
            return;
        }

        if (sheep.polyHorns) {
            this.theHornLeft.setRotation(-0.2F, -0.1F, -Mth.HALF_PI * 0.5F);
            this.theHornRight.setRotation(-0.2F, 0.1F, Mth.HALF_PI * 0.5F);
        } else {
            this.theHornLeft.setRotation(-0.45F, 0.0F, -Mth.HALF_PI * 0.3F);
            this.theHornRight.setRotation(-0.45F, 0.0F, Mth.HALF_PI * 0.3F);
        }

        shapeHorn(this.hornLeft, firstGrownSegment(sheep.leftHornLength, hornGrowth), sheep, -1.0F, 1.0F);
        shapeHorn(this.hornRight, firstGrownSegment(sheep.rightHornLength, hornGrowth), sheep, 1.0F, -1.0F);
    }

    private static int firstGrownSegment(int hornLength, float hornGrowth) {
        return Math.max(0, 19 - (int) ((19 - hornLength) * hornGrowth));
    }

    private static void shapeHorn(WrappedModelPart[] segments, int firstGrown, SheepPhenotype sheep, float ySide, float zSide) {
        for (int i = 0; i < segments.length; i++) {
            ModelPart segment = segments[i].modelPart;
            boolean grown = i >= firstGrown;
            segments[i].boxIsRendered = grown;
            if (!grown || i == firstGrown) {
                segment.y = 0.0F;
                segment.setRotation(0.0F, 0.0F, 0.0F);
            } else {
                int previous = i - 1;
                segment.y = previous < 10 ? -1.95F : -(1.8F - (((previous - 10) * 1.4F) / 9.0F));
                segment.setRotation(-sheep.hornGeneticsX[i], sheep.hornGeneticsY[i] * ySide, sheep.hornGeneticsZ[i] * zSide);
            }
        }
    }

    private SheepModelData getCreateSheepModelData(T enhancedSheep) {
        return (SheepModelData) getCreateAnimalModelData(enhancedSheep);
    }

    @Override
    protected void setInitialModelData(T enhancedAnimal) {
        SheepModelData sheepModelData = new SheepModelData();
        setBaseInitialModelData(sheepModelData, enhancedAnimal);
    }

    @Override
    protected void additionalModelDataInfo(AnimalModelData animalModelData, T enhancedAnimal) {
        ((SheepModelData) animalModelData).bagSize = (enhancedAnimal.getEntityStatus().equals(EntityState.MOTHER.toString()) || enhancedAnimal.getEntityStatus().equals(EntityState.PREGNANT.toString())) ? enhancedAnimal.getBagSize() : -1.0F;
        ((SheepModelData) animalModelData).coatLength = Math.min(enhancedAnimal.getCoatLength(), 15);
    }

    @Override
    protected void additionalUpdateModelDataInfo(AnimalModelData animalModelData, T enhancedAnimal) {
        if (((SheepModelData)animalModelData).hornGrowth != 1.0F) {
            ((SheepModelData)animalModelData).hornGrowth = enhancedAnimal.hornGrowthAmount();
        }
        ((SheepModelData) animalModelData).bagSize = (enhancedAnimal.getEntityStatus().equals(EntityState.MOTHER.toString()) || enhancedAnimal.getEntityStatus().equals(EntityState.PREGNANT.toString())) ? enhancedAnimal.getBagSize() : -1.0F;
        ((SheepModelData) animalModelData).coatLength = Math.min(enhancedAnimal.getCoatLength(), 15);
        animalModelData.bridle = enhancedAnimal.hasBridle();
        animalModelData.chests = enhancedAnimal.hasChest();
        animalModelData.hasEnviromentCubes = /*enhancedAnimal.getEnvironmentEffect() == EnvironmentEffect.MOSSY*/true; //TODO doesn't seem to work when checking Enviroment status
    }

    @Override
    protected Phenotype createPhenotype(T enhancedAnimal) {
        return new SheepPhenotype(enhancedAnimal.getGenes().getAutosomalGenes(), enhancedAnimal.getOrSetIsFemale(), enhancedAnimal.getVariation());
    }
}
