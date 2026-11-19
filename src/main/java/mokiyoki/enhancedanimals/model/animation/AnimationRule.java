package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeClip;
import mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer;

import java.util.ArrayList;
import java.util.List;

public final class AnimationRule<R extends AnimalRig> {
    enum Mode {
        PLAY_WHILE,
        START_WHEN,
        START_EVERY
    }

    private final String name;
    private Move<R> move;
    private Mode mode = Mode.PLAY_WHILE;
    private Condition<R> trigger = Condition.always();
    private final List<Condition<R>> gates = new ArrayList<>();
    private float minLength = Float.POSITIVE_INFINITY;
    private float maxLength = Float.POSITIVE_INFINITY;
    private float everyMin;
    private float everyMax;
    private float fadeIn = 0.25F;
    private float fadeOut = 0.25F;
    private MixMode mixMode = MixMode.REPLACE;
    private float smoothing;
    private boolean randomlyMirrored;

    private AnimationRule(String name, Move<R> move) {
        this.name = name;
        this.move = move;
    }

    public static <R extends AnimalRig> AnimationRule<R> of(String name, Move<R> move) {
        return new AnimationRule<>(name, move);
    }

    public static <R extends AnimalRig> AnimationRule<R> clip(String name, KeyframeClip clip) {
        AnimationRule<R> rule = new AnimationRule<>(name, null);
        rule.move = (body, status, play, pose) -> ClipPlayer.animate(clip, body, status, play.seconds(), pose, rule.randomlyMirrored && play.chosenSide() < 0);
        if (!clip.looping()) {
            rule.forSeconds(clip.lengthInSeconds());
        }
        return rule;
    }

    public AnimationRule<R> playWhile(Condition<R> condition) {
        this.mode = Mode.PLAY_WHILE;
        this.trigger = condition;
        return this;
    }

    public AnimationRule<R> playWhileIn(Enum<?>... states) {
        return playWhile(Condition.inState(states));
    }

    public AnimationRule<R> startWhen(Condition<R> condition) {
        this.mode = Mode.START_WHEN;
        this.trigger = condition;
        return this;
    }

    public AnimationRule<R> startEvery(float minSeconds, float maxSeconds) {
        this.mode = Mode.START_EVERY;
        this.trigger = Condition.always();
        this.everyMin = minSeconds;
        this.everyMax = maxSeconds;
        return this;
    }

    public AnimationRule<R> allowOnlyWhen(Condition<R> condition) {
        this.gates.add(condition);
        return this;
    }

    public AnimationRule<R> allowOnlyIn(Enum<?>... states) {
        return allowOnlyWhen(Condition.inState(states));
    }

    public AnimationRule<R> forSeconds(float seconds) {
        return forSeconds(seconds, seconds);
    }

    public AnimationRule<R> forSeconds(float minSeconds, float maxSeconds) {
        this.minLength = minSeconds;
        this.maxLength = maxSeconds;
        return this;
    }

    public AnimationRule<R> fadeIn(float seconds) {
        this.fadeIn = seconds;
        return this;
    }

    public AnimationRule<R> fadeOut(float seconds) {
        this.fadeOut = seconds;
        return this;
    }

    public AnimationRule<R> fade(float inSeconds, float outSeconds) {
        return fadeIn(inSeconds).fadeOut(outSeconds);
    }

    public AnimationRule<R> addOnTop() {
        this.mixMode = MixMode.ADD_ON_TOP;
        return this;
    }

    public AnimationRule<R> randomlyMirrored() {
        this.randomlyMirrored = true;
        return this;
    }

    public AnimationRule<R> smoothed(float responsiveness) {
        this.smoothing = responsiveness;
        return this;
    }

    public String name() { return this.name; }
    Move<R> move() { return this.move; }
    Mode mode() { return this.mode; }
    MixMode mixMode() { return this.mixMode; }
    float smoothing() { return this.smoothing; }
    float fadeInSeconds() { return this.fadeIn; }
    float fadeOutSeconds() { return this.fadeOut; }
    float everyMin() { return this.everyMin; }
    float everyMax() { return this.everyMax; }

    float rollLength(float roll) {
        return AnimMath.lerp(this.minLength, this.maxLength, roll);
    }

    boolean triggered(R body, AnimalStatus status) {
        return this.trigger.test(body, status);
    }

    boolean gatesOpen(R body, AnimalStatus status) {
        for (Condition<R> gate : this.gates) {
            if (!gate.test(body, status)) {
                return false;
            }
        }
        return true;
    }

    public String describeMode() {
        return switch (this.mode) {
            case PLAY_WHILE -> "play-while";
            case START_WHEN -> "start-when";
            case START_EVERY -> "start-every " + this.everyMin + "-" + this.everyMax + "s";
        };
    }
}
