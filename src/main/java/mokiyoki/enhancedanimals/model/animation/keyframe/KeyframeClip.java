package mokiyoki.enhancedanimals.model.animation.keyframe;

import mokiyoki.enhancedanimals.model.animation.Joint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record KeyframeClip(float lengthInSeconds, boolean looping, Map<Joint, List<KeyframeTrack>> jointTracks, Map<String, List<KeyframeTrack>> namedTracks) {

    public static final class Builder {
        private final float length;
        private final Map<Joint, List<KeyframeTrack>> byJoint = new LinkedHashMap<>();
        private final Map<String, List<KeyframeTrack>> byName = new LinkedHashMap<>();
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

        public Builder addTrack(Joint joint, KeyframeTrack track) {
            this.byJoint.computeIfAbsent(joint, j -> new ArrayList<>()).add(track);
            return this;
        }

        public Builder addTrack(String modelPartName, KeyframeTrack track) {
            this.byName.computeIfAbsent(modelPartName, n -> new ArrayList<>()).add(track);
            return this;
        }

        public KeyframeClip build() {
            return new KeyframeClip(this.length, this.looping, Collections.unmodifiableMap(this.byJoint), Collections.unmodifiableMap(this.byName));
        }
    }
}
