package mokiyoki.enhancedanimals.model.animation;

public interface Measure {
    String name();

    default String displayName() {
        return name().toLowerCase();
    }
}
