package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Move;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

public final class EarBounce<R extends AnimalRig> implements Move<R> {
    private final QuadrupedWalk<R> walk;
    private final Joint leftEar;
    private final Joint rightEar;
    private float lag = 0.08F;
    private float swing = 1.4F;
    private float bounce = 6.0F;

    private EarBounce(QuadrupedWalk<R> walk, Joint leftEar, Joint rightEar) {
        this.walk = walk;
        this.leftEar = leftEar;
        this.rightEar = rightEar;
    }

    public static <R extends AnimalRig> EarBounce<R> following(QuadrupedWalk<R> walk, Joint leftEar, Joint rightEar) {
        return new EarBounce<>(walk, leftEar, rightEar);
    }

    public EarBounce<R> lag(float fractionOfStride) {
        this.lag = fractionOfStride;
        return this;
    }

    public EarBounce<R> swing(float multiplierOfBodyRoll) {
        this.swing = multiplierOfBodyRoll;
        return this;
    }

    public EarBounce<R> bounce(float multiplierOfBodyPitch) {
        this.bounce = multiplierOfBodyPitch;
        return this;
    }

    @Override
    public void animate(R body, AnimalStatus status, PlayProgress play, Pose pose) {
        float amount = this.walk.amount(status);
        float earlier = status.walkPhase() - this.lag * Mth.TWO_PI;

        float sideSwing = this.walk.smoothedBodyRollAt(earlier) * this.swing;
        float droop = this.walk.smoothedBodyPitchAt(earlier) * this.bounce;

        pose.rotateZ(this.leftEar, (sideSwing + droop) * amount);
        pose.rotateZ(this.rightEar, (sideSwing - droop) * amount);
    }
}
