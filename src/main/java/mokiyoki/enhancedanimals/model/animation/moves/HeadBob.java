package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.JointChain;
import mokiyoki.enhancedanimals.model.animation.Move;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import net.minecraft.util.Mth;

public final class HeadBob<R extends AnimalRig> implements Move<R> {
    private final QuadrupedWalk<R> walk;
    private final JointChain neck;
    private float lag = 0.05F;
    private float dip = 0.08F;
    private float nod = 4.0F;

    private HeadBob(QuadrupedWalk<R> walk, JointChain neck) {
        this.walk = walk;
        this.neck = neck;
    }

    public static <R extends AnimalRig> HeadBob<R> following(QuadrupedWalk<R> walk, JointChain neck) {
        return new HeadBob<>(walk, neck);
    }

    public HeadBob<R> lag(float fractionOfStride) {
        this.lag = fractionOfStride;
        return this;
    }

    public HeadBob<R> dip(float radians) {
        this.dip = radians;
        return this;
    }

    public HeadBob<R> nod(float multiplierOfBodyPitch) {
        this.nod = multiplierOfBodyPitch;
        return this;
    }

    @Override
    public void animate(R body, AnimalStatus status, PlayProgress play, Pose pose) {
        float earlier = status.walkPhase() - this.lag * Mth.TWO_PI;
        float lowered = this.dip + this.walk.smoothedBodyPitchAt(earlier) * this.nod;
        this.neck.rotateX(pose, lowered * this.walk.amount(status));
    }
}
