package mokiyoki.enhancedanimals.model.animation.sheep;

import mokiyoki.enhancedanimals.entity.EnhancedSheep;
import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.ik.StraightLeg;
import mokiyoki.enhancedanimals.model.animation.ik.TwoBoneIK;
import mokiyoki.enhancedanimals.model.modeldata.SheepModelData;
import mokiyoki.enhancedanimals.model.modeldata.SheepPhenotype;
import net.minecraft.util.Mth;

import java.util.List;

import static mokiyoki.enhancedanimals.model.animation.sheep.SheepJoint.*;

public class SheepRig extends AnimalRig {
    private static final float GROUND_Y = 24.0F;
    private static final float LEG_TOP_Y = 3.0F;
    private static final float KNEELING_ROOT_Y = 14.1F;
    private static final float RISING_ROOT_Y = 13.0F;
    private static final float LYING_ROOT_Y = 18.1F;
    private static final float UPPER_LEG_LENGTH = 5.0F;
    private static final float LOWER_LEG_LENGTH = 5.0F;
    private static final float LEG_SIDE = 2.51F;
    private static final float FRONT_LEG_Z = -6.5F;
    private static final float BACK_LEG_Z = 6.5F;
    private static final float SHOULDER_HEIGHT = 5.0F;
    private static final float HIP_HEIGHT = 3.0F;
    private static final float SHOULDER_LIFT_SHARE = 0.6F;
    private static final float HIP_LIFT_SHARE = 0.4F;
    private static final float SHOULDER_SLIDE_SHARE = 0.5F;
    private static final float HIP_SLIDE_SHARE = 0.35F;
    private static final float NECK_ANGLE = Mth.HALF_PI * 0.5F;
    private static final float JAW_ANGLE = -Mth.HALF_PI * 0.2F;

    private final TwoBoneIK.Result frontLeft = new TwoBoneIK.Result();
    private final TwoBoneIK.Result frontRight = new TwoBoneIK.Result();
    private final TwoBoneIK.Result backLeft = new TwoBoneIK.Result();
    private final TwoBoneIK.Result backRight = new TwoBoneIK.Result();

    public SheepPhenotype phenotype;
    public float growth;
    public float hornGrowth;
    public int coatLength;
    public boolean noAi;
    private float lastKneeBend;
    private float lastFreeLegs;

    public boolean sleeping;
    public boolean grazing;

    public SheepRig() {
        super(SheepJoint.class);
    }

    public void update(EnhancedSheep sheep, SheepModelData data) {
        SheepPhenotype phenotype = data.getPhenotype();
        if (phenotype != this.phenotype) {
            markRestPoseDirty();
        }
        this.phenotype = phenotype;
        this.growth = data.growthAmount;
        this.hornGrowth = data.hornGrowth;
        this.coatLength = data.coatLength;
        this.noAi = sheep.isNoAi();
        this.sleeping = data.sleeping;
        this.grazing = sheep.isGrazing();

        setMeasurement(CommonMeasurement.HEIGHT, standingRootY());
        setMeasurement(CommonMeasurement.LEG_LENGTH, UPPER_LEG_LENGTH + LOWER_LEG_LENGTH);
        setMeasurement(CommonMeasurement.SIT_DROP, LYING_ROOT_Y - standingRootY());
        setMeasurement(SheepMeasurement.KNEEL_DROP, KNEELING_ROOT_Y - standingRootY());
        setMeasurement(SheepMeasurement.RISE_DROP, RISING_ROOT_Y - standingRootY());
        setMeasurement(CommonMeasurement.GROWTH, this.growth);
    }

    public float standingRootY() {
        return GROUND_Y - UPPER_LEG_LENGTH - LOWER_LEG_LENGTH - LEG_TOP_Y;
    }

    public float tailFat() {
        return this.phenotype.tailFat;
    }

    public static void bendKnees(Pose pose, float amount) {
        pose.moveXTo(KNEE_BEND, amount);
    }

    public static float kneeBend(Pose pose) {
        return AnimMath.clampTo0and1(pose.x(KNEE_BEND));
    }

