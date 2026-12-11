package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.entity.EnhancedCow;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.ik.StraightLeg;
import mokiyoki.enhancedanimals.model.animation.ik.TwoBoneIK;
import mokiyoki.enhancedanimals.model.modeldata.CowModelData;
import mokiyoki.enhancedanimals.model.modeldata.CowPhenotype;
import net.minecraft.util.Mth;

import java.util.List;

import static mokiyoki.enhancedanimals.model.animation.AnimMath.degToRad;
import static mokiyoki.enhancedanimals.model.animation.cow.CowJoint.*;

public class CowRig extends AnimalRig {
    private static final float GROUND_Y = 24.0F;
    private static final float LYING_ROOT_Y = 20.5F;
    private static final float SHOULDER_HEIGHT = 8.0F;
    private static final float HIP_HEIGHT = 5.0F;
    private static final float SHOULDER_LIFT_SHARE = 0.6F;
    private static final float HIP_LIFT_SHARE = 0.4F;
    private static final float SHOULDER_SLIDE_SHARE = 0.5F;
    private static final float HIP_SLIDE_SHARE = 0.35F;

    private final TwoBoneIK.Result frontLeft = new TwoBoneIK.Result();
    private final TwoBoneIK.Result frontRight = new TwoBoneIK.Result();
    private final TwoBoneIK.Result backLeft = new TwoBoneIK.Result();
    private final TwoBoneIK.Result backRight = new TwoBoneIK.Result();

    public CowPhenotype phenotype;
    public float growth;
    public float hornGrowth;
    public boolean noAi;
    private float lastKneeBend;

    public boolean sleeping;
    public boolean grazing;
    public boolean patted;

    public CowRig() {
        super(CowJoint.class);
    }

    public void update(EnhancedCow cow, CowModelData data) {
        CowPhenotype phenotype = data.getPhenotype();
        if (phenotype != this.phenotype) {
            markRestPoseDirty();
        }
        this.phenotype = phenotype;
        this.growth = data.growthAmount;
        this.hornGrowth = data.hornGrowth;
        this.noAi = cow.isNoAi();
        this.sleeping = data.sleeping;
        this.grazing = cow.isGrazing();
        this.patted = cow.isBeingPatted();

        setMeasurement(CommonMeasurement.HEIGHT, standingRootY());
        setMeasurement(CommonMeasurement.LEG_LENGTH, upperLegLength() + lowerLegLength());
        setMeasurement(CommonMeasurement.SIT_DROP, LYING_ROOT_Y - standingRootY());
        setMeasurement(CommonMeasurement.GROWTH, this.growth);
    }

    public float standingRootY() {
        return GROUND_Y - upperLegLength() - lowerLegLength();
    }

    public float upperLegLength() {
        return this.phenotype.dwarf ? 4.0F : 5.0F;
    }

    public float lowerLegLength() {
        return this.phenotype.dwarf ? 4.0F : 5.0F;
    }

    public static void bendKnees(Pose pose, float amount) {
        pose.moveXTo(KNEE_BEND, amount);
    }

    public static float kneeBend(Pose pose) {
        return AnimMath.clampTo0and1(pose.x(KNEE_BEND));
    }

    public float legPivotHeight(Joint pivot) {
        return isShoulder(pivot) ? SHOULDER_HEIGHT : HIP_HEIGHT;
    }

    public float pivotLiftShare(Joint pivot) {
        return isShoulder(pivot) ? SHOULDER_LIFT_SHARE : HIP_LIFT_SHARE;
    }

    public float pivotSlideShare(Joint pivot) {
        return isShoulder(pivot) ? SHOULDER_SLIDE_SHARE : HIP_SLIDE_SHARE;
    }

    private static boolean isShoulder(Joint pivot) {
        return pivot == SHOULDER_FRONT_LEFT || pivot == SHOULDER_FRONT_RIGHT;
    }

    public float earDroop() {
        CowPhenotype c = this.phenotype;
        return c.averageEars ? 1.1F + (c.earSize * 0.16F) : c.earFloppiness;
    }

