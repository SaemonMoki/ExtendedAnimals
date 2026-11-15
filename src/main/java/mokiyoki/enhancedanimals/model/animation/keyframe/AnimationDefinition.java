package mokiyoki.enhancedanimals.model.animation.keyframe;

import mokiyoki.enhancedanimals.model.animation.Joint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record AnimationDefinition(float lengthInSeconds, boolean looping, Map<Joint, List<AnimationChannel>> jointAnimations, Map<String, List<AnimationChannel>> namedAnimations) {

    public static final class Builder {
        private final float length;
        private final Map<Joint, List<AnimationChannel>> byJoint = new EnumMap<>(Joint.class);
        private final Map<String, List<AnimationChannel>> byName = new LinkedHashMap<>();
        private boolean looping;

        private Builder(float lengthInSeconds) {
            this.length = lengthInSeconds;
        }

        public static Builder withLength(float lengthInSeconds) {
            return new Builder(lengthInSeconds);
        }

        public Builder looping() {
            this.looping = true;
            return this;
        }

        public Builder addAnimation(Joint joint, AnimationChannel channel) {
            this.byJoint.computeIfAbsent(joint, j -> new ArrayList<>()).add(channel);
            return this;
        }

        public Builder addAnimation(String modelPartName, AnimationChannel channel) {
            this.byName.computeIfAbsent(modelPartName, n -> new ArrayList<>()).add(channel);
            return this;
        }

        public AnimationDefinition build() {
            return new AnimationDefinition(this.length, this.looping, Collections.unmodifiableMap(this.byJoint), Collections.unmodifiableMap(this.byName));
        }
    }
}
