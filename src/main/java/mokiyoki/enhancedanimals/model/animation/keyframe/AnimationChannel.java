package mokiyoki.enhancedanimals.model.animation.keyframe;

import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Pose;

public record AnimationChannel(Target target, Keyframe... keyframes) {

    @FunctionalInterface
    public interface Target {
        void apply(Pose pose, Joint joint, Vector3f value);
    }

    public static final class Targets {
        public static final Target POSITION = (pose, joint, v) -> pose.move(joint, v.x(), v.y(), v.z());
        public static final Target ROTATION = (pose, joint, v) -> pose.rotate(joint, v.x(), v.y(), v.z());

        private Targets() {
        }
    }

    @FunctionalInterface
    public interface Interpolation {
        Vector3f apply(Vector3f destination, float t, Vector3f before, Vector3f from, Vector3f to, Vector3f after, float scale);
    }

    public static final class Interpolations {
        public static final Interpolation LINEAR = (dest, t, before, from, to, after, scale) -> {
            dest.set(
                    AnimMath.lerp(from.x(), to.x(), t) * scale,
                    AnimMath.lerp(from.y(), to.y(), t) * scale,
                    AnimMath.lerp(from.z(), to.z(), t) * scale);
            return dest;
        };

        public static final Interpolation CATMULLROM = (dest, t, before, from, to, after, scale) -> {
            dest.set(
                    catmullrom(t, before.x(), from.x(), to.x(), after.x()) * scale,
                    catmullrom(t, before.y(), from.y(), to.y(), after.y()) * scale,
                    catmullrom(t, before.z(), from.z(), to.z(), after.z()) * scale);
            return dest;
        };

        public static final Interpolation SMOOTH = (dest, t, before, from, to, after, scale) ->
                LINEAR.apply(dest, AnimMath.smoothstep(t), before, from, to, after, scale);

        public static final Interpolation STEP = (dest, t, before, from, to, after, scale) -> {
            Vector3f source = t >= 1.0F ? to : from;
            dest.set(source.x() * scale, source.y() * scale, source.z() * scale);
            return dest;
        };

        private Interpolations() {
        }

        private static float catmullrom(float t, float p0, float p1, float p2, float p3) {
            return 0.5F * (2.0F * p1 + (p2 - p0) * t + (2.0F * p0 - 5.0F * p1 + 4.0F * p2 - p3) * t * t + (3.0F * p1 - p0 - 3.0F * p2 + p3) * t * t * t);
        }
    }
}
