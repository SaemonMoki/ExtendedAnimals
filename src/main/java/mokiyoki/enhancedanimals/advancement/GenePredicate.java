package mokiyoki.enhancedanimals.advancement;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.util.GsonHelper;

import java.util.ArrayList;
import java.util.List;

public record GenePredicate(int gene, List<MinMaxBounds.Ints> alleles) {

    public boolean matches(int[] genes) {
        if (this.gene + 1 >= genes.length) {
            return false;
        }

        int first = genes[this.gene];
        int second = genes[this.gene + 1];
        MinMaxBounds.Ints wanted = this.alleles.get(0);
        if (this.alleles.size() == 1) {
            return wanted.matches(first) || wanted.matches(second);
        }

        MinMaxBounds.Ints otherWanted = this.alleles.get(1);
        return (wanted.matches(first) && otherWanted.matches(second)) || (wanted.matches(second) && otherWanted.matches(first));
    }

    public int count(int[] genes, boolean hasTwoAlleles) {
        if (!this.matches(genes)) {
            return 0;
        }
        if (this.alleles.size() == 2 || !hasTwoAlleles) {
            return 1;
        }

        MinMaxBounds.Ints wanted = this.alleles.get(0);
        return wanted.matches(genes[this.gene]) && wanted.matches(genes[this.gene + 1]) ? 2 : 1;
    }

    public static List<GenePredicate> listFromJson(JsonObject json, String key) {
        List<GenePredicate> predicates = new ArrayList<>();
        if (json.has(key)) {
            for (JsonElement element : GsonHelper.getAsJsonArray(json, key)) {
                predicates.add(fromJson(GsonHelper.convertToJsonObject(element, key)));
            }
        }
        return predicates;
    }

    public static JsonArray listToJson(List<GenePredicate> predicates) {
        JsonArray array = new JsonArray();
        predicates.forEach(predicate -> array.add(predicate.toJson()));
        return array;
    }

    private static GenePredicate fromJson(JsonObject json) {
        int gene = GsonHelper.getAsInt(json, "gene");
        if (gene < 0 || gene % 2 != 0) {
            throw new JsonSyntaxException("Gene " + gene + " must be the even index that starts an allele pair");
        }

        List<MinMaxBounds.Ints> alleles = new ArrayList<>();
        for (JsonElement allele : GsonHelper.getAsJsonArray(json, "alleles")) {
            alleles.add(MinMaxBounds.Ints.fromJson(allele));
        }
        if (alleles.isEmpty() || alleles.size() > 2) {
            throw new JsonSyntaxException("Gene " + gene + " must list one or two alleles, found " + alleles.size());
        }
        return new GenePredicate(gene, alleles);
    }

    private JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("gene", this.gene);
        JsonArray array = new JsonArray();
        this.alleles.forEach(allele -> array.add(allele.serializeToJson()));
        json.add("alleles", array);
        return json;
    }
}
