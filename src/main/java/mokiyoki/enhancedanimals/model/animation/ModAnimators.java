package mokiyoki.enhancedanimals.model.animation;

import mokiyoki.enhancedanimals.model.animation.axolotl.AxolotlAnimations;
import mokiyoki.enhancedanimals.model.animation.axolotl.AxolotlRig;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenAnimations;
import mokiyoki.enhancedanimals.model.animation.chicken.ChickenRig;
import mokiyoki.enhancedanimals.model.animation.cow.CowAnimations;
import mokiyoki.enhancedanimals.model.animation.cow.CowRig;
import mokiyoki.enhancedanimals.model.animation.llama.LlamaAnimations;
import mokiyoki.enhancedanimals.model.animation.llama.LlamaRig;
import mokiyoki.enhancedanimals.model.animation.pig.PigAnimations;
import mokiyoki.enhancedanimals.model.animation.pig.PigRig;
import mokiyoki.enhancedanimals.model.animation.rabbit.RabbitAnimations;
import mokiyoki.enhancedanimals.model.animation.rabbit.RabbitRig;
import mokiyoki.enhancedanimals.model.animation.sheep.SheepAnimations;
import mokiyoki.enhancedanimals.model.animation.sheep.SheepRig;
import mokiyoki.enhancedanimals.model.animation.turtle.TurtleAnimations;
import mokiyoki.enhancedanimals.model.animation.turtle.TurtleRig;

public class ModAnimators {
    public static final ReloadableAnimator<ChickenRig> CHICKEN = AnimatorRegistry.register("chicken", ChickenAnimations::build);
    public static final ReloadableAnimator<CowRig> COW = AnimatorRegistry.register("cow", CowAnimations::build);
    public static final ReloadableAnimator<PigRig> PIG = AnimatorRegistry.register("pig", PigAnimations::build);
    public static final ReloadableAnimator<SheepRig> SHEEP = AnimatorRegistry.register("sheep", SheepAnimations::build);
    public static final ReloadableAnimator<LlamaRig> LLAMA = AnimatorRegistry.register("llama", LlamaAnimations::build);
    public static final ReloadableAnimator<TurtleRig> TURTLE = AnimatorRegistry.register("turtle", TurtleAnimations::build);
    public static final ReloadableAnimator<AxolotlRig> AXOLOTL = AnimatorRegistry.register("axolotl", AxolotlAnimations::build);
    public static final ReloadableAnimator<RabbitRig> RABBIT = AnimatorRegistry.register("rabbit", RabbitAnimations::build);

    public static void init() {
    }
}
