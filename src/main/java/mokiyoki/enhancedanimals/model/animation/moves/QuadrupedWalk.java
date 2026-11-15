package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.Animation;
import mokiyoki.enhancedanimals.model.animation.AnimationFrame;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.BodyMeasure;
import mokiyoki.enhancedanimals.model.animation.Playback;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.Rig;
import net.minecraft.util.Mth;

public final class QuadrupedWalk<R extends Rig> implements Animation<R> {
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

    private final Joint body;
    private final Joint frontLeftFootTarget;
    private final Joint frontRightFootTarget;
    private final Joint backLeftFootTarget;
    private final Joint backRightFootTarget;
    private Gait gait = Gait.WALK;
    private float stride = 0.3F;
    private float lift = 0.25F;
    private float crouch = 0.04F;
    private float bodyBob = 0.03F;

    private QuadrupedWalk(Joint body, Joint frontLeft, Joint frontRight, Joint backLeft, Joint backRight) {
        this.body = body;
        this.frontLeftFootTarget = frontLeft;
        this.frontRightFootTarget = frontRight;
        this.backLeftFootTarget = backLeft;
        this.backRightFootTarget = backRight;
    }

    public static <R extends Rig> QuadrupedWalk<R> create(Joint body, Joint frontLeftFootTarget, Joint frontRightFootTarget, Joint backLeftFootTarget, Joint backRightFootTarget) {
        return new QuadrupedWalk<>(body, frontLeftFootTarget, frontRightFootTarget, backLeftFootTarget, backRightFootTarget);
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

    @Override
    public void animate(R rig, AnimationFrame frame, Playback play, Pose pose) {
        float amount = Math.min(1.0F, frame.limbSwingAmount());
        float leg = rig.measure(BodyMeasure.LEG_LENGTH);
        float phase = frame.limbSwing() * VANILLA_CADENCE;

        step(pose, this.frontLeftFootTarget, phase + this.gait.frontLeft * Mth.TWO_PI, leg, amount);
        step(pose, this.frontRightFootTarget, phase + this.gait.frontRight * Mth.TWO_PI, leg, amount);
        step(pose, this.backLeftFootTarget, phase + this.gait.backLeft * Mth.TWO_PI, leg, amount);
        step(pose, this.backRightFootTarget, phase + this.gait.backRight * Mth.TWO_PI, leg, amount);

        pose.moveY(this.body, (this.crouch + this.bodyBob * Math.abs(Mth.sin(phase * 2.0F))) * leg * amount);
    }

    private void step(Pose pose, Joint footTarget, float phase, float leg, float amount) {
        float forwardBack = this.stride * leg * Mth.cos(phase) * amount;
        float up = this.lift * leg * Math.max(0.0F, Mth.sin(phase)) * amount;
        pose.moveZ(footTarget, forwardBack);
        pose.moveY(footTarget, -up);
    }
}
