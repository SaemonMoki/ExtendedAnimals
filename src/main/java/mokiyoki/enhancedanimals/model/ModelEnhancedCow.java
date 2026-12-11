package mokiyoki.enhancedanimals.model;

import mokiyoki.enhancedanimals.model.animation.cow.CowJoint;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import mokiyoki.enhancedanimals.entity.EnhancedCow;
import mokiyoki.enhancedanimals.entity.EnhancedMoobloom;
import mokiyoki.enhancedanimals.entity.EnhancedMooshroom;
import mokiyoki.enhancedanimals.entity.EntityState;
import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.ModAnimators;
import mokiyoki.enhancedanimals.model.animation.ModelPartLinks;
import mokiyoki.enhancedanimals.model.animation.cow.CowRig;
import mokiyoki.enhancedanimals.model.animation.cow.CowState;
import mokiyoki.enhancedanimals.model.animation.debug.SkeletonRecorder;
import mokiyoki.enhancedanimals.model.modeldata.AnimalModelData;
import mokiyoki.enhancedanimals.model.modeldata.CowModelData;
import mokiyoki.enhancedanimals.model.modeldata.CowPhenotype;
import mokiyoki.enhancedanimals.model.modeldata.HornType;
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
public class ModelEnhancedCow<T extends EnhancedCow> extends EnhancedAnimalModel<T> {
    protected WrappedModelPart theCow;

    protected WrappedModelPart theHead;
    protected WrappedModelPart theEarLeft;
    protected WrappedModelPart theEarRight;
    protected WrappedModelPart theHornNub;
    protected WrappedModelPart theHornLeft;
    protected WrappedModelPart theHornRight;
    protected WrappedModelPart theNeck;
    protected WrappedModelPart theHump;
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

    private final WrappedModelPart headFemale;
    private final WrappedModelPart headMale;
    private final WrappedModelPart noseFemale;
    private final WrappedModelPart noseMale;
    private final WrappedModelPart jaw;
    private final WrappedModelPart headHair;
    private final WrappedModelPart headNubXSmall;
    private final WrappedModelPart headNubSmall;
    private final WrappedModelPart headNubMedium;
    private final WrappedModelPart headNubLarge;
    private final WrappedModelPart headNubXLarge;

    private final WrappedModelPart earXShortL;
    private final WrappedModelPart earShortL;
    private final WrappedModelPart earMediumL;
    private final WrappedModelPart earLongL;
    private final WrappedModelPart earXLongL;
    private final WrappedModelPart earXShortR;
    private final WrappedModelPart earShortR;
    private final WrappedModelPart earMediumR;
    private final WrappedModelPart earLongR;
    private final WrappedModelPart earXLongR;

    private final WrappedModelPart hornLeft[] = new WrappedModelPart[10];
    private final WrappedModelPart hornRight[] = new WrappedModelPart[10];

    private final WrappedModelPart neckFemale;
    private final WrappedModelPart neckMale;

    private final WrappedModelPart bodyNormal;
    private final WrappedModelPart bodyHairy;

    private final WrappedModelPart humpXXSmall;
    private final WrappedModelPart humpXSmall;
    private final WrappedModelPart humpSmall;
    private final WrappedModelPart humpMedium;
    private final WrappedModelPart humpLarge;
    private final WrappedModelPart humpXLarge;
    private final WrappedModelPart humpXXLarge;

    private final WrappedModelPart udder;
    private final WrappedModelPart nipples;

    private final WrappedModelPart legFrontLeft;
    private final WrappedModelPart legFrontRight;
    private final WrappedModelPart legBackLeft;
    private final WrappedModelPart legBackRight;
    private final WrappedModelPart legFrontLeftDwarf;
    private final WrappedModelPart legFrontRightDwarf;
    private final WrappedModelPart legBackLeftDwarf;
    private final WrappedModelPart legBackRightDwarf;

    private final WrappedModelPart legBottomFrontLeft;
    private final WrappedModelPart legBottomFrontRight;
    private final WrappedModelPart legBottomBackLeft;
    private final WrappedModelPart legBottomBackRight;
    private final WrappedModelPart legBottomFrontLeftDwarf;
    private final WrappedModelPart legBottomFrontRightDwarf;
    private final WrappedModelPart legBottomBackLeftDwarf;
    private final WrappedModelPart legBottomBackRightDwarf;

    private WrappedModelPart tailBase;
    private WrappedModelPart tailMiddle;
    private WrappedModelPart tailEnd;
    private WrappedModelPart tailBrush;

    private WrappedModelPart mushroom[] = new WrappedModelPart[8];

    private WrappedModelPart bridleNose[] = new WrappedModelPart[2];

