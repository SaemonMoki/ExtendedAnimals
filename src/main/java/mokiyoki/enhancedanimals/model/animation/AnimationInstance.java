package mokiyoki.enhancedanimals.model.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AnimationInstance<R extends AnimalRig> {
    final R body;
    final Random random;
    final Pose rest;
    final Pose result;
    final Pose scratch;
    final AnimalStatus status = new AnimalStatus();
    final List<PlayProgress> progress = new ArrayList<>();
    final List<Pose> smoothed = new ArrayList<>();
    Animator<R> animator;
    StateMachine<R>.Runtime machine;
    ModelPartLinks restBuiltFor;
    float clock;
    float lastAge = Float.NaN;
    float fakeLimbSwing;
    float lastRawLimbSwing = Float.NaN;
    float scaledLimbSwing;

    public AnimationInstance(R body, long seed) {
        this.body = body;
        this.random = new Random(seed);
        this.rest = Pose.fullPose(body.joints());
        this.result = Pose.fullPose(body.joints());
        this.scratch = Pose.changesFrom(this.rest);
    }

    void resetFor(Animator<R> animator) {
        this.animator = animator;
        this.restBuiltFor = null;
        this.progress.clear();
        this.smoothed.clear();
        for (int i = 0; i < animator.rules().size(); i++) {
            this.progress.add(new PlayProgress(new Random(this.random.nextLong())));
            this.smoothed.add(null);
        }
        this.machine = animator.states() == null ? null : animator.states().newRuntime(new Random(this.random.nextLong()));
    }

    public R body() {
        return this.body;
    }

    public Pose pose() {
        return this.result;
    }

    public Pose restPose() {
        return this.rest;
    }

    public AnimalStatus status() {
        return this.status;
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

    public List<RuleStatus> ruleStatuses() {
        List<RuleStatus> statuses = new ArrayList<>();
        if (this.animator == null) {
            return statuses;
        }
        List<AnimationRule<R>> rules = this.animator.rules();
        for (int i = 0; i < rules.size() && i < this.progress.size(); i++) {
            PlayProgress play = this.progress.get(i);
            statuses.add(new RuleStatus(rules.get(i).name(), play.weight(), play.isPlaying(), play.seconds(), play.length()));
        }
        return statuses;
    }

    public record RuleStatus(String name, float weight, boolean playing, float seconds, float length) {
    }
}
