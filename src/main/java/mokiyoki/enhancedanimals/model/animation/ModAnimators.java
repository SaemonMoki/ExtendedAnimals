package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.chicken.ChickenAnimations;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenRig;
import mokiyoki.enhancedanimals.model.animation.cow.CowAnimations;
import mokiyoki.enhancedanimals.model.animation.cow.CowRig;
import mokiyoki.enhancedanimals.model.animation.pig.PigAnimations;
import mokiyoki.enhancedanimals.model.animation.pig.PigRig;

public class ModAnimators {
    public static final ReloadableAnimator<ChickenRig> CHICKEN = AnimatorRegistry.register("chicken", ChickenAnimations::build);
    public static final ReloadableAnimator<CowRig> COW = AnimatorRegistry.register("cow", CowAnimations::build);
    public static final ReloadableAnimator<PigRig> PIG = AnimatorRegistry.register("pig", PigAnimations::build);

    public static void init() {
    }
}
