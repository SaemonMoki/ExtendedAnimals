package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.rabbit.RabbitRig;

public class RabbitModelData extends AnimalModelData {
    public float noseTwitch;
    public int coatLength;
    private AnimationInstance<RabbitRig> animationInstance;

    public RabbitPhenotype getPhenotype() {
        return (RabbitPhenotype) this.phenotype;
    }

    @Override
    public AnimationInstance<RabbitRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<RabbitRig> animationInstance) {
        this.animationInstance = animationInstance;
    }
}
