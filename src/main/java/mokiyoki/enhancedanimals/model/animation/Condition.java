package mokiyoki.enhancedanimals.model.animation;

@FunctionalInterface
public interface Condition<R extends Rig> {
    boolean test(R rig, AnimationFrame frame);

    default Condition<R> and(Condition<R> other) {
        return (rig, frame) -> this.test(rig, frame) && other.test(rig, frame);
    }

    default Condition<R> negate() {
        return (rig, frame) -> !this.test(rig, frame);
    }

    static <R extends Rig> Condition<R> always() {
        return (rig, frame) -> true;
    }

    static <R extends Rig> Condition<R> inState(Enum<?>... states) {
        return (rig, frame) -> frame.isIn(states);
    }
}
