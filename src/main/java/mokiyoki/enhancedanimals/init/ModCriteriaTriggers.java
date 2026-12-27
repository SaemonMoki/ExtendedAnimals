package mokiyoki.enhancedanimals.init;

import mokiyoki.enhancedanimals.advancement.AnimalBornTrigger;
import mokiyoki.enhancedanimals.advancement.EquippedAnimalTrigger;
import mokiyoki.enhancedanimals.advancement.RecipeCraftedTrigger;
import net.minecraft.advancements.CriteriaTriggers;

public class ModCriteriaTriggers {

    public static final RecipeCraftedTrigger RECIPE_CRAFTED = new RecipeCraftedTrigger();
    public static final EquippedAnimalTrigger EQUIPPED_ANIMAL = new EquippedAnimalTrigger("equipped_animal");
    public static final EquippedAnimalTrigger UNEQUIPPED_ANIMAL = new EquippedAnimalTrigger("unequipped_animal");
    public static final AnimalBornTrigger ANIMAL_BORN = new AnimalBornTrigger();

    public static void register() {
        CriteriaTriggers.register(RECIPE_CRAFTED);
        CriteriaTriggers.register(EQUIPPED_ANIMAL);
        CriteriaTriggers.register(UNEQUIPPED_ANIMAL);
        CriteriaTriggers.register(ANIMAL_BORN);
    }
}
