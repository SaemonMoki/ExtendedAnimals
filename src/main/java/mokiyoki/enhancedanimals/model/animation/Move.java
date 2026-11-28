package mokiyoki.enhancedanimals.model.animation;

public interface Move<R extends AnimalRig> {
    void animate(R body, AnimalStatus status, PlayProgress play, Pose pose);
}
