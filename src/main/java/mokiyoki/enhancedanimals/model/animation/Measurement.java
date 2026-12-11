package mokiyoki.enhancedanimals.model.animation;

public interface Measurement {
    String name();

    default String displayName() {
        return name().toLowerCase();
    }
}
