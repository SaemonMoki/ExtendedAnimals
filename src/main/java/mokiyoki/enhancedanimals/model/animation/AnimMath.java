package mokiyoki.enhancedanimals.model.animation;

import net.minecraft.util.Mth;

public final class AnimMath {
    private AnimMath() {
    }

    public static float clamp01(float value) {
        return Mth.clamp(value, 0.0F, 1.0F);
    }

    public static float smoothstep(float t) {
        t = clamp01(t);
        return t * t * (3.0F - 2.0F * t);
    }

    public static float easeOut(float t) {
        t = clamp01(t);
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    public static float easeIn(float t) {
        t = clamp01(t);
        return t * t;
    }

    public static float lerp(float from, float to, float t) {
        return from + (to - from) * t;
    }

    public static float remap(float value, float fromMin, float fromMax, float toMin, float toMax) {
        return toMin + (toMax - toMin) * clamp01((value - fromMin) / (fromMax - fromMin));
    }

    public static float wave(float seconds, float cyclesPerSecond) {
        return Mth.sin(seconds * cyclesPerSecond * Mth.TWO_PI);
    }

    public static float wave01(float seconds, float cyclesPerSecond) {
        return 0.5F + 0.5F * wave(seconds, cyclesPerSecond);
    }

    public static float approach(float current, float target, float responsiveness, float deltaSeconds) {
        return current + (target - current) * smoothingFactor(responsiveness, deltaSeconds);
    }

    public static float smoothingFactor(float responsiveness, float deltaSeconds) {
        return 1.0F - (float) Math.exp(-responsiveness * deltaSeconds);
    }
}
