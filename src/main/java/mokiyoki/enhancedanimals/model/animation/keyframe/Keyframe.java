package mokiyoki.enhancedanimals.model.animation.keyframe;

import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.Rig;

public record Keyframe(float timestamp, Value target, AnimationChannel.Interpolation interpolation) {

    public Keyframe(float timestamp, Vector3f target, AnimationChannel.Interpolation interpolation) {
        this(timestamp, Value.constant(target), interpolation);
    }

    @FunctionalInterface
    public interface Value {
        Vector3f resolve(Rig rig);

        static Value constant(Vector3f vector) {
            Vector3f copy = vector.copy();
            return rig -> copy;
        }
    }
}
