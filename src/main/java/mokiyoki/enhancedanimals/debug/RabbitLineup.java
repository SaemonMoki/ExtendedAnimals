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

public final class RabbitLineup extends AnimalLineup {
    private static final Consumer<Genes> BASE = set(1, 24, 25, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43);

    private static final List<LineupVariant> VARIANTS = List.of(
            variant("standard", nothing()),
            variant("buck", nothing()).asMale(),
            variant("kit", nothing()).asBaby(),
            variant("dwarf", set(2, 34, 35)),
            variant("full lop", set(3, 36, 37).andThen(set(2, 38, 39))),
            variant("half lop", set(3, 36, 37, 40, 41)),
            variant("lion head", set(2, 24, 25)),
            variant("dwarf lop", set(2, 34, 35, 38, 39).andThen(set(3, 36, 37)))
    );

    @Override
    public String name() {
        return "rabbit";
    }

    @Override
    public EntityType<? extends EnhancedAnimalAbstract> entityType() {
        return ModEntities.ENHANCED_RABBIT.get();
    }

    @Override
    public long adultAge() {
        return GeneticAnimalsConfig.COMMON.adultAgeRabbit.get();
    }

    @Override
    public List<LineupVariant> variants() {
        return VARIANTS;
    }

    @Override
    public double spacing() {
        return 1.25D;
    }

    private static LineupVariant variant(String name, Consumer<Genes> genes) {
        return LineupVariant.of(name, BASE.andThen(genes));
    }
}
