package mokiyoki.enhancedanimals.debug;

import mokiyoki.enhancedanimals.util.Genes;

import java.util.function.Consumer;

public record LineupVariant(String name, boolean isFemale, boolean isBaby, Consumer<Genes> genes) {

    public static LineupVariant of(String name, Consumer<Genes> genes) {
        return new LineupVariant(name, true, false, genes);
    }

    public LineupVariant asMale() {
        return new LineupVariant(this.name, false, this.isBaby, this.genes);
    }

    public LineupVariant asBaby() {
        return new LineupVariant(this.name, this.isFemale, true, this.genes);
    }

    public static Consumer<Genes> set(int value, int... genes) {
        return g -> {
            for (int gene : genes) {
                if (gene < g.getNumberOfAutosomalGenes()) {
                    g.setAutosomalGene(gene, value);
                }
            }
        };
    }

    public static Consumer<Genes> range(int value, int fromInclusive, int toExclusive) {
        return g -> {
            for (int gene = fromInclusive; gene < toExclusive && gene < g.getNumberOfAutosomalGenes(); gene++) {
                g.setAutosomalGene(gene, value);
            }
        };
    }

    public static Consumer<Genes> nothing() {
        return g -> {
        };
    }
}
