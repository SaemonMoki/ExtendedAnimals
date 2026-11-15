package mokiyoki.enhancedanimals.debug;

import mokiyoki.enhancedanimals.config.GeneticAnimalsConfig;
import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import mokiyoki.enhancedanimals.init.ModEntities;
import mokiyoki.enhancedanimals.util.Genes;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.function.Consumer;

import static mokiyoki.enhancedanimals.debug.LineupVariant.set;

public final class CowLineup extends AnimalLineup {
    private static final Consumer<Genes> NOT_DWARF = set(2, 26, 27);
    private static final Consumer<Genes> HORNED = set(2, 12, 13);
    private static final Consumer<Genes> POLLED = set(1, 12, 13).andThen(set(2, 76, 77, 78, 79));

    private static final List<LineupVariant> VARIANTS = List.of(
            variant("standard", HORNED),
            variant("bull", HORNED).asMale(),
            variant("calf", HORNED).asBaby(),
            variant("dwarf", HORNED.andThen(set(1, 26))),
            variant("dwarf bull", HORNED.andThen(set(1, 26))).asMale(),
            variant("polled", POLLED),
            variant("long horns", HORNED.andThen(set(1, 80, 81, 82, 83, 88, 89, 90, 91))),
            variant("wide body", HORNED.andThen(set(3, 54, 55))),
            variant("narrow body", HORNED.andThen(set(1, 54, 55))),
            variant("humped", HORNED.andThen(set(6, 38, 39))),
            variant("floppy ears", HORNED.andThen(set(5, 42, 43)).andThen(set(2, 44, 45)).andThen(set(4, 46, 47))),
            variant("small ears", HORNED.andThen(set(1, 42, 43)).andThen(set(2, 46, 47))),
            variant("hairy", HORNED.andThen(set(2, 48, 49, 50, 51, 52, 53)))
    );

    @Override
    public String name() {
        return "cow";
    }

    @Override
    public EntityType<? extends EnhancedAnimalAbstract> entityType() {
        return ModEntities.ENHANCED_COW.get();
    }

    @Override
    public long adultAge() {
        return GeneticAnimalsConfig.COMMON.adultAgeCow.get();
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
        return LineupVariant.of(name, NOT_DWARF.andThen(genes));
    }
}
