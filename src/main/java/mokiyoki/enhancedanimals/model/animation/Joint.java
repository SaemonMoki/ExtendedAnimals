package mokiyoki.enhancedanimals.model.animation;

import java.util.List;

public interface Joint {
    String name();

    int ordinal();

    boolean isVirtual();

    default String displayName() {
        return name().toLowerCase();
    }

    default Joint oppositeSide() {
        return OppositeSide.of(this);
    }

    static List<Joint> allOf(Class<? extends Joint> type) {
        Joint[] constants = type.getEnumConstants();
        if (constants == null) {
            throw new IllegalArgumentException(type.getSimpleName() + " must be an enum of joints");
        }
        return List.of(constants);
    }
}
