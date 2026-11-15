package mokiyoki.enhancedanimals.model.animation.moves;

import mokiyoki.enhancedanimals.model.animation.Animation;
import mokiyoki.enhancedanimals.model.animation.AnimationFrame;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Playback;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.Rig;
import net.minecraft.util.Mth;

public final class WingFlap<R extends Rig> implements Animation<R> {
    private float beatsPerSecond = 3.2F;
    private float spread = 1.2F;
    private float maxLift = Mth.PI * 0.25F;

    public static <R extends Rig> WingFlap<R> create() {
        return new WingFlap<>();
    }

    public WingFlap<R> beatsPerSecond(float beats) {
        this.beatsPerSecond = beats;
        return this;
    }

    public WingFlap<R> spread(float radians) {
        this.spread = radians;
        return this;
    }

    public WingFlap<R> maxLift(float radians) {
        this.maxLift = radians;
        return this;
    }

    @Override
    public void animate(R rig, AnimationFrame frame, Playback play, Pose pose) {
        float beat = Mth.cos(play.seconds() * this.beatsPerSecond * Mth.TWO_PI) + 1.0F;
        float open = this.spread * beat;
        float lift = -Math.min(open, this.maxLift);
        pose.rotateTo(Joint.WING_LEFT, lift, 0.0F, -open);
        pose.rotateTo(Joint.WING_RIGHT, lift, 0.0F, open);
    }
}