    @Override
    public void buildRestPose(Pose rest) {
        CowPhenotype c = this.phenotype;

        rest.moveYTo(ROOT, standingRootY());

        rest.moveTo(HUMP, 0.0F, c.humpPlacement, 3.0F).rotateXTo(HUMP, -0.2F);
        rest.rotateXTo(NECK, 0.2F);
        rest.rotateXTo(HEAD, degToRad(18.0F));
        rest.rotateXTo(JAW, -degToRad(18.0F));
        rest.rotateZTo(EAR_LEFT, earDroop());
        rest.rotateZTo(EAR_RIGHT, -earDroop());
        rest.moveYTo(HORNS, c.hornType.getPlacement()).moveZTo(HORNS, 0.01F);

        rest.moveTo(SHOULDER_FRONT_LEFT, 3.0F, -SHOULDER_HEIGHT, -10.0F);
        rest.moveTo(SHOULDER_FRONT_RIGHT, -3.0F, -SHOULDER_HEIGHT, -10.0F);
        rest.moveTo(HIP_BACK_LEFT, 3.0F, -HIP_HEIGHT, 9.0F);
        rest.moveTo(HIP_BACK_RIGHT, -3.0F, -HIP_HEIGHT, 9.0F);
        rest.moveTo(UPPER_LEG_FRONT_LEFT, 0.0F, SHOULDER_HEIGHT, 0.0F);
        rest.moveTo(UPPER_LEG_FRONT_RIGHT, 0.0F, SHOULDER_HEIGHT, 0.0F);
        rest.moveTo(UPPER_LEG_BACK_LEFT, 0.0F, HIP_HEIGHT, 0.0F);
        rest.moveTo(UPPER_LEG_BACK_RIGHT, 0.0F, HIP_HEIGHT, 0.0F);

        for (Joint lower : List.of(LOWER_LEG_FRONT_LEFT, LOWER_LEG_FRONT_RIGHT, LOWER_LEG_BACK_LEFT, LOWER_LEG_BACK_RIGHT)) {
            rest.moveYTo(lower, upperLegLength());
        }

        rest.rotateXTo(TAIL_BASE, 0.4F);
        rest.rotateXTo(TAIL_MID, -0.2F);
        rest.rotateXTo(TAIL, -0.2F);
    }

    @Override
    public void fitLegsToGround(Pose pose, Pose rest, AnimalStatus status) {
        solveLeg(pose, rest, SHOULDER_FRONT_LEFT, UPPER_LEG_FRONT_LEFT, LOWER_LEG_FRONT_LEFT, FOOT_TARGET_FRONT_LEFT, TwoBoneIK.Bend.KNEE_FORWARD, this.frontLeft);
        solveLeg(pose, rest, SHOULDER_FRONT_RIGHT, UPPER_LEG_FRONT_RIGHT, LOWER_LEG_FRONT_RIGHT, FOOT_TARGET_FRONT_RIGHT, TwoBoneIK.Bend.KNEE_FORWARD, this.frontRight);
        solveLeg(pose, rest, HIP_BACK_LEFT, UPPER_LEG_BACK_LEFT, LOWER_LEG_BACK_LEFT, FOOT_TARGET_BACK_LEFT, TwoBoneIK.Bend.KNEE_BACKWARD, this.backLeft);
        solveLeg(pose, rest, HIP_BACK_RIGHT, UPPER_LEG_BACK_RIGHT, LOWER_LEG_BACK_RIGHT, FOOT_TARGET_BACK_RIGHT, TwoBoneIK.Bend.KNEE_BACKWARD, this.backRight);
    }

