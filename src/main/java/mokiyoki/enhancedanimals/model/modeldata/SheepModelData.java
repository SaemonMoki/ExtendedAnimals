package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.sheep.SheepRig;

public class SheepModelData extends AnimalModelData {
    public float bagSize = 0.0F;
    public float hornGrowth = 0.0F;
    public int coatLength = 0;
    private AnimationInstance<SheepRig> animationInstance;

    public SheepPhenotype getPhenotype() {
        return (SheepPhenotype) this.phenotype;
    }

    @Override
    public AnimationInstance<SheepRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<SheepRig> animationInstance) {
        this.animationInstance = animationInstance;
    }
}
