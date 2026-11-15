package mokiyoki.enhancedanimals.model.animation.chicken;

import mokiyoki.enhancedanimals.model.animation.Joint;

public enum ChickenJoint implements Joint {
    ROOT,
    BODY,
    NECK,
    NECK_INNER,
    HEAD,
    BEAK,
    JAW,
    EARS,
    COMB_BASE,
    COMB,
    COMB_DUPLEX,
    CREST,
    WING_LEFT,
    WING_RIGHT,
    THIGH_LEFT,
    THIGH_RIGHT,
    LEG_LEFT,
    LEG_RIGHT,
    FOOT_LEFT,
    FOOT_RIGHT,
    LEG_FEATHERS_LEFT,
    LEG_FEATHERS_RIGHT,
    TAIL_BASE,
    TAIL_MID,
    TAIL,
    TAIL_NUB,
    FOOT_TARGET_LEFT(true),
    FOOT_TARGET_RIGHT(true);

    private final boolean virtual;

    ChickenJoint() {
        this(false);
    }

    ChickenJoint(boolean virtual) {
        this.virtual = virtual;
    }

    @Override
    public boolean isVirtual() {
        return this.virtual;
    }
}
