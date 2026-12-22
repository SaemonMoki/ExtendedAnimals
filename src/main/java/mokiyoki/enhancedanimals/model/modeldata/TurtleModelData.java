package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.turtle.TurtleRig;

public class TurtleModelData extends AnimalModelData {
    public boolean hasEggs;
    private AnimationInstance<TurtleRig> animationInstance;

    public TurtlePhenotype getPhenotype() {
        return (TurtlePhenotype) this.phenotype;
    }

    @Override
    public AnimationInstance<TurtleRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<TurtleRig> animationInstance) {
        this.animationInstance = animationInstance;
    }
}