    public static void freeLegs(Pose pose, float amount) {
        pose.moveXTo(FREE_LEGS, amount);
    }

    public static float freeLegs(Pose pose) {
        return AnimMath.clampTo0and1(pose.x(FREE_LEGS));
    }

    private static boolean isShoulder(Joint pivot) {
        return pivot == SHOULDER_FRONT_LEFT || pivot == SHOULDER_FRONT_RIGHT;
    }

    private static float legPivotHeight(Joint pivot) {
        return isShoulder(pivot) ? SHOULDER_HEIGHT : HIP_HEIGHT;
    }

    private static float pivotLiftShare(Joint pivot) {
        return isShoulder(pivot) ? SHOULDER_LIFT_SHARE : HIP_LIFT_SHARE;
    }

    private static float pivotSlideShare(Joint pivot) {
        return isShoulder(pivot) ? SHOULDER_SLIDE_SHARE : HIP_SLIDE_SHARE;
    }

    @Override
    public void buildRestPose(Pose rest) {
        rest.moveYTo(ROOT, standingRootY());

        rest.rotateXTo(NECK, NECK_ANGLE);
        rest.rotateXTo(JAW, JAW_ANGLE);

        rest.moveTo(SHOULDER_FRONT_LEFT, LEG_SIDE, LEG_TOP_Y - SHOULDER_HEIGHT, FRONT_LEG_Z);
        rest.moveTo(SHOULDER_FRONT_RIGHT, -LEG_SIDE, LEG_TOP_Y - SHOULDER_HEIGHT, FRONT_LEG_Z);
        rest.moveTo(HIP_BACK_LEFT, LEG_SIDE, LEG_TOP_Y - HIP_HEIGHT, BACK_LEG_Z);
        rest.moveTo(HIP_BACK_RIGHT, -LEG_SIDE, LEG_TOP_Y - HIP_HEIGHT, BACK_LEG_Z);
        rest.moveTo(UPPER_LEG_FRONT_LEFT, 0.0F, SHOULDER_HEIGHT, 0.0F);
        rest.moveTo(UPPER_LEG_FRONT_RIGHT, 0.0F, SHOULDER_HEIGHT, 0.0F);
        rest.moveTo(UPPER_LEG_BACK_LEFT, 0.0F, HIP_HEIGHT, 0.0F);
        rest.moveTo(UPPER_LEG_BACK_RIGHT, 0.0F, HIP_HEIGHT, 0.0F);

        for (Joint lower : List.of(LOWER_LEG_FRONT_LEFT, LOWER_LEG_FRONT_RIGHT, LOWER_LEG_BACK_LEFT, LOWER_LEG_BACK_RIGHT)) {
            rest.moveTo(lower, 0.0F, UPPER_LEG_LENGTH, 0.0F);
        }
    }

    @Override
    public void fitLegsToGround(Pose pose, Pose rest, AnimalStatus status) {
        float freeLegs = freeLegs(pose);
        this.lastFreeLegs = freeLegs;
        float planted = 1.0F - freeLegs;
        solveLeg(pose, rest, SHOULDER_FRONT_LEFT, UPPER_LEG_FRONT_LEFT, LOWER_LEG_FRONT_LEFT, FOOT_TARGET_FRONT_LEFT, TwoBoneIK.Bend.KNEE_FORWARD, this.frontLeft, planted);
        solveLeg(pose, rest, SHOULDER_FRONT_RIGHT, UPPER_LEG_FRONT_RIGHT, LOWER_LEG_FRONT_RIGHT, FOOT_TARGET_FRONT_RIGHT, TwoBoneIK.Bend.KNEE_FORWARD, this.frontRight, planted);
        solveLeg(pose, rest, HIP_BACK_LEFT, UPPER_LEG_BACK_LEFT, LOWER_LEG_BACK_LEFT, FOOT_TARGET_BACK_LEFT, TwoBoneIK.Bend.KNEE_BACKWARD, this.backLeft, planted);
        solveLeg(pose, rest, HIP_BACK_RIGHT, UPPER_LEG_BACK_RIGHT, LOWER_LEG_BACK_RIGHT, FOOT_TARGET_BACK_RIGHT, TwoBoneIK.Bend.KNEE_BACKWARD, this.backRight, planted);
    }

