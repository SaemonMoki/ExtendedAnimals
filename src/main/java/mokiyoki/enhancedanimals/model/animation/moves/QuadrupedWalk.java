package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.Move;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import net.minecraft.util.Mth;

public final class QuadrupedWalk<R extends AnimalRig> implements Move<R> {
    private static final float VANILLA_CADENCE = 0.6662F;

    public enum Gait {
        WALK(0.25F, 0.75F, 0.0F, 0.5F),
        TROT(0.0F, 0.5F, 0.5F, 0.0F),
        PACE(0.0F, 0.5F, 0.0F, 0.5F);

        private final float frontLeft;
        private final float frontRight;
        private final float backLeft;
        private final float backRight;

        Gait(float frontLeft, float frontRight, float backLeft, float backRight) {
            this.frontLeft = frontLeft;
            this.frontRight = frontRight;
            this.backLeft = backLeft;
            this.backRight = backRight;
        }
    }

    private final Joint bodyJoint;
    private final Joint frontLeftFootTarget;
    private final Joint frontRightFootTarget;
    private final Joint backLeftFootTarget;
    private final Joint backRightFootTarget;
    private Gait gait = Gait.WALK;
    private float stride = 0.3F;
    private float lift = 0.25F;
    private float crouch = 0.04F;
    private float bodyBob = 0.03F;
    private float bodyPitch = 0.0F;
    private float bodyRoll = 0.0F;

    private QuadrupedWalk(Joint bodyJoint, Joint frontLeft, Joint frontRight, Joint backLeft, Joint backRight) {
        this.bodyJoint = bodyJoint;
        this.frontLeftFootTarget = frontLeft;
        this.frontRightFootTarget = frontRight;
        this.backLeftFootTarget = backLeft;
        this.backRightFootTarget = backRight;
    }

    public static <R extends AnimalRig> QuadrupedWalk<R> create(Joint bodyJoint, Joint frontLeftFootTarget, Joint frontRightFootTarget, Joint backLeftFootTarget, Joint backRightFootTarget) {
        return new QuadrupedWalk<>(bodyJoint, frontLeftFootTarget, frontRightFootTarget, backLeftFootTarget, backRightFootTarget);
    }

    public QuadrupedWalk<R> gait(Gait gait) {
        this.gait = gait;
        return this;
    }

    public QuadrupedWalk<R> stride(float fractionOfLegLength) {
        this.stride = fractionOfLegLength;
        return this;
    }

    public QuadrupedWalk<R> lift(float fractionOfLegLength) {
        this.lift = fractionOfLegLength;
        return this;
    }

    public QuadrupedWalk<R> crouch(float fractionOfLegLength) {
        this.crouch = fractionOfLegLength;
        return this;
    }

    public QuadrupedWalk<R> bodyBob(float fractionOfLegLength) {
        this.bodyBob = fractionOfLegLength;
        return this;
    }

    public QuadrupedWalk<R> bodyPitch(float radians) {
        this.bodyPitch = radians;
        return this;
    }

    public QuadrupedWalk<R> bodyRoll(float radians) {
        this.bodyRoll = radians;
        return this;
    }

    @Override
    public void animate(R body, AnimalStatus status, PlayProgress play, Pose pose) {
        float amount = Math.min(1.0F, status.limbSwingAmount());
        float leg = body.measurement(CommonMeasurement.LEG_LENGTH);
        float phase = status.limbSwing() * VANILLA_CADENCE;

        float frontLifted = step(pose, this.frontLeftFootTarget, phase + this.gait.frontLeft * Mth.TWO_PI, leg, amount)
                + step(pose, this.frontRightFootTarget, phase + this.gait.frontRight * Mth.TWO_PI, leg, amount);
        float backLifted = step(pose, this.backLeftFootTarget, phase + this.gait.backLeft * Mth.TWO_PI, leg, amount)
                + step(pose, this.backRightFootTarget, phase + this.gait.backRight * Mth.TWO_PI, leg, amount);

        pose.moveY(this.bodyJoint, (this.crouch + this.bodyBob * Math.abs(Mth.sin(phase * 2.0F))) * leg * amount);
        pose.rotateX(this.bodyJoint, this.bodyPitch * (frontLifted - backLifted) * 0.5F * amount);

        float leftUp = Mth.sin(phase + this.gait.frontLeft * Mth.TWO_PI) + Mth.sin(phase + this.gait.backLeft * Mth.TWO_PI);
        float rightUp = Mth.sin(phase + this.gait.frontRight * Mth.TWO_PI) + Mth.sin(phase + this.gait.backRight * Mth.TWO_PI);
        pose.rotateZ(this.bodyJoint, this.bodyRoll * Mth.clamp((leftUp - rightUp) * 0.35F, -1.0F, 1.0F) * amount);
    }

    private float step(Pose pose, Joint footTarget, float phase, float leg, float amount) {
        float lifted = Math.max(0.0F, Mth.sin(phase));
        pose.moveZ(footTarget, this.stride * leg * Mth.cos(phase) * amount);
        pose.moveY(footTarget, -this.lift * leg * lifted * amount);
        return lifted;
    }
}
