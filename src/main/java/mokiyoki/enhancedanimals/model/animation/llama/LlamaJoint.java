package mokiyoki.enhancedanimals.model.animation.llama;

import mokiyoki.enhancedanimals.model.animation.Joint;

public enum LlamaJoint implements Joint {
    ROOT,
    BODY,
    NECK,
    HEAD,
    EAR_LEFT,
    EAR_RIGHT,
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
    TOE_FRONT_LEFT,
    TOE_FRONT_RIGHT,
    TOE_BACK_LEFT,
    TOE_BACK_RIGHT,
    FOOT_TARGET_FRONT_LEFT(true),
    FOOT_TARGET_FRONT_RIGHT(true),
    FOOT_TARGET_BACK_LEFT(true),
    FOOT_TARGET_BACK_RIGHT(true),
    KNEE_BEND(true),
    FREE_LEGS(true);

    private final boolean virtual;

    LlamaJoint() {
        this(false);
    }

    LlamaJoint(boolean virtual) {
        this.virtual = virtual;
    }

    @Override
    public boolean isVirtual() {
        return this.virtual;
    }
}
