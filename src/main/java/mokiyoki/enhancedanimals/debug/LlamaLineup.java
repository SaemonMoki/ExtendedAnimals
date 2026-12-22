package mokiyoki.enhancedanimals.debug;

import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.init.ModEntities;
import mokiyoki.enhancedanimals.util.Genes;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.function.Consumer;

import static mokiyoki.enhancedanimals.debug.LineupVariant.nothing;
import static mokiyoki.enhancedanimals.debug.LineupVariant.set;

public final class LlamaLineup extends AnimalLineup {
    private static final Consumer<Genes> BASE = set(1, 18, 19, 22, 23, 30, 31, 32, 33).andThen(set(2, 28, 29));

    private static final List<LineupVariant> VARIANTS = List.of(
            variant("standard", nothing()),
            variant("male", nothing()).asMale(),
            variant("cria", nothing()).asBaby(),
            variant("banana ears", set(2, 18, 19)),
            variant("long coat", set(3, 22, 23).andThen(set(1, 24, 25)).andThen(set(2, 26, 27))),
            variant("high nose", set(1, 28, 29).andThen(set(2, 30, 31)).andThen(set(3, 32, 33))),
            variant("low nose", set(5, 32, 33))
    );

    @Override
    public String name() {
        return "llama";
    }

    @Override
    public EntityType<? extends EnhancedAnimalAbstract> entityType() {
        return ModEntities.ENHANCED_LLAMA.get();
    }

    @Override
    public long adultAge() {
        return GeneticAnimalsConfig.COMMON.adultAgeLlama.get();
    }

    @Override
    public List<LineupVariant> variants() {
        return VARIANTS;
    }

    @Override
    public double spacing() {
        return 2.5D;
    }

    private static LineupVariant variant(String name, Consumer<Genes> genes) {
        return LineupVariant.of(name, BASE.andThen(genes));
    }
}
