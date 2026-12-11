package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenRig;

public class ChickenModelData extends AnimalModelData {
    public boolean isFemale = true;
    public float extraGrowth = 0.0F;
    public int brooding = 0;
    private AnimationInstance<ChickenRig> animationInstance;

    public ChickenPhenotype getPhenotype() {
        return (ChickenPhenotype) this.phenotype;
    }
    public boolean isBrooding() {
        return brooding != 0;
    }

    @Override
    public AnimationInstance<ChickenRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<ChickenRig> animationInstance) {
        this.animationInstance = animationInstance;
    }
}
