package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.pig.PigRig;

public class PigModelData extends AnimalModelData {
    private AnimationInstance<PigRig> animationInstance;

    public PigPhenotype getPhenotype() {
        return (PigPhenotype) this.phenotype;
    }

    @Override
    public AnimationInstance<PigRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<PigRig> animationInstance) {
        this.animationInstance = animationInstance;
    }
}
