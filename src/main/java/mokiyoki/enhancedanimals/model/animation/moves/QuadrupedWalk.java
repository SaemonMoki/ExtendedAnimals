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
    private static final int SMOOTHING_SAMPLES = 8;
    private static final float SMOOTHING_WINDOW = 0.25F * Mth.TWO_PI;

    public enum Gait {
        WALK(0.25F, 0.75F, 0.0F, 0.5F, 4, 0.0F),
        TROT(0.0F, 0.5F, 0.5F, 0.0F, 2, 0.0F),
        PACE(0.0F, 0.5F, 0.0F, 0.5F, 2, 0.0F),
        GALLOP(0.05F, 0.95F, 0.5F, 0.4F, 1, 0.25F);

        private final float frontLeft;
        private final float frontRight;
        private final float backLeft;
        private final float backRight;
        private final int bobsPerStride;
        private final float highestAt;

        Gait(float frontLeft, float frontRight, float backLeft, float backRight, int bobsPerStride, float highestAtFractionOfStride) {
            this.frontLeft = frontLeft;
            this.frontRight = frontRight;
            this.backLeft = backLeft;
            this.backRight = backRight;
            this.bobsPerStride = bobsPerStride;
            this.highestAt = highestAtFractionOfStride;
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
    private float rumpLift = 0.0F;
    private float fullStrideAt = 1.0F;
    private final PhaseSignal rollSignal = this::bodyRollAt;
    private final PhaseSignal pitchSignal = this::bodyPitchAt;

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

    public QuadrupedWalk<R> rumpLift(float radians) {
        this.rumpLift = radians;
        return this;
    }

    public QuadrupedWalk<R> fullStrideAt(float limbSwingAmount) {
        this.fullStrideAt = limbSwingAmount;
        return this;
    }

    public float amount(AnimalStatus status) {
        return Math.min(1.0F, status.limbSwingAmount() / this.fullStrideAt);
    }

    @Override
    public void animate(R body, AnimalStatus status, PlayProgress play, Pose pose) {
        float amount = amount(status);
        float leg = body.measurement(CommonMeasurement.LEG_LENGTH);
        float phase = status.walkPhase();

        step(pose, this.frontLeftFootTarget, phase + this.gait.frontLeft * Mth.TWO_PI, leg, amount);
        step(pose, this.frontRightFootTarget, phase + this.gait.frontRight * Mth.TWO_PI, leg, amount);
        step(pose, this.backLeftFootTarget, phase + this.gait.backLeft * Mth.TWO_PI, leg, amount);
        step(pose, this.backRightFootTarget, phase + this.gait.backRight * Mth.TWO_PI, leg, amount);

        pose.moveY(this.bodyJoint, bodyDropAt(phase, leg) * amount);
        pose.rotateX(this.bodyJoint, (bodyPitchAt(phase) + this.rumpLift) * amount);
        pose.rotateZ(this.bodyJoint, bodyRollAt(phase) * amount);
    }

    public float bodyPitchAt(float phase) {
        float frontLifted = lifted(phase + this.gait.frontLeft * Mth.TWO_PI) + lifted(phase + this.gait.frontRight * Mth.TWO_PI);
        float backLifted = lifted(phase + this.gait.backLeft * Mth.TWO_PI) + lifted(phase + this.gait.backRight * Mth.TWO_PI);
        return this.bodyPitch * (frontLifted - backLifted) * 0.5F;
    }

    public float bodyDropAt(float phase, float legLength) {
        float sinceHighest = phase - this.gait.highestAt * Mth.TWO_PI;
        return (this.crouch + this.bodyBob * Math.abs(Mth.sin(sinceHighest * this.gait.bobsPerStride * 0.5F))) * legLength;
    }

    public float bodyRollAt(float phase) {
        float leftUp = Mth.sin(phase + this.gait.frontLeft * Mth.TWO_PI) + Mth.sin(phase + this.gait.backLeft * Mth.TWO_PI);
        float rightUp = Mth.sin(phase + this.gait.frontRight * Mth.TWO_PI) + Mth.sin(phase + this.gait.backRight * Mth.TWO_PI);
        return this.bodyRoll * Mth.clamp((leftUp - rightUp) * 0.35F, -1.0F, 1.0F);
    }

    public float smoothedBodyRollAt(float phase) {
        return smoothed(this.rollSignal, phase);
    }

    public float smoothedBodyPitchAt(float phase) {
        return smoothed(this.pitchSignal, phase);
    }

    private static float smoothed(PhaseSignal signal, float phase) {
        float total = 0.0F;
        for (int i = 0; i < SMOOTHING_SAMPLES; i++) {
            total += signal.at(phase + SMOOTHING_WINDOW * ((i + 0.5F) / SMOOTHING_SAMPLES - 0.5F));
        }
        return total / SMOOTHING_SAMPLES;
    }

    @FunctionalInterface
    private interface PhaseSignal {
        float at(float phase);
    }

    private void step(Pose pose, Joint footTarget, float phase, float leg, float amount) {
        pose.moveZ(footTarget, this.stride * leg * Mth.cos(phase) * amount);
        pose.moveY(footTarget, -this.lift * leg * lifted(phase) * amount);
    }

    private static float lifted(float legPhase) {
        return Math.max(0.0F, Mth.sin(legPhase));
    }
}
