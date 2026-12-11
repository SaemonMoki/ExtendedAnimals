package mokiyoki.enhancedanimals.model.animation;

import net.minecraft.util.Mth;

public class AnimMath {
    public static float clampTo0and1(float value) {
        return Mth.clamp(value, 0.0F, 1.0F);
    }

    //eases in and out, 0 to 1. anything outside 0-1 gets clamped first
    public static float smoothstep(float progress) {
        float clamped = clampTo0and1(progress);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    public static float easeOutQuad(float progress) {
        float remaining = 1.0F - clampTo0and1(progress);
        return 1.0F - remaining * remaining;
    }

    public static float easeInQuad(float progress) {
        float clamped = clampTo0and1(progress);
        return clamped * clamped;
    }

    //fraction from 0(from) to 1(to)
    public static float lerp(float from, float to, float fraction) {
        return from + (to - from) * fraction;
    }

    //write angles in degrees, minecraft wants radians(because of-fucking-course it does...)
    public static float degToRad(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    //a fraction of the way round a cycle, as radians. 0.25 is a quarter of a step or swing
    public static float cycles(float fraction) {
        return fraction * Mth.TWO_PI;
    }

    public static float sineWave(float seconds, float cyclesPerSecond) {
        return Mth.sin(seconds * cyclesPerSecond * Mth.TWO_PI);
    }

    public static float sineWave01(float seconds, float cyclesPerSecond) {
        return 0.5F + 0.5F * sineWave(seconds, cyclesPerSecond);
    }

    //moves part of the way to target each frame, same feel at 30fps or 144fps so they finally look fucking normal on high fps
    public static float damp(float current, float target, float responsiveness, float deltaSeconds) {
        return lerp(current, target, smoothingFactor(responsiveness, deltaSeconds));
    }

    //how much of the gap to close this frame. higher responsiveness = snappier
    public static float smoothingFactor(float responsiveness, float deltaSeconds) {
        return 1.0F - (float) Math.exp(-responsiveness * deltaSeconds);
    }
}
