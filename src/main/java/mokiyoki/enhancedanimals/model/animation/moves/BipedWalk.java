package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.Move;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import net.minecraft.util.Mth;

public class BipedWalk<R extends AnimalRig> implements Move<R> {
    private final Joint bodyJoint;
    private final Joint leftFoot;
    private final Joint rightFoot;
    private float stride = 0.55F;
    private float lift = 0.35F;
    private float bodyBob = 0.08F;
    private float crouch = 0.1F;

    private BipedWalk(Joint bodyJoint, Joint leftFoot, Joint rightFoot) {
        this.bodyJoint = bodyJoint;
        this.leftFoot = leftFoot;
        this.rightFoot = rightFoot;
    }

    public static <R extends AnimalRig> BipedWalk<R> create(Joint bodyJoint, Joint leftFoot, Joint rightFoot) {
        return new BipedWalk<>(bodyJoint, leftFoot, rightFoot);
    }

    public BipedWalk<R> stride(float stride) {
        this.stride = stride;
        return this;
    }

    public BipedWalk<R> lift(float lift) {
        this.lift = lift;
        return this;
    }

    public BipedWalk<R> crouch(float crouch) {
        this.crouch = crouch;
        return this;
    }

    public BipedWalk<R> bodyBob(float bodyBob) {
        this.bodyBob = bodyBob;
        return this;
    }

    @Override
    public void animate(R body, AnimalStatus status, PlayProgress play, Pose pose) {
        float amount = status.walkAmount();
        float leg = body.measurement(CommonMeasurement.LEG_LENGTH);
        float phase = status.walkPhase();

        step(pose, this.rightFoot, phase, leg, amount);
        step(pose, this.leftFoot, phase + Mth.PI, leg, amount);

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
