package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.cow.CowRig;

public class CowModelData extends AnimalModelData {
    public float bagSize = 0.0F;
    public float hornGrowth = 0.0F;
    private AnimationInstance<CowRig> animationInstance;

    public CowPhenotype getPhenotype() {
        return (CowPhenotype) this.phenotype;
    }

    @Override
    public AnimationInstance<CowRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<CowRig> animationInstance) {
        this.animationInstance = animationInstance;
    }
}
