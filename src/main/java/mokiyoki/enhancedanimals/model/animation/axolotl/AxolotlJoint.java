package mokiyoki.enhancedanimals.model.animation.axolotl;

import mokiyoki.enhancedanimals.model.animation.Joint;

public enum AxolotlJoint implements Joint {
    ROOT,
    BODY,
    HEAD,
    GILLS_TOP,
    GILLS_LEFT,
    GILLS_RIGHT,
    LEG_FRONT_LEFT,
    LEG_FRONT_RIGHT,
    LEG_BACK_LEFT,
    LEG_BACK_RIGHT,
    TAIL;

    @Override
    public boolean isVirtual() {
        return false;
    }
}
