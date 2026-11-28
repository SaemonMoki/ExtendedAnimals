package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.Move;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.PlayProgress;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import net.minecraft.util.Mth;

public class WingFlap<R extends AnimalRig> implements Move<R> {
    private final Joint leftWing;
    private final Joint rightWing;
    private float beatsPerSecond = 3.2F;
    private float spread = 1.2F;
    private float maxLift = Mth.PI * 0.25F;

    private WingFlap(Joint leftWing, Joint rightWing) {
        this.leftWing = leftWing;
        this.rightWing = rightWing;
    }

    public static <R extends AnimalRig> WingFlap<R> create(Joint leftWing, Joint rightWing) {
        return new WingFlap<>(leftWing, rightWing);
    }

    public WingFlap<R> beatsPerSecond(float beatsPerSecond) {
        this.beatsPerSecond = beatsPerSecond;
        return this;
    }

    public WingFlap<R> spread(float spread) {
        this.spread = spread;
        return this;
    }

    public WingFlap<R> maxLift(float maxLift) {
        this.maxLift = maxLift;
        return this;
    }

    @Override
    public void animate(R body, AnimalStatus status, PlayProgress play, Pose pose) {
        float beat = Mth.cos(play.seconds() * this.beatsPerSecond * Mth.TWO_PI) + 1.0F;
        float open = this.spread * beat;
        float lift = -Math.min(open, this.maxLift);
        pose.rotateTo(this.leftWing, lift, 0.0F, -open);
        pose.rotateTo(this.rightWing, lift, 0.0F, open);
    }
}
