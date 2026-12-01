package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.Move;
import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Motion;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import net.minecraft.util.Mth;

public class QuadrupedWalk<R extends AnimalRig> implements Move<R> {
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

        Gait(float frontLeft, float frontRight, float backLeft, float backRight, int bobsPerStride, float highestAt) {
            this.frontLeft = frontLeft;
            this.frontRight = frontRight;
            this.backLeft = backLeft;
            this.backRight = backRight;
            this.bobsPerStride = bobsPerStride;
            this.highestAt = highestAt;
        }
    }

    private final Joint bodyJoint;
    private final Joint frontLeftFoot;
    private final Joint frontRightFoot;
    private final Joint backLeftFoot;
    private final Joint backRightFoot;
    private Gait gait = Gait.WALK;
    //stride, lift, crouch and bodyBob are all a fraction of the leg length so they scale with the animal
    private float stride = 0.3F;
    private float lift = 0.25F;
    private float crouch = 0.04F;
    private float bodyBob = 0.03F;
    private float bodyPitch = 0.0F;
    private float bodyRoll = 0.0F;
    private float rumpLift = 0.0F;
    private float fullStrideAt = 1.0F;

    private QuadrupedWalk(Joint bodyJoint, Joint frontLeft, Joint frontRight, Joint backLeft, Joint backRight) {
        this.bodyJoint = bodyJoint;
        this.frontLeftFoot = frontLeft;
        this.frontRightFoot = frontRight;
        this.backLeftFoot = backLeft;
        this.backRightFoot = backRight;
    }

    public static <R extends AnimalRig> QuadrupedWalk<R> create(Joint bodyJoint, Joint frontLeftFoot, Joint frontRightFoot, Joint backLeftFoot, Joint backRightFoot) {
        return new QuadrupedWalk<>(bodyJoint, frontLeftFoot, frontRightFoot, backLeftFoot, backRightFoot);
    }

    public QuadrupedWalk<R> gait(Gait gait) {
        this.gait = gait;
        return this;
    }

    public QuadrupedWalk<R> stride(float stride) {
        this.stride = stride;
        return this;
    }

    public QuadrupedWalk<R> lift(float lift) {
        this.lift = lift;
        return this;
    }

    public QuadrupedWalk<R> crouch(float crouch) {
        this.crouch = crouch;
        return this;
    }

    public QuadrupedWalk<R> bodyBob(float bodyBob) {
        this.bodyBob = bodyBob;
        return this;
    }

    public QuadrupedWalk<R> bodyPitch(float bodyPitch) {
        this.bodyPitch = bodyPitch;
        return this;
    }

    public QuadrupedWalk<R> bodyRoll(float bodyRoll) {
        this.bodyRoll = bodyRoll;
        return this;
    }

    public QuadrupedWalk<R> rumpLift(float rumpLift) {
        this.rumpLift = rumpLift;
        return this;
    }

    public QuadrupedWalk<R> fullStrideAt(float fullStrideAt) {
        this.fullStrideAt = fullStrideAt;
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

        step(pose, this.frontLeftFoot, phase + AnimMath.cycles(this.gait.frontLeft), leg, amount);
        step(pose, this.frontRightFoot, phase + AnimMath.cycles(this.gait.frontRight), leg, amount);
        step(pose, this.backLeftFoot, phase + AnimMath.cycles(this.gait.backLeft), leg, amount);
        step(pose, this.backRightFoot, phase + AnimMath.cycles(this.gait.backRight), leg, amount);

        pose.moveY(this.bodyJoint, bodyDropAt(phase, leg) * amount);
        pose.rotateX(this.bodyJoint, (bodyPitchAt(phase) + this.rumpLift) * amount);
        pose.rotateZ(this.bodyJoint, bodyRollAt(phase) * amount);
    }

    public float bodyPitchAt(float phase) {
        float frontLifted = lifted(phase + AnimMath.cycles(this.gait.frontLeft)) + lifted(phase + AnimMath.cycles(this.gait.frontRight));
        float backLifted = lifted(phase + AnimMath.cycles(this.gait.backLeft)) + lifted(phase + AnimMath.cycles(this.gait.backRight));
        return this.bodyPitch * (frontLifted - backLifted) * 0.5F;
    }

    public float bodyDropAt(float phase, float legLength) {
        float sinceHighest = phase - AnimMath.cycles(this.gait.highestAt);
        return (this.crouch + this.bodyBob * Math.abs(Mth.sin(sinceHighest * this.gait.bobsPerStride * 0.5F))) * legLength;
    }

    public float bodyRollAt(float phase) {
        float leftUp = Mth.sin(phase + AnimMath.cycles(this.gait.frontLeft)) + Mth.sin(phase + AnimMath.cycles(this.gait.backLeft));
        float rightUp = Mth.sin(phase + AnimMath.cycles(this.gait.frontRight)) + Mth.sin(phase + AnimMath.cycles(this.gait.backRight));
        return this.bodyRoll * Mth.clamp((leftUp - rightUp) * 0.35F, -1.0F, 1.0F);
    }

    public float smoothedBodyRollAt(float phase) {
        return smoothed(phase, true);
    }

    public float smoothedBodyPitchAt(float phase) {
        return smoothed(phase, false);
    }

    //fml this method
    //its just kinda a 'softer' version of the body sway, so the head and ears move smoothly instead of jerking every step
    private float smoothed(float phase, boolean roll) {
        float total = 0.0F;
        for (int i = 0; i < SMOOTHING_SAMPLES; i++) {
            float at = phase + SMOOTHING_WINDOW * ((i + 0.5F) / SMOOTHING_SAMPLES - 0.5F);
            total += roll ? bodyRollAt(at) : bodyPitchAt(at);
        }
        return total / SMOOTHING_SAMPLES;
    }

    //foot goes forward and back on a circle only lifting on the forward half
    private void step(Pose pose, Joint footTarget, float phase, float leg, float amount) {
        Steps.step(pose, footTarget, Motion.MOVE_Z, phase, this.stride * leg, this.lift * leg, amount);
    }

    private static float lifted(float legPhase) {
        return Math.max(0.0F, Mth.sin(legPhase));
    }
}
