package mokiyoki.enhancedanimals.advancement;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import mokiyoki.enhancedanimals.util.Reference;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class RecipeCraftedTrigger extends SimpleCriterionTrigger<RecipeCraftedTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation(Reference.MODID, "recipe_crafted");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext context) {
        ResourceLocation recipeId = json.has("recipe_id") ? new ResourceLocation(GsonHelper.getAsString(json, "recipe_id")) : null;
        return new TriggerInstance(player, recipeId, ItemPredicate.fromJsonArray(json.get("ingredients")));
    }

    public void trigger(ServerPlayer player, ResourceLocation recipeId, List<ItemStack> ingredients) {
        this.trigger(player, instance -> instance.matches(recipeId, ingredients));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final ResourceLocation recipeId;
        private final ItemPredicate[] ingredients;

        public TriggerInstance(EntityPredicate.Composite player, @Nullable ResourceLocation recipeId, ItemPredicate[] ingredients) {
            super(ID, player);
            this.recipeId = recipeId;
            this.ingredients = ingredients;
        }

        public boolean matches(ResourceLocation recipeId, List<ItemStack> usedIngredients) {
            if (this.recipeId != null && !this.recipeId.equals(recipeId)) {
                return false;
            }

            List<ItemStack> unmatched = new ArrayList<>(usedIngredients);
            for (ItemPredicate ingredient : this.ingredients) {
                if (!removeFirstMatch(unmatched, ingredient)) {
                    return false;
                }
            }
            return true;
        }

        private static boolean removeFirstMatch(List<ItemStack> stacks, ItemPredicate ingredient) {
            Iterator<ItemStack> iterator = stacks.iterator();
            while (iterator.hasNext()) {
                if (ingredient.matches(iterator.next())) {
                    iterator.remove();
                    return true;
                }
            }
            return false;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            if (this.recipeId != null) {
                json.addProperty("recipe_id", this.recipeId.toString());
            }
            if (this.ingredients.length > 0) {
                JsonArray array = new JsonArray();
                for (ItemPredicate ingredient : this.ingredients) {
                    array.add(ingredient.serializeToJson());
                }
                json.add("ingredients", array);
            }
            return json;
        }
    }
}
