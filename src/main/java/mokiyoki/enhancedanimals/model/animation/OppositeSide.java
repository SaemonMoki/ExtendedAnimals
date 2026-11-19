package mokiyoki.enhancedanimals.model.animation;

import java.util.HashMap;
import java.util.Map;

final class OppositeSide {
    private static final Map<Joint, Joint> MIRRORS = new HashMap<>();

    private OppositeSide() {
    }

    static Joint of(Joint joint) {
        return MIRRORS.computeIfAbsent(joint, OppositeSide::find);
    }

    private static Joint find(Joint joint) {
        String name = joint.name();
        String mirrored = name.contains("LEFT") ? name.replace("LEFT", "RIGHT") : name.replace("RIGHT", "LEFT");
        for (Joint other : Joint.allOf(joint.getClass())) {
            if (other.name().equals(mirrored)) {
                return other;
            }
        }
        return joint;
    }
}
