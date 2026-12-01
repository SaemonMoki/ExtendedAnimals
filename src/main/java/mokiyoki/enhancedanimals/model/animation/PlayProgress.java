package mokiyoki.enhancedanimals.model.animation;

import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//This is the main class of all the calc animation shit, using true 'animator' terms for the functions so that it's easier to look up tutorials
public class PlayProgress {
    private static final float MAX_SPRING_STEP = 1.0F / 60.0F;

    private final Random random;
    private boolean playing;
    private float seconds;
    private float length = Float.POSITIVE_INFINITY;
    private float weight;
    private float roll;
    private int side = 1;
    private float nextStart = -1.0F;
    private boolean onOff;
    private float onOffSwitchAt = -1.0F;
    private float lastDeltaSeconds;
    private final List<Spring> springs = new ArrayList<>();

    PlayProgress(Random random) {
        this.random = random;
    }

    void start(float length) {
        this.playing = true;
        this.seconds = 0.0F;
        this.length = length;
        this.roll = this.random.nextFloat();
        this.side = this.random.nextBoolean() ? 1 : -1;
        this.onOff = true;
        this.onOffSwitchAt = -1.0F;
        for (Spring spring : this.springs) {
            spring.started = false;
        }
    }

    void resume() {
        this.playing = true;
    }

    void setLength(float length) {
        this.length = length;
    }

    void stop() {
        this.playing = false;
    }

    void advance(float deltaSeconds) {
        this.seconds += deltaSeconds;
        this.lastDeltaSeconds = deltaSeconds;
    }

    void setWeight(float weight) {
        this.weight = weight;
    }

    float rawWeight() {
        return this.weight;
    }

    float nextStart() {
        return this.nextStart;
    }

    void setNextStart(float at) {
        this.nextStart = at;
    }

    Random random() {
        return this.random;
    }

    public boolean isPlaying() {
        return this.playing;
    }

    public float seconds() {
        return this.seconds;
    }

    public float length() {
        return this.length;
    }

    public float progress() {
        return Float.isInfinite(this.length) ? 0.0F : AnimMath.clampTo0and1(this.seconds / this.length);
    }

    public boolean isFinished() {
        return this.seconds >= this.length;
    }

    public float weight() {
        return AnimMath.smoothstep(this.weight);
    }

    public int chosenSide() {
        return this.side;
    }

    public float randomValue() {
        return this.roll;
    }

    public int randomChoice(int options) {
        return Math.min((int) (this.roll * options), options - 1);
    }

    public float between(float min, float max) {
        return AnimMath.lerp(min, max, this.roll);
    }

    public <T> T pickSide(T ifPositive, T ifNegative) {
        return this.side > 0 ? ifPositive : ifNegative;
    }

    //All the wave stuff is just a number that rises and falls smoothly, over and over, forever. It's just a sine wave function.


    //how far along a wave we are in radians(why minecraft...), goes timesPerSecond times a second starting at startSeconds
    public float wavePhase(float timesPerSecond, float startSeconds) {
        return Mth.TWO_PI * timesPerSecond * (this.seconds - startSeconds);
    }

    //swings -1 to 1 and back, timesPerSecond times a second
    public float wave(float timesPerSecond) {
        return wave(timesPerSecond, 0.0F, 0.0F);
    }

    //same as above but doesn't start swinging till startSeconds
    public float wave(float timesPerSecond, float startSeconds) {
        return wave(timesPerSecond, startSeconds, 0.0F);
    }

    //shift slides the wave along in radians so parts can be ahead or behind each other, AnimMath.cycles(0.25F) shifts it a quarter of a swing
    public float wave(float timesPerSecond, float startSeconds, float shift) {
        return Mth.sin(wavePhase(timesPerSecond, startSeconds) + shift);
    }

    //goes 0 up to 1 and back down to 0, timesPerSecond times a second. good for chewing, nibbling, blinking
    public float pulse(float timesPerSecond) {
        return 0.5F - 0.5F * Mth.cos(wavePhase(timesPerSecond, 0.0F));
    }

    //chases the target but overshoots and wobbles a bit before it settles, like a floppy ear following the head, speed is how quick it catches up, wobble 0 means no overshoot and closer to 1 gets wobblier.
    //if a move uses more than one spring give each its own slot, 0, 1, 2 ect so that shit doesn't mess with each other
    public float spring(int slot, float target, float speed, float wobble) {
        while (this.springs.size() <= slot) {
            this.springs.add(new Spring());
        }
        Spring spring = this.springs.get(slot);
        if (!spring.started) {
            spring.value = target;
            spring.velocity = 0.0F;
            spring.started = true;
            return target;
        }
        float damping = 2.0F * speed * (1.0F - wobble);
        //done in small bits a fast spring goes crazy on one long laggy frame
        float left = this.lastDeltaSeconds;
        while (left > 0.0F) {
            float step = Math.min(left, MAX_SPRING_STEP);
            spring.velocity += (speed * speed * (target - spring.value) - damping * spring.velocity) * step;
            spring.value += spring.velocity * step;
            left -= step;
        }
        return spring.value;
    }

    //0 until startSeconds, then 'ramps' up to 1 over durationSeconds
    public float ramp(float startSeconds, float durationSeconds) {
        if (durationSeconds <= 0.0F) {
            return this.seconds >= startSeconds ? 1.0F : 0.0F;
        }
        return AnimMath.smoothstep((this.seconds - startSeconds) / durationSeconds);
    }

    //rises to 1 and comes back down to 0 by endSeconds, good for one part of a longer move
    public float window(float startSeconds, float riseSeconds, float endSeconds, float fallSeconds) {
        return ramp(startSeconds, riseSeconds) * (1.0F - ramp(endSeconds - fallSeconds, fallSeconds));
    }

    //how strongly the animation shows. builds up from nothing to full at the start, then dies away to nothing right before it ends. if it never ends it just stays at full
    public float fadeInOut(float fadeInSeconds, float fadeOutSeconds) {
        float in = fadeInSeconds <= 0.0F ? 1.0F : AnimMath.smoothstep(this.seconds / fadeInSeconds);
        if (Float.isInfinite(this.length) || fadeOutSeconds <= 0.0F) {
            return in;
        }
        float out = AnimMath.smoothstep((this.length - this.seconds) / fadeOutSeconds);
        return Math.min(in, out);
    }

    //flips between on and off at random times, handy for things like chewing
    public boolean randomlyOnOff(float onMinSeconds, float onMaxSeconds, float offMinSeconds, float offMaxSeconds) {
        if (this.onOffSwitchAt < 0.0F) {
            this.onOff = true;
            this.onOffSwitchAt = this.seconds + Mth.randomBetween(this.random, onMinSeconds, onMaxSeconds);
        }
        while (this.seconds >= this.onOffSwitchAt) {
            this.onOff = !this.onOff;
            float min = this.onOff ? onMinSeconds : offMinSeconds;
            float max = this.onOff ? onMaxSeconds : offMaxSeconds;
            this.onOffSwitchAt += Math.max(0.05F, Mth.randomBetween(this.random, min, max));
        }
        return this.onOff;
    }

    private static class Spring {
        float value;
        float velocity;
        boolean started;
    }
}
