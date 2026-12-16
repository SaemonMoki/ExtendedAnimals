package mokiyoki.enhancedanimals.debug;

import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.init.ModEntities;
import net.minecraft.world.entity.EntityType;

import java.util.List;

import static mokiyoki.enhancedanimals.debug.LineupVariant.nothing;
import static mokiyoki.enhancedanimals.debug.LineupVariant.range;
import static mokiyoki.enhancedanimals.debug.LineupVariant.set;

public final class PigLineup extends AnimalLineup {
    private static final List<LineupVariant> VARIANTS = List.of(
            LineupVariant.of("standard", nothing()),
            LineupVariant.of("boar", nothing()).asMale(),
            LineupVariant.of("piglet", nothing()).asBaby(),
            LineupVariant.of("long body", range(9, 182, 190)),
            LineupVariant.of("short body", range(2, 182, 190)),
            LineupVariant.of("long snout", set(1, 18, 19, 42, 43, 44, 45, 46, 47, 66, 67)),
            LineupVariant.of("short snout", set(5, 18, 19, 66, 67).andThen(set(4, 42, 43)).andThen(set(3, 44, 45)).andThen(set(2, 46, 47))),
            LineupVariant.of("floppy ears", set(2, 68, 69, 70, 71, 74, 75)),
            LineupVariant.of("erect ears", range(1, 68, 120)),
            LineupVariant.of("fat", range(10, 174, 182)),
            LineupVariant.of("muscled", range(10, 166, 172).andThen(set(2, 172, 173))),
            LineupVariant.of("curly tail", range(1, 20, 32)),
            LineupVariant.of("straight tail", set(1, 20, 22, 24, 26, 28, 30).andThen(set(2, 21, 23, 25, 27, 29, 31))),
            LineupVariant.of("waddles", set(1, 32, 33))
    );

    @Override
    public String name() {
        return "pig";
    }

    @Override
    public EntityType<? extends EnhancedAnimalAbstract> entityType() {
        return ModEntities.ENHANCED_PIG.get();
    }

    @Override
    public long adultAge() {
        return GeneticAnimalsConfig.COMMON.adultAgePig.get();
    }

    @Override
    public List<LineupVariant> variants() {
        return VARIANTS;
    }

    @Override
    public double spacing() {
        return 2.0D;
    }
}
