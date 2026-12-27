package mokiyoki.enhancedanimals.advancement;

import com.google.gson.JsonObject;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.util.Parentage;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootContext;

import javax.annotation.Nullable;

public class AnimalBornTrigger extends SimpleCriterionTrigger<AnimalBornTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation(Reference.MODID, "animal_born");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext context) {
        EntityPredicate.Composite child = EntityPredicate.Composite.fromJson(json, "child", context);
        EntityPredicate.Composite mother = EntityPredicate.Composite.fromJson(json, "mother", context);
        EntityPredicate.Composite father = EntityPredicate.Composite.fromJson(json, "father", context);
        return new TriggerInstance(player, child, mother, father);
    }

    public void triggerHatched(EnhancedAnimalAbstract child, @Nullable Parentage parentage) {
        if (parentage != null) {
            this.trigger(child, parentage.createMother(child), parentage);
        }
    }

    public void triggerBorn(EnhancedAnimalAbstract child, EnhancedAnimalAbstract mother, @Nullable Parentage parentage) {
        if (parentage != null) {
            this.trigger(child, mother, parentage);
        }
    }

    private void trigger(EnhancedAnimalAbstract child, @Nullable EnhancedAnimalAbstract mother, Parentage parentage) {
        if (!(child.level instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer breeder = level.getServer().getPlayerList().getPlayer(parentage.breeder());
        EnhancedAnimalAbstract father = parentage.createFather(child);
        if (breeder == null || mother == null || father == null) {
            return;
        }

        LootContext childContext = EntityPredicate.createContext(breeder, child);
        LootContext motherContext = EntityPredicate.createContext(breeder, mother);
        LootContext fatherContext = EntityPredicate.createContext(breeder, father);
        this.trigger(breeder, instance -> instance.matches(childContext, motherContext, fatherContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite child;
        private final EntityPredicate.Composite mother;
        private final EntityPredicate.Composite father;

        public TriggerInstance(EntityPredicate.Composite player, EntityPredicate.Composite child, EntityPredicate.Composite mother, EntityPredicate.Composite father) {
            super(ID, player);
            this.child = child;
            this.mother = mother;
            this.father = father;
        }

        public boolean matches(LootContext childContext, LootContext motherContext, LootContext fatherContext) {
            return this.child.matches(childContext) && this.mother.matches(motherContext) && this.father.matches(fatherContext);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.add("child", this.child.toJson(context));
            json.add("mother", this.mother.toJson(context));
            json.add("father", this.father.toJson(context));
            return json;
        }
    }
}
