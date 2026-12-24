package mokiyoki.enhancedanimals.advancement;

import com.google.gson.JsonObject;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

public class EquippedAnimalTrigger extends SimpleCriterionTrigger<EquippedAnimalTrigger.TriggerInstance> {
    private final ResourceLocation id;

    public EquippedAnimalTrigger(String name) {
        this.id = new ResourceLocation(Reference.MODID, name);
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext context) {
        ItemPredicate item = ItemPredicate.fromJson(json.get("item"));
        EntityPredicate.Composite entity = EntityPredicate.Composite.fromJson(json, "entity", context);
        return new TriggerInstance(this.id, player, item, entity);
    }

    public void trigger(ServerPlayer player, EnhancedAnimalAbstract animal, ItemStack equipment) {
        LootContext animalContext = EntityPredicate.createContext(player, animal);
        this.trigger(player, instance -> instance.matches(equipment, animalContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;
        private final EntityPredicate.Composite entity;

        public TriggerInstance(ResourceLocation id, EntityPredicate.Composite player, ItemPredicate item, EntityPredicate.Composite entity) {
            super(id, player);
            this.item = item;
            this.entity = entity;
        }

        public boolean matches(ItemStack equipment, LootContext animalContext) {
            return this.item.matches(equipment) && this.entity.matches(animalContext);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.add("item", this.item.serializeToJson());
            json.add("entity", this.entity.toJson(context));
            return json;
        }
    }
}
