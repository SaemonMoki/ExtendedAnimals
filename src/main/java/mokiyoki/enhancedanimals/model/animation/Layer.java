package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.keyframe.AnimationDefinition;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeAnimations;

import java.util.ArrayList;
import java.util.List;

public final class Layer<R extends Rig> {
    enum Mode {
        WHILE_TRUE,
        PLAY_WHEN,
        EVERY
    }

    private final String name;
    private Animation<R> animation;
    private Mode mode = Mode.WHILE_TRUE;
    private Condition<R> trigger = Condition.always();
    private final List<Condition<R>> gates = new ArrayList<>();
    private float minLength = Float.POSITIVE_INFINITY;
    private float maxLength = Float.POSITIVE_INFINITY;
    private float everyMin;
    private float everyMax;
    private float fadeIn = 0.25F;
    private float fadeOut = 0.25F;
    private Blend blend = Blend.OVERRIDE;
    private float smoothing;
    private boolean randomSide;

    private Layer(String name, Animation<R> animation) {
        this.name = name;
        this.animation = animation;
    }

    public static <R extends Rig> Layer<R> of(String name, Animation<R> animation) {
        return new Layer<>(name, animation);
    }

    public static <R extends Rig> Layer<R> clip(String name, AnimationDefinition clip) {
        Layer<R> layer = new Layer<>(name, null);
        layer.animation = (rig, frame, play, pose) -> KeyframeAnimations.animate(clip, rig, frame, play.seconds(), pose, layer.randomSide && play.side() < 0);
        if (!clip.looping()) {
            layer.lasting(clip.lengthInSeconds());
        }
        return layer;
    }

    public Layer<R> whileTrue(Condition<R> condition) {
        this.mode = Mode.WHILE_TRUE;
        this.trigger = condition;
        return this;
    }

    public Layer<R> whileIn(Enum<?>... states) {
        return whileTrue(Condition.inState(states));
    }

    public Layer<R> playWhen(Condition<R> condition) {
        this.mode = Mode.PLAY_WHEN;
        this.trigger = condition;
        return this;
    }

    public Layer<R> every(float minSeconds, float maxSeconds) {
        this.mode = Mode.EVERY;
        this.trigger = Condition.always();
        this.everyMin = minSeconds;
        this.everyMax = maxSeconds;
        return this;
    }

    public Layer<R> onlyWhen(Condition<R> condition) {
        this.gates.add(condition);
        return this;
    }

    public Layer<R> onlyIn(Enum<?>... states) {
        return onlyWhen(Condition.inState(states));
    }

    public Layer<R> lasting(float seconds) {
        return lasting(seconds, seconds);
    }

    public Layer<R> lasting(float minSeconds, float maxSeconds) {
        this.minLength = minSeconds;
        this.maxLength = maxSeconds;
        return this;
    }

    public Layer<R> fadeIn(float seconds) {
        this.fadeIn = seconds;
        return this;
    }

    public Layer<R> fadeOut(float seconds) {
        this.fadeOut = seconds;
        return this;
    }

    public Layer<R> fade(float inSeconds, float outSeconds) {
        return fadeIn(inSeconds).fadeOut(outSeconds);
    }

    public Layer<R> additive() {
        this.blend = Blend.ADDITIVE;
        return this;
    }

    public Layer<R> randomSide() {
        this.randomSide = true;
        return this;
    }

    public Layer<R> smoothed(float responsiveness) {
        this.smoothing = responsiveness;
        return this;
    }

    public String name() { return this.name; }
    Animation<R> animation() { return this.animation; }
    Mode mode() { return this.mode; }
    Blend blend() { return this.blend; }
    float smoothing() { return this.smoothing; }
    float fadeInSeconds() { return this.fadeIn; }
    float fadeOutSeconds() { return this.fadeOut; }
    float everyMin() { return this.everyMin; }
    float everyMax() { return this.everyMax; }

    float rollLength(float roll) {
        return AnimMath.lerp(this.minLength, this.maxLength, roll);
    }

    boolean triggered(R rig, AnimationFrame frame) {
        return this.trigger.test(rig, frame);
    }

    boolean gatesOpen(R rig, AnimationFrame frame) {
        for (Condition<R> gate : this.gates) {
            if (!gate.test(rig, frame)) {
                return false;
            }
        }
        return true;
    }

    public String describeMode() {
        return switch (this.mode) {
            case WHILE_TRUE -> "while";
            case PLAY_WHEN -> "play-when";
            case EVERY -> "every " + this.everyMin + "-" + this.everyMax + "s";
        };
    }
}