    private void solveLeg(Pose pose, Pose rest, Joint pivot, Joint upper, Joint lower, Joint target, TwoBoneIK.Bend bend, TwoBoneIK.Result result, float planted) {
        float pivotHeight = legPivotHeight(pivot);

        float roll = pose.zRot(ROOT);
        float pitch = pose.xRot(ROOT);
        float cos = Mth.cos(pitch);
        float sin = Mth.sin(pitch);

        float hoofLift = Math.max(0.0F, -pose.y(target));
        float pivotY = pose.y(pivot) - hoofLift * pivotLiftShare(pivot) * planted;
        pose.set(pivot, Motion.MOVE_Y, pivotY);
        float pivotZ = pose.z(pivot);
        float groundY = GROUND_Y - pose.y(ROOT) + pose.y(target) - pose.x(pivot) * Mth.sin(roll);
        float groundZ = pivotY * sin + pivotZ * cos + pose.z(target);
        float targetY = groundY * cos + groundZ * sin;
        float targetZ = groundZ * cos - groundY * sin;

        float slide = pose.z(target) * pivotSlideShare(pivot) * planted;
        pose.set(pivot, Motion.MOVE_Z, pivotZ + slide);
        float legTopY = pivotY + pivotHeight;
        float legTopZ = pivotZ + slide;

        float kneeBend = kneeBend(pose);
        this.lastKneeBend = kneeBend;
        float upperAngle = StraightLeg.angleTowards(legTopY, legTopZ, targetY, targetZ, UPPER_LEG_LENGTH + LOWER_LEG_LENGTH);
        float kneeAngle = 0.0F;
        result.fold = 0.0F;
        if (kneeBend > 0.0F) {
            TwoBoneIK.solve(legTopY, legTopZ, targetY, targetZ, UPPER_LEG_LENGTH, LOWER_LEG_LENGTH, bend, result);
            upperAngle = AnimMath.lerp(upperAngle, result.upperAngle, kneeBend);
            kneeAngle = (result.lowerAngle - result.upperAngle) * kneeBend;
            result.fold *= kneeBend;
        }

        float reach = Mth.sqrt((targetY - legTopY) * (targetY - legTopY) + (targetZ - legTopZ) * (targetZ - legTopZ));
        float splay = -(float) Mth.atan2(pose.x(target), reach);

        pose.set(pivot, Motion.ROTATE_Z, pose.zRot(pivot) - roll * planted);
        pose.set(upper, Motion.ROTATE_X, pose.xRot(upper) + (upperAngle - rest.xRot(upper)) * planted);
        pose.set(upper, Motion.ROTATE_Z, pose.zRot(upper) + splay * planted);
        pose.set(lower, Motion.ROTATE_X, pose.xRot(lower) + (kneeAngle - rest.xRot(lower)) * planted);

        float sideX = pose.x(pivot) + pose.x(target) + (pose.x(pivot) > 0.0F ? 1.5F : -1.5F);
        markDebugPoint(ROOT, sideX, targetY, targetZ);
        markDebugPoint(ROOT, sideX, legTopY, legTopZ);
    }

    @Override
    public List<String> debugInfoLines() {
        SheepPhenotype s = this.phenotype;
        return List.of(
                String.format("legs upper %.0f lower %.0f  knee bend %.2f  free legs %.2f  fold FL%.2f FR%.2f BL%.2f BR%.2f", UPPER_LEG_LENGTH, LOWER_LEG_LENGTH,
                        this.lastKneeBend, this.lastFreeLegs, this.frontLeft.fold, this.frontRight.fold, this.backLeft.fold, this.backRight.fold),
                String.format("horns %s%s L%d R%d growth %.2f", s.hornType, s.polyHorns ? " poly" : "", s.leftHornLength, s.rightHornLength, this.hornGrowth),
                String.format("tail length %d fat %.2f  face wool %d  coat %d", s.tailLength, s.tailFat, s.faceWool, this.coatLength),
                String.format("growth %.2f  flags sleeping %s grazing %s", this.growth, this.sleeping, this.grazing));
    }
}
