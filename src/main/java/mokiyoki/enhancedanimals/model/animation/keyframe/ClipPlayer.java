package mokiyoki.enhancedanimals.model.animation.keyframe;

import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Pose;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;
import mokiyoki.enhancedanimals.model.animation.ModelPartLinks;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Map;

public final class ClipPlayer {
    private ClipPlayer() {
    }

    public static void animate(KeyframeClip definition, AnimalRig body, AnimalStatus status, float seconds, Pose pose) {
        animate(definition, body, status, seconds, pose, false);
    }

    public static void animate(KeyframeClip definition, AnimalRig body, AnimalStatus status, float seconds, Pose pose, boolean mirrored) {
        float elapsed = definition.looping() ? seconds % definition.lengthInSeconds() : seconds;
        Vector3f cache = new Vector3f();

        for (Map.Entry<Joint, List<KeyframeTrack>> entry : definition.jointTracks().entrySet()) {
            for (KeyframeTrack channel : entry.getValue()) {
                sample(channel, body, elapsed, cache);
                applyTo(pose, entry.getKey(), channel, cache, mirrored);
            }
        }

        if (!definition.namedTracks().isEmpty()) {
            ModelPartLinks partLinks = status.partLinks();
            for (Map.Entry<String, List<KeyframeTrack>> entry : definition.namedTracks().entrySet()) {
                Joint joint = partLinks == null ? null : partLinks.jointNamed(entry.getKey());
                if (joint == null) {
                    continue;
                }
                for (KeyframeTrack channel : entry.getValue()) {
                    sample(channel, body, elapsed, cache);
                    applyTo(pose, joint, channel, cache, mirrored);
                }
            }
        }
    }

    private static void applyTo(Pose pose, Joint joint, KeyframeTrack channel, Vector3f value, boolean mirrored) {
        if (mirrored) {
            if (channel.target() == KeyframeTrack.Targets.POSITION) {
                value.set(-value.x(), value.y(), value.z());
            } else if (channel.target() == KeyframeTrack.Targets.ROTATION) {
                value.set(value.x(), -value.y(), -value.z());
            }
            joint = joint.oppositeSide();
        }
        channel.target().apply(pose, joint, value);
    }

    private static void sample(KeyframeTrack channel, AnimalRig body, float elapsed, Vector3f destination) {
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

        Vector3f before = keyframes[Math.max(0, from - 1)].target().resolve(body);
        Vector3f start = a.target().resolve(body);
        Vector3f end = b.target().resolve(body);
        Vector3f after = keyframes[Math.min(count - 1, to + 1)].target().resolve(body);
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
