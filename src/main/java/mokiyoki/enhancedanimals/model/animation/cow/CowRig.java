package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.BodyMeasure;
import mokiyoki.enhancedanimals.entity.EnhancedCow;
import mokiyoki.enhancedanimals.model.animation.AnimationFrame;
import mokiyoki.enhancedanimals.model.animation.Channel;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.Rig;
import mokiyoki.enhancedanimals.model.animation.ik.TwoBoneIK;
import mokiyoki.enhancedanimals.model.modeldata.CowModelData;
import mokiyoki.enhancedanimals.model.modeldata.CowPhenotype;
import net.minecraft.util.Mth;

import java.util.List;

import static mokiyoki.enhancedanimals.model.animation.cow.CowJoint.*;

public final class CowRig extends Rig {
    private static final float HALF_PI = Mth.HALF_PI;
    private static final float GROUND_Y = 24.0F;
    private static final float LYING_ROOT_Y = 20.5F;

    private final TwoBoneIK.Result frontLeft = new TwoBoneIK.Result();
    private final TwoBoneIK.Result frontRight = new TwoBoneIK.Result();
    private final TwoBoneIK.Result backLeft = new TwoBoneIK.Result();
    private final TwoBoneIK.Result backRight = new TwoBoneIK.Result();

    public CowPhenotype phenotype;
    public float growth;
    public float hornGrowth;
    public boolean noAi;

    public boolean sleeping;
    public boolean grazing;

    public CowRig() {
        super(CowJoint.class);
    }

    public void update(EnhancedCow cow, CowModelData data) {
        this.phenotype = data.getPhenotype();
        this.growth = data.growthAmount;
        this.hornGrowth = data.hornGrowth;
        this.noAi = cow.isNoAi();
        this.sleeping = data.sleeping;
        this.grazing = cow.isGrazing();

        setMeasure(BodyMeasure.HEIGHT, standingRootY());
        setMeasure(BodyMeasure.LEG_LENGTH, upperLegLength() + lowerLegLength());
        setMeasure(BodyMeasure.SIT_DROP, LYING_ROOT_Y - standingRootY());
        setMeasure(BodyMeasure.GROWTH, this.growth);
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
        rest.rotateXTo(HEAD, HALF_PI * 0.2F);
        rest.rotateXTo(JAW, -HALF_PI * 0.2F);
        rest.rotateZTo(EAR_LEFT, earDroop());
        rest.rotateZTo(EAR_RIGHT, -earDroop());
        rest.moveYTo(HORNS, c.hornType.getPlacement()).moveZTo(HORNS, 0.01F);

        for (Joint lower : List.of(LOWER_LEG_FRONT_LEFT, LOWER_LEG_FRONT_RIGHT, LOWER_LEG_BACK_LEFT, LOWER_LEG_BACK_RIGHT)) {
            rest.moveYTo(lower, upperLegLength());
        }

        rest.rotateXTo(TAIL_BASE, 0.4F);
        rest.rotateXTo(TAIL_MID, -0.2F);
        rest.rotateXTo(TAIL, -0.2F);
    }

    @Override
    public void constrain(Pose pose, Pose rest, AnimationFrame frame) {
        solveLeg(pose, rest, UPPER_LEG_FRONT_LEFT, LOWER_LEG_FRONT_LEFT, FOOT_TARGET_FRONT_LEFT, TwoBoneIK.Bend.KNEE_FORWARD, this.frontLeft);
        solveLeg(pose, rest, UPPER_LEG_FRONT_RIGHT, LOWER_LEG_FRONT_RIGHT, FOOT_TARGET_FRONT_RIGHT, TwoBoneIK.Bend.KNEE_FORWARD, this.frontRight);
        solveLeg(pose, rest, UPPER_LEG_BACK_LEFT, LOWER_LEG_BACK_LEFT, FOOT_TARGET_BACK_LEFT, TwoBoneIK.Bend.KNEE_BACKWARD, this.backLeft);
        solveLeg(pose, rest, UPPER_LEG_BACK_RIGHT, LOWER_LEG_BACK_RIGHT, FOOT_TARGET_BACK_RIGHT, TwoBoneIK.Bend.KNEE_BACKWARD, this.backRight);
    }

    private void solveLeg(Pose pose, Pose rest, Joint upper, Joint lower, Joint target, TwoBoneIK.Bend bend, TwoBoneIK.Result result) {
        float upperLength = upperLegLength();
        float lowerLength = lowerLegLength();
        float rootDrop = pose.y(ROOT) - rest.y(ROOT);

        float hipY = pose.y(upper);
        float hipZ = pose.z(upper);
        float targetY = rest.y(upper) + upperLength + lowerLength - rootDrop + pose.y(target);
        float targetZ = rest.z(upper) + pose.z(target);

        TwoBoneIK.solve(hipY, hipZ, targetY, targetZ, upperLength, lowerLength, bend, result);

        float upperOffset = pose.xRot(upper) - rest.xRot(upper);
        float lowerOffset = pose.xRot(lower) - rest.xRot(lower);
        pose.set(upper, Channel.X_ROT, result.upperAngle + upperOffset);
        pose.set(lower, Channel.X_ROT, (result.lowerAngle - result.upperAngle) + lowerOffset);

        float sideX = rest.x(upper) + (rest.x(upper) > 0.0F ? 1.5F : -1.5F);
        markDebugPoint(ROOT, sideX, targetY, targetZ);
        markDebugPoint(ROOT, sideX, hipY, hipZ);
    }

    @Override
    public List<String> describe() {
        CowPhenotype c = this.phenotype;
        return List.of(
                String.format("legs %s  upper %.0f lower %.0f  fold FL%.2f FR%.2f BL%.2f BR%.2f", c.dwarf ? "dwarf" : "normal", upperLegLength(), lowerLegLength(),
                        this.frontLeft.fold, this.frontRight.fold, this.backLeft.fold, this.backRight.fold),
                String.format("horns %s L%d R%d growth %.2f  hump %d  ears %.1f (%s)", c.hornType, c.leftHornLength, c.rightHornLength, this.hornGrowth, c.hump,
                        c.earSize, c.averageEars ? "average" : "floppy"),
                String.format("body width %.2f length %.2f  growth %.2f  %s", c.bodyWidth, c.bodyLength, this.growth, c.isFemale ? "cow" : "bull"),
                String.format("flags sleeping %s grazing %s", this.sleeping, this.grazing));
    }
}
