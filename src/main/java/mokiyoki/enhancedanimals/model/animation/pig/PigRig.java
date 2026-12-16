package mokiyoki.enhancedanimals.model.animation.pig;

import mokiyoki.enhancedanimals.entity.EnhancedPig;
import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.ik.StraightLeg;
import mokiyoki.enhancedanimals.model.modeldata.PigModelData;
import mokiyoki.enhancedanimals.model.modeldata.PigPhenotype;
import net.minecraft.util.Mth;

import java.util.List;

import static mokiyoki.enhancedanimals.model.animation.pig.PigJoint.*;

public class PigRig extends AnimalRig {
    private static final float GROUND_Y = 24.0F;
    private static final float STANDING_ROOT_Y = 16.0F;
    private static final float KNEELING_ROOT_Y = 20.2F;
    private static final float LYING_ROOT_Y = 22.2F;
    private static final float SIDE_LYING_ROOT_Y = 20.0F;
    private static final float FRONT_LEG_LENGTH = 8.0F;
    private static final float BACK_LEG_LENGTH = 6.0F;
    private static final float HIP_DROP = 2.0F;
    private static final float LEG_SIDE = 4.0F;

    public PigPhenotype phenotype;
    public float growth;
    public boolean noAi;
    private float lastFreeLegs;

    public boolean sleeping;
    public boolean grazing;
    public boolean wallowing;
    public boolean shakingOffMud;

    public PigRig() {
        super(PigJoint.class);
    }

    public void update(EnhancedPig pig, PigModelData data) {
        PigPhenotype phenotype = data.getPhenotype();
        if (phenotype != this.phenotype) {
            markRestPoseDirty();
        }
        this.phenotype = phenotype;
        this.growth = data.growthAmount;
        this.noAi = pig.isNoAi();
        this.sleeping = data.sleeping;
        this.grazing = pig.isGrazing();
        this.wallowing = pig.isWallowing();
        this.shakingOffMud = pig.isShakingOffMud();

        setMeasurement(CommonMeasurement.HEIGHT, STANDING_ROOT_Y);
        setMeasurement(CommonMeasurement.LEG_LENGTH, (FRONT_LEG_LENGTH + BACK_LEG_LENGTH) * 0.5F);
        setMeasurement(CommonMeasurement.SIT_DROP, LYING_ROOT_Y - STANDING_ROOT_Y);
        setMeasurement(PigMeasurement.KNEEL_DROP, KNEELING_ROOT_Y - STANDING_ROOT_Y);
        setMeasurement(PigMeasurement.SIDE_DROP, SIDE_LYING_ROOT_Y - STANDING_ROOT_Y);
        setMeasurement(CommonMeasurement.GROWTH, this.growth);
    }

    public float hipZ() {
        return this.phenotype.bodyLength + 1 + this.phenotype.buttTranslation;
    }

    public static void freeLegs(Pose pose, float amount) {
        pose.moveXTo(FREE_LEGS, amount);
    }

    public static float freeLegs(Pose pose) {
        return AnimMath.clampTo0and1(pose.x(FREE_LEGS));
    }

    @Override
    public void buildRestPose(Pose rest) {
        PigPhenotype p = this.phenotype;

        rest.moveTo(ROOT, 0.0F, STANDING_ROOT_Y, -(p.buttTranslation + 2.5F));
        rest.moveYTo(BUTT, (p.bodyLength - 2) + p.buttTranslation);

        rest.moveTo(LEG_FRONT_LEFT, LEG_SIDE, 0.0F, 0.0F);
        rest.moveTo(LEG_FRONT_RIGHT, -LEG_SIDE, 0.0F, 0.0F);
        rest.moveTo(LEG_BACK_LEFT, LEG_SIDE, HIP_DROP, hipZ());
        rest.moveTo(LEG_BACK_RIGHT, -LEG_SIDE, HIP_DROP, hipZ());

        buildEars(rest, p);
        buildTail(rest, p);
    }

    //earFlopMod: -1.0 = full droop, -0.65 = half droop, -0.25 = over eyes flop, 0 = stiff flop, 0.5 is half flop, 1 is no flop
    private static void buildEars(Pose rest, PigPhenotype p) {
        float flop = p.earFlopMod;
        float continuation = 1.0F;
        if (flop < -0.25F) {
            continuation = (1.0F + flop) / 0.75F;
            flop = -0.25F;
        }
        float droop = 1.0F - continuation;

        float x = (-Mth.HALF_PI * flop * continuation) + ((Mth.PI / 2.2F) * droop);
        float y = (Mth.PI / 3.0F) * continuation;
        float z = (-(Mth.PI / 10.0F) * continuation) + ((Mth.PI / 2.2F) * droop);
        float earZ = flop == -0.25F ? 3.0F * continuation : 3.0F;

        rest.rotateToMirrored(EAR_LEFT, EAR_RIGHT, x, y, z);
        rest.moveZTo(EAR_LEFT, earZ);
        rest.moveZTo(EAR_RIGHT, earZ);
    }

