package mokiyoki.enhancedanimals.debug;

import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.init.ModEntities;
import mokiyoki.enhancedanimals.util.Genes;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.function.Consumer;

import static mokiyoki.enhancedanimals.debug.LineupVariant.set;

public final class SheepLineup extends AnimalLineup {
    private static final Consumer<Genes> BASE = set(2, 36, 37).andThen(set(1, 92, 93, 94, 95, 96, 97, 98, 99)).andThen(set(2, 42, 43));
    private static final Consumer<Genes> POLLED = set(1, 6, 7);
    private static final Consumer<Genes> HORNED = set(2, 6, 7);
    private static final Consumer<Genes> SEX_HORNED = set(3, 6, 7);

    private static final List<LineupVariant> VARIANTS = List.of(
            variant("standard", POLLED),
            variant("ram", SEX_HORNED).asMale(),
            variant("lamb", POLLED).asBaby(),
            variant("horned ewe", HORNED),
            variant("scurred", set(1, 6).andThen(set(2, 7))).asMale(),
            variant("poly horned ram", SEX_HORNED.andThen(set(1, 36, 37))).asMale(),
            variant("long tail", POLLED.andThen(set(2, 92, 93))),
            variant("fat tail", POLLED.andThen(set(2, 94, 95, 96, 97, 98, 99))),
            variant("woolly face", POLLED.andThen(set(1, 38, 39, 40, 41, 42, 43)))
    );

    @Override
    public String name() {
        return "sheep";
    }

    @Override
    public EntityType<? extends EnhancedAnimalAbstract> entityType() {
        return ModEntities.ENHANCED_SHEEP.get();
    }

    @Override
    public long adultAge() {
        return GeneticAnimalsConfig.COMMON.adultAgeSheep.get();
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
