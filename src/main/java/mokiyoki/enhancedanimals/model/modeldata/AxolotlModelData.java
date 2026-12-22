package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.axolotl.AxolotlRig;

public class AxolotlModelData extends AnimalModelData {
    public boolean hasEggs = false;
    private AnimationInstance<AxolotlRig> animationInstance;

    public AxolotlPhenotype getPhenotype() {
        return (AxolotlPhenotype) this.phenotype;
    }

    @Override
    public AnimationInstance<AxolotlRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<AxolotlRig> animationInstance) {
        this.animationInstance = animationInstance;
    }
}
