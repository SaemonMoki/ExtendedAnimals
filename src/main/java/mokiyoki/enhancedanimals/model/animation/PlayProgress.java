package mokiyoki.enhancedanimals.model.animation;

import net.minecraft.util.Mth;

import java.util.Random;

public final class PlayProgress {
    private final Random random;
    private boolean playing;
    private float seconds;
    private float length = Float.POSITIVE_INFINITY;
    private float weight;
    private float roll;
    private int side = 1;
    private float nextScheduledStart = -1.0F;
    private boolean alternateOn;
    private float alternateSwitchAt = -1.0F;

    PlayProgress(Random random) {
        this.random = random;
    }

    void start(float length) {
        this.playing = true;
        this.seconds = 0.0F;
        this.length = length;
        this.roll = this.random.nextFloat();
        this.side = this.random.nextBoolean() ? 1 : -1;
        this.alternateOn = true;
        this.alternateSwitchAt = -1.0F;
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
    }

    void setWeight(float weight) {
        this.weight = weight;
    }

    float rawWeight() {
        return this.weight;
    }

    float nextScheduledStart() {
        return this.nextScheduledStart;
    }

    void scheduleNextStart(float at) {
        this.nextScheduledStart = at;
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
        return Float.isInfinite(this.length) ? 0.0F : AnimMath.clamp01(this.seconds / this.length);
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

    public float ramp(float startSeconds, float durationSeconds) {
        if (durationSeconds <= 0.0F) {
            return this.seconds >= startSeconds ? 1.0F : 0.0F;
        }
        return AnimMath.smoothstep((this.seconds - startSeconds) / durationSeconds);
    }

    public float fadeInOut(float fadeInSeconds, float fadeOutSeconds) {
        float in = fadeInSeconds <= 0.0F ? 1.0F : AnimMath.smoothstep(this.seconds / fadeInSeconds);
        if (Float.isInfinite(this.length) || fadeOutSeconds <= 0.0F) {
            return in;
        }
        float out = AnimMath.smoothstep((this.length - this.seconds) / fadeOutSeconds);
        return Math.min(in, out);
    }

    public boolean switchOnAndOffRandomly(float onMinSeconds, float onMaxSeconds, float offMinSeconds, float offMaxSeconds) {
        if (this.alternateSwitchAt < 0.0F) {
            this.alternateOn = true;
            this.alternateSwitchAt = this.seconds + Mth.randomBetween(this.random, onMinSeconds, onMaxSeconds);
        }
        while (this.seconds >= this.alternateSwitchAt) {
            this.alternateOn = !this.alternateOn;
            float min = this.alternateOn ? onMinSeconds : offMinSeconds;
            float max = this.alternateOn ? onMaxSeconds : offMaxSeconds;
            this.alternateSwitchAt += Math.max(0.05F, Mth.randomBetween(this.random, min, max));
        }
        return this.alternateOn;
    }
}
