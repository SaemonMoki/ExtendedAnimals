package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.chicken.ChickenAnimations;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenRig;

public final class ModAnimators {
    public static final AnimatorRegistry.Handle<ChickenRig> CHICKEN = AnimatorRegistry.register("chicken", ChickenAnimations::build);

    private ModAnimators() {
    }

    public static void init() {
    }
}
