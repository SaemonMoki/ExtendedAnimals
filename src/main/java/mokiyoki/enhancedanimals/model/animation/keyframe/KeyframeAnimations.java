package mokiyoki.enhancedanimals.model.animation.keyframe;

import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.AnimationFrame;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.Rig;
import mokiyoki.enhancedanimals.model.animation.Skeleton;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Map;

public final class KeyframeAnimations {
    private KeyframeAnimations() {
    }

    public static void animate(AnimationDefinition definition, Rig rig, AnimationFrame frame, float seconds, Pose pose) {
        animate(definition, rig, frame, seconds, pose, false);
    }

    public static void animate(AnimationDefinition definition, Rig rig, AnimationFrame frame, float seconds, Pose pose, boolean mirrored) {
        float elapsed = definition.looping() ? seconds % definition.lengthInSeconds() : seconds;
        Vector3f cache = new Vector3f();

        for (Map.Entry<Joint, List<AnimationChannel>> entry : definition.jointAnimations().entrySet()) {
            for (AnimationChannel channel : entry.getValue()) {
                sample(channel, rig, elapsed, cache);
                applyTo(pose, entry.getKey(), channel, cache, mirrored);
            }
        }

        if (!definition.namedAnimations().isEmpty()) {
            Skeleton skeleton = frame.skeleton();
            for (Map.Entry<String, List<AnimationChannel>> entry : definition.namedAnimations().entrySet()) {
                Joint joint = skeleton == null ? null : skeleton.jointNamed(entry.getKey());
                if (joint == null) {
                    continue;
                }
                for (AnimationChannel channel : entry.getValue()) {
                    sample(channel, rig, elapsed, cache);
                    applyTo(pose, joint, channel, cache, mirrored);
                }
            }
        }
    }

    private static void applyTo(Pose pose, Joint joint, AnimationChannel channel, Vector3f value, boolean mirrored) {
        if (mirrored) {
            if (channel.target() == AnimationChannel.Targets.POSITION) {
                value.set(-value.x(), value.y(), value.z());
            } else if (channel.target() == AnimationChannel.Targets.ROTATION) {
                value.set(value.x(), -value.y(), -value.z());
            }
            joint = joint.mirrored();
        }
        channel.target().apply(pose, joint, value);
    }

    private static void sample(AnimationChannel channel, Rig rig, float elapsed, Vector3f destination) {
        Keyframe[] keyframes = channel.keyframes();
        int count = keyframes.length;
        int next = 0;
        while (next < count && keyframes[next].timestamp() < elapsed) {
            next++;
        }
        int from = Math.max(0, next - 1);
        int to = Math.min(count - 1, next);
        if (next >= count) {
            from = count - 1;
            to = count - 1;
        }

        Keyframe a = keyframes[from];
        Keyframe b = keyframes[to];
        float t = to != from ? Mth.clamp((elapsed - a.timestamp()) / (b.timestamp() - a.timestamp()), 0.0F, 1.0F) : 0.0F;

        Vector3f before = keyframes[Math.max(0, from - 1)].target().resolve(rig);
        Vector3f start = a.target().resolve(rig);
        Vector3f end = b.target().resolve(rig);
        Vector3f after = keyframes[Math.min(count - 1, to + 1)].target().resolve(rig);
        b.interpolation().apply(destination, t, before, start, end, after, 1.0F);
    }

    public static Vector3f posVec(float x, float y, float z) {
        return new Vector3f(x, -y, z);
    }

    public static Vector3f degreeVec(float x, float y, float z) {
        return new Vector3f(x * Mth.DEG_TO_RAD, y * Mth.DEG_TO_RAD, z * Mth.DEG_TO_RAD);
    }

    public static Vector3f radianVec(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }
}
