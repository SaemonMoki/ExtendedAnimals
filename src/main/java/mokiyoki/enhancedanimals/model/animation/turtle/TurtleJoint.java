package mokiyoki.enhancedanimals.model.animation.turtle;

import mokiyoki.enhancedanimals.model.animation.Joint;

public enum TurtleJoint implements Joint {
    ROOT,
    BODY,
    HEAD,
    LEG_FRONT_LEFT,
    LEG_FRONT_RIGHT,
    LEG_BACK_LEFT,
    LEG_BACK_RIGHT;

    @Override
    public boolean isVirtual() {
        return false;
    }
}
