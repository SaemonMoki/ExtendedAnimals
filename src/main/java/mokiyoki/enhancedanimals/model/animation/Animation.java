package mokiyoki.enhancedanimals.model.animation;

@FunctionalInterface
public interface Animation<R extends Rig> {
    void animate(R rig, AnimationFrame frame, Playback play, Pose pose);
}
