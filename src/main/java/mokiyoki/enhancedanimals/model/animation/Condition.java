package mokiyoki.enhancedanimals.model.animation;

@FunctionalInterface
public interface Condition<R extends AnimalRig> {
    boolean test(R body, AnimalStatus status);

    default Condition<R> and(Condition<R> other) {
        return (body, status) -> this.test(body, status) && other.test(body, status);
    }

    default Condition<R> negate() {
        return (body, status) -> !this.test(body, status);
    }

    static <R extends AnimalRig> Condition<R> always() {
        return (body, status) -> true;
    }

    static <R extends AnimalRig> Condition<R> inState(Enum<?>... states) {
        return (body, status) -> status.isIn(states);
    }
}
