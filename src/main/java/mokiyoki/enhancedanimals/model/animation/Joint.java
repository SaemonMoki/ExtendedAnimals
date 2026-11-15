package mokiyoki.enhancedanimals.model.animation;

public enum Joint {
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

    public static final int COUNT = values().length;

    private final boolean virtual;

    Joint() {
        this(false);
    }

    Joint(boolean virtual) {
        this.virtual = virtual;
    }

    public boolean isVirtual() {
        return this.virtual;
    }

    public String displayName() {
        return this.name().toLowerCase();
    }
}
