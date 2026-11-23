package mokiyoki.enhancedanimals.model.animation.keyframe;

import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.AnimalRig;

public record Keyframe(float timestamp, Value target, KeyframeTrack.Interpolation interpolation) {

    public Keyframe(float timestamp, Vector3f target, KeyframeTrack.Interpolation interpolation) {
        this(timestamp, Value.constant(target), interpolation);
    }

    @FunctionalInterface
    public interface Value {
        Vector3f resolve(AnimalRig body, Vector3f into);

        static Value constant(Vector3f vector) {
            Vector3f copy = vector.copy();
            return (body, into) -> {
                into.load(copy);
                return into;
            };
        }
    }
}