    //this is suppose to put the hoof on the ground. the leg top slides and lifts with the hoof so the shoulder
    // also rolls, instead of the leg just swinging like a stick, and root pitch/roll gets calcd so
    //the legs stay hanging straight down
    private void solveLeg(Pose pose, Pose rest, Joint pivot, Joint upper, Joint lower, Joint target, TwoBoneIK.Bend bend, TwoBoneIK.Result result) {
        float upperLength = upperLegLength();
        float lowerLength = lowerLegLength();
        float pivotHeight = legPivotHeight(pivot);

        float roll = pose.zRot(ROOT);
        float pitch = pose.xRot(ROOT);
        float cos = Mth.cos(pitch);
        float sin = Mth.sin(pitch);

        float hoofLift = Math.max(0.0F, -pose.y(target));
        float pivotY = pose.y(pivot) - hoofLift * pivotLiftShare(pivot);
        pose.set(pivot, Motion.MOVE_Y, pivotY);
        float pivotZ = pose.z(pivot);
        float groundY = GROUND_Y - pose.y(ROOT) + pose.y(target) - pose.x(pivot) * Mth.sin(roll);
        float groundZ = pivotY * sin + pivotZ * cos + pose.z(target);
        float targetY = groundY * cos + groundZ * sin;
        float targetZ = groundZ * cos - groundY * sin;

        float slide = pose.z(target) * pivotSlideShare(pivot);
        pose.set(pivot, Motion.MOVE_Z, pivotZ + slide);
        float legTopY = pivotY + pivotHeight;
        float legTopZ = pivotZ + slide;

        float kneeBend = kneeBend(pose);
        this.lastKneeBend = kneeBend;
        float upperAngle = StraightLeg.angleTowards(legTopY, legTopZ, targetY, targetZ, upperLength + lowerLength);
        float kneeAngle = 0.0F;
        result.fold = 0.0F;
        if (kneeBend > 0.0F) {
            TwoBoneIK.solve(legTopY, legTopZ, targetY, targetZ, upperLength, lowerLength, bend, result);
            upperAngle = AnimMath.lerp(upperAngle, result.upperAngle, kneeBend);
            kneeAngle = (result.lowerAngle - result.upperAngle) * kneeBend;
            result.fold *= kneeBend;
        }

        //tip the whole leg out sideways if the hoof has been moved left or right
        float reach = Mth.sqrt((targetY - legTopY) * (targetY - legTopY) + (targetZ - legTopZ) * (targetZ - legTopZ));
        float splay = -(float) Mth.atan2(pose.x(target), reach);

        addToRestedRotation(pose, rest, pivot, 0.0F);
        pose.set(pivot, Motion.ROTATE_Z, rest.zRot(pivot) - roll);
        addToRestedRotation(pose, rest, upper, upperAngle);
        pose.add(upper, Motion.ROTATE_Z, splay);
        addToRestedRotation(pose, rest, lower, kneeAngle);

        float sideX = pose.x(pivot) + pose.x(target) + (pose.x(pivot) > 0.0F ? 1.5F : -1.5F);
        markDebugPoint(ROOT, sideX, targetY, targetZ);
        markDebugPoint(ROOT, sideX, legTopY, legTopZ);
    }

    private static void addToRestedRotation(Pose pose, Pose rest, Joint joint, float angle) {
        pose.set(joint, Motion.ROTATE_X, angle + pose.xRot(joint) - rest.xRot(joint));
    }

    @Override
    public List<String> debugInfoLines() {
        CowPhenotype c = this.phenotype;
        return List.of(
                String.format("legs %s  upper %.0f lower %.0f  knee bend %.2f  fold FL%.2f FR%.2f BL%.2f BR%.2f", c.dwarf ? "dwarf" : "normal", upperLegLength(), lowerLegLength(), this.lastKneeBend,
                        this.frontLeft.fold, this.frontRight.fold, this.backLeft.fold, this.backRight.fold),
                String.format("horns %s L%d R%d growth %.2f  hump %d  ears %.1f (%s)", c.hornType, c.leftHornLength, c.rightHornLength, this.hornGrowth, c.hump,
                        c.earSize, c.averageEars ? "average" : "floppy"),
                String.format("body width %.2f length %.2f  growth %.2f  %s", c.bodyWidth, c.bodyLength, this.growth, c.isFemale ? "cow" : "bull"),
                String.format("flags sleeping %s grazing %s patted %s", this.sleeping, this.grazing, this.patted));
    }
}
