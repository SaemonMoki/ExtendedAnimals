package mokiyoki.enhancedanimals.debug;

import java.util.List;

import static mokiyoki.enhancedanimals.debug.LineupVariant.nothing;
import static mokiyoki.enhancedanimals.debug.LineupVariant.range;
import static mokiyoki.enhancedanimals.debug.LineupVariant.set;

public final class ChickenLineup {
    public static final List<LineupVariant> VARIANTS = List.of(
            LineupVariant.of("standard", nothing()),
            LineupVariant.of("rooster", nothing()).asMale(),
            LineupVariant.of("chick", nothing()).asBaby(),
            LineupVariant.of("long legs", set(2, 168, 169)),
            LineupVariant.of("creeper", set(2, 70, 71)),
            LineupVariant.of("creeper long", set(2, 70, 71).andThen(set(2, 168, 169))),
            LineupVariant.of("upright", range(2, 186, 196).andThen(range(2, 248, 258))),
            LineupVariant.of("level", range(1, 186, 196).andThen(range(1, 248, 258))),
            LineupVariant.of("big body", set(2, 146, 147).andThen(set(1, 148, 149))),
            LineupVariant.of("bantam body", set(2, 148, 149).andThen(set(1, 146, 147))),
            LineupVariant.of("crested", set(1, 54, 55)),
            LineupVariant.of("naked neck", set(1, 52, 53)),
            LineupVariant.of("rumpless", set(2, 72, 73)),
            LineupVariant.of("scaleless", set(2, 108, 109))
    );

    private ChickenLineup() {
    }
}