    private static void buildTail(Pose rest, PigPhenotype p) {
        float curl = p.tailCurlAmount;
        float twist = (p.tailCurl ? 0.3555F : -0.3555F) * curl;

        rest.rotateTo(TAIL_0, (1.5F * curl) - Mth.HALF_PI, twist, 0.0F);
        rest.rotateTo(TAIL_1, 1.1111F * curl, twist, 0.0F);
        rest.rotateTo(TAIL_2, 1.2222F * curl, twist, 0.0F);
        rest.rotateTo(TAIL_3, 1.3333F * curl, twist, 0.0F);
        rest.rotateXTo(TAIL_4, 1.5F * curl);
        rest.rotateXTo(TAIL_5, 0.1F * curl);
    }

    @Override
    public void fitLegsToGround(Pose pose, Pose rest, AnimalStatus status) {
        float freeLegs = freeLegs(pose);
        this.lastFreeLegs = freeLegs;
        solveLeg(pose, rest, LEG_FRONT_LEFT, FOOT_TARGET_FRONT_LEFT, FRONT_LEG_LENGTH, freeLegs);
        solveLeg(pose, rest, LEG_FRONT_RIGHT, FOOT_TARGET_FRONT_RIGHT, FRONT_LEG_LENGTH, freeLegs);
        solveLeg(pose, rest, LEG_BACK_LEFT, FOOT_TARGET_BACK_LEFT, BACK_LEG_LENGTH, freeLegs);
        solveLeg(pose, rest, LEG_BACK_RIGHT, FOOT_TARGET_BACK_RIGHT, BACK_LEG_LENGTH, freeLegs);
    }

    private void solveLeg(Pose pose, Pose rest, Joint leg, Joint target, float legLength, float freeLegs) {
        float roll = pose.zRot(ROOT);
        float pitch = pose.xRot(ROOT);
        float cos = Mth.cos(pitch);
        float sin = Mth.sin(pitch);

        float legY = pose.y(leg);
        float legZ = pose.z(leg);
        float groundY = GROUND_Y - pose.y(ROOT) + pose.y(target) - pose.x(leg) * Mth.sin(roll);
        float groundZ = legY * sin + legZ * cos + pose.z(target);
        float targetY = groundY * cos + groundZ * sin;
        float targetZ = groundZ * cos - groundY * sin;

        float angle = StraightLeg.angleTowards(legY, legZ, targetY, targetZ, legLength);
        float reach = Mth.sqrt((targetY - legY) * (targetY - legY) + (targetZ - legZ) * (targetZ - legZ));
        float splay = -(float) Mth.atan2(pose.x(target), reach);

        float planted = 1.0F - freeLegs;
        pose.set(leg, Motion.ROTATE_X, pose.xRot(leg) + (angle - rest.xRot(leg)) * planted);
        pose.set(leg, Motion.ROTATE_Z, pose.zRot(leg) + (splay - roll) * planted);

        float sideX = pose.x(leg) + pose.x(target) + (pose.x(leg) > 0.0F ? 1.5F : -1.5F);
        markDebugPoint(ROOT, sideX, targetY, targetZ);
        markDebugPoint(ROOT, sideX, legY, legZ);
    }

    @Override
    public List<String> debugInfoLines() {
        PigPhenotype p = this.phenotype;
        return List.of(
                String.format("legs front %.0f back %.0f  hip z %.2f  free legs %.2f", FRONT_LEG_LENGTH, BACK_LEG_LENGTH, hipZ(), this.lastFreeLegs),
                String.format("body length %d  scaling %.2f  butt %.2f  shape %d", p.bodyLength, p.lengthScaling, p.buttTranslation, p.shape),
                String.format("ears size %d flop %.2f  snout length %.2f angle %.2f  tail curl %.2f (%s)", p.earSizeMod, p.earFlopMod, p.snoutLength, p.snoutAngle,
                        p.tailCurlAmount, p.tailCurl ? "left" : "right"),
                String.format("growth %.2f  flags sleeping %s grazing %s wallowing %s", this.growth, this.sleeping, this.grazing, this.wallowing));
    }
}
