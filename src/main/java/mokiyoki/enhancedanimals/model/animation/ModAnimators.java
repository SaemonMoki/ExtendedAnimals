package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.chicken.ChickenAnimations;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenRig;
import mokiyoki.enhancedanimals.model.animation.cow.CowAnimations;
import mokiyoki.enhancedanimals.model.animation.cow.CowRig;

public final class ModAnimators {
    public static final AnimatorRegistry.Handle<ChickenRig> CHICKEN = AnimatorRegistry.register("chicken", ChickenAnimations::build);
    public static final AnimatorRegistry.Handle<CowRig> COW = AnimatorRegistry.register("cow", CowAnimations::build);

    private ModAnimators() {
    }

    public static void init() {
    }
}
