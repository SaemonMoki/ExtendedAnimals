package mokiyoki.enhancedanimals.model.animation.rabbit;

import mokiyoki.enhancedanimals.model.animation.Joint;

public enum RabbitJoint implements Joint {
    ROOT,
    BODY,
    BUTT,
    NECK,
    HEAD,
    NOSE,
    NOSE_TIP,
    EAR_LEFT,
    EAR_RIGHT,
    LEG_FRONT_LEFT,
    LEG_FRONT_RIGHT,
    LEG_BACK_LEFT,
    LEG_BACK_RIGHT,
    TIBIA_BACK_LEFT,
    TIBIA_BACK_RIGHT,
    FOOT_BACK_LEFT,
    FOOT_BACK_RIGHT,
    TAIL;

    @Override
    public boolean isVirtual() {
        return false;
    }
}
