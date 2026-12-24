package mokiyoki.enhancedanimals.advancement;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import mokiyoki.enhancedanimals.advancement.GeneticsCondition.Target;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.init.ModLootNumberProviders;
import mokiyoki.enhancedanimals.util.Genes;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

import java.util.List;
import java.util.Set;

public record GeneCountProvider(Target target, List<GenePredicate> autosomal, List<GenePredicate> sexlinked) implements NumberProvider {

    @Override
    public LootNumberProviderType getType() {
        return ModLootNumberProviders.GENE_COUNT.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public float getFloat(LootContext context) {
        EnhancedAnimalAbstract animal = this.target.findAnimal(context);
        if (animal == null) {
            return 0.0F;
        }

        Genes genes = animal.getGenes();
        boolean hasTwoSexlinkedAlleles = GeneticsCondition.hasTwoSexlinkedAlleles(animal);
        return count(this.autosomal, genes.getAutosomalGenes(), true)
                + count(this.sexlinked, genes.getSexlinkedGenes(hasTwoSexlinkedAlleles), hasTwoSexlinkedAlleles);
    }

    private static int count(List<GenePredicate> predicates, int[] genes, boolean hasTwoAlleles) {
        return predicates.stream().mapToInt(predicate -> predicate.count(genes, hasTwoAlleles)).sum();
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<GeneCountProvider> {
        @Override
        public void serialize(JsonObject json, GeneCountProvider provider, JsonSerializationContext context) {
            json.addProperty("target", provider.target.serializedName());
            json.add("autosomal", GenePredicate.listToJson(provider.autosomal));
            json.add("sexlinked", GenePredicate.listToJson(provider.sexlinked));
        }

        @Override
        public GeneCountProvider deserialize(JsonObject json, JsonDeserializationContext context) {
            Target target = Target.byName(GsonHelper.getAsString(json, "target", Target.THIS.serializedName()));
            return new GeneCountProvider(target, GenePredicate.listFromJson(json, "autosomal"), GenePredicate.listFromJson(json, "sexlinked"));
        }
    }
}
