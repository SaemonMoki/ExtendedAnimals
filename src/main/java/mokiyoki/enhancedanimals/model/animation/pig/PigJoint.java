package mokiyoki.enhancedanimals.model.animation.pig;

import mokiyoki.enhancedanimals.model.animation.Joint;

public enum PigJoint implements Joint {
    ROOT,
    BODY,
    BUTT,
    NECK,
    HEAD,
    SNOUT,
    JAW,
    EAR_LEFT,
    EAR_RIGHT,
    LEG_FRONT_LEFT,
    LEG_FRONT_RIGHT,
    LEG_BACK_LEFT,
    LEG_BACK_RIGHT,
    TAIL_ROOT,
    TAIL_0,
    TAIL_1,
    TAIL_2,
    TAIL_3,
    TAIL_4,
    TAIL_5,
    FOOT_TARGET_FRONT_LEFT(true),
    FOOT_TARGET_FRONT_RIGHT(true),
    FOOT_TARGET_BACK_LEFT(true),
    FOOT_TARGET_BACK_RIGHT(true),
    FREE_LEGS(true);

    private final boolean virtual;

    PigJoint() {
        this(false);
    }

    PigJoint(boolean virtual) {
        this.virtual = virtual;
    }

    @Override
    public boolean isVirtual() {
        return this.virtual;
    }
}
