package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimatorState;
import mokiyoki.enhancedanimals.model.animation.cow.CowRig;

public class CowModelData extends AnimalModelData {
    public float bagSize = 0.0F;
    public float hornGrowth = 0.0F;
    private AnimatorState<CowRig> animatorState;

    public CowPhenotype getPhenotype() {
        return (CowPhenotype) this.phenotype;
    }

    @Override
    public AnimatorState<CowRig> animatorState() {
        return this.animatorState;
    }

    public void setAnimatorState(AnimatorState<CowRig> animatorState) {
        this.animatorState = animatorState;
    }
}
