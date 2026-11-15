package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimatorState;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenRig;

public class ChickenModelData extends AnimalModelData {
    public boolean isFemale = true;
    public float extraGrowth = 0.0F;
    public int brooding = 0;
    private AnimatorState<ChickenRig> animatorState;

    public ChickenPhenotype getPhenotype() {
        return (ChickenPhenotype) this.phenotype;
    }
    public boolean isBrooding() {
        return brooding != 0;
    }

    @Override
    public AnimatorState<ChickenRig> animatorState() {
        return this.animatorState;
    }

    public void setAnimatorState(AnimatorState<ChickenRig> animatorState) {
        this.animatorState = animatorState;
    }
}
