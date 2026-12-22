package mokiyoki.enhancedanimals.debug;

import mokiyoki.enhancedanimals.entity.EnhancedAnimalAbstract;
import net.minecraft.world.entity.EntityType;

import java.util.List;

public abstract class AnimalLineup {
    public static final List<AnimalLineup> ALL = List.of(new ChickenLineup(), new CowLineup(), new PigLineup(), new SheepLineup(), new LlamaLineup(), new TurtleLineup(), new AxolotlLineup(), new RabbitLineup());

    public abstract String name();

    public abstract EntityType<? extends EnhancedAnimalAbstract> entityType();

    public abstract long adultAge();

    public abstract List<LineupVariant> variants();

    public double spacing() {
        return 1.5D;
    }

    public static List<String> names() {
        return ALL.stream().map(AnimalLineup::name).toList();
    }
}
