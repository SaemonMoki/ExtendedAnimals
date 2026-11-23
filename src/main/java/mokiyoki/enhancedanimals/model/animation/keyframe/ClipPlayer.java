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
    private static final Vector3f SAMPLED = new Vector3f();
    private static final Vector3f BEFORE = new Vector3f();
    private static final Vector3f START = new Vector3f();
    private static final Vector3f END = new Vector3f();
    private static final Vector3f AFTER = new Vector3f();

    private ClipPlayer() {
    }

    public static void animate(KeyframeClip clip, AnimalRig body, AnimalStatus status, float seconds, Pose pose) {
        animate(clip, body, status, seconds, pose, false);
    }

    public static void animate(KeyframeClip clip, AnimalRig body, AnimalStatus status, float seconds, Pose pose, boolean mirrored) {
        float elapsed = clip.looping() ? seconds % clip.lengthInSeconds() : seconds;
        Vector3f sampled = SAMPLED;

        for (Map.Entry<Joint, List<KeyframeTrack>> entry : clip.jointTracks().entrySet()) {
            for (KeyframeTrack track : entry.getValue()) {
                sample(track, body, elapsed, sampled);
                applyTo(pose, entry.getKey(), track, sampled, mirrored);
            }
        }

        if (!clip.namedTracks().isEmpty()) {
            ModelPartLinks partLinks = status.partLinks();
            for (Map.Entry<String, List<KeyframeTrack>> entry : clip.namedTracks().entrySet()) {
                Joint joint = partLinks == null ? null : partLinks.jointNamed(entry.getKey());
                if (joint == null) {
                    continue;
                }
                for (KeyframeTrack track : entry.getValue()) {
                    sample(track, body, elapsed, sampled);
                    applyTo(pose, joint, track, sampled, mirrored);
                }
            }
        }
    }

    private static void applyTo(Pose pose, Joint joint, KeyframeTrack track, Vector3f value, boolean mirrored) {
        if (mirrored) {
            if (track.target() == KeyframeTrack.Targets.POSITION) {
                value.set(-value.x(), value.y(), value.z());
            } else if (track.target() == KeyframeTrack.Targets.ROTATION) {
                value.set(value.x(), -value.y(), -value.z());
            }
            joint = joint.oppositeSide();
        }
        track.target().apply(pose, joint, value);
    }

    private static void sample(KeyframeTrack track, AnimalRig body, float elapsed, Vector3f destination) {
        Keyframe[] keyframes = track.keyframes();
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

        Keyframe fromKeyframe = keyframes[from];
        Keyframe toKeyframe = keyframes[to];
        float progress = to != from ? Mth.clamp((elapsed - fromKeyframe.timestamp()) / (toKeyframe.timestamp() - fromKeyframe.timestamp()), 0.0F, 1.0F) : 0.0F;

        Vector3f before = keyframes[Math.max(0, from - 1)].target().resolve(body, BEFORE);
        Vector3f start = fromKeyframe.target().resolve(body, START);
        Vector3f end = toKeyframe.target().resolve(body, END);
        Vector3f after = keyframes[Math.min(count - 1, to + 1)].target().resolve(body, AFTER);
        toKeyframe.interpolation().apply(destination, progress, before, start, end, after, 1.0F);
    }

    public static Vector3f posVec(float x, float y, float z) {
        return posVec(new Vector3f(), x, y, z);
    }

    public static Vector3f degreeVec(float x, float y, float z) {
        return degreeVec(new Vector3f(), x, y, z);
    }

    public static Vector3f radianVec(float x, float y, float z) {
        return radianVec(new Vector3f(), x, y, z);
    }

    public static Vector3f posVec(Vector3f into, float x, float y, float z) {
        into.set(x, -y, z);
        return into;
    }

    public static Vector3f degreeVec(Vector3f into, float x, float y, float z) {
        into.set(x * Mth.DEG_TO_RAD, y * Mth.DEG_TO_RAD, z * Mth.DEG_TO_RAD);
        return into;
    }

    public static Vector3f radianVec(Vector3f into, float x, float y, float z) {
        into.set(x, y, z);
        return into;
    }
}
