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
        return List.of(type.getEnumConstants());
    }
}
