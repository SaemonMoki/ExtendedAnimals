package mokiyoki.enhancedanimals.debug;

import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.init.ModEntities;
import mokiyoki.enhancedanimals.util.Genes;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.function.Consumer;

import static mokiyoki.enhancedanimals.debug.LineupVariant.nothing;

public final class TurtleLineup extends AnimalLineup {
    private static final Consumer<Genes> BASE = nothing();

    private static final List<LineupVariant> VARIANTS = List.of(
            variant("standard", nothing()),
            variant("male", nothing()).asMale(),
            variant("hatchling", nothing()).asBaby()
    );

    @Override
    public String name() {
        return "turtle";
    }

    @Override
    public EntityType<? extends EnhancedAnimalAbstract> entityType() {
        return ModEntities.ENHANCED_TURTLE.get();
    }

    @Override
    public long adultAge() {
        return GeneticAnimalsConfig.COMMON.adultAgeTurtle.get();
    }

    @Override
    public List<LineupVariant> variants() {
        return VARIANTS;
    }

    @Override
    public double spacing() {
        return 2.0D;
    }

    private static LineupVariant variant(String name, Consumer<Genes> genes) {
        return LineupVariant.of(name, BASE.andThen(genes));
    }
}
