package mokiyoki.enhancedanimals.model;

import mokiyoki.enhancedanimals.model.animation.chicken.ChickenJoint;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.EnhancedChicken;
import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.ModAnimators;
import mokiyoki.enhancedanimals.model.animation.ModelPartLinks;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenRig;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenState;
import mokiyoki.enhancedanimals.model.animation.debug.SkeletonRecorder;
import mokiyoki.enhancedanimals.model.modeldata.AnimalModelData;
import mokiyoki.enhancedanimals.model.modeldata.ChickenModelData;
import mokiyoki.enhancedanimals.model.modeldata.ChickenPhenotype;
import mokiyoki.enhancedanimals.model.modeldata.ChickenPhenotypeEnums.*;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by saemon on 8/09/2018.
 */
@OnlyIn(Dist.CLIENT)
public class ModelEnhancedChicken<T extends EnhancedChicken> extends EnhancedAnimalModel<T> {
    private static WrappedModelPart theChicken;

    private static WrappedModelPart theHead;
    private static WrappedModelPart theEars;
    private static WrappedModelPart theComb;
    private static WrappedModelPart theWaddles;
    private static WrappedModelPart theCrest;
    private static WrappedModelPart theBeard;
    private static WrappedModelPart theNeck;
    private static WrappedModelPart theBody;
    private static WrappedModelPart theWingLeft;
    private static WrappedModelPart theWingRight;
    private static WrappedModelPart theLegLeft;
    private static WrappedModelPart theLegRight;
    private static WrappedModelPart theFootLeft;
    private static WrappedModelPart theFootRight;
    private static WrappedModelPart theSaddle;
    private static WrappedModelPart theTailCoverts;
    private static WrappedModelPart theTail;

    private static WrappedModelPart head;
    private static WrappedModelPart headFeathers;

    private static WrappedModelPart beak;
    private static WrappedModelPart jaw;
    private static WrappedModelPart earTiny;
    private static WrappedModelPart earSmall;
    private static WrappedModelPart earMedium;
    private static WrappedModelPart earLarge;
    private static WrappedModelPart earXLarge;
    private static WrappedModelPart waddlesSmall;
    private static WrappedModelPart waddlesMedium;
    private static WrappedModelPart waddlesLarge;
    private static WrappedModelPart waddlesPea;
    private static WrappedModelPart waddlesBearded;

    private static WrappedModelPart comb;
    private static WrappedModelPart combDuplex;
    private static WrappedModelPart combSingleXs;
    private static WrappedModelPart combSingleS;
    private static WrappedModelPart combSingleM;
    private static WrappedModelPart combSingleL;
    private static WrappedModelPart combSingleXl;
    private static WrappedModelPart combRoseTallS;
    private static WrappedModelPart combRoseTallM;
    private static WrappedModelPart combRoseTallL;
    private static WrappedModelPart combRoseFlatS;
    private static WrappedModelPart combRoseFlatM;
    private static WrappedModelPart combRoseFlatL;
    private static WrappedModelPart combPeaS;
    private static WrappedModelPart combPeaM;
    private static WrappedModelPart combPeaL;
    private static WrappedModelPart combWalnutS;
    private static WrappedModelPart combWalnutM;
    private static WrappedModelPart combWalnutL;
    private static WrappedModelPart combV;

    private static WrappedModelPart combRootSingleXs;
    private static WrappedModelPart combRootSingleS;
    private static WrappedModelPart combRootSingleM;
    private static WrappedModelPart combRootSingleL;
    private static WrappedModelPart combRootSingleXl;
    private static WrappedModelPart combRootRoseTallS;
    private static WrappedModelPart combRootRoseTallM;
    private static WrappedModelPart combRootRoseTallL;
    private static WrappedModelPart combRootRoseFlatS;
    private static WrappedModelPart combRootRoseFlatM;
    private static WrappedModelPart combRootRoseFlatL;
    private static WrappedModelPart combRootPeaS;
    private static WrappedModelPart combRootPeaM;
    private static WrappedModelPart combRootPeaL;

    private static WrappedModelPart crestSmall;
    private static WrappedModelPart crestMedium;
    private static WrappedModelPart crestLarge;

    private static WrappedModelPart beardNakedNeck;
    private static WrappedModelPart beardLarge;

    private static WrappedModelPart earTuftLeft;
    private static WrappedModelPart earTuftRight;

    private static WrappedModelPart neck;
    private static WrappedModelPart hackle;

    private static WrappedModelPart bodyNaked;
    private static WrappedModelPart bodyFeathers;

    private static WrappedModelPart wingLeftNaked;
    private static WrappedModelPart wingRightNaked;
    private static WrappedModelPart wingLeftSmall;
    private static WrappedModelPart wingRightSmall;
    private static WrappedModelPart wingLeftMedium;
    private static WrappedModelPart wingRightMedium;

    private static WrappedModelPart thighLeft;
    private static WrappedModelPart thighRight;
    private static WrappedModelPart bloomersLeft;
    private static WrappedModelPart bloomersRight;

    private static WrappedModelPart legLeftStubby;
    private static WrappedModelPart legLeftShort;
    private static WrappedModelPart legLeftMedium;
    private static WrappedModelPart legLeftLong;
    private static WrappedModelPart legRightStubby;
    private static WrappedModelPart legRightShort;
    private static WrappedModelPart legRightMedium;
    private static WrappedModelPart legRightLong;

    private static WrappedModelPart footLeft;
    private static WrappedModelPart footRight;

    private static WrappedModelPart[] pantsLeft = new WrappedModelPart[3];
    private static WrappedModelPart[] pantsRight = new WrappedModelPart[3];
    private static WrappedModelPart bootsLeft;
    private static WrappedModelPart bootsRight;
    private static WrappedModelPart toeFeathersLeft;
    private static WrappedModelPart toeFeathersRight;
    private static WrappedModelPart vultureHockLeft;
    private static WrappedModelPart vultureHockRight;
    private static WrappedModelPart tailNub;
    private static WrappedModelPart cushion;
    private static WrappedModelPart tailCover;
    private static WrappedModelPart tailFeathers;

    private ChickenModelData chickenModelData;
    private final ModelPartLinks partLinks;
    private int renderingEntityId = -1;
    private static Map<String, WrappedModelPart> chickenModelParts = new HashMap<>();
    private static final float earMaxGrowth = GeneticAnimalsConfig.COMMON.adultAgeChicken.get();

