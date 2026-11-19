package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.Move;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import net.minecraft.util.Mth;

public final class BipedWalk<R extends AnimalRig> implements Move<R> {
    private static final float VANILLA_CADENCE = 0.6662F;

    private final Joint bodyJoint;
    private final Joint leftFootTarget;
    private final Joint rightFootTarget;
    private float stride = 0.55F;
    private float lift = 0.35F;
    private float bodyBob = 0.08F;
    private float crouch = 0.1F;

    private BipedWalk(Joint bodyJoint, Joint leftFootTarget, Joint rightFootTarget) {
        this.bodyJoint = bodyJoint;
        this.leftFootTarget = leftFootTarget;
        this.rightFootTarget = rightFootTarget;
    }

    public static <R extends AnimalRig> BipedWalk<R> create(Joint bodyJoint, Joint leftFootTarget, Joint rightFootTarget) {
        return new BipedWalk<>(bodyJoint, leftFootTarget, rightFootTarget);
    }

    public BipedWalk<R> stride(float fractionOfLegLength) {
        this.stride = fractionOfLegLength;
        return this;
    }

    public BipedWalk<R> lift(float fractionOfLegLength) {
        this.lift = fractionOfLegLength;
        return this;
    }

    public BipedWalk<R> crouch(float fractionOfLegLength) {
        this.crouch = fractionOfLegLength;
        return this;
    }

    public BipedWalk<R> bodyBob(float fractionOfLegLength) {
        this.bodyBob = fractionOfLegLength;
        return this;
    }

    @Override
    public void animate(R body, AnimalStatus status, PlayProgress play, Pose pose) {
        float amount = Math.min(1.0F, status.limbSwingAmount());
        float leg = body.measurement(CommonMeasurement.LEG_LENGTH);
        float phase = status.limbSwing() * VANILLA_CADENCE;

        step(pose, this.rightFootTarget, phase, leg, amount);
        step(pose, this.leftFootTarget, phase + Mth.PI, leg, amount);

        pose.moveY(this.bodyJoint, (this.crouch + this.bodyBob * Math.abs(Mth.cos(phase))) * leg * amount);
    }

    private void step(Pose pose, Joint footTarget, float phase, float leg, float amount) {
        float forwardBack = this.stride * leg * Mth.cos(phase) * amount;
        float up = this.lift * leg * Math.max(0.0F, Mth.sin(phase)) * amount;
        pose.moveZ(footTarget, forwardBack);
        pose.moveY(footTarget, -up);
        pose.rotateX(footTarget, up * 0.15F);
    }
}