    private CowModelData cowModelData;
    private final ModelPartLinks partLinks;
    private int renderingEntityId = -1;
    private static final double HEAD_RECORD_RANGE_SQR = 8.0D * 8.0D;
    private final PoseStack headStack = new PoseStack();
    private final Vector4f headPoint = new Vector4f();
    private boolean recordHead;

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition base = meshdefinition.getRoot().addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition bCow = base.addOrReplaceChild("bCow", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));
        PartDefinition bBody = bCow.addOrReplaceChild("bBody", CubeListBuilder.create(), PartPose.offset(0.0F, -11.0F, -10.0F));
        PartDefinition bHump = bBody.addOrReplaceChild("bHump", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 1.0F));
        PartDefinition bNeck = bBody.addOrReplaceChild("bNeck", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 2.0F));
        PartDefinition bHead = bNeck.addOrReplaceChild("bHead", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -10.0F));
        PartDefinition bEarLeft = bHead.addOrReplaceChild("bEarL", CubeListBuilder.create(), PartPose.offset(4.0F, 0.0F, -3.0F));
        PartDefinition bEarRight = bHead.addOrReplaceChild("bEarR", CubeListBuilder.create(), PartPose.offset(-4.0F, 0.0F, -3.0F));
        PartDefinition bHornNub = bHead.addOrReplaceChild("bHornNub", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, -0.5F));
        PartDefinition bHornLeft = bHornNub.addOrReplaceChild("bHornL", CubeListBuilder.create(), PartPose.offsetAndRotation(1.0F, 0.5F, -2.5F, Mth.HALF_PI, -Mth.HALF_PI, 0.0F));
        PartDefinition bHornRight = bHornNub.addOrReplaceChild("bHornR", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 0.5F, -2.5F, Mth.HALF_PI, Mth.HALF_PI, 0.0F));
        bCow.addOrReplaceChild("bShoulderFL", CubeListBuilder.create(), PartPose.offset(3.0F, -8.0F, -10.0F));
        bCow.addOrReplaceChild("bShoulderFR", CubeListBuilder.create(), PartPose.offset(-3.0F, -8.0F, -10.0F));
        bCow.addOrReplaceChild("bHipBL", CubeListBuilder.create(), PartPose.offset(3.0F, -5.0F, 9.0F));
        bCow.addOrReplaceChild("bHipBR", CubeListBuilder.create(), PartPose.offset(-3.0F, -5.0F, 9.0F));
        PartDefinition bLegFrontLeft = bCow.addOrReplaceChild("bLegFL", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition bLegFrontRight = bCow.addOrReplaceChild("bLegFR", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition bLegBackLeft = bCow.addOrReplaceChild("bLegBL", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
        PartDefinition bLegBackRight = bCow.addOrReplaceChild("bLegBR", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
            bCow.addOrReplaceChild("bLegBFL", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
            bCow.addOrReplaceChild("bLegBFR", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
            bCow.addOrReplaceChild("bLegBBL", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
            bCow.addOrReplaceChild("bLegBBR", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
        PartDefinition bTail = bBody.addOrReplaceChild("bTail", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 22.0F));

        bHead.addOrReplaceChild("eyes", CubeListBuilder.create()
                    .texOffs(22, 40)
                    .addBox(3.0F, 2.0F, -7.0F, 1, 2, 2, new CubeDeformation(0.01F))
                    .texOffs(0, 40)
                    .addBox(-4.0F, 2.0F, -7.0F, 1, 2, 2, new CubeDeformation(0.01F)),
                PartPose.ZERO
        );
        bHead.addOrReplaceChild("headF", CubeListBuilder.create()
                        .texOffs(0, 38)
                        .addBox(-4.0F, 0.0F, -7.0F, 8, 7, 6),
                PartPose.ZERO
        );
        bHead.addOrReplaceChild("headM", CubeListBuilder.create()
                        .texOffs(0, 38)
                        .addBox(-4.0F, 0.0F, -7.0F, 8, 7, 6),
                PartPose.ZERO
        );
        bHead.addOrReplaceChild("noseF", CubeListBuilder.create()
                        .texOffs(28, 38)
                        .addBox(-2.0F, 0.6F, -10.75F, 4, 4, 4, new CubeDeformation(-0.25F))
                        .texOffs(16, 51)
                        .addBox(-2.5F, 0.7F, -13.0F, 5, 4, 3, new CubeDeformation(-0.125F)),
                PartPose.ZERO
        );
        bHead.addOrReplaceChild("noseM", CubeListBuilder.create()
                        .texOffs(28, 38)
                        .addBox(-2.0F, -0.15F, -10.0F, 4, 5, 4, new CubeDeformation(0.25F))
                        .texOffs(16, 51)
                        .addBox(-2.5F, 0.2F, -13.0F, 5, 4, 3),
                PartPose.ZERO
        );
        bHead.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(25, 51)
                        .addBox(-1.5F, 1.0F, -10.0F, 3, 3, 7, new CubeDeformation(0.1F))
                        .texOffs(38, 51)
                        .addBox(-1.5F, 3.0F, -10.0F, 3, 1, 6, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 4.0F, -2.0F)
        );
        bHead.addOrReplaceChild("headHair", CubeListBuilder.create()
                        .texOffs(51, 50)
                        .addBox(-5.0F, -1.0F, -8.0F, 10, 8, 8),
                PartPose.ZERO
        );

        bHornNub.addOrReplaceChild("nubXS", CubeListBuilder.create()
                        .texOffs(44, 38)
                        .addBox(-2.0F, 1.0F, -0.5F, 4, 2, 2),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bHornNub.addOrReplaceChild("nubS", CubeListBuilder.create()
                        .texOffs(44, 38)
                        .addBox(-2.0F, 1.0F, -0.5F, 4, 3, 2),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bHornNub.addOrReplaceChild("nubM", CubeListBuilder.create()
                        .texOffs(44, 38)
                        .addBox(-2.0F, 1.0F, -0.5F, 4, 4, 2),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bHornNub.addOrReplaceChild("nubL", CubeListBuilder.create()
                        .texOffs(44, 38)
                        .addBox(-2.0F, 1.0F, -0.5F, 4, 5, 2),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );
        bHornNub.addOrReplaceChild("nubXL", CubeListBuilder.create()
                        .texOffs(44, 38)
                        .addBox(-2.0F, 1.0F, -0.5F, 4, 6, 2),
                PartPose.rotation(-Mth.HALF_PI, 0.0F, 0.0F)
        );

        bEarLeft.addOrReplaceChild("earXSL", CubeListBuilder.create()
                        .texOffs(0, 51)
                        .addBox(0.0F, -3.0F, -0.5F, 3, 3, 1),
                PartPose.ZERO
        );
        bEarLeft.addOrReplaceChild("earSL", CubeListBuilder.create()
                        .texOffs(0, 51)
                        .addBox(0.0F, -4.0F, -0.5F, 3, 4, 1),
                PartPose.ZERO
        );
        bEarLeft.addOrReplaceChild("earML", CubeListBuilder.create()
                        .texOffs(0, 51)
                        .addBox(0.0F, -5.0F, -0.5F, 3, 5, 1),
                PartPose.ZERO
        );
        bEarLeft.addOrReplaceChild("earLL", CubeListBuilder.create()
                        .texOffs(0, 51)
                        .addBox(-0.5F, -7.0F, -0.5F, 3, 6, 1, new CubeDeformation(0.5F, 0.5F, 0.0F)),
                PartPose.ZERO
        );
        bEarLeft.addOrReplaceChild("earXLL", CubeListBuilder.create()
                        .texOffs(0, 51)
                        .addBox(-1.0F, -9.0F, -0.5F, 3, 7, 1, new CubeDeformation(1.0F, 1.0F, 0.0F)),
                PartPose.ZERO
        );

        bEarRight.addOrReplaceChild("earXSR", CubeListBuilder.create()
                        .texOffs(8, 51)
                        .addBox(-3.0F, -3.0F, -0.5F, 3, 3, 1),
                PartPose.ZERO
        );
        bEarRight.addOrReplaceChild("earSR", CubeListBuilder.create()
                        .texOffs(8, 51)
                        .addBox(-3.0F, -4.0F, -0.5F, 3, 4, 1),
                PartPose.ZERO
        );
        bEarRight.addOrReplaceChild("earMR", CubeListBuilder.create()
                        .texOffs(8, 51)
                        .addBox(-3.0F, -5.0F, -0.5F, 3, 5, 1),
                PartPose.ZERO
        );
        bEarRight.addOrReplaceChild("earLR", CubeListBuilder.create()
                        .texOffs(8, 51)
                        .addBox(-2.5F, -7.0F, -0.5F, 3, 6, 1, new CubeDeformation(0.5F, 0.5F, 0.0F)),
                PartPose.ZERO
        );
        bEarRight.addOrReplaceChild("earXLR", CubeListBuilder.create()
                        .texOffs(8, 51)
                        .addBox(-2.0F, -9.0F, -0.5F, 3, 7, 1, new CubeDeformation(1.0F, 1.0F, 0.0F)),
                PartPose.ZERO
        );

        for (int i = 0; i < 10; i++) {
            float scale = i < 5 ? -1.0F - (i*0.001F) : -1.0F - ((i-4)*0.1F);
            CubeListBuilder hornBitL = CubeListBuilder.create()
                    .texOffs(57, i < 5 ? 85 + (i*8) : 117)
                    .addBox(-2.0F, -4.0F, -2.0F, 4, 4, 4, new CubeDeformation(scale));
            CubeListBuilder hornBitR = CubeListBuilder.create()
                    .texOffs(57, i < 5 ? 85 + (i*8) : 117)
                    .addBox(-2.0F, -4.0F, -2.0F, 4, 4, 4, new CubeDeformation(scale));
            bHornLeft.addOrReplaceChild("hornL"+i, hornBitL, PartPose.ZERO);
            bHornRight.addOrReplaceChild("hornR"+i, hornBitR, PartPose.ZERO);
        }

        bNeck.addOrReplaceChild("neckF", CubeListBuilder.create()
                        .texOffs(46, 0)
                        .addBox(-3.0F, 0.5F, -11.0F, 6, 7, 11),
                PartPose.ZERO
        );
        bNeck.addOrReplaceChild("neckM", CubeListBuilder.create()
                        .texOffs(46, 0)
                        .addBox(-3.0F, 0.0001F, -11.0F, 6, 8, 11),
                PartPose.ZERO
        );

        bBody.addOrReplaceChild("bodyN", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6.0F, 0.0F, 0.0F, 12, 11, 22)
                        .texOffs(47, 24)
                        .addBox(-6.0F, 11.0F, 0.0F, 12, 0, 22),
                PartPose.ZERO
        );
        bBody.addOrReplaceChild("bodyH", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6.0F, 0.0F, 0.0F, 12, 16, 22, new CubeDeformation(0.01F))
                        .texOffs(47, 24)
                        .addBox(-6.0F, 11.0F, 0.0F, 12, 0, 22, new CubeDeformation(0.01F)),
                PartPose.ZERO
        );

        bBody.addOrReplaceChild("udder", CubeListBuilder.create()
                        .texOffs(24, 72)
                        .addBox(-2.5F, -2.5F, -4.5F, 5, 5, 5, new CubeDeformation(-0.5F, -0.5F, 0.5F)),
                PartPose.offset(0.0F, 10.0F, 21.25F)
        );
        bBody.addOrReplaceChild("nipples", CubeListBuilder.create()
                        .texOffs(24, 82)
                        .addBox(-2.0F, 0.0F, -1.0F, 1, 2, 1, new CubeDeformation(-0.15F))
                        .texOffs(29, 82)
                        .addBox(1.0F, 0.0F, -1.0F, 1, 2, 1, new CubeDeformation(-0.15F))
                        .texOffs(35, 82)
                        .addBox(-2.0F, 0.0F, 2.0F, 1, 2, 1, new CubeDeformation(-0.15F))
                        .texOffs(40, 82)
                        .addBox(1.0F, 0.0F, 2.0F, 1, 2, 1, new CubeDeformation(-0.15F)),
                PartPose.offset(0.0F, 1.5F, -3.5F)
        );

        bHump.addOrReplaceChild("humpXXS", CubeListBuilder.create()
                        .texOffs(0,8)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 8, 6, new CubeDeformation(-1.0F)),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );
        bHump.addOrReplaceChild("humpXS", CubeListBuilder.create()
                        .texOffs(0,8)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 8, 6, new CubeDeformation(-0.5F)),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );
        bHump.addOrReplaceChild("humpS", CubeListBuilder.create()
                        .texOffs(0,8)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 8, 6, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );
        bHump.addOrReplaceChild("humpM", CubeListBuilder.create()
                        .texOffs(0,8)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 8, 6),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );
        bHump.addOrReplaceChild("humpL", CubeListBuilder.create()
                        .texOffs(0,8)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 8, 6, new CubeDeformation(0.5F)),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );
        bHump.addOrReplaceChild("humpXL", CubeListBuilder.create()
                        .texOffs(0,8)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 8, 6, new CubeDeformation(1.0F)),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );
        bHump.addOrReplaceChild("humpXXL", CubeListBuilder.create()
                        .texOffs(0,8)
                        .addBox(-2.0F, 0.0F, 0.0F, 4, 8, 6, new CubeDeformation(1.5F)),
                PartPose.offset(0.0F, 0.0F, -3.0F)
        );

        bLegFrontLeft.addOrReplaceChild("legFL", CubeListBuilder.create()
                        .texOffs(0, 59)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.ZERO
        );
        bLegFrontLeft.addOrReplaceChild("legFLD", CubeListBuilder.create()
                        .texOffs(0, 59)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 4, 3),
                PartPose.ZERO
        );
        bLegFrontLeft.addOrReplaceChild("legBFL", CubeListBuilder.create()
                        .texOffs(0, 64)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.ZERO
        );
        bLegFrontLeft.addOrReplaceChild("legBFLD", CubeListBuilder.create()
                        .texOffs(0, 62)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 4, 3),
                PartPose.ZERO
        );


        bLegFrontRight.addOrReplaceChild("legFR", CubeListBuilder.create()
                        .texOffs(12, 59)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.ZERO
        );
        bLegFrontRight.addOrReplaceChild("legFRD", CubeListBuilder.create()
                        .texOffs(12, 59)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 4, 3),
                PartPose.ZERO
        );
        bLegFrontRight.addOrReplaceChild("legBFR", CubeListBuilder.create()
                        .texOffs(12, 64)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.ZERO
        );
        bLegFrontRight.addOrReplaceChild("legBFRD", CubeListBuilder.create()
                        .texOffs(12, 62)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 4, 3),
                PartPose.ZERO
        );

        bLegBackLeft.addOrReplaceChild("legBL", CubeListBuilder.create()
                        .texOffs(0, 72)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.ZERO
        );
        bLegBackLeft.addOrReplaceChild("legBLD", CubeListBuilder.create()
                        .texOffs(0, 72)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 4, 3),
                PartPose.ZERO
        );
        bLegBackLeft.addOrReplaceChild("legBBL", CubeListBuilder.create()
                        .texOffs(0, 77)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.ZERO
        );
        bLegBackLeft.addOrReplaceChild("legBBLD", CubeListBuilder.create()
                        .texOffs(0, 75)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 4, 3),
                PartPose.ZERO
        );

        bLegBackRight.addOrReplaceChild("legBR", CubeListBuilder.create()
                        .texOffs(12, 72)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.ZERO
        );
        bLegBackRight.addOrReplaceChild("legBRD", CubeListBuilder.create()
                        .texOffs(12, 72)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 4, 3),
                PartPose.ZERO
        );
        bLegBackRight.addOrReplaceChild("legBBR", CubeListBuilder.create()
                        .texOffs(12, 77)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 5, 3),
                PartPose.ZERO
        );
        bLegBackRight.addOrReplaceChild("legBBRD", CubeListBuilder.create()
                        .texOffs(12, 75)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 4, 3),
                PartPose.ZERO
        );

        bTail.addOrReplaceChild("tail0", CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, 0.0F, 0.0F, 2, 4, 1),
                PartPose.ZERO
        );
        bTail.addOrReplaceChild("tail1", CubeListBuilder.create()
                        .texOffs(6, 0)
                        .addBox(-0.5F, 0.0F, 0.0F, 1, 4, 1),
                PartPose.offset(0.0F, 4.0F, 0.0F)
        );
        bTail.addOrReplaceChild("tail2", CubeListBuilder.create()
                        .texOffs(10, 0)
                        .addBox(-0.5F, 0.0F, 0.0F, 1, 3, 1, new CubeDeformation(-0.01F)),
                PartPose.offset(0.0F, 3.0F, 0.0F)
        );
        bTail.addOrReplaceChild("tailB", CubeListBuilder.create()
                        .texOffs(14, 0)
                        .addBox(-1.0F, 0.0F, -0.5F, 2, 4, 2),
                PartPose.offset(0.0F, 3.0F, 0.0F)
        );

        CubeListBuilder mushroomBox = CubeListBuilder.create()
                .texOffs(54, 64)
                .addBox(0.0F, -8.0F, -4.0F, 1, 8, 8)
                .texOffs(62, 71)
                .addBox(-3.0F, -8.0F, 0.0F, 8, 8, 1);
        for (int i = 0; i < 8; i++) {
            bCow.addOrReplaceChild("mushroom"+i, mushroomBox, PartPose.ZERO);
        }

        /**
         *      Equipment Stuff
         */

        base.addOrReplaceChild("blanket", CubeListBuilder.create()
                        .texOffs(25, 61)
                        .addBox(1.0F, 0.0F, -5.0F, 4, 9, 1, new CubeDeformation(0.001F))
                        .texOffs(34, 61)
                        .addBox(1.0F, 0.0F, 4.0F, 4, 9, 1, new CubeDeformation(0.001F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, Mth.HALF_PI, 0.0F)
        );

        base.addOrReplaceChild("chestL", CubeListBuilder.create()
                        .texOffs(80, 0)
                        .addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3),
                PartPose.offsetAndRotation(-8.75F, 3.0F, 17.0F, 0.0F, Mth.HALF_PI, 0.0F)
        );
        base.addOrReplaceChild("chestR", CubeListBuilder.create()
                        .texOffs(80, 11)
                        .addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3),
                PartPose.offsetAndRotation(0.0F, 0.0F, 14.5F, 0.0F, 0.0F, 0.0F)
        );

        base.addOrReplaceChild("collar", CubeListBuilder.create()
                        .texOffs(80, 68)
                        .addBox(-3.5F, 1.0F, -0.5F, 7,  2, 9)
                        .texOffs(81, 71)
                        .addBox(0.0F, 0.5F, 8.5F, 0,  3, 3)
                        .texOffs(103, 71)
                        .addBox(-1.5F, 0.5F, 10.0F, 3, 3, 3, new CubeDeformation(-0.25F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, -Mth.HALF_PI, 0.0F, 0.0F)
        );

        base.addOrReplaceChild("bridle", CubeListBuilder.create()
                        .texOffs(0, 92)
                        .addBox(-8.0F, 0.0F, -14.0F, 16, 14, 12, new CubeDeformation(-3.8F, -3.2F, -2.8F)),
                PartPose.offset(0.0F, -3.0F, 4.0F)
        );
        base.addOrReplaceChild("bridleM", CubeListBuilder.create()
                        .texOffs(0, 118)
                        .addBox(-4.0F, -0.15F, -10.0F, 8, 12, 8, new CubeDeformation(-1.65F, -2.65F, -1.65F)),
                PartPose.offset(0.0F, 0.0F, -5.0F)
        );
        base.addOrReplaceChild("bridleF", CubeListBuilder.create()
                        .texOffs(0, 118)
                        .addBox(-4.0F, 0.6F, -10.75F, 8, 12, 8, new CubeDeformation(-2.15F, -3.15F, -2.15F)),
                PartPose.offset(0.0F, 0.0F, -5.0F)
        );

        base.addOrReplaceChild("saddle", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 8.0F));
        base.addOrReplaceChild("saddleW", CubeListBuilder.create()
                        .texOffs(210, 0)
                        .addBox(-5.0F, -2.0F, -5.0F, 10, 2, 13)
                        .texOffs(210, 15)
                        .addBox(-4.0F, -3.0F, 5.0F, 8, 2, 4)
                        .texOffs(230, 15)
                        .addBox(-3.5F, -4.0F, 8.0F, 7, 2, 2),
                PartPose.offset(0.0F, 0.0F, 8.0F)
        );
        base.addOrReplaceChild("saddleE", CubeListBuilder.create()
                        .texOffs(211, 1)
                        .addBox(-5.0F, -1.0F, -4.0F, 10, 2, 12)
                        .texOffs(210, 15)
                        .addBox(-4.0F, -1.5F, 5.0F, 8, 2, 4)
                        .texOffs(230, 15)
                        .addBox(-3.5F, -2.0F, 7.5F, 7, 2, 2),
                PartPose.offset(0.0F, 0.0F, 8.0F)
        );
        base.addOrReplaceChild("saddleH", CubeListBuilder.create()
                        .texOffs(234, 19)
                        .addBox(-4.0F, -2.0F, -3.0F, 8, 2, 3),
                PartPose.ZERO
        );
        base.addOrReplaceChild("saddleP", CubeListBuilder.create()
                        .texOffs(243, 0)
                        .addBox(-1.0F, -3.0F, -2.0F, 2, 4, 2, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, -2.0F, -2.0F)
        );
        base.addOrReplaceChild("saddleL", CubeListBuilder.create()
                        .texOffs(234, 49)
                        .addBox(0.0F, 0.0F, 0.0F, 3, 4, 8),
                PartPose.ZERO
        );
        base.addOrReplaceChild("saddleR", CubeListBuilder.create()
                        .texOffs(234, 61)
                        .addBox(-3.0F, 0.0F, 0.0F, 3, 4, 8),
                PartPose.ZERO
        );
        base.addOrReplaceChild("stirrupWL", CubeListBuilder.create()
                        .texOffs(248, 24)
                        .addBox(0.0F, 0.0F, 0.0F, 0, 10, 4),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("stirrupWR", CubeListBuilder.create()
                        .texOffs(248, 24)
                        .addBox(0.0F, 0.0F, 0.0F, 0, 10, 4),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("stirrupNL", CubeListBuilder.create()
                        .texOffs(249, 27)
                        .addBox(-1.0F, 0.0F, 0.0F, 1, 10, 1),
                PartPose.ZERO
        );
        base.addOrReplaceChild("stirrupNR", CubeListBuilder.create()
                        .texOffs(251, 27)
                        .addBox(0.0F, 0.0F, 0.0F, 1, 10, 1),
                PartPose.ZERO
        );
        base.addOrReplaceChild("stirrup", CubeListBuilder.create()
                        .texOffs(210, 0)
                        .addBox(-0.5F, 9.5F, -1.0F, 1, 1, 1)
                        .texOffs(214, 0)
                        .addBox(-0.5F, 9.5F, 1.0F, 1, 1, 1)
                        .texOffs(210, 2)
                        .addBox(-0.5F, 10.5F, -1.5F, 1, 3, 1)
                        .texOffs(214, 2)
                        .addBox(-0.5F, 10.5F, 1.5F, 1, 3, 1)
                        .texOffs(211, 7)
                        .addBox(-0.5F, 12.5F, -0.5F, 1, 1, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("saddlePad", CubeListBuilder.create()
                        .texOffs(194, 24)
                        .addBox(-8.0F, -1.0F, -6.0F, 16, 10, 15, new CubeDeformation(-1.0F)),
                PartPose.ZERO
        );

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public ModelEnhancedCow(ModelPart modelPart, boolean isMooshroom) {
        super(modelPart);
        ModelPart base = modelPart.getChild("base");
        ModelPart bCow = base.getChild("bCow");
        ModelPart bBody = bCow.getChild("bBody");
        ModelPart bHump = bBody.getChild("bHump");
        ModelPart bNeck = bBody.getChild("bNeck");
        ModelPart bHead = bNeck.getChild("bHead");
        ModelPart bEarLeft = bHead.getChild("bEarL");
        ModelPart bEarRight = bHead.getChild("bEarR");
        ModelPart bHornNub = bHead.getChild("bHornNub");
        ModelPart bHornLeft = bHornNub.getChild("bHornL");
        ModelPart bHornRight = bHornNub.getChild("bHornR");
        ModelPart bLegFL = bCow.getChild("bLegFL");
        ModelPart bLegFR = bCow.getChild("bLegFR");
        ModelPart bLegBL = bCow.getChild("bLegBL");
        ModelPart bLegBR = bCow.getChild("bLegBR");
        ModelPart bTail = bBody.getChild("bTail");

        this.theCow = new WrappedModelPart(bCow, "bCow");
        this.theBody = new WrappedModelPart(bBody, "bBody");
        this.theHump = new WrappedModelPart(bHump, "bHump");
        this.theNeck = new WrappedModelPart(bNeck, "bNeck");
        this.theHead = new WrappedModelPart(bHead, "bHead");
        this.theEarLeft = new WrappedModelPart(bEarLeft, "bEarL");
        this.theEarRight = new WrappedModelPart(bEarRight, "bEarR");
        this.theHornNub = new WrappedModelPart(bHornNub, "bHornNub");
        this.theHornLeft = new WrappedModelPart(bHornLeft, "bHornL");
        this.theHornRight = new WrappedModelPart(bHornRight, "bHornR");
        this.theShoulderFrontLeft = new WrappedModelPart("bShoulderFL", bCow);
        this.theShoulderFrontRight = new WrappedModelPart("bShoulderFR", bCow);
        this.theHipBackLeft = new WrappedModelPart("bHipBL", bCow);
        this.theHipBackRight = new WrappedModelPart("bHipBR", bCow);
        this.theLegFrontLeft = new WrappedModelPart(bLegFL, "bLegFL");
        this.theLegFrontRight = new WrappedModelPart(bLegFR, "bLegFR");
        this.theLegBackLeft = new WrappedModelPart(bLegBL, "bLegBL");
        this.theLegBackRight = new WrappedModelPart(bLegBR, "bLegBR");
        this.theLegBottomFrontLeft = new WrappedModelPart("bLegBFL", bCow);
        this.theLegBottomFrontRight = new WrappedModelPart("bLegBFR", bCow);
        this.theLegBottomBackLeft = new WrappedModelPart("bLegBBL", bCow);
        this.theLegBottomBackRight = new WrappedModelPart("bLegBBR", bCow);
        this.theTail = new WrappedModelPart(bTail, "bTail");

        this.bodyNormal = new WrappedModelPart("bodyN", bBody);
        this.bodyHairy = new WrappedModelPart("bodyH", bBody);

        this.udder = new WrappedModelPart("udder", bBody);
        this.nipples = new WrappedModelPart("nipples", bBody);

        this.humpXXSmall = new WrappedModelPart("humpXXS", bHump);
        this.humpXSmall = new WrappedModelPart("humpXS", bHump);
        this.humpSmall = new WrappedModelPart("humpS", bHump);
        this.humpMedium = new WrappedModelPart("humpM", bHump);
        this.humpLarge = new WrappedModelPart("humpL", bHump);
        this.humpXLarge = new WrappedModelPart("humpXL", bHump);
        this.humpXXLarge = new WrappedModelPart("humpXXL", bHump);

        this.neckFemale = new WrappedModelPart("neckF", bNeck);
        this.neckMale = new WrappedModelPart("neckM", bNeck);

        this.headFemale = new WrappedModelPart("headF", bHead);
        this.headMale = new WrappedModelPart("headM", bHead);
        this.noseFemale = new WrappedModelPart("noseF", bHead);
        this.noseMale = new WrappedModelPart("noseM", bHead);
        this.jaw = new WrappedModelPart("jaw", bHead);
        this.headHair = new WrappedModelPart("headHair", bHead);

        this.headNubXSmall = new WrappedModelPart("nubXS", bHornNub);
        this.headNubSmall = new WrappedModelPart("nubS", bHornNub);
        this.headNubMedium = new WrappedModelPart("nubM", bHornNub);
        this.headNubLarge = new WrappedModelPart("nubL", bHornNub);
        this.headNubXLarge = new WrappedModelPart("nubXL", bHornNub);

        this.eyes = new WrappedModelPart("eyes", bHead);

        this.earXShortL = new WrappedModelPart("earXSL", bEarLeft);
        this.earShortL = new WrappedModelPart("earSL", bEarLeft);
        this.earMediumL = new WrappedModelPart("earML", bEarLeft);
        this.earLongL = new WrappedModelPart("earLL", bEarLeft);
        this.earXLongL = new WrappedModelPart("earXLL", bEarLeft);
        this.earXShortR = new WrappedModelPart("earXSR", bEarRight);
        this.earShortR = new WrappedModelPart("earSR", bEarRight);
        this.earMediumR = new WrappedModelPart("earMR", bEarRight);
        this.earLongR = new WrappedModelPart("earLR", bEarRight);
        this.earXLongR = new WrappedModelPart("earXLR", bEarRight);

        for (int i = 9; i >= 0; i--) {
            this.hornLeft[i] = i !=9 ? new WrappedModelPart("hornL"+i, bHornLeft, this.hornLeft[i+1]) : new WrappedModelPart("hornL"+i, bHornLeft);
            this.hornRight[i] = i !=9 ? new WrappedModelPart("hornR"+i, bHornRight, this.hornRight[i+1]) : new WrappedModelPart("hornR"+i, bHornRight);
        }

        this.legFrontLeft = new WrappedModelPart("legFL", bLegFL);
        this.legFrontRight = new WrappedModelPart("legFR", bLegFR);
        this.legBackLeft = new WrappedModelPart("legBL", bLegBL);
        this.legBackRight = new WrappedModelPart("legBR", bLegBR);
        this.legFrontLeftDwarf = new WrappedModelPart("legFLD", bLegFL);
        this.legFrontRightDwarf = new WrappedModelPart("legFRD", bLegFR);
        this.legBackLeftDwarf = new WrappedModelPart("legBLD", bLegBL);
        this.legBackRightDwarf = new WrappedModelPart("legBRD", bLegBR);

        this.legBottomFrontLeft = new WrappedModelPart("legBFL", bLegFL);
        this.legBottomFrontRight = new WrappedModelPart("legBFR", bLegFR);
        this.legBottomBackLeft = new WrappedModelPart("legBBL", bLegBL);
        this.legBottomBackRight = new WrappedModelPart("legBBR", bLegBR);
        this.legBottomFrontLeftDwarf = new WrappedModelPart("legBFLD", bLegFL);
        this.legBottomFrontRightDwarf = new WrappedModelPart("legBFRD", bLegFR);
        this.legBottomBackLeftDwarf = new WrappedModelPart("legBBLD", bLegBL);
        this.legBottomBackRightDwarf = new WrappedModelPart("legBBRD", bLegBR);

        this.tailBase = new WrappedModelPart("tail0", bTail);
        this.tailMiddle = new WrappedModelPart("tail1", bTail);
        this.tailEnd = new WrappedModelPart("tail2", bTail);
        this.tailBrush = new WrappedModelPart("tailB", bTail);

        this.theCow.addChild(this.theBody);
        this.theBody.addChild(this.theNeck);
        this.theBody.addChild(this.theHump);
        this.theNeck.addChild(this.theHead);
        this.theHead.addChild(this.theEarLeft);
        this.theHead.addChild(this.theEarRight);
        this.theHead.addChild(this.theHornNub);
        this.theHornNub.addChild(this.theHornLeft);
        this.theHornNub.addChild(this.theHornRight);
        this.theCow.addChild(this.theShoulderFrontLeft);
        this.theCow.addChild(this.theShoulderFrontRight);
        this.theCow.addChild(this.theHipBackLeft);
        this.theCow.addChild(this.theHipBackRight);
        this.theShoulderFrontLeft.addChild(this.theLegFrontLeft);
        this.theShoulderFrontRight.addChild(this.theLegFrontRight);
        this.theHipBackLeft.addChild(this.theLegBackLeft);
        this.theHipBackRight.addChild(this.theLegBackRight);
        this.theLegFrontLeft.addChild(this.theLegBottomFrontLeft);
        this.theLegFrontRight.addChild(this.theLegBottomFrontRight);
        this.theLegBackLeft.addChild(this.theLegBottomBackLeft);
        this.theLegBackRight.addChild(this.theLegBottomBackRight);
        this.theBody.addChild(this.theTail);

        this.theHead.addChild(this.eyes);
        this.theHead.addChild(this.jaw);
        this.theHead.addChild(this.headFemale);
        this.theHead.addChild(this.headMale);
        this.theHead.addChild(this.noseFemale);
        this.theHead.addChild(this.noseMale);
        this.theHead.addChild(this.headHair);

        this.theHornNub.addChild(this.headNubXSmall);
        this.theHornNub.addChild(this.headNubSmall);
        this.theHornNub.addChild(this.headNubMedium);
        this.theHornNub.addChild(this.headNubLarge);
        this.theHornNub.addChild(this.headNubXLarge);

        this.theEarLeft.addChild(this.earXShortL);
        this.theEarLeft.addChild(this.earShortL);
        this.theEarLeft.addChild(this.earMediumL);
        this.theEarLeft.addChild(this.earLongL);
        this.theEarLeft.addChild(this.earXLongL);

        this.theHornLeft.addChild(this.hornLeft[0]);
        this.theHornRight.addChild(this.hornRight[0]);

        this.theEarRight.addChild(this.earXShortR);
        this.theEarRight.addChild(this.earShortR);
        this.theEarRight.addChild(this.earMediumR);
        this.theEarRight.addChild(this.earLongR);
        this.theEarRight.addChild(this.earXLongR);

        this.theNeck.addChild(this.neckFemale);
        this.theNeck.addChild(this.neckMale);

        this.theBody.addChild(this.bodyNormal);
        this.theBody.addChild(this.bodyHairy);
        this.theBody.addChild(this.udder);
        this.udder.addChild(this.nipples);

        this.theHump.addChild(this.humpXXSmall);
        this.theHump.addChild(this.humpXSmall);
        this.theHump.addChild(this.humpSmall);
        this.theHump.addChild(this.humpMedium);
        this.theHump.addChild(this.humpLarge);
        this.theHump.addChild(this.humpXLarge);
        this.theHump.addChild(this.humpXXLarge);

        this.theLegFrontLeft.addChild(this.legFrontLeft);
        this.theLegFrontLeft.addChild(this.legFrontLeftDwarf);

        this.theLegFrontRight.addChild(this.legFrontRight);
        this.theLegFrontRight.addChild(this.legFrontRightDwarf);

        this.theLegBackLeft.addChild(this.legBackLeft);
        this.theLegBackLeft.addChild(this.legBackLeftDwarf);

        this.theLegBackRight.addChild(this.legBackRight);
        this.theLegBackRight.addChild(this.legBackRightDwarf);

        this.theLegBottomFrontLeft.addChild(this.legBottomFrontLeft);
        this.theLegBottomFrontLeft.addChild(this.legBottomFrontLeftDwarf);

        this.theLegBottomFrontRight.addChild(this.legBottomFrontRight);
        this.theLegBottomFrontRight.addChild(this.legBottomFrontRightDwarf);

        this.theLegBottomBackLeft.addChild(this.legBottomBackLeft);
        this.theLegBottomBackLeft.addChild(this.legBottomBackLeftDwarf);

        this.theLegBottomBackRight.addChild(this.legBottomBackRight);
        this.theLegBottomBackRight.addChild(this.legBottomBackRightDwarf);

        this.theTail.addChild(this.tailBase);
        this.tailBase.addChild(this.tailMiddle);
        this.tailMiddle.addChild(this.tailEnd);
        this.tailEnd.addChild(this.tailBrush);

        if (isMooshroom) {
            for (int i = 0; i < 8; i++) {
                this.mushroom[i] = new WrappedModelPart("mushroom"+i, bCow);
                if (i < 5) {
                    this.theCow.addChild(this.mushroom[i]);
                } else if (i < 7) {
                    this.theNeck.addChild(this.mushroom[i]);
                } else {
                    this.theHornNub.addChild(this.mushroom[i]);
                }
            }
        }

        /**
         *      Equipment
         */

        this.chests = new WrappedModelPart("chestL", base);
        this.chestsR = new WrappedModelPart("chestR", base);
        this.collar = new WrappedModelPart("collar", base);
        this.blanket = new WrappedModelPart("blanket", base);
        this.bridle = new WrappedModelPart("bridle", base);
        this.bridleNose[0] = new WrappedModelPart("bridleM", base);
        this.bridleNose[1] = new WrappedModelPart("bridleF", base);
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

        this.theBody.addChild(this.saddleVanilla);
        this.theBody.addChild(this.saddleWestern);
        this.theBody.addChild(this.saddleEnglish);

        this.saddleVanilla.addChild(this.saddlePad);
        this.saddleVanilla.addChild(this.stirrupNarrowLeft);
        this.saddleVanilla.addChild(this.stirrupNarrowRight);

        this.saddleWestern.addChild(this.saddleHorn);
        this.saddleWestern.addChild(this.saddleSideLeft);
        this.saddleWestern.addChild(this.saddleSideRight);
        this.saddleWestern.addChild(this.saddlePad);
        this.saddleWestern.addChild(this.stirrupWideLeft);
        this.saddleWestern.addChild(this.stirrupWideRight);

        this.saddleEnglish.addChild(this.saddleHorn);
        this.saddleEnglish.addChild(this.saddleSideLeft);
        this.saddleEnglish.addChild(this.saddleSideRight);
        this.saddleEnglish.addChild(this.saddlePad);
        this.saddleEnglish.addChild(this.stirrupNarrowLeft);
        this.saddleEnglish.addChild(this.stirrupNarrowRight);

        this.theNeck.addChild(this.collar);
        this.theHead.addChild(this.blanket);
        this.theHead.addChild(this.bridle);
        this.theBody.addChild(this.chests);
        this.chests.addChild(this.chestsR);
        this.bridle.addChild(this.bridleNose[0]);
        this.bridle.addChild(this.bridleNose[1]);
        this.saddleHorn.addChild(this.saddlePomel);
        this.stirrupWideLeft.addChild(this.stirrup);
        this.stirrupWideRight.addChild(this.stirrup);
        this.stirrupNarrowLeft.addChild(this.stirrup);
        this.stirrupNarrowRight.addChild(this.stirrup);

        this.partLinks = new ModelPartLinks(CowJoint.class)
                .bind(CowJoint.ROOT, this.theCow)
                .bind(CowJoint.BODY, this.theBody)
                .bind(CowJoint.HUMP, this.theHump)
                .bind(CowJoint.NECK, this.theNeck)
                .bind(CowJoint.HEAD, this.theHead)
                .bind(CowJoint.JAW, this.jaw)
                .bind(CowJoint.EAR_LEFT, this.theEarLeft)
                .bind(CowJoint.EAR_RIGHT, this.theEarRight)
                .bind(CowJoint.HORNS, this.theHornNub)
                .bind(CowJoint.SHOULDER_FRONT_LEFT, this.theShoulderFrontLeft)
                .bind(CowJoint.SHOULDER_FRONT_RIGHT, this.theShoulderFrontRight)
                .bind(CowJoint.HIP_BACK_LEFT, this.theHipBackLeft)
                .bind(CowJoint.HIP_BACK_RIGHT, this.theHipBackRight)
                .bind(CowJoint.UPPER_LEG_FRONT_LEFT, this.theLegFrontLeft)
                .bind(CowJoint.UPPER_LEG_FRONT_RIGHT, this.theLegFrontRight)
                .bind(CowJoint.UPPER_LEG_BACK_LEFT, this.theLegBackLeft)
                .bind(CowJoint.UPPER_LEG_BACK_RIGHT, this.theLegBackRight)
                .bind(CowJoint.LOWER_LEG_FRONT_LEFT, this.theLegBottomFrontLeft)
                .bind(CowJoint.LOWER_LEG_FRONT_RIGHT, this.theLegBottomFrontRight)
                .bind(CowJoint.LOWER_LEG_BACK_LEFT, this.theLegBottomBackLeft)
                .bind(CowJoint.LOWER_LEG_BACK_RIGHT, this.theLegBottomBackRight)
                .bind(CowJoint.TAIL_ROOT, this.theTail)
                .bind(CowJoint.TAIL_BASE, this.tailBase)
                .bind(CowJoint.TAIL_MID, this.tailMiddle)
                .bind(CowJoint.TAIL, this.tailEnd)
                .bind(CowJoint.TAIL_TIP, this.tailBrush);
    }

    private void resetCubes() {

        this.bodyNormal.hide();
        this.bodyHairy.hide();

        this.neckFemale.hide();
        this.neckMale.hide();

        this.headFemale.hide();
        this.noseFemale.hide();

        this.headMale.hide();
        this.noseMale.hide();

        this.headNubXSmall.hide();
        this.headNubSmall.hide();
        this.headNubMedium.hide();
        this.headNubLarge.hide();
        this.headNubXLarge.hide();
        this.headHair.hide();

        for (WrappedModelPart part : this.theEarLeft.children) {
            part.hide();
        }
        for (WrappedModelPart part : this.theEarRight.children) {
            part.hide();
        }

        for (WrappedModelPart part : this.theHump.children) {
            part.hide();
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        if (this.cowModelData != null && this.cowModelData.getPhenotype() != null) {
            CowPhenotype cow = this.cowModelData.getPhenotype();

            resetCubes();

            super.renderToBuffer(this.cowModelData, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            Map<String, List<Float>> mapOfScale = new HashMap<>();

            if (cowModelData.isWet || cowModelData.dryness < 0.5F) {
                red *= WET;
                green *= WET;
                blue *= WET;
            } else if (cowModelData.dryness != 1.0F) {
                if (cowModelData.dryness >= 0.5F) {
                    red = cowModelData.dryness;
                    green = cowModelData.dryness;
                    blue = cowModelData.dryness;
                }
            }

            if (cow.isFemale) {
                this.neckFemale.show();
                this.headFemale.show();
                this.noseFemale.show();
            } else {
                this.neckMale.show();
                this.headMale.show();
                this.noseMale.show();
            }

            this.bridleNose[0].show(!cow.isFemale);
            this.bridleNose[1].show(cow.isFemale);

            switch (cow.hornNubLength) {
                default:
                case 0:
                    this.headNubXSmall.show();
                    break;
                case 1 :
                    this.headNubSmall.show();
                    break;
                case 2:
                    this.headNubMedium.show();
                    break;
                case 3:
                    this.headNubLarge.show();
                    break;
                case 4:
                    this.headNubXLarge.show();
                    break;
            }

            /**
             *      Horns
             */

            shapeHorns(cow, cowModelData.hornGrowth);

            List<Float> scalingsForHorn = ModelHelper.createScalings(cow.hornScale,0.0F, 0.0F, 0.0F);
            mapOfScale.put("bHornL", scalingsForHorn);
            mapOfScale.put("bHornR", ModelHelper.mirrorX(scalingsForHorn));

            /**
             *      Ears
             */
            switch ((int) cow.earSize) {
                case 0, 1 -> {
                    this.earXShortL.show();
                    this.earXShortR.show();
                }
                case 2, 3 -> {
                    this.earShortL.show();
                    this.earShortR.show();
                }
                case 4, 5 -> {
                    this.earMediumL.show();
                    this.earMediumR.show();
                }
                case 6, 7 -> {
                    this.earLongL.show();
                    this.earLongR.show();
                }
                default -> {
                    this.earXLongL.show();
                    this.earXLongR.show();
                }
            }

            if (cow.hairy) {
                this.bodyHairy.show();
                this.headHair.show();
            } else {
                this.bodyNormal.show();
            }

            if (cow.dwarf) {
                this.legFrontLeftDwarf.show();
                this.legFrontRightDwarf.show();
                this.legBackLeftDwarf.show();
                this.legBackRightDwarf.show();
                this.legBottomFrontLeftDwarf.show();
                this.legBottomFrontRightDwarf.show();
                this.legBottomBackLeftDwarf.show();
                this.legBottomBackRightDwarf.show();

                this.legFrontLeft.hide();
                this.legFrontRight.hide();
                this.legBackLeft.hide();
                this.legBackRight.hide();
                this.legBottomFrontLeft.hide();
                this.legBottomFrontRight.hide();
                this.legBottomBackLeft.hide();
                this.legBottomBackRight.hide();
            } else {
                this.legFrontLeft.show();
                this.legFrontRight.show();
                this.legBackLeft.show();
                this.legBackRight.show();
                this.legBottomFrontLeft.show();
                this.legBottomFrontRight.show();
                this.legBottomBackLeft.show();
                this.legBottomBackRight.show();

                this.legFrontLeftDwarf.hide();
                this.legFrontRightDwarf.hide();
                this.legBackLeftDwarf.hide();
                this.legBackRightDwarf.hide();
                this.legBottomFrontLeftDwarf.hide();
                this.legBottomFrontRightDwarf.hide();
                this.legBottomBackLeftDwarf.hide();
                this.legBottomBackRightDwarf.hide();
            }

            /**
             *      Hump
             */
            switch (cow.hump) {
                case 1 -> this.humpXXSmall.show();
                case 2, 3 -> this.humpXSmall.show();
                case 4, 5 -> this.humpSmall.show();
                case 6, 7 -> this.humpMedium.show();
                case 8, 9 -> this.humpLarge.show();
                case 10, 11 -> this.humpXLarge.show();
                case 12 -> this.humpXXLarge.show();
            }

            /**
             *      Udder
             */
            if (cowModelData.bagSize != -1.0F) {
                this.udder.show();
                this.nipples.show();
                float nipScale = 1.5F / (0.5F + cowModelData.bagSize);
                float bagthickness = cowModelData.bagSize * cowModelData.bagSize;
                mapOfScale.put("udder", ModelHelper.createScalings(bagthickness, cowModelData.bagSize, bagthickness, 0.0F, 0.0F, 0.0F));
                mapOfScale.put("nipples", ModelHelper.createScalings(nipScale, nipScale, nipScale, 0.0F, (cowModelData.bagSize - 1.0F) * 0.05F, 0.0F));
            } else {
                this.udder.hide();
                this.nipples.hide();
            }

            float babyScale;

            if (cowModelData.growthAmount != 1.0F) {
                babyScale = 2.0F - cowModelData.growthAmount;
                mapOfScale.put("bLegFL", ModelHelper.createScalings(1.0F, babyScale, 1.0F, 0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegFR", ModelHelper.createScalings(1.0F, babyScale, 1.0F, 0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegBL", ModelHelper.createScalings(1.0F, babyScale, 1.0F, 0.0F, 0.0F, 0.0F));
                mapOfScale.put("bLegBR", ModelHelper.createScalings(1.0F, babyScale, 1.0F, 0.0F, 0.0F, 0.0F));
            }

            if (cow.mushrooms != null) {
                for (int i = 0; i < 8; i++) {
                    Vector3f at = mushroomPosition(cow.mushrooms, i);
                    if (this.mushroom[i].modelPart.visible = at != null) {
                        this.mushroom[i].setPos(at);
                        if (cowModelData.growthAmount != 1.0F) {
                            mapOfScale.put("mushroom" + i, ModelHelper.createScalings(cowModelData.growthAmount, 0.0F, 0.0F, 0.0F));
                        }
                    }
                }
            }

            poseStack.pushPose();

            float d = 0.0F;
            if (!cowModelData.sleeping) {
                if (cow.dwarf) {
                    d = 0.2F * (1.0F - cowModelData.growthAmount);
                } else {
                    d = 0.3F * (1.0F - cowModelData.growthAmount);
                }
            }

            float finalCowSize = ((((cow.isFemale ? 1.8F : 2.0F) * cowModelData.growthAmount) + 1.0F) / 3.0F) * cowModelData.size;
            float width = finalCowSize + (finalCowSize * cow.bodyWidth * cowModelData.growthAmount);
            float length = finalCowSize + (finalCowSize * cow.bodyLength * cowModelData.growthAmount);
            poseStack.scale(width, finalCowSize, length);
            poseStack.translate(0.0F, (-1.35F + (1.35F / finalCowSize)) - d, 0.0F);
            if (this.recordHead) {
                recordHeadPosition(width, finalCowSize, length, d);
            } else {
                this.cowModelData.headRecorded = false;
            }

            AnimationInstance<CowRig> instance = this.cowModelData.animationInstance();
            if (instance != null) {
                SkeletonRecorder.begin(this.renderingEntityId, this.partLinks, instance.body());
            }
            gaRender(this.theCow, mapOfScale, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            SkeletonRecorder.end();

            poseStack.popPose();
        }
    }

    @Override
    public void setupAnim(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.cowModelData = getCreateCowModelData(entityIn);
        if (this.cowModelData == null || this.cowModelData.getPhenotype() == null) {
            return;
        }

        AnimationInstance<CowRig> instance = this.cowModelData.animationInstance();
        if (instance == null) {
            instance = new AnimationInstance<>(new CowRig(), entityIn.getUUID().getLeastSignificantBits());
            this.cowModelData.setAnimationInstance(instance);
        }

        CowRig body = instance.body();
        body.update(entityIn, this.cowModelData);
        ModAnimators.COW.get().animate(instance, this.partLinks, entityIn, ageInTicks, limbSwing, limbSwingAmount, netHeadYaw, headPitch, !body.noAi);

        boolean settlingToSleep = body.sleeping && !instance.status().isMoving();
        this.cowModelData.sleepDelay = settlingToSleep ? (instance.state() == CowState.STANDING ? 1 : 0) : -1;
        this.renderingEntityId = entityIn.getId();
        Player player = Minecraft.getInstance().player;
        this.recordHead = player != null && entityIn.distanceToSqr(player) < HEAD_RECORD_RANGE_SQR;

        if (this.cowModelData.saddle != SaddleType.NONE) {
            orientateSaddle(this.cowModelData.saddle);
        }

        handleWetness(this.cowModelData);
    }

    private void recordHeadPosition(float width, float size, float length, float drop) {
        PoseStack stack = this.headStack;
        stack.last().pose().setIdentity();
        stack.last().normal().setIdentity();
        stack.scale(width, size, length);
        stack.translate(0.0F, (-1.35F + (1.35F / size)) - drop, 0.0F);
        this.theCow.modelPart.translateAndRotate(stack);
        this.theBody.modelPart.translateAndRotate(stack);
        this.theNeck.modelPart.translateAndRotate(stack);
        this.theHead.modelPart.translateAndRotate(stack);
        Matrix4f matrix = stack.last().pose();
        toEntitySpace(matrix, 0.0F, 3.5F, -4.0F, this.cowModelData.headCentre);
        toEntitySpace(matrix, 0.0F, 2.5F, -11.0F, this.cowModelData.muzzle);
        this.cowModelData.headScale = size;
        this.cowModelData.headRecorded = true;
    }

    private void toEntitySpace(Matrix4f matrix, float x, float y, float z, Vector3f into) {
        Vector4f point = this.headPoint;
        point.set(x / 16.0F, y / 16.0F, z / 16.0F, 1.0F);
        point.transform(matrix);
        into.set(-point.x(), 1.501F - point.y(), point.z());
    }

    private void shapeHorns(CowPhenotype cow, float hornGrowth) {
        boolean horned = cow.hornType != HornType.POLLED;
        this.theHornLeft.show(horned);
        this.theHornRight.show(horned);
        if (horned) {
            shapeHorn(this.hornLeft, firstGrownSegment(cow.leftHornLength, hornGrowth), cow, 1.0F);
            shapeHorn(this.hornRight, firstGrownSegment(cow.rightHornLength, hornGrowth), cow, -1.0F);
        }
    }

    private static int firstGrownSegment(int hornLength, float hornGrowth) {
        return Math.max(0, 10 - (int) ((10 - hornLength) * hornGrowth));
    }

    private static void shapeHorn(WrappedModelPart[] segments, int firstGrown, CowPhenotype cow, float side) {
        for (int i = 0; i < segments.length; i++) {
            ModelPart segment = segments[i].modelPart;
            boolean grown = i >= firstGrown;
            segments[i].boxIsRendered = grown;
            if (!grown || i == firstGrown) {
                segment.y = 0.0F;
                segment.setRotation(0.0F, 0.0F, 0.0F);
            } else {
                int previous = i - 1;
                segment.y = previous > 4 ? -(2.0F - ((previous - 4) * 0.2F)) : -2.0F;
                segment.setRotation(-cow.hornGeneticsX[i], cow.hornGeneticsY[i] * side, cow.hornGeneticsZ[i] * side);
            }
        }
    }

    private static Vector3f mushroomPosition(int[] m, int index) {
        return switch (index) {
            case 0 -> m[0] == -1 ? null : new Vector3f(m[0] - 6, -10.5F, m[1] - 7);
            case 1 -> m[2] == -1 ? null : new Vector3f(m[2] + 1, -10.5F, m[3] - 3);
            case 2 -> m[4] == -1 ? null : new Vector3f(m[4] - 6, -10.5F, m[5] + 1);
            case 3 -> m[6] == -1 ? null : new Vector3f(m[6] + 1, -10.5F, m[7] + 5);
            case 4 -> m[8] == -1 ? null : new Vector3f((m[8] * 2.0F) - 3.0F, -10.5F, m[9] + 9);
            case 5 -> m[10] == -1 ? null : new Vector3f(m[10] - 3.0F, 0.5F, (m[11] * 2.0F) - 8);
            case 6 -> m[12] == -1 ? null : new Vector3f(m[12], 0.5F, ((m[13] * 2.0F) + 2.0F) - 8);
            case 7 -> m[14] == -1 ? null : new Vector3f(m[14] - 2.0F, -0.5F, -2.0F);
            default -> null;
        };
    }


    private void orientateSaddle(SaddleType saddleType) {
        switch (saddleType) {
            case VANILLA -> {
                this.saddleVanilla.setY(-0.1F);
                this.stirrupNarrowLeft.setPos(7.5F, 0.0F, 0.0F);
                this.stirrupNarrowRight.setPos(-7.5F, 0.0F, 0.0F);
            }
            case ENGLISH -> {
                this.saddleEnglish.setY(-0.1F);
                this.saddleSideLeft.setPos(3.25F, -0.5F, -4.0F);
                this.saddleSideRight.setPos(-3.25F, -0.5F, -4.0F);
                this.saddleHorn.setPos(0.0F, -1.0F, -1.0F);
                this.saddleHorn.setXRot(Mth.PI / 4.5F);
                this.stirrupNarrowLeft.setPos(7.25F, -0.25F, -1.5F);
                this.stirrupNarrowRight.setPos(-7.25F, -0.25F, -1.5F);
            }
            case WESTERN -> {
                this.saddleWestern.setY(-0.1F);
                this.saddleSideLeft.setPos(4.75F, -1.0F, -5.25F);
                this.saddleSideRight.setPos(-4.75F, -1.0F, -5.25F);
                this.saddleHorn.setPos(0.0F, -2.0F, -2.0F);
                this.saddleHorn.setXRot(Mth.PI * 0.125F);
                this.stirrupWideLeft.setX(7.5F);
                this.stirrupWideRight.setX(-7.5F);
            }
        }
    }

    private CowModelData getCreateCowModelData(T enhancedCow) {
        return (CowModelData) getCreateAnimalModelData(enhancedCow);
    }

    @Override
    protected void setInitialModelData(T enhancedCow) {
        CowModelData cowModelData = new CowModelData();
        setBaseInitialModelData(cowModelData, enhancedCow);
    }

    @Override
    protected void additionalModelDataInfo(AnimalModelData animalModelData, T enhancedAnimal) {
        ((CowModelData) animalModelData).bagSize = (enhancedAnimal.getEntityStatus().equals(EntityState.MOTHER.toString()) || enhancedAnimal.getEntityStatus().equals(EntityState.PREGNANT.toString())) ? enhancedAnimal.getBagSize() : -1.0F;
    }

    @Override
    protected void additionalUpdateModelDataInfo(AnimalModelData animalModelData, T enhancedAnimal) {
        ((CowModelData)animalModelData).hornGrowth = enhancedAnimal.hornGrowthAmount();
        ((CowModelData) animalModelData).bagSize = (enhancedAnimal.getEntityStatus().equals(EntityState.MOTHER.toString()) || enhancedAnimal.getEntityStatus().equals(EntityState.PREGNANT.toString())) ? enhancedAnimal.getBagSize() : -1.0F;
        animalModelData.saddle = getSaddle(enhancedAnimal.getEnhancedInventory());
        animalModelData.bridle = enhancedAnimal.hasBridle();
        animalModelData.blanket = enhancedAnimal.hasBlanket();
        animalModelData.chests = enhancedAnimal.hasChest();
    }

    @Override
    protected CowPhenotype createPhenotype(T enhancedAnimal) {
        return new CowPhenotype(enhancedAnimal.getGenes().getAutosomalGenes(), enhancedAnimal.getVariation(), enhancedAnimal.getOrSetIsFemale(), enhancedAnimal instanceof EnhancedMooshroom || enhancedAnimal instanceof EnhancedMoobloom);
    }
}
