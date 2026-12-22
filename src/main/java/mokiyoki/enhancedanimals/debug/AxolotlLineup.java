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

public final class AxolotlLineup extends AnimalLineup {
    private static final Consumer<Genes> BASE = set(1, 26, 27, 32, 33);

    private static final List<LineupVariant> VARIANTS = List.of(
            variant("standard", nothing()),
            variant("larva", nothing()).asBaby(),
            variant("long body", set(2, 32, 33)),
            variant("long tail", set(2, 26)),
            variant("extra long tail", set(2, 26, 27)),
            variant("long body, long tail", set(2, 32, 33, 26)),
            variant("long body, extra long tail", set(2, 32, 33, 26, 27))
    );

    @Override
    public String name() {
        return "axolotl";
    }

    @Override
    public EntityType<? extends EnhancedAnimalAbstract> entityType() {
        return ModEntities.ENHANCED_AXOLOTL.get();
    }

    @Override
    public long adultAge() {
        return GeneticAnimalsConfig.COMMON.adultAgeAxolotl.get();
    }

    @Override
    public List<LineupVariant> variants() {
        return VARIANTS;
    }

    @Override
    public double spacing() {
        return 1.0D;
    }

    private static LineupVariant variant(String name, Consumer<Genes> genes) {
        return LineupVariant.of(name, BASE.andThen(genes));
    }
}