    private static Map<String, WrappedModelPart> getModelParts() {
        Map<String, WrappedModelPart> map = new HashMap<>();
        map.put("bChicken", theChicken);
        map.put("bHead", theHead);
        map.put("bEars",  theEars);
        map.put("bComb",  theComb);
        map.put("bWaddles",  theWaddles);
        map.put("bCrest",  theCrest);
        map.put("bBeard",  theBeard);
        map.put("bNeck",  theNeck);
        map.put("bBody",  theBody);
        map.put("bWingL",  theWingLeft);
        map.put("bWingR",  theWingRight);
        map.put("bLegL",  theLegLeft);
        map.put("bLegR",  theLegRight);
        map.put("bFootL",  theFootLeft);
        map.put("bFootR",  theFootRight);
        map.put("bSaddle",  theSaddle);
        map.put("bCoverts",  theTailCoverts);
        map.put("bTail",  theTail);

        map.put("head",  head);
        map.put("headF",  headFeathers);

        map.put("beak",  beak);
        map.put("jaw", jaw);
        map.put("earT",  earTiny);
        map.put("earS",  earSmall);
        map.put("earM",  earMedium);
        map.put("earL",  earLarge);
        map.put("earXl",  earXLarge);
        map.put("waddlesS",  waddlesSmall);
        map.put("waddlesM",  waddlesMedium);
        map.put("waddlesL",  waddlesLarge);
        map.put("waddlesP",  waddlesPea);
        map.put("waddlesB",  waddlesBearded);

        map.put("combDuplex",  combDuplex);
        map.put("combSingleXs",  combSingleXs);
        map.put("combSingleS",  combSingleS);
        map.put("combSingleM",  combSingleM);
        map.put("combSingleL",  combSingleL);
        map.put("combSingleXl",  combSingleXl);
        map.put("combRoseTallS",  combRoseTallS);
        map.put("combRoseTallM",  combRoseTallM);
        map.put("combRoseTallL",  combRoseTallL);
        map.put("combRoseFlatS",  combRoseFlatS);
        map.put("combRoseFlatM",  combRoseFlatM);
        map.put("combRoseFlatL",  combRoseFlatL);
        map.put("combPeaS",  combPeaS);
        map.put("combPeaM",  combPeaM);
        map.put("combPeaL",  combPeaL);
        map.put("combWalnutS",  combWalnutS);
        map.put("combWalnutM",  combWalnutM);
        map.put("combWalnutL",  combWalnutL);
        map.put("combV",  combV);

        map.put("crestS",  crestSmall);
        map.put("crestM",  crestMedium);
        map.put("crestL",  crestLarge);
        map.put("beardN",  beardNakedNeck);
        map.put("beardL",  beardLarge);
        map.put("earTuftL",  earTuftLeft);
        map.put("earTuftR",  earTuftRight);
        map.put("neck",  neck);
        map.put("hackle",  hackle);
        map.put("bodyN",  bodyNaked);
        map.put("bodyF",  bodyFeathers);
        map.put("wingLN",  wingLeftNaked);
        map.put("wingRN",  wingRightNaked);
        map.put("wingLS",  wingLeftSmall);
        map.put("wingRS",  wingRightSmall);
        map.put("wingLM",  wingLeftMedium);
        map.put("wingRM",  wingRightMedium);
        map.put("thighL",  thighLeft);
        map.put("thighR",  thighRight);
        map.put("bloomersL",  bloomersLeft);
        map.put("bloomersR",  bloomersRight);
        map.put("legLSt", legLeftStubby);
        map.put("legLS", legLeftShort);
        map.put("legLM",  legLeftMedium);
        map.put("legLL",  legLeftLong);
        map.put("legRSt",  legRightStubby);
        map.put("legRS",  legRightShort);
        map.put("legRM",  legRightMedium);
        map.put("legRL",  legRightLong);
        map.put("footL",  footLeft);
        map.put("footR",  footRight);
        map.put("bootsL",  bootsLeft);
        map.put("bootsR",  bootsRight);
        map.put("toeFeathersL",  toeFeathersLeft);
        map.put("toeFeathersR",  toeFeathersRight);
        map.put("vultureHocksL",  vultureHockLeft);
        map.put("vultureHocksR",  vultureHockRight);
        map.put("tailN",  tailNub);
        map.put("cushion",  cushion);
        map.put("tailC",  tailCover);
        map.put("tail",  tailFeathers);
        return map;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition base = meshdefinition.getRoot().addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        base.addOrReplaceChild("bChicken", CubeListBuilder.create(), PartPose.offset(0.0F, 17.5F, 0.0F));
        base.addOrReplaceChild("bBody", CubeListBuilder.create(), PartPose.ZERO);
        base.addOrReplaceChild("bNeck", CubeListBuilder.create(), PartPose.offset(0.0F, -2.5F, -3.5F));
        base.addOrReplaceChild("bHead", CubeListBuilder.create(), PartPose.offset(0.0F, -4.625F, 0.3F));
        base.addOrReplaceChild("bEars", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, 0.0F));
        base.addOrReplaceChild("bComb", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -2.5F));
        base.addOrReplaceChild("bWaddles", CubeListBuilder.create(), PartPose.offset(0.0F, -0.5F, -1.0F));
        base.addOrReplaceChild("bCrest", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F,-1.0F));
        base.addOrReplaceChild("bBeard", CubeListBuilder.create(), PartPose.offset(0.0F, 2.5F, 0.0F));
        base.addOrReplaceChild("bWingL", CubeListBuilder.create(), PartPose.offset(3.0F, -5.0F, -3.0F));
        base.addOrReplaceChild("bWingR", CubeListBuilder.create(), PartPose.offset(-3.0F, -5.0F, -3.0F));
        base.addOrReplaceChild("bLegL", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, -0.5F));
        base.addOrReplaceChild("bLegR", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, -0.5F));
        base.addOrReplaceChild("bFootL", CubeListBuilder.create(), PartPose.ZERO);
        base.addOrReplaceChild("bFootR", CubeListBuilder.create(), PartPose.ZERO);
        base.addOrReplaceChild("bSaddle", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, 2.5F));
        base.addOrReplaceChild("bCoverts", CubeListBuilder.create(), PartPose.offset(0.0F,2.0F, 2.0F));
        base.addOrReplaceChild("bTail", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, 0.0F));

        /**
         *      - Heads and HeadParts
         */
        base.addOrReplaceChild("headF",
                CubeListBuilder.create()
                        .texOffs(12, 0)
                        .addBox(-2.0F, -2.5F, -3.0F, 4, 3, 4, new CubeDeformation(-0.5F)),
                PartPose.ZERO
        );
        base.addOrReplaceChild("head", //naked featherless head
                CubeListBuilder.create()
                        .texOffs(0, 5)
                        .addBox(-2.0F, -2.5F, -3.0F, 4, 3, 4, new CubeDeformation(-0.51F)),
                PartPose.ZERO
        );
        base.addOrReplaceChild("beak",
                CubeListBuilder.create()
                        .texOffs(0, 21)
                        .addBox(-0.5F, 0.0F, -2.0F, 1, 1, 2, new CubeDeformation(-0.05F)),
                PartPose.offsetAndRotation(0.0F,  -1.25F, -2.0F, 0.08F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(0, 22)
                        .addBox(-0.5F, 0.0F, -2.0F, 1, 1, 2, new CubeDeformation(-0.06F, -0.4F, -0.15F)),
                PartPose.offset(0.0F,  -0.65F, -2.0F)
        );

        /**
         *  Ears
         */
        base.addOrReplaceChild("earT",
                CubeListBuilder.create()
                        .texOffs(0, 49)
                        .mirror(true)
                        .addBox(-2.0F, 0.0F, -1.0F, 1, 2, 2, new CubeDeformation(-0.25F, -0.5F, -0.5F))
                        .mirror(false)
                        .addBox(1.0F, 0.0F, -1.0F, 1, 2, 2, new CubeDeformation(-0.25F, -0.5F, -0.5F)),
                PartPose.offset(0.0F, -0.75F, -0.625F)
        );
        base.addOrReplaceChild("earS",
                CubeListBuilder.create()
                        .texOffs(0, 49)
                        .mirror(true)
                        .addBox(-2.0F, 0.0F, -1.0F, 1, 2, 2, new CubeDeformation(-0.25F))
                        .mirror(false)
                        .addBox(1.0F, 0.0F, -1.0F, 1, 2, 2, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, -0.75F, -0.625F)
        );
        base.addOrReplaceChild("earM",
                CubeListBuilder.create()
                        .texOffs(0, 49)
                        .mirror(true)
                        .addBox(-2.0F, 0.0F, -1.0F, 1, 3, 3, new CubeDeformation(-0.25F, -0.5F, -0.5F))
                        .mirror(false)
                        .addBox(1.0F, 0.0F, -1.0F, 1, 3, 3, new CubeDeformation(-0.25F, -0.5F, -0.5F)),
                PartPose.offset(0.0F, -0.75F, -1.125F)
        );
        base.addOrReplaceChild("earL",
                CubeListBuilder.create()
                        .texOffs(0, 49)
                        .mirror(true)
                        .addBox(-2.0F, 0.0F, -1.0F, 1, 4, 3, new CubeDeformation(-0.25F, -0.5F, -0.5F))
                        .mirror(false)
                        .addBox(1.0F, 0.0F, -1.0F, 1, 4, 3, new CubeDeformation(-0.25F, -0.5F, -0.5F)),
                PartPose.offset(0.0F, -0.75F, -1.125F)
        );
        base.addOrReplaceChild("earXl",
                CubeListBuilder.create()
                        .texOffs(0, 49)
                        .mirror(true)
                        .addBox(-2.0F, 0.0F, -1.0F, 1, 5, 4, new CubeDeformation(-0.25F, -0.5F, -0.5F))
                        .mirror(false)
                        .addBox(1.0F, 0.0F, -1.0F, 1, 5, 4, new CubeDeformation(-0.25F, -0.5F, -0.5F)),
                PartPose.offset(0.0F, -0.75F, -2.125F)
        );

        /**
         *  Eyes
         */
        base.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(24, 0)
                        .addBox(0.61F, 0.05F, -0.201F, 1, 1, 1, new CubeDeformation(-0.1F))
                        .texOffs(12, 0)
                        .addBox(-1.61F, 0.05F, -0.201F, 1, 1, 1, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, -1.6F, -2.41F)
        );

        /**
         *  Waddles
         */
        base.addOrReplaceChild("waddlesS",
                CubeListBuilder.create()
                        .texOffs(7, -2)
                        .addBox(-0.491F, 0.0F, -2.0F, 0, 1, 2)
                        .addBox(0.491F, 0.0F, -2.0F, 0, 1, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("waddlesM",
                CubeListBuilder.create()
                        .texOffs(7, -2)
                        .addBox(-0.491F, 0.0F, -2.0F, 0, 2, 2)
                        .addBox(0.491F, 0.0F, -2.0F, 0, 2, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("waddlesL",
                    CubeListBuilder.create()
                            .texOffs(7, -2)
                            .addBox(-0.491F, 0.0F, -2.0F, 0, 3, 2)
                            .addBox(0.491F, 0.0F, -2.0F, 0, 3, 2),
                    PartPose.ZERO
        );
        base.addOrReplaceChild("waddlesP",
                    CubeListBuilder.create()
                            .texOffs(7, -2)
                            .addBox(0.0F, 0.0F, -2.0F, 0, 2, 2),
                    PartPose.ZERO
        );
        base.addOrReplaceChild("waddlesB",
                    CubeListBuilder.create()
                            .texOffs(0, 1)
                            .addBox(-0.75F, -0.2F, -2.0F, 1.5F, 1, 1),
                    PartPose.ZERO
        );

        /**
         *     Beard
         */
        base.addOrReplaceChild("beardL",
            CubeListBuilder.create()
                .texOffs(0, 30)
                .addBox(-2.5F, -4.0F, -2.0F, 2, 2, 2)
                .texOffs(0, 34)
                .addBox(-2.0F, -3.5F, -2.75F, 4, 2, 2)
                .texOffs(10, 32)
                .addBox(-1.0F, -2.75F, -3.25F, 2, 2, 2)
                .texOffs(6, 28)
                .addBox(0.5F, -4.0F, -2.0F, 2, 2, 2),
            PartPose.ZERO
        );
        base.addOrReplaceChild("beardN", CubeListBuilder.create()
                .texOffs(0, 30)
                .addBox(-3F, -4F, -2F, 1, 2, 2)
                .texOffs(6, 28)
                .addBox(2F, -4F, -2F, 1, 2, 2)
                .texOffs(0, 34)
                .addBox(-2F, -3.0F, -2.75F, 2, 2, 2)
                .texOffs(4, 34)
                .addBox(0F, -3F, -2.75F, 2, 2, 2)
                .texOffs(10, 32)
                .addBox(-0.5F, -2.0F, -3.5F, 1, 1, 1),
            PartPose.ZERO
        );

        /**
         *      EarTufts
         */
        base.addOrReplaceChild("earTuftL", CubeListBuilder.create()
                .texOffs(19, 8)
                .addBox(-3.0F, 0.0F, 0.0F, 3, 2, 0),
            PartPose.offsetAndRotation(-1.5F, -1.5F, -1.0F, 0.0F, Mth.HALF_PI*0.5F, 0.0F)
        );
        base.addOrReplaceChild("earTuftR", CubeListBuilder.create()
                .mirror(true)
                .texOffs(22, 8)
                .addBox(0.0F, 0.0F, 0.0F, 3, 2, 0),
            PartPose.offsetAndRotation(1.5F, -1.5F, -1.0F, 0.0F, -Mth.HALF_PI*0.5F, 0.0F)
        );

        /**
         *      Crests
         */
        base.addOrReplaceChild("crestS", CubeListBuilder.create()
                        .texOffs(0, 38)
                        .addBox(-2.0F, -3.0F, -2.0F, 4, 4, 4, new CubeDeformation(-0.4F)),
                PartPose.ZERO
        );
        base.addOrReplaceChild("crestM", CubeListBuilder.create()
                        .texOffs(0, 38)
                        .addBox(-2.0F, -3.0F, -2.0F, 4, 4, 4, new CubeDeformation(0.1F)),
                PartPose.ZERO
        );
        base.addOrReplaceChild("crestL", CubeListBuilder.create()
                        .texOffs(0, 38)
                        .addBox(-2.0F, -4.0F, -2.0F, 4, 4, 4, new CubeDeformation(0.5F)),
                PartPose.ZERO
        );

        /**
         *      Combs
         */
        base.addOrReplaceChild("combSingleXs",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-0.5F, -2.0F, -2.5F, 1, 2, 1, new CubeDeformation(-0.25F))
                    .addBox(-0.5F, -1.75F, -2.0F, 1, 1.75F, 1, new CubeDeformation(-0.25F))
                    .addBox(-0.5F, -2.25F, -1.5F, 1, 2, 1, new CubeDeformation(-0.25F))
                    .addBox(-0.5F, -1.75F, -1.0F, 1, 1, 1, new CubeDeformation(-0.25F))
                    .addBox(-0.5F, -2.0F, -0.5F, 1, 1, 1, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combSingleS",
                    CubeListBuilder.create()
                        .texOffs(0, 0)
                            .texOffs(0, 0)
                            .addBox(-0.5F, -1.75F, -3.0F, 1, 1.0F, 1, new CubeDeformation(-0.125F))
                            .addBox(-0.5F, -2.5F, -2.5F, 1, 2.5F, 1, new CubeDeformation(-0.124F))
                            .addBox(-0.5F, -1.75F, -2.0F, 1, 1.75F, 1, new CubeDeformation(-0.125F))
                            .addBox(-0.5F, -2.5F, -1.25F, 1, 2.5F, 1, new CubeDeformation(-0.124F))
                            .addBox(-0.5F, -1.75F, -0.75F, 1, 1.75F, 1, new CubeDeformation(-0.125F))
                            .addBox(-0.5F, -2.0F, 0.0F, 1, 1, 1, new CubeDeformation(-0.125F)),
                    PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        CubeDeformation cubeDeformation = new CubeDeformation(-0.125F, 0.0F, 0.0F);
        base.addOrReplaceChild("combSingleM",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -2.5F, -2.0F, 1, 2, 1, cubeDeformation)
                        .addBox(-0.5F, -2.0F, -1.0F, 1, 1.5F, 1, cubeDeformation)
                        .addBox(-0.5F, -2.5F, 0.0F, 1, 2, 1, cubeDeformation)
                        .addBox(-0.5F, -1.5F, 1.0F, 1, 1, 1, cubeDeformation),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combSingleL",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                        .addBox(-0.5F, -2.5F, -3.5F, 1, 1, 1, cubeDeformation)
                        .addBox(-0.5F, -2.0F, -3.0F, 1, 2.0F, 1, cubeDeformation)
                        .addBox(-0.5F, -3.5F, -2.0F, 1, 3.5F, 1, cubeDeformation)
                        .addBox(-0.5F, -2.5F, -1.0F, 1, 2.5F, 1, cubeDeformation)
                        .addBox(-0.5F, -4.0F, 0.0F, 1, 4, 1, cubeDeformation)
                        .addBox(-0.5F, -2.5F, 1.0F, 1, 2, 1, cubeDeformation)
                        .addBox(-0.5F, -3.5F, 2.0F, 1, 3, 1, cubeDeformation)
                        .addBox(-0.5F, -2.0F, 3.0F, 1, 1, 1, cubeDeformation),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combSingleXl",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                        .addBox(-0.5F, -3.5F, -3.5F, 1, 2, 1, cubeDeformation)
                        .addBox(-0.5F, -2.5F, -3.0F, 1, 2, 1, new CubeDeformation(-0.1255F, 0.0F, 0.001F))
                        .addBox(-0.5F, -5.0F, -2.0F, 1, 4.5F, 1, cubeDeformation)
                        .addBox(-0.5F, -3.5F, -1.0F, 1, 3, 1, cubeDeformation)
                        .addBox(-0.5F, -4.5F, 0.0F, 1, 4, 1, cubeDeformation)
                        .addBox(-0.5F, -5.5F, 0.5F, 1, 1, 1, cubeDeformation)
                        .addBox(-0.5F, -3.5F, 1.0F, 1, 3, 1, cubeDeformation)
                        .addBox(-0.5F, -4.5F, 2.0F, 1, 4, 1, cubeDeformation)
                        .addBox(-0.5F, -5.0F, 2.5F, 1, 1, 1, cubeDeformation)
                        .addBox(-0.5F, -3.0F, 3.0F, 1, 2, 1, cubeDeformation)
                        .addBox(-0.5F, -3.5F, 4.0F, 1, 2, 1, cubeDeformation)
                ,
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combRoseTallS",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-0.5F, -2.25F, -2.625F, 1, 2, 1, new CubeDeformation(-0.1F))
                    .addBox(-0.5F, -2.65F, -2.125F, 1, 1, 1, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combRoseTallM",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-0.5F, -2.25F, -2.0F, 1, 2, 1, new CubeDeformation(0.25F))
                    .addBox(-0.5F, -3.25F, -1.0F, 1, 1, 1),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combRoseTallL",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                        .addBox(-0.5F, -2.25F, -2.75F, 1, 2, 2, new CubeDeformation(0.2F))
                        .addBox(-0.5F, -3.25F, -0.75F, 1, 2, 1)
                        .addBox(-0.5F, -4.25F, -0.25F, 1, 1, 1),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combRoseFlatS",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.5F, -2.0F, 1, 1, 1)
                        .addBox(-0.5F, -1.4F, -1.0F, 1, 1, 1),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combRoseFlatM",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -2.0F, -2.0F, 1, 1, 1, new CubeDeformation(0.25F))
                        .addBox(-0.5F, -2.0F, -1.0F, 1, 1, 1),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combRoseFlatL",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, -1.75F, -2.5F, 2, 1, 2)
                        .addBox(-0.5F, -1.5F, -0.5F, 1, 1, 1, new CubeDeformation(0.2F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combPeaS",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.5F, -2.75F, 1, 1, 1, new CubeDeformation(-0.15F))
                        .addBox(-0.5F, -1.5F, -2.4F, 1, 1, 1, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combPeaM",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.5F, -2.75F, 1, 1, 1)
                        .addBox(-0.5F, -2.0F, -2.25F, 1, 2, 1, new CubeDeformation(-0.2F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combPeaL",
                    CubeListBuilder.create()
                            .texOffs(0, 0)
                            .addBox(-0.5F, -1.5F, -2.75F, 1, 1, 1, new CubeDeformation(0.0F, 0.1F, 0.1F))
                            .addBox(-0.5F, -2.0F, -2.25F, 1, 2, 1, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combWalnutS",
                    CubeListBuilder.create()
                            .texOffs(0, 0)
                            .addBox(-0.5F, -0.9F, -3.0F, 1, 1, 1, new CubeDeformation(-0.25F)),
                    PartPose.offset(0.0F, 0.5F, 2.5F)
            );
        base.addOrReplaceChild("combWalnutM",
                    CubeListBuilder.create()
                            .texOffs(0, 0)
                            .addBox(-0.5F, -1.1F, -3.0F, 1, 1, 1),
                    PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combWalnutL",
                    CubeListBuilder.create()
                            .texOffs(0, 0)
                            .addBox(-1.0F, -1.5F, -3.25F, 2, 2, 1, new CubeDeformation(-0.125F))
                            .addBox(-0.5F, -1.5F, -2.75F, 1, 1, 1),
                    PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("combV",
                    CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.0F, -3.0F, 1, 1, 1, new CubeDeformation(0.0F, 0.1F, 0.0F))
                        .addBox(-0.1F, -1.75F, -2.75F, 1, 1, 1, new CubeDeformation(-0.2F))
                        .addBox(-0.9F, -1.75F, -2.75F, 1, 1, 1, new CubeDeformation(-0.2F))
                        .addBox(0.1F, -2.1F, -2.5F, 1, 1, 1, new CubeDeformation(-0.3F))
                        .addBox(-1.1F, -2.1F, -2.5F, 1, 1, 1, new CubeDeformation(-0.3F)),
                    PartPose.offset(0.0F, 1.0F, 2.5F)
            );
        base.addOrReplaceChild("comb", CubeListBuilder.create(), PartPose.ZERO);
        base.addOrReplaceChild("combDuplex", CubeListBuilder.create(), PartPose.ZERO);

        /**
         *      CombRoot
         */

        cubeDeformation = new CubeDeformation(-0.1251F, 0.0F, 0.0001F);

        base.addOrReplaceChild("combRootSingleXs",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.5F, -3.0F, 1, 2, 1, new CubeDeformation(-0.25F))
                        .addBox(-0.5F, -1.5F, -2.5F, 1, 1.5F, 1, new CubeDeformation(-0.25F))
                        .addBox(-0.5F, -1.5F, -2.0F, 1, 1.75F, 1, new CubeDeformation(-0.25F))
                        .addBox(-0.5F, -1.5F, -1.5F, 1, 1.25F, 1, new CubeDeformation(-0.25F))
                        .addBox(-0.5F, -1.5F, -1.0F, 1, 0.75F, 1, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootSingleS",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.5F, -3.0F, 1, 1.75F, 1, new CubeDeformation(-0.125F))
                        .addBox(-0.5F, -1.5F, -2.5F, 1, 1, 1, new CubeDeformation(-0.125F))
                        .addBox(-0.5F, -1.5F, -2.25F, 1, 1.25F, 2, new CubeDeformation(-0.125F))
                        .addBox(-0.5F, -1.5F, -0.75F, 1, 0.75F, 1, new CubeDeformation(-0.125F))
                ,
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootSingleM",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.0F, -3.0F, 1, 1, 1, cubeDeformation)
                        .addBox(-0.5F, -1.5F, -3.0F, 1, 1, 1, cubeDeformation)
                        .addBox(-0.5F, -1.5F, -2.0F, 1, 2, 1, cubeDeformation)
                        .addBox(-0.5F, -1.5F, -1.0F, 1, 1.5F, 1, cubeDeformation)
                        .addBox(-0.5F, -1.5F, 0.0F, 1, 1, 1, cubeDeformation),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootSingleL",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.5F, -3.0F, 1, 2, 1, cubeDeformation)
                        .addBox(-0.5F, -1.5F, -2.0F, 1, 2, 1, cubeDeformation),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootSingleXl",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.5F, -3.0F, 1, 2, 1, cubeDeformation)
                        .addBox(-0.5F, -1.5F, -2.0F, 1, 1.5F, 1, cubeDeformation)
                        .addBox(-0.5F, -1.5F, -1.0F, 1, 2, 1, cubeDeformation)
                ,
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootRoseTallS",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1F, -1.5F, -3.125F, 2, 2, 1, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootRoseTallM",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.25F, -3.0F, 1, 1, 1, new CubeDeformation(0.5F, 0.5F, 0.0F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootRoseTallL",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, -1.25F, -3.25F, 2, 2, 1),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootRoseFlatS",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.0F, -2.5F, 1, 1, 1, new CubeDeformation(0.1F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootRoseFlatM",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, -1.5F, -2.0F, 2, 1, 1)
                        .addBox(-1.0F, -1.5F, -3.0F, 2, 2, 1),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootRoseFlatL",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, -1.5F, -3.25F, 2, 2, 1),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootPeaS",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.0F, -3.0F, 1, 1, 1, new CubeDeformation(-0.25F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootPeaM",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.0F, -3.125F, 1, 1, 2, new CubeDeformation(-0.2F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );
        base.addOrReplaceChild("combRootPeaL",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.5F, -1.0F, -3.125F, 1, 1, 2, new CubeDeformation(-0.1F)),
                PartPose.offset(0.0F, 1.0F, 2.5F)
        );

        /**
         *      Necks
         */
        base.addOrReplaceChild("neck", CubeListBuilder.create()
                        .texOffs(0, 15)
                        .addBox(-0.5F, -5.0F, -1.0F, 1, 5, 1)
                        .texOffs(0, 19)
                        .addBox(-0.5F,-1.0F,0.0F, 1, 1, 1),
                PartPose.rotation(Mth.HALF_PI*-0.1F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("hackle", CubeListBuilder.create()
                        .texOffs(48, 13)
                        .addBox(-2.0F, -3.0F, -2.0F, 4, 6, 4, new CubeDeformation(-0.4F)),
                PartPose.offset(0.0F, -2.0F, 0.0F)
        );

        /**
         *      Bodies
         */
        base.addOrReplaceChild("bodyN", CubeListBuilder.create()
                        .texOffs(40, 52)
                        .addBox(-2.5F, -2.5F, -3.5F, 5, 5, 7, new CubeDeformation(-0.51F)),
                PartPose.offset(0.0F, -3.0F, 0.0F)
        );
        base.addOrReplaceChild("bodyF", CubeListBuilder.create()
                        .texOffs(12, 10)
                        .addBox(-3.0F, -3.0F, -4.0F, 6, 6, 8),
                PartPose.offset(0.0F, -3.0F, 0.0F)
        );

        /**
         *      Wings
         */
        base.addOrReplaceChild("wingLM", CubeListBuilder.create()
                        .texOffs(30, 24)
                        .addBox(0.0F, 0.0F, 0.0F, 1, 4, 6),
                PartPose.ZERO
        );
        base.addOrReplaceChild("wingLS", CubeListBuilder.create()
                        .texOffs(31, 25)
                        .addBox(0.0F, 0.0F, 0.0F, 1, 3, 5),
                PartPose.ZERO
        );
        base.addOrReplaceChild("wingLN", CubeListBuilder.create()
                        .texOffs(47, 58)
                        .addBox(-0.5F, 0.0F, 0.0F, 1, 2, 3),
                PartPose.offsetAndRotation(-0.5F, 0.0F, 0.0F, 0.0F, 0.4F, 0.0F)
        );

        base.addOrReplaceChild("wingRM", CubeListBuilder.create()
                        .texOffs(16, 24)
                        .addBox(-1.0F, 0.0F, 0.0F, 1, 4, 6),
                PartPose.ZERO
        );
        base.addOrReplaceChild("wingRS", CubeListBuilder.create()
                        .texOffs(17, 25)
                        .addBox(-1.0F, 0.0F, 0.0F, 1, 3, 5),
                PartPose.ZERO
        );
        base.addOrReplaceChild("wingRN", CubeListBuilder.create()
                        .texOffs(47, 58)
                        .addBox(-0.5F, 0.0F, 0.0F, 1, 2, 3),
                PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.0F, -0.4F, 0.0F)
        );

        /**
         *      Legs
         */
        base.addOrReplaceChild("thighL", CubeListBuilder.create()
                        .texOffs(40, 59)
                        .addBox(-1.0F, -1.0F, 0.5F, 2, 2, 3),
                PartPose.offset(-1.5F, -1.0F, 0.0F)
        );
        base.addOrReplaceChild("thighR", CubeListBuilder.create()
                        .texOffs(54, 59)
                        .addBox(-1.0F, -1.0F, 0.5F, 2, 2, 3),
                PartPose.offset(1.5F, -1.0F, 0.0F)
        );

        base.addOrReplaceChild("legLSt", CubeListBuilder.create()
                        .texOffs(8, 21)
                        .addBox(-0.5F, 0.5F, 1.0F, 1, 3, 1),
                PartPose.offset(-1.5F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("legLS", CubeListBuilder.create()
                        .texOffs(8, 21)
                        .addBox(-0.5F, 0.5F, 1.0F, 1, 4, 1),
                PartPose.offset(-1.5F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("legLM", CubeListBuilder.create()
                        .texOffs(8, 21)
                        .addBox(-0.5F, 0.5F, 1.0F, 1, 5, 1),
                PartPose.offset(-1.5F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("legLL", CubeListBuilder.create()
                        .texOffs(8, 21)
                        .addBox(-0.5F, 0.5F, 1.0F, 1, 2, 1)
                        .addBox(-0.5F, 2.5F, 1.0F, 1, 5, 1),
                PartPose.offset(-1.5F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("legRSt", CubeListBuilder.create()
                        .texOffs(8, 21)
                        .addBox(-0.5F, 0.5F, 1.0F, 1, 3, 1),
                PartPose.offset(1.5F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("legRS", CubeListBuilder.create()
                        .texOffs(8, 21)
                        .addBox(-0.5F, 0.5F, 1.0F, 1, 4, 1),
                PartPose.offset(1.5F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("legRM", CubeListBuilder.create()
                        .texOffs(8, 21)
                        .addBox(-0.5F, 0.5F, 1.0F, 1, 5, 1),
                PartPose.offset(1.5F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("legRL", CubeListBuilder.create()
                        .texOffs(8, 21)
                        .addBox(-0.5F, 0.5F, 1.0F, 1, 2, 1)
                        .addBox(-0.5F, 2.5F, 1.0F, 1, 5, 1),
                PartPose.offset(1.5F, 0.0F, 0.0F)
        );

        base.addOrReplaceChild("footL", CubeListBuilder.create()
                        .texOffs(1, 26)
                        .addBox(-3.0F, 0.19F, 0.0F, 3, 1, 1)
                        .texOffs(3, 26)
                        .addBox(-2.0F, 0.19F, -1.0F, 1, 1, 1),
                PartPose.ZERO
        );
        base.addOrReplaceChild("footR", CubeListBuilder.create()
                        .texOffs(1, 26)
                        .addBox(0.0F, 0.18F, 0.0F, 3, 1, 1)
                        .texOffs(3, 26)
                        .addBox(1.0F, 0.18F, -1.0F, 1, 1, 1),
                PartPose.ZERO
        );

        /**
         *      Leg Feathers
         */
        base.addOrReplaceChild("bloomersL", CubeListBuilder.create()
                        .texOffs(38, 20)
                        .addBox(-1.5F, -1.5F, 0.0F, 3, 3, 4, new CubeDeformation(0.5F)),
                PartPose.ZERO
        );
        base.addOrReplaceChild("bloomersR", CubeListBuilder.create()
                        .texOffs(50, 23)
                        .addBox(-1.5F, -1.5F, 0.0F, 3, 3, 4, new CubeDeformation(0.5F)),
                PartPose.ZERO
        );

        base.addOrReplaceChild("pantsL", CubeListBuilder.create()
                        .texOffs(40, 11)
                        .addBox(-2.0F, 0.901F, 0.5F, 2, 3, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("pantsLM", CubeListBuilder.create()
                        .texOffs(40, 11)
                        .addBox(-2.0F, 1.901F, 0.5F, 2, 4, 2)
                        .addBox(-2.0F, -0.099F, 0.5F, 2, 2, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("pantsLL", CubeListBuilder.create()
                        .texOffs(40, 11)
                        .addBox(-2.0F, 3.901F, 0.5F, 2, 4, 2)
                        .addBox(-2.0F, 1.901F, 0.5F, 2, 2, 2)
                        .addBox(-2.0F, 0.901F, 0.5F, 2, 1, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("pantsR", CubeListBuilder.create()
                        .texOffs(32, 11)
                        .addBox(0.0F, 0.901F, 0.5F, 2, 3, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("pantsRM", CubeListBuilder.create()
                        .texOffs(32, 11)
                        .addBox(0.0F, 1.901F, 0.5F, 2, 4, 2)
                        .addBox(0.0F, -0.099F, 0.5F, 2, 2, 2),
                PartPose.ZERO
        );
        base.addOrReplaceChild("pantsRL", CubeListBuilder.create()
                        .texOffs(32, 11)
                        .addBox(0.0F, 3.901F, 0.5F, 2, 4, 2)
                        .addBox(0.0F, 1.901F, 0.5F, 2, 2, 2)
                        .addBox(0.0F, 0.901F, 0.5F, 2, 1, 2),
                PartPose.ZERO
        );

        base.addOrReplaceChild("bootsL", CubeListBuilder.create()
                        .texOffs(38, 0)
                        .addBox(0.0F, 0.9F, 0.0F, 5, 5, 0),
                PartPose.offsetAndRotation(-2.25F, 0.0F, 4.0F, 0.0F, Mth.HALF_PI, 0.0F)
        );
        base.addOrReplaceChild("bootsR", CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(0.0F, 0.9F, 0.0F, 5, 5, 0),
                PartPose.offsetAndRotation(2.25F, 0.0F, 4.0F, 0.0F, Mth.HALF_PI, 0.0F)
        );

        base.addOrReplaceChild("toeFeathersL", CubeListBuilder.create()
                        .texOffs(4, 12)
                        .addBox(-6.0F, 0.9F, -2.0F, 5, 0, 6),
                PartPose.ZERO
        );
        base.addOrReplaceChild("toeFeathersR", CubeListBuilder.create()
                        .texOffs(6, 24)
                        .addBox(1.0F, 0.9F, -2.0F, 5, 0, 6),
                PartPose.ZERO
        );

        base.addOrReplaceChild("vultureHocksL", CubeListBuilder.create()
                        .texOffs(28, 23)
                        .addBox(-3.5F, 0.0F, 2.5F, 0, 3, 4, new CubeDeformation(0.0F, -0.2F, -0.2F)),
                PartPose.ZERO
        );
        base.addOrReplaceChild("vultureHocksR", CubeListBuilder.create()
                        .texOffs(24, 23)
                        .addBox(3.5F, 0.0F, 2.5F, 0, 3, 4, new CubeDeformation(0.0F, -0.2F, -0.2F)),
                PartPose.ZERO
        );

        /**
         *      Saddles
         */
        base.addOrReplaceChild("cushion", CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-2.5F, -3.5F, 0.0F, 5, 5, 5, new CubeDeformation(-0.001F)),
                PartPose.ZERO
        );
        base.addOrReplaceChild("tailN", CubeListBuilder.create()
                        .texOffs(46, 58)
                        .addBox(-0.5F, -2.0F, 0.0F, 1,2,1),
                PartPose.ZERO
        );

        /**
         *      Tail Coverts
         */
        base.addOrReplaceChild("tailC", CubeListBuilder.create()
                        .texOffs(48, 0)
                        .addBox(-1.0F, -7.25F, -1.5F, 2, 7, 6),
                PartPose.ZERO
        );

        /**
         *      Tails
         */
        base.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(24, 14)
                        .addBox(0.0F, -9.5F, -3.0F, 0, 16, 20),
                PartPose.ZERO
        );

        /**
         *      Equipment
         */
        base.addOrReplaceChild("collar", CubeListBuilder.create()
                        .texOffs(2, 53)
                        .addBox(-4.5F, -2.0F, -3.0F, 9,  2, 9)
                        .texOffs(28, 54)
                        .addBox(0.0F, -2.6666F, -5.0F, 0,  4, 4),
                PartPose.offsetAndRotation(0.0F, 0.0F, -0.25F, Mth.HALF_PI * 0.5F, 0.0F, 0.0F)
        );
        base.addOrReplaceChild("collarH", CubeListBuilder.create()
                        .texOffs(30, 52)
                        .addBox(-1.5F, 0.0F, -1.5F, 3, 3, 3, new CubeDeformation(-1.0F)),
                PartPose.offsetAndRotation(0.0F, -1.5F, -3.0F, Mth.HALF_PI * -0.5F, 0.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public ModelEnhancedChicken(ModelPart modelPart) {
        super(modelPart);
        ModelPart base = modelPart.getChild("base");

        theChicken = new WrappedModelPart("bChicken", base);
        theBody = new WrappedModelPart("bBody", base);
        theLegLeft = new WrappedModelPart("bLegL", base);
        theLegRight = new WrappedModelPart("bLegR", base);
        theFootLeft = new WrappedModelPart("bFootL", base);
        theFootRight = new WrappedModelPart("bFootR", base);
        theNeck = new WrappedModelPart("bNeck", base);
        theHead = new WrappedModelPart("bHead", base);
        theEars = new WrappedModelPart("bEars", base, false);
        theWingLeft = new WrappedModelPart("bWingL", base);
        theWingRight = new WrappedModelPart("bWingR", base);
        theSaddle = new WrappedModelPart("bSaddle", base);
        theTailCoverts = new WrappedModelPart("bCoverts", base);
        theTail = new WrappedModelPart("bTail", base);
        theComb = new WrappedModelPart("bComb", base);
        theWaddles = new WrappedModelPart("bWaddles", base);
        theCrest = new WrappedModelPart("bCrest", base);
        theBeard = new WrappedModelPart("bBeard", base);


        head = new WrappedModelPart("head", base);
        headFeathers = new WrappedModelPart("headF", base);

        beak = new WrappedModelPart("beak", base);
        jaw = new WrappedModelPart("jaw", base);
        eyes = new WrappedModelPart("eyes", base);

        earTiny = new WrappedModelPart("earT", base);
        earSmall = new WrappedModelPart("earS", base);
        earMedium = new WrappedModelPart("earM", base);
        earLarge = new WrappedModelPart("earL", base);
        earXLarge = new WrappedModelPart("earXl", base);

        hackle = new WrappedModelPart("hackle", base);
        neck = new WrappedModelPart("neck", base);

        comb = new WrappedModelPart("comb", base, false);
        combDuplex = new WrappedModelPart("combDuplex", base, false);
        combSingleXs = new WrappedModelPart("combSingleXs", base);
        combSingleS = new WrappedModelPart("combSingleS", base);
        combSingleM = new WrappedModelPart("combSingleM", base);
        combSingleL = new WrappedModelPart("combSingleL", base);
        combSingleXl = new WrappedModelPart("combSingleXl", base);
        combRoseTallS = new WrappedModelPart("combRoseTallS", base);
        combRoseTallM = new WrappedModelPart("combRoseTallM", base);
        combRoseTallL = new WrappedModelPart("combRoseTallL", base);
        combRoseFlatS = new WrappedModelPart("combRoseFlatS", base);
        combRoseFlatM = new WrappedModelPart("combRoseFlatM", base);
        combRoseFlatL = new WrappedModelPart("combRoseFlatL", base);
        combPeaS = new WrappedModelPart("combPeaS", base);
        combPeaM = new WrappedModelPart("combPeaM", base);
        combPeaL = new WrappedModelPart("combPeaL", base);
        combWalnutS = new WrappedModelPart("combWalnutS", base);
        combWalnutM = new WrappedModelPart("combWalnutM", base);
        combWalnutL = new WrappedModelPart("combWalnutL", base);
        combV = new WrappedModelPart("combV", base);

        combRootSingleXs = new WrappedModelPart("combRootSingleXs", base);
        combRootSingleS = new WrappedModelPart("combRootSingleS", base);
        combRootSingleM = new WrappedModelPart("combRootSingleM", base);
        combRootSingleL = new WrappedModelPart("combRootSingleL", base);
        combRootSingleXl = new WrappedModelPart("combRootSingleXl", base);
        combRootRoseTallS = new WrappedModelPart("combRootRoseTallS", base);
        combRootRoseTallM = new WrappedModelPart("combRootRoseTallM", base);
        combRootRoseTallL = new WrappedModelPart("combRootRoseTallL", base);
        combRootRoseFlatS = new WrappedModelPart("combRootRoseFlatS", base);
        combRootRoseFlatM = new WrappedModelPart("combRootRoseFlatM", base);
        combRootRoseFlatL = new WrappedModelPart("combRootRoseFlatL", base);
        combRootPeaS = new WrappedModelPart("combRootPeaS", base);
        combRootPeaM = new WrappedModelPart("combRootPeaM", base);
        combRootPeaL = new WrappedModelPart("combRootPeaL", base);

        waddlesSmall = new WrappedModelPart("waddlesS", base);
        waddlesMedium = new WrappedModelPart("waddlesM", base);
        waddlesLarge = new WrappedModelPart("waddlesL", base);
        waddlesPea = new WrappedModelPart("waddlesP", base);
        waddlesBearded = new WrappedModelPart("waddlesB", base);
        crestSmall = new WrappedModelPart("crestS", base);
        crestMedium = new WrappedModelPart("crestM", base);
        crestLarge = new WrappedModelPart("crestL", base);
        earTuftLeft = new WrappedModelPart("earTuftL", base);
        earTuftRight = new WrappedModelPart("earTuftR", base);
        beardNakedNeck = new WrappedModelPart("beardN", base);
        beardLarge = new WrappedModelPart("beardL", base);
        bodyNaked = new WrappedModelPart("bodyN", base);
        bodyFeathers = new WrappedModelPart("bodyF", base);
        wingLeftNaked = new WrappedModelPart("wingLN", base);
        wingRightNaked = new WrappedModelPart("wingRN", base);
        wingLeftSmall = new WrappedModelPart("wingLS", base);
        wingLeftMedium = new WrappedModelPart("wingLM", base);
        wingRightSmall = new WrappedModelPart("wingRS", base);
        wingRightMedium = new WrappedModelPart("wingRM", base);
        thighLeft = new WrappedModelPart("thighL", base);
        thighRight = new WrappedModelPart("thighR", base);
        legLeftStubby = new WrappedModelPart("legLSt", base);
        legLeftShort = new WrappedModelPart("legLS", base);
        legLeftMedium = new WrappedModelPart("legLM", base);
        legLeftLong = new WrappedModelPart("legLL", base);
        legRightStubby = new WrappedModelPart("legRSt", base);
        legRightShort = new WrappedModelPart("legRS", base);
        legRightMedium = new WrappedModelPart("legRM", base);
        legRightLong = new WrappedModelPart("legRL", base);
        footLeft = new WrappedModelPart("footL", base);
        footRight = new WrappedModelPart("footR", base);
        bloomersLeft = new WrappedModelPart("bloomersL", base);
        bloomersRight = new WrappedModelPart("bloomersR", base);
        pantsLeft[0] = new WrappedModelPart("pantsL", base);
        pantsLeft[1] = new WrappedModelPart("pantsLM", base);
        pantsLeft[2] = new WrappedModelPart("pantsLL", base);
        pantsRight[0] = new WrappedModelPart("pantsR", base);
        pantsRight[1] = new WrappedModelPart("pantsRM", base);
        pantsRight[2] = new WrappedModelPart("pantsRL", base);
        bootsLeft = new WrappedModelPart("bootsL", base);
        bootsRight = new WrappedModelPart("bootsR", base);
        toeFeathersLeft = new WrappedModelPart("toeFeathersL", base);
        toeFeathersRight = new WrappedModelPart("toeFeathersR", base);
        vultureHockLeft = new WrappedModelPart("vultureHocksL", base);
        vultureHockRight = new WrappedModelPart("vultureHocksR", base);
        tailNub = new WrappedModelPart("tailN", base);
        cushion = new WrappedModelPart("cushion", base);
        tailCover = new WrappedModelPart("tailC", base);
        tailFeathers = new WrappedModelPart("tail", base);

        theChicken.addChild(theBody);
        theChicken.addChild(theLegLeft);
        theChicken.addChild(theLegRight);
        theBody.addChild(theNeck);
        theBody.addChild(theWingLeft);
        theBody.addChild(theWingRight);
        theBody.addChild(theSaddle);
        theNeck.addChild(theHead);
        theHead.addChild(theComb);
        theHead.addChild(theEars);
        theHead.addChild(theWaddles);
        theHead.addChild(theCrest);
        theHead.addChild(theBeard);
        theLegLeft.addChild(theFootLeft);
        theLegRight.addChild(theFootRight);

        theNeck.addChild(hackle);
        theNeck.addChild(neck);

        theHead.addChild(head);
        theHead.addChild(headFeathers);
        theHead.addChild(beak);
        theHead.addChild(jaw);
        theHead.addChild(eyes);

        theEars.addChild(earTiny);
        theEars.addChild(earSmall);
        theEars.addChild(earMedium);
        theEars.addChild(earLarge);
        theEars.addChild(earXLarge);
        theEars.addChild(earTuftLeft);
        theEars.addChild(earTuftRight);

        theComb.addChild(comb);
        theComb.addChild(combDuplex);

        theComb.addChild(combRootSingleXs);
        theComb.addChild(combRootSingleS);
        theComb.addChild(combRootSingleM);
        theComb.addChild(combRootSingleL);
        theComb.addChild(combRootSingleXl);
        theComb.addChild(combRootRoseTallS);
        theComb.addChild(combRootRoseTallM);
        theComb.addChild(combRootRoseTallL);
        theComb.addChild(combRootRoseFlatS);
        theComb.addChild(combRootRoseFlatM);
        theComb.addChild(combRootRoseFlatL);
        theComb.addChild(combRootPeaS);
        theComb.addChild(combRootPeaM);
        theComb.addChild(combRootPeaL);

        comb.addChild(combSingleXs);
        comb.addChild(combSingleS);
        comb.addChild(combSingleM);
        comb.addChild(combSingleL);
        comb.addChild(combSingleXl);
        comb.addChild(combRoseTallS);
        comb.addChild(combRoseTallM);
        comb.addChild(combRoseTallL);
        comb.addChild(combRoseFlatS);
        comb.addChild(combRoseFlatM);
        comb.addChild(combRoseFlatL);
        comb.addChild(combPeaS);
        comb.addChild(combPeaM);
        comb.addChild(combPeaL);
        comb.addChild(combWalnutS);
        comb.addChild(combWalnutM);
        comb.addChild(combWalnutL);
        comb.addChild(combV);

        for (WrappedModelPart part : comb.children) {
            combDuplex.addChild(part);
        }

        theWaddles.addChild(waddlesSmall);
        theWaddles.addChild(waddlesMedium);
        theWaddles.addChild(waddlesLarge);
        theWaddles.addChild(waddlesPea);
        theWaddles.addChild(waddlesBearded);

        theCrest.addChild(crestSmall);
        theCrest.addChild(crestMedium);
        theCrest.addChild(crestLarge);

        theBeard.addChild(beardLarge);
        theBeard.addChild(beardNakedNeck);

        theBody.addChild(bodyNaked);
        theBody.addChild(bodyFeathers);
        theBody.addChild(thighLeft);
        theBody.addChild(thighRight);
        thighLeft.addChild(bloomersLeft);
        thighRight.addChild(bloomersRight);

        theWingLeft.addChild(wingLeftSmall);
        theWingLeft.addChild(wingLeftMedium);
        theWingLeft.addChild(wingLeftNaked);

        theWingRight.addChild(wingRightSmall);
        theWingRight.addChild(wingRightMedium);
        theWingRight.addChild(wingRightNaked);

        theLegLeft.addChild(legLeftStubby);
        theLegLeft.addChild(legLeftShort);
        theLegLeft.addChild(legLeftMedium);
        theLegLeft.addChild(legLeftLong);
        theLegLeft.addChild(bootsLeft);
        theLegLeft.addChild(vultureHockLeft);
        theLegRight.addChild(legRightStubby);
        theLegRight.addChild(legRightShort);
        theLegRight.addChild(legRightMedium);
        theLegRight.addChild(legRightLong);
        theLegRight.addChild(bootsRight);
        theLegRight.addChild(vultureHockRight);

        legLeftStubby.addChild(pantsLeft[0]);
        legLeftShort.addChild(pantsLeft[0]);
        legLeftMedium.addChild(pantsLeft[1]);
        legLeftLong.addChild(pantsLeft[2]);
        legRightStubby.addChild(pantsRight[0]);
        legRightShort.addChild(pantsRight[0]);
        legRightMedium.addChild(pantsRight[1]);
        legRightLong.addChild(pantsRight[2]);

        theFootLeft.addChild(footLeft);
        theFootLeft.addChild(toeFeathersLeft);
        theFootRight.addChild(footRight);
        theFootRight.addChild(toeFeathersRight);

        theSaddle.addChild(theTailCoverts);
        theSaddle.addChild(cushion);
        theSaddle.addChild(tailNub);

        theTailCoverts.addChild(theTail);
        theTailCoverts.addChild(tailCover);

        theTail.addChild(tailFeathers);

        /**
         *      Equipment
         */
        this.collar = new WrappedModelPart("collar", base);
        this.collarHardware = new WrappedModelPart("collarH", base);
        theNeck.addChild(this.collar);

        this.collar.addChild(this.collarHardware);

        chickenModelParts = getModelParts();

        this.partLinks = new ModelPartLinks(ChickenJoint.class)
                .bind(ChickenJoint.ROOT, theChicken)
                .bind(ChickenJoint.BODY, theBody)
                .bind(ChickenJoint.NECK, theNeck)
                .bind(ChickenJoint.NECK_INNER, neck)
                .bind(ChickenJoint.HEAD, theHead)
                .bind(ChickenJoint.BEAK, beak)
                .bind(ChickenJoint.JAW, jaw)
                .bind(ChickenJoint.EARS, theEars)
                .bind(ChickenJoint.COMB_BASE, theComb)
                .bind(ChickenJoint.COMB, comb)
                .bind(ChickenJoint.COMB_DUPLEX, combDuplex)
                .bind(ChickenJoint.CREST, theCrest)
                .bind(ChickenJoint.WING_LEFT, theWingLeft)
                .bind(ChickenJoint.WING_RIGHT, theWingRight)
                .bind(ChickenJoint.THIGH_LEFT, thighLeft)
                .bind(ChickenJoint.THIGH_RIGHT, thighRight)
                .bind(ChickenJoint.LEG_LEFT, theLegLeft)
                .bind(ChickenJoint.LEG_RIGHT, theLegRight)
                .bind(ChickenJoint.FOOT_LEFT, theFootLeft)
                .bind(ChickenJoint.FOOT_RIGHT, theFootRight)
                .bind(ChickenJoint.LEG_FEATHERS_LEFT, bootsLeft)
                .bind(ChickenJoint.LEG_FEATHERS_RIGHT, bootsRight)
                .bind(ChickenJoint.TAIL_BASE, theSaddle)
                .bind(ChickenJoint.TAIL_MID, theTailCoverts)
                .bind(ChickenJoint.TAIL, theTail)
                .bind(ChickenJoint.TAIL_NUB, tailNub);
    }

    private void resetCubes() {

        theComb.hide();
        combDuplex.hide();

        combRootSingleXs.hide();
        combRootSingleS.hide();
        combRootSingleM.hide();
        combRootSingleL.hide();
        combRootSingleXl.hide();
        combRootRoseTallS.hide();
        combRootRoseTallM.hide();
        combRootRoseTallL.hide();
        combRootRoseFlatS.hide();
        combRootRoseFlatM.hide();
        combRootRoseFlatL.hide();
        combRootPeaS.hide();
        combRootPeaM.hide();
        combRootPeaL.hide();

        for (WrappedModelPart comb : comb.children) {
            comb.hide();
        }

        for (WrappedModelPart waddles : theWaddles.children) {
            waddles.hide();
        }

        crestSmall.hide();
        crestMedium.hide();
        crestLarge.hide();

        beardLarge.hide();
        beardNakedNeck.hide();

        wingLeftSmall.hide();
        wingLeftMedium.hide();
        wingLeftNaked.hide();
        wingRightSmall.hide();
        wingRightMedium.hide();
        wingRightNaked.hide();

        for (WrappedModelPart legPart : theLegLeft.children) {
            legPart.hide();
        }
        for (WrappedModelPart legPart : theLegRight.children) {
            legPart.hide();
        }

        for (WrappedModelPart pants : pantsLeft) {
            pants.hide();
        }
        for (WrappedModelPart pants : pantsRight) {
            pants.hide();
        }

        toeFeathersLeft.hide();
        toeFeathersRight.hide();

        bloomersLeft.show();
        bloomersRight.show();

        theFootLeft.show();
        theFootRight.show();

        for (WrappedModelPart earPart : theEars.children) {
            earPart.hide();
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha)  {
        if (this.chickenModelData != null && this.chickenModelData.getPhenotype() != null) {
            ChickenPhenotype chicken = (ChickenPhenotype) this.chickenModelData.phenotype;

            resetCubes();
            super.renderToBuffer(this.chickenModelData, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            Map<String, List<Float>> mapOfScale = new HashMap<>();
            float size = this.chickenModelData.size;
            float finalChickenSize = ((3.0F * size * this.chickenModelData.growthAmount) + size) / 4.0F;

            if (chickenModelData.isWet || chickenModelData.dryness < 0.5F) {
                red *= WET;
                green *= WET;
                blue *= WET;
            } else if (chickenModelData.dryness != 1.0F) {
                if (chickenModelData.dryness >= 0.5F) {
                    red = chickenModelData.dryness;
                    green = chickenModelData.dryness;
                    blue = chickenModelData.dryness;
                }
            }

            /**
             *      Ears
             */

            if (chicken.earSize > 1 && chickenModelData.extraGrowth > 0.0F) {
                List<Float> earScale = new ArrayList<>();
                switch (chicken.earSize) {
                    case 2 -> {
                        earTiny.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.75F, 0.75F, 0.0F, -0.03F, -0.01F);
                    }
                    case 3 -> {
                        earTiny.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.85F, 0.85F, 0.0F, -0.015F, -0.005F);
                    }
                    case 4 -> {
                        earTiny.show();
                    }
                    case 5 -> {
                        earSmall.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.8F, 0.8F, 0.0F, -0.03F, -0.01F);
                    }
                    case 6 -> {
                        earSmall.show();
                    }
                    case 7 -> {
                        earMedium.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.8F, 0.8F, 0.0F, -0.03F, -0.01F);
                    }
                    case 8 -> {
                        earMedium.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.9F, 0.9F, 0.0F, -0.015F, -0.005F);
                    }
                    case 9 -> {
                        earMedium.show();
                    }
                    case 10 -> {
                        earLarge.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.75F,1.0F, 0.0F, -0.03F, 0.0F);
                    }
                    case 11 -> {
                        earLarge.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.85F,1.0F, 0.0F, -0.015F, 0.0F);
                    }
                    case 12 -> {
                        earLarge.show();
                    }
                    case 13 -> {
                        earXLarge.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.75F, 0.75F, 0.0F, -0.03F, -0.01F);
                    }
                    case 14 -> {
                        earXLarge.show();
                        earScale = ModelHelper.createScalings(1.0F, 0.85F, 0.85F, 0.0F, -0.015F, -0.005F);
                    }
                    case 15 -> {
                        earXLarge.show();
                    }
                }

                if (earScale.isEmpty()) {
                    if (chickenModelData.extraGrowth < 1.0F) {
                        float growth = chickenModelData.isFemale ? chickenModelData.extraGrowth - (0.2F*chickenModelData.extraGrowth) : chickenModelData.extraGrowth;
                        mapOfScale.put("bEars", ModelHelper.createScalings(1.0F, growth, growth, 0.0F, 0.0F, 0.0F));
                    } else if (chickenModelData.isFemale) {
                        mapOfScale.put("bEars", ModelHelper.createScalings(1.0F, 0.8F, 0.8F, 0.0F, 0.0F, 0.0F));
                    }
                } else {
                    float growth = chickenModelData.isFemale ? chickenModelData.extraGrowth - (0.2F*chickenModelData.extraGrowth) : chickenModelData.extraGrowth;
                    earScale.set(1, earScale.get(1)*growth);
                    earScale.set(1, earScale.get(1)*growth);
                    mapOfScale.put("bEars", earScale);
                }
            }

            /**
             *      Comb
             */
            if (chickenModelData.growthAmount>0.25F) {

                if (chicken.waddleSize >= 0 || !chickenModelData.isFemale) {
                    if (chicken.waddleSize >= 2) {
                        if (chicken.isBearded() && (!chicken.comb.hasPeaComb())) {
                            waddlesBearded.show();
                        }
                        if (!chicken.isBearded()) {
                            if (chicken.comb.hasPeaComb()) {
                                waddlesPea.show();
                            }
                        }
                    }
                    if (!chicken.isBearded() && (!chicken.comb.hasPeaComb())) {
                        if (chicken.waddleSize >= 3) {
                            waddlesLarge.show();
                        } else if (chicken.waddleSize >= 1) {
                            waddlesMedium.show();
                        } else {
                            waddlesSmall.show();
                        }
                    }
                }

                if (chicken.isCombed()) {
                    theComb.show();
                    if (chicken.comb == Comb.SINGLE && (chicken.crestType == Crested.NONE || chicken.combSize >= 3)) {
                        switch (chicken.combSize) {
                            case 0:
                                combSingleXs.show();
                                combRootSingleXs.show();
                                break;
                            case 1:
                                combSingleS.show();
                                combRootSingleS.show();
                                break;
                            case 2:
                                combSingleM.show();
                                combRootSingleM.show();
                                break;
                            case 3:
                                combSingleL.show();
                                combRootSingleL.show();
                                break;
                            case 4:
                            default:
                                combSingleXl.show();
                                combRootSingleXl.show();
                                break;

                        }
                    } else if (chicken.comb == Comb.ROSE_ONE && chicken.crestType == Crested.NONE) {
                        switch (chicken.combSize) {
                            case 0:
                                combRoseTallS.show();
                                combRootRoseTallS.show();
                                break;
                            case 1:
                            case 2:
                            case 3:
                                combRoseTallM.show();
                                combRootRoseTallM.show();
                                break;
                            case 4:
                            default:
                                combRoseTallL.show();
                                combRootRoseTallL.show();
                                break;
                        }
                    } else if (chicken.comb == Comb.ROSE_TWO) {
                        switch (chicken.combSize) {
                            case 0:
                                combRoseFlatS.show();
                                combRootRoseFlatS.show();
                                break;
                            case 1:
                            case 2:
                            case 3:
                                combRoseFlatM.show();
                                combRootRoseFlatM.show();
                                break;
                            case 4:
                            default:
                                combRoseFlatL.show();
                                combRootRoseFlatL.show();
                                break;
                        }
                    } else if (chicken.comb == Comb.PEA || (chicken.comb == Comb.SINGLE && chicken.crestType != Crested.NONE)) {
                        switch (chicken.combSize) {
                            case 0 -> {}
                            case 1, 2 -> {
                                combPeaS.show();
                                combRootPeaS.show();
                            }
                            case 3 -> {
                                combPeaM.show();
                                combRootPeaM.show();
                            }
                            default -> {
                                combPeaL.show();
                                combRootPeaL.show();
                            }
                        }
                    } else if (chicken.comb == Comb.WALNUT || ((chicken.comb == Comb.ROSE_ONE || chicken.comb == Comb.ROSE_TWO) && chicken.crestType != Crested.NONE)) {
                        switch (chicken.combSize) {
                            case 0 -> {}
                            case 1, 2 -> combWalnutS.show();
                            case 3 -> combWalnutM.show();
                            default -> combWalnutL.show();
                        }
                    } else if (chicken.comb == Comb.V) {
                        combV.show();
                    }

                    if (chicken.duplex) {
                        combDuplex.show();
                    }
                }

                if (chickenModelData.extraGrowth < 1.0F) {
                    if (chicken.isCombed()) mapOfScale.put("bComb", ModelHelper.createScalings(chickenModelData.isFemale ? chickenModelData.extraGrowth -(0.2F*chickenModelData.extraGrowth) : chickenModelData.extraGrowth, 0.0F, 0.0F, 0.0F));
                    mapOfScale.put("bWaddles", ModelHelper.createScalings(1.0F, chickenModelData.isFemale ? this.chickenModelData.extraGrowth - (0.2F*this.chickenModelData.extraGrowth): this.chickenModelData.extraGrowth, 1.0F, 0.0F, 0.0F, 0.0F));
                } else if (chickenModelData.isFemale) {
                    if (chicken.isCombed()) mapOfScale.put("bComb", ModelHelper.createScalings(0.8F, 0.0F, 0.0F, 0.0F));
                    mapOfScale.put("bWaddles", ModelHelper.createScalings(1.0F, 0.8F, 1.0F, 0.0F, 0.0F, 0.0F));
                }

            }

            /**
             *      Legs
             */
            int leglength = 0;
            AnimationInstance<ChickenRig> instance = this.chickenModelData.animationInstance();
            if (instance != null) {
                if (instance.pose().y(ChickenJoint.BODY) < 8.0F + (15.5F - chicken.height)) {
                    if (chicken.creeper) {
                        if (chicken.hasLongLegs()) {
                            legLeftShort.show();
                            legRightShort.show();
                            leglength = 1;
                        } else {
                            legLeftStubby.show();
                            legRightStubby.show();
                        }

                    } else {
                        if (chicken.hasLongLegs()) {
                            legLeftLong.show();
                            legRightLong.show();
                            leglength = 2;
                        } else {
                            legLeftMedium.show();
                            legRightMedium.show();
                            leglength = 1;
                        }
                    }
                }
            }

            if (!chicken.rumpless) {
                theSaddle.show();
                theTailCoverts.show(this.chickenModelData.growthAmount>0.25F);
                theTail.show(this.chickenModelData.growthAmount>0.4F);
            } else {
                theSaddle.hide();
            }

            if (chicken.isScaleless) {
                headFeathers.hide();
                bodyFeathers.hide();
                neck.show();
                hackle.hide();
                bloomersLeft.hide();
                bloomersRight.hide();
                wingLeftNaked.show();
                wingRightNaked.show();
                theTailCoverts.hide();
                cushion.hide();
                tailNub.show();
            } else {

                /**
                 *      Head Feathers
                 */
                headFeathers.show();

                /**
                 *      Neck Feathers
                 */
                hackle.show(chicken.nakedNeckType!=NakedNeckType.NAKED_NECK);
                neck.show(chicken.nakedNeckType!=NakedNeckType.NONE);

                /**
                 *      Beard
                 */
                switch (chicken.beard) {
                    case BIG_BEARD -> {
                        beardLarge.show();
                    }
                    case SMALL_BEARD, NN_BEARD -> {
                        beardNakedNeck.show();
                    }
                }

                /**
                 *      EarTufts
                 */
                earTuftLeft.show(chicken.earTufts);
                earTuftRight.show(chicken.earTufts);


                /**
                 *      Crest
                 */
                if (chicken.crestType != Crested.NONE) {
                    if ((chicken.crestType == Crested.SMALL_CREST || chicken.crestType == Crested.SMALL_FORWARDCREST) && this.chickenModelData.growthAmount > 0.5F) {
                        crestSmall.show();
                        if (chicken.isCombed() && chicken.comb != Comb.V) {
                            if (!chicken.comb.hasPeaComb()) {
                                mapOfScale.put("comb", ModelHelper.createScalings(1.0F, 0.85F - (0.4F * (chicken.combSize / 4F)), 0.85F - (0.4F * (chicken.combSize / 4F)), 0.0F, 0.0625F, 0.0F));
                                mapOfScale.put("bCrest", ModelHelper.createScalings(0.85F - (0.4F*((2.0F-chicken.combSize)/4F)), 0.0F, 0.0F, 0.03F));
                                if (chicken.duplex) {
                                    mapOfScale.put("combDuplex", mapOfScale.get("comb"));
                                }
                            }
                        }
                    } else if (chicken.crestType == Crested.BIG_FORWARDCREST) {
                        crestMedium.show();
                        if (chicken.isCombed() && chicken.comb != Comb.V) {
                            if (!chicken.comb.hasPeaComb()) {
                                mapOfScale.put("comb", ModelHelper.createScalings(1.0F, 0.75F - (0.4F * (chicken.combSize / 4F)), 0.75F - (0.4F * (chicken.combSize / 4F)), 0.0F, 0.0625F, 0.0F));
                                mapOfScale.put("bCrest", ModelHelper.createScalings(0.75F - (0.4F*(chicken.combSize/4F)), 0.0F, 0.0F, 0.03F));
                                if (chicken.duplex) {
                                    mapOfScale.put("combDuplex", mapOfScale.get("comb"));
                                }
                            }
                        }
                    } else if (chicken.crestType == Crested.BIG_CREST) {
                        crestLarge.show();
                        if (chicken.isCombed() && chicken.comb != Comb.V) {
                            if (!chicken.comb.hasPeaComb()) {
                                mapOfScale.put("comb", ModelHelper.createScalings(1.0F, 0.65F - (0.4F * (chicken.combSize / 4F)), 0.65F - (0.4F * (chicken.combSize / 4F)), 0.0F, 0.0625F, 0.0F));
                                mapOfScale.put("bCrest", ModelHelper.createScalings(0.65F - (0.4F*(chicken.combSize/4F)), 0.0F, 0.0F, 0.03F));
                                if (chicken.duplex) {
                                    mapOfScale.put("combDuplex", mapOfScale.get("comb"));
                                }
                            }
                        }
                    }
                }

                /**
                 *      Wing Feathers
                 */
                if (chicken.wingSize == 2) {
                    wingLeftMedium.show();
                    wingRightMedium.show();
                } else {
                    wingLeftSmall.show();
                    wingRightSmall.show();
                }

                /**
                 *      Leg Feathers
                 */
                bloomersLeft.show();
                bloomersRight.show();

                switch (chicken.footFeatherType) {
                    case BIG_TOEFEATHERS:
                    case TOEFEATHERS:
                        toeFeathersLeft.show();
                        toeFeathersRight.show();
                    case FOOTFEATHERS:
                        bootsLeft.show();
                        bootsRight.show();
                    case LEGFEATHERS:
                        if (!this.chickenModelData.sleeping) {
                            pantsLeft[leglength].show();
                            pantsRight[leglength].show();
                            if (chicken.isVultureHocked) {
                                vultureHockLeft.show();
                                vultureHockRight.show();
                            }
                        }
                        break;
                }


                /**
                 *      Body Feathers
                 */
                bodyFeathers.show();

                /**
                 *      Tail Feathers
                 */

                cushion.show();
                tailNub.hide();
                theTailCoverts.show(!chicken.tailless);

                /**
                 *      feather shape variation
                 */

                float FeatherFluff = chicken.fluffiness;
                boolean fluffedUp = chickenModelData.isBrooding() || (instance != null && instance.state() == ChickenState.DUST_BATHING && instance.secondsInState() >= ChickenRig.DUST_BATH_SCRATCH_SECONDS);

                if (fluffedUp) {
                    FeatherFluff += (2.0F-FeatherFluff)*0.75F;
                    mapOfScale.put("bBody", ModelHelper.createScalings(1.1F, 0.8F, 0.95F, 0.0F, 0.0F, 0.0F));
                }

                float scale = 0.62F + (FeatherFluff*0.38F);
                scale = scale + ((1.505F-scale)*(chicken.neckPoof*1.35F));
                if (chickenModelData.isFemale) scale*=0.85F;
                mapOfScale.put("hackle", ModelHelper.createScalings(fluffedUp?scale+0.15F:scale, 1.0F + (chicken.neckPoof), fluffedUp?scale+0.15F:scale, 0.0F, 0.0F, 0.0F));
                scale = 0.75F + (FeatherFluff*0.25F);
                mapOfScale.put("bodyF", ModelHelper.createScalings(fluffedUp?scale+0.15F:scale, 0.0F, 0.0F, 0.0F));
                scale = 0.62F + (chicken.fluffiness*0.38F);
                List<Float> scalings = ModelHelper.createScalings(scale, 0.0F, 0.0F, scale<1.0F?(1.0F-scale)*0.21F:0.0F);
                mapOfScale.put("bloomersL", scalings);
                mapOfScale.put("bloomersR", scalings);
                scale = 1.0F + (chicken.fluffiness*0.5F);
                scalings = ModelHelper.createScalings(scale, 1.0F, scale, 0.0F, 0.0F, 0.0F);
                mapOfScale.put("pantsL", scalings);
                mapOfScale.put("pantsLM", scalings);
                mapOfScale.put("pantsLL", scalings);
                mapOfScale.put("pantsR", scalings);
                mapOfScale.put("pantsRM", scalings);
                mapOfScale.put("pantsRL", scalings);
                scale = 1.0F + (chicken.fluffiness*0.25F);
                scalings = ModelHelper.createScalings(scale, 1.0F, scale, 0.0F, 0.0F, 0.0F);
                mapOfScale.put("toeFeathersL", scalings);
                mapOfScale.put("toeFeathersR", scalings);
                scale = 0.05F - FeatherFluff*0.05F;
                mapOfScale.put("bWingL", ModelHelper.createScalings(1.0F, -scale, 0.0F, 0.0F));
                mapOfScale.put("bWingR", ModelHelper.createScalings(1.0F, scale, 0.0F, 0.0F));
                float tailHelp = 0.5F * (chicken.tailPinch + 1.0F);
                scale = 0.4F + (FeatherFluff*tailHelp*0.6F);
                mapOfScale.put("bSaddle", ModelHelper.createScalings(scale, 1.0F, chicken.tailPinch, 0.0F, 0.0F, 0.0F));
                mapOfScale.put("bCoverts", ModelHelper.createScalings(1.0F, 1.0F, 1.0F,0.0F,0.0F,0.0F));
                mapOfScale.put("bTail", ModelHelper.createScalings(1.0F, tailHelp, 1.0F,0.0F,0.0F,0.0F));
            }

            /**
             *      shape variation
             */

            if (chicken.meatiness!=1.0F) {
                float scale = 0.65F + (chicken.meatiness*0.35F);
                List<Float> scalings = ModelHelper.createScalings(scale, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F);
                mapOfScale.put("head", scalings);
                mapOfScale.put("headF", scalings);
                mapOfScale.put("eyes", scalings);
                mapOfScale.put("bBeard", scalings);
                if (chickenModelData.extraGrowth > 0.0F) {
                    scalings = mapOfScale.getOrDefault("bEars", ModelHelper.createDefaultScalings());
                    scalings.set(0, scalings.get(0) * scale);
                    mapOfScale.put("bEars", scalings);
                }
                scale = 1.0F + (chicken.meatiness*0.75F);
                mapOfScale.put("neck", ModelHelper.createScalings(scale, 1.0F, scale, 0.0F, 0.0F, 0.0F));

                mapOfScale.put("bodyN", ModelHelper.createScalings(0.8F + (chicken.meatiness*0.2F), 1.0F,1.0F, 0.0F, 0.0F, 0.0F));

                if (mapOfScale.containsKey("bodyF")) {
                    scalings = mapOfScale.get("bodyF");
                    mapOfScale.put("bodyF", ModelHelper.createScalings(scalings.get(0) * (0.8F + (chicken.meatiness*0.2F)), scalings.get(1),scalings.get(2), 0.0F, 0.0F /*scalings.get(4)*/, 0.0F));
                } else {
                    mapOfScale.put("bodyF", ModelHelper.createScalings(0.8F + (chicken.meatiness*0.2F), 1.0F,1.0F, 0.0F, 0.0F, 0.0F));
                }

                if (mapOfScale.containsKey("bWingR")) {
                    scale = mapOfScale.get("bWingR").get(3) + (0.025F - chicken.meatiness*0.025F);
                    mapOfScale.put("bWingL", ModelHelper.createScalings(1.0F, -scale, 0.0F, 0.0F));
                    mapOfScale.put("bWingR", ModelHelper.createScalings(1.0F, scale, 0.0F, 0.0F));
                }

                scale = 0.65F + (chicken.meatiness*0.35F);
                scalings = ModelHelper.createScalings(scale, 1.0F + (1.0F-scale)*0.01F, scale, /*(1.0F-scale)*-0.16F*/0.0F, 0.0F, 0.0F);
                mapOfScale.put("legLSt", scalings);
                mapOfScale.put("legLS", scalings);
                mapOfScale.put("legLM", scalings);
                mapOfScale.put("legLL", scalings);
                mapOfScale.put("legRSt", scalings);
                mapOfScale.put("legRS", scalings);
                mapOfScale.put("legRM", scalings);
                mapOfScale.put("legRL", scalings);
                scalings = ModelHelper.createScalings(1.0F, scale, 1.0F, 0.0F, 0.0F, 0.0F);
                mapOfScale.put("footL", scalings);
                mapOfScale.put("footR", scalings);
            }

            /**
             *      Child variation
             */

            if (this.chickenModelData.growthAmount != 1.0F) {
                mapOfScale.put("bNeck", ModelHelper.createScalings(1.0F + ((1.0F-this.chickenModelData.growthAmount)*0.3F), 0.0F, (1.0F-this.chickenModelData.growthAmount)*0.1F, 0.0F));
                List<Float> beakScaling = ModelHelper.createScalings(1.0F, 1.0F, 0.7F + (chickenModelData.growthAmount*0.3F), 0.0F, 0.0F, 0.0F);
                mapOfScale.put("beak", beakScaling);
                mapOfScale.put("jaw", beakScaling);
            }
            mapOfScale.put("collar", ModelHelper.createScalings(chicken.isScaleless||chicken.nakedNeckType==NakedNeckType.NAKED_NECK?0.25F:0.5F, 0.0F, 0.0F, 0.0F));
            mapOfScale.put("collarH", ModelHelper.createScalings(2.0F, 0.0F, 0.0F, 0.0F));

            poseStack.pushPose();
            poseStack.scale(finalChickenSize, finalChickenSize, finalChickenSize);
            poseStack.translate(0.0F, -1.5F + 1.5F / finalChickenSize, 0.0F);

            if (instance != null) {
                SkeletonRecorder.begin(this.renderingEntityId, this.partLinks, instance.body());
            }
            gaRender(theChicken, mapOfScale, poseStack, vertexConsumer, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            SkeletonRecorder.end();

            poseStack.popPose();
        }
  }

    @Override
    public void setupAnim(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.chickenModelData = getCreateChickenModelData(entityIn);
        if (this.chickenModelData == null || this.chickenModelData.getPhenotype() == null) {
            return;
        }

        AnimationInstance<ChickenRig> instance = this.chickenModelData.animationInstance();
        if (instance == null) {
            instance = new AnimationInstance<>(new ChickenRig(), entityIn.getUUID().getLeastSignificantBits());
            this.chickenModelData.setAnimationInstance(instance);
        }

        ChickenRig body = instance.body();
        body.update(entityIn, this.chickenModelData);
        ModAnimators.CHICKEN.get().animate(instance, this.partLinks, entityIn, ageInTicks, limbSwing, limbSwingAmount, netHeadYaw, headPitch, !body.noAi);
        handleWetness(this.chickenModelData);

        boolean settlingToSleep = body.sleeping && !instance.status().isMoving();
        this.chickenModelData.sleepDelay = settlingToSleep ? (instance.state() == ChickenState.STANDING ? 1 : 0) : -1;
        this.renderingEntityId = entityIn.getId();
    }

    private ChickenModelData getCreateChickenModelData(T enhancedChicken) {
        return (ChickenModelData) getCreateAnimalModelData(enhancedChicken);
    }

    @Override
    protected void setInitialModelData(T enhancedChicken) {
        ChickenModelData chickenModelData = new ChickenModelData();
        chickenModelData.isFemale = enhancedChicken.getOrSetIsFemale();
        chickenModelData.brooding = enhancedChicken.isBrooding() ? 1 : 0;
        chickenModelData.extraGrowth = getExtraGrowth(enhancedChicken.getEnhancedAnimalAge());
        setBaseInitialModelData(chickenModelData, enhancedChicken);
    }

    @Override
    protected void additionalUpdateModelDataInfo(AnimalModelData animalModelData, T enhancedAnimal) {
        if (enhancedAnimal.isBrooding()) {
            if (((ChickenModelData) animalModelData).brooding==0) ((ChickenModelData) animalModelData).brooding = 1;
        } else {
            ((ChickenModelData) animalModelData).brooding = 0;
        }
        ((ChickenModelData) animalModelData).extraGrowth = getExtraGrowth(enhancedAnimal.getEnhancedAnimalAge());
    }

    @Override
    protected ChickenPhenotype createPhenotype(T enhancedAnimal) {
        return new ChickenPhenotype(enhancedAnimal.getGenes(), enhancedAnimal.getOrSetIsFemale(), enhancedAnimal.getVariation());
    }

    protected float getExtraGrowth(float age) {
        if (age<0) age=0;
        if (age > 3.5F*earMaxGrowth) return 1.0F;
        if (age>(0.5F*earMaxGrowth)) {
            return 0.25F + (age-(0.5F*earMaxGrowth)) / (3.0F*earMaxGrowth);
        }
        return age < 0.1F*earMaxGrowth ? (age/(0.1F*earMaxGrowth)) * 0.25F : 0.25F;
    }
}
