package mokiyoki.enhancedanimals.model.modeldata;

import mokiyoki.enhancedanimals.model.animation.AnimationInstance;
import mokiyoki.enhancedanimals.model.animation.llama.LlamaRig;

 public class LlamaModelData extends AnimalModelData {
    public int coatlength;
    private AnimationInstance<LlamaRig> animationInstance;

    public LlamaPhenotype getPhenotype() {
        return (LlamaPhenotype) this.phenotype;
    }

    @Override
    public AnimationInstance<LlamaRig> animationInstance() {
        return this.animationInstance;
    }

    public void setAnimationInstance(AnimationInstance<LlamaRig> animationInstance) {
        this.animationInstance = animationInstance;
    }
}
