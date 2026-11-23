package mokiyoki.enhancedanimals.model.animation.keyframe;

import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.AnimMath;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Pose;

public record KeyframeTrack(Target target, Keyframe... keyframes) {

    @FunctionalInterface
    public interface Target {
        void apply(Pose pose, Joint joint, Vector3f value);
    }

    public static final class Targets {
        public static final Target POSITION = (pose, joint, value) -> pose.move(joint, value.x(), value.y(), value.z());
        public static final Target ROTATION = (pose, joint, value) -> pose.rotate(joint, value.x(), value.y(), value.z());

        private Targets() {
        }
    }

    @FunctionalInterface
    public interface Interpolation {
        Vector3f apply(Vector3f destination, float progress, Vector3f before, Vector3f from, Vector3f to, Vector3f after, float scale);
    }

    public static final class Interpolations {
        public static final Interpolation LINEAR = (destination, progress, before, from, to, after, scale) -> {
            destination.set(
                    AnimMath.lerp(from.x(), to.x(), progress) * scale,
                    AnimMath.lerp(from.y(), to.y(), progress) * scale,
                    AnimMath.lerp(from.z(), to.z(), progress) * scale);
            return destination;
        };

        public static final Interpolation CATMULLROM = (destination, progress, before, from, to, after, scale) -> {
            destination.set(
                    catmullRom(progress, before.x(), from.x(), to.x(), after.x()) * scale,
                    catmullRom(progress, before.y(), from.y(), to.y(), after.y()) * scale,
                    catmullRom(progress, before.z(), from.z(), to.z(), after.z()) * scale);
            return destination;
        };

        public static final Interpolation SMOOTH = (destination, progress, before, from, to, after, scale) ->
                LINEAR.apply(destination, AnimMath.smoothstep(progress), before, from, to, after, scale);

        public static final Interpolation STEP = (destination, progress, before, from, to, after, scale) -> {
            Vector3f source = progress >= 1.0F ? to : from;
            destination.set(source.x() * scale, source.y() * scale, source.z() * scale);
            return destination;
        };

        private Interpolations() {
        }

        private static float catmullRom(float progress, float before, float from, float to, float after) {
            float squared = progress * progress;
            float cubed = squared * progress;
            return 0.5F * (2.0F * from + (to - before) * progress + (2.0F * before - 5.0F * from + 4.0F * to - after) * squared + (3.0F * from - before - 3.0F * to + after) * cubed);
        }
    }
}
