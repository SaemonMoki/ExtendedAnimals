package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.Joint;

public enum CowJoint implements Joint {
    ROOT,
    BODY,
    HUMP,
    NECK,
    HEAD,
    JAW,
    EAR_LEFT,
    EAR_RIGHT,
    HORNS,
    SHOULDER_FRONT_LEFT,
    SHOULDER_FRONT_RIGHT,
    HIP_BACK_LEFT,
    HIP_BACK_RIGHT,
    UPPER_LEG_FRONT_LEFT,
    UPPER_LEG_FRONT_RIGHT,
    UPPER_LEG_BACK_LEFT,
    UPPER_LEG_BACK_RIGHT,
    LOWER_LEG_FRONT_LEFT,
    LOWER_LEG_FRONT_RIGHT,
    LOWER_LEG_BACK_LEFT,
    LOWER_LEG_BACK_RIGHT,
    TAIL_ROOT,
    TAIL_BASE,
    TAIL_MID,
    TAIL,
    TAIL_TIP,
    FOOT_TARGET_FRONT_LEFT(true),
    FOOT_TARGET_FRONT_RIGHT(true),
    FOOT_TARGET_BACK_LEFT(true),
    FOOT_TARGET_BACK_RIGHT(true),
    KNEE_BEND(true);

    private final boolean virtual;

    CowJoint() {
        this(false);
    }

    CowJoint(boolean virtual) {
        this.virtual = virtual;
    }

    @Override
    public boolean isVirtual() {
        return this.virtual;
    }
}
