package mokiyoki.enhancedanimals.init;

import mokiyoki.enhancedanimals.advancement.RecipeCraftedTrigger;
import net.minecraft.advancements.CriteriaTriggers;

public class ModCriteriaTriggers {

    public static final RecipeCraftedTrigger RECIPE_CRAFTED = new RecipeCraftedTrigger();

    public static void register() {
        CriteriaTriggers.register(RECIPE_CRAFTED);
    }
}
