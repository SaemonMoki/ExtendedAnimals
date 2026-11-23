package mokiyoki.enhancedanimals.model.animation;

import net.minecraft.util.Mth;

public final class AnimMath {
    private AnimMath() {
    }

    public static float clamp01(float value) {
        return Mth.clamp(value, 0.0F, 1.0F);
    }

    public static float smoothstep(float progress) {
        float clamped = clamp01(progress);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    public static float easeOutQuad(float progress) {
        float remaining = 1.0F - clamp01(progress);
        return 1.0F - remaining * remaining;
    }

    public static float easeInQuad(float progress) {
        float clamped = clamp01(progress);
        return clamped * clamped;
    }

    public static float lerp(float from, float to, float fraction) {
        return from + (to - from) * fraction;
    }

    public static float sineWave(float seconds, float cyclesPerSecond) {
        return Mth.sin(seconds * cyclesPerSecond * Mth.TWO_PI);
    }

    public static float sineWave01(float seconds, float cyclesPerSecond) {
        return 0.5F + 0.5F * sineWave(seconds, cyclesPerSecond);
    }

    public static float damp(float current, float target, float responsiveness, float deltaSeconds) {
        return lerp(current, target, smoothingFactor(responsiveness, deltaSeconds));
    }

    public static float smoothingFactor(float responsiveness, float deltaSeconds) {
        return 1.0F - (float) Math.exp(-responsiveness * deltaSeconds);
    }
}
