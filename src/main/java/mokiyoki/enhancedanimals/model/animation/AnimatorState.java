package mokiyoki.enhancedanimals.model.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class AnimatorState<R extends Rig> {
    final R rig;
    final Random random;
    final Pose rest;
    final Pose result;
    final Pose scratch;
    final AnimationFrame frame = new AnimationFrame();
    final List<Playback> playbacks = new ArrayList<>();
    final List<Pose> smoothed = new ArrayList<>();
    Animator<R> animator;
    StateMachine<R>.Runtime machine;
    float clock;
    float lastAge = Float.NaN;

    public AnimatorState(R rig, long seed) {
        this.rig = rig;
        this.random = new Random(seed);
        this.rest = Pose.absolute(rig.joints());
        this.result = Pose.absolute(rig.joints());
        this.scratch = Pose.offsetsFrom(this.rest);
    }

    void resetFor(Animator<R> animator) {
        this.animator = animator;
        this.playbacks.clear();
        this.smoothed.clear();
        for (int i = 0; i < animator.layers().size(); i++) {
            this.playbacks.add(new Playback(new Random(this.random.nextLong())));
            this.smoothed.add(null);
        }
        this.machine = animator.states() == null ? null : animator.states().newRuntime(new Random(this.random.nextLong()));
    }

    public R rig() {
        return this.rig;
    }

    public Pose pose() {
        return this.result;
    }

    public Pose restPose() {
        return this.rest;
    }

    public AnimationFrame frame() {
        return this.frame;
    }

    public Animator<R> animator() {
        return this.animator;
    }

    public Enum<?> state() {
        return this.machine == null ? null : this.machine.current();
    }

    public float secondsInState() {
        return this.machine == null ? 0.0F : this.machine.secondsInState();
    }

    public List<LayerStatus> layerStatuses() {
        List<LayerStatus> statuses = new ArrayList<>();
        if (this.animator == null) {
            return statuses;
        }
        List<Layer<R>> layers = this.animator.layers();
        for (int i = 0; i < layers.size() && i < this.playbacks.size(); i++) {
            Playback play = this.playbacks.get(i);
            statuses.add(new LayerStatus(layers.get(i).name(), layers.get(i).describeMode(), play.weight(), play.isPlaying(), play.seconds(), play.length()));
        }
        return statuses;
    }

    public record LayerStatus(String name, String mode, float weight, boolean playing, float seconds, float length) {
    }
}
