package mokiyoki.enhancedanimals.model.animation;

import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class StateMachine<R extends AnimalRig> {
    private final Enum<?> initial;
    private final List<Transition<R>> transitions;

    private StateMachine(Enum<?> initial, List<Transition<R>> transitions) {
        this.initial = initial;
        this.transitions = transitions;
    }

    public static <R extends AnimalRig, S extends Enum<S>> Builder<R, S> startIn(S initial) {
        return new Builder<>(initial);
    }

    public Enum<?> initial() {
        return this.initial;
    }

    public List<Enum<?>> states() {
        return List.of(this.initial.getDeclaringClass().getEnumConstants());
    }

    Runtime newRuntime(Random random) {
        return new Runtime(random);
    }

    record Transition<R extends AnimalRig>(Set<? extends Enum<?>> from, Enum<?> to, Condition<R> condition, float minDelay, float maxDelay) {
        boolean appliesFrom(Enum<?> state) {
            return this.from == null ? state != this.to : this.from.contains(state);
        }
    }

    final class Runtime {
        private final Random random;
        private final float[] heldFor;
        private final float[] requiredHold;
        private Enum<?> current = StateMachine.this.initial;
        private float secondsInState;

        private Runtime(Random random) {
            this.random = random;
            this.heldFor = new float[StateMachine.this.transitions.size()];
            this.requiredHold = new float[StateMachine.this.transitions.size()];
            for (int i = 0; i < this.requiredHold.length; i++) {
                this.requiredHold[i] = -1.0F;
            }
        }

        Enum<?> current() {
            return this.current;
        }

        float secondsInState() {
            return this.secondsInState;
        }

        void force(Enum<?> state) {
            if (state != this.current) {
                enter(state);
            }
        }

        void update(R body, AnimalStatus status, float deltaSeconds) {
            this.secondsInState += deltaSeconds;
            List<Transition<R>> all = StateMachine.this.transitions;
            for (int i = 0; i < all.size(); i++) {
                Transition<R> transition = all.get(i);
                if (!transition.appliesFrom(this.current) || !transition.condition().test(body, status)) {
                    this.heldFor[i] = 0.0F;
                    this.requiredHold[i] = -1.0F;
                    continue;
                }
                if (this.requiredHold[i] < 0.0F) {
                    this.requiredHold[i] = Mth.randomBetween(this.random, transition.minDelay(), transition.maxDelay());
                }
                this.heldFor[i] += deltaSeconds;
                if (this.heldFor[i] >= this.requiredHold[i]) {
                    enter(transition.to());
                    return;
                }
            }
        }

        private void enter(Enum<?> state) {
            this.current = state;
            this.secondsInState = 0.0F;
            for (int i = 0; i < this.heldFor.length; i++) {
                this.heldFor[i] = 0.0F;
                this.requiredHold[i] = -1.0F;
            }
        }
    }

    public static final class Builder<R extends AnimalRig, S extends Enum<S>> {
        private final S initial;
        private final List<Transition<R>> transitions = new ArrayList<>();
        private Set<S> pendingFrom;
        private boolean pendingFromAny;
        private S pendingTo;
        private Condition<R> pendingCondition;
        private float pendingMinDelay;
        private float pendingMaxDelay;

        private Builder(S initial) {
            this.initial = initial;
        }

        @SafeVarargs
        public final Builder<R, S> from(S first, S... others) {
            commit();
            this.pendingFrom = EnumSet.of(first, others);
            this.pendingFromAny = false;
            return this;
        }

        public Builder<R, S> fromAny() {
            commit();
            this.pendingFrom = null;
            this.pendingFromAny = true;
            return this;
        }

        public Builder<R, S> to(S state) {
            this.pendingTo = state;
            return this;
        }

        public Builder<R, S> when(Condition<R> condition) {
            this.pendingCondition = condition;
            return this;
        }

        public Builder<R, S> after(float seconds) {
            return after(seconds, seconds);
        }

        public Builder<R, S> after(float minSeconds, float maxSeconds) {
            this.pendingMinDelay = minSeconds;
            this.pendingMaxDelay = maxSeconds;
            return this;
        }

        public StateMachine<R> build() {
            commit();
            return new StateMachine<>(this.initial, Collections.unmodifiableList(new ArrayList<>(this.transitions)));
        }

        private void commit() {
            if (this.pendingTo != null) {
                if (this.pendingCondition == null) {
                    throw new IllegalStateException("Transition to " + this.pendingTo + " needs a when(...) condition");
                }
                this.transitions.add(new Transition<>(this.pendingFromAny ? null : this.pendingFrom, this.pendingTo, this.pendingCondition, this.pendingMinDelay, this.pendingMaxDelay));
            }
            this.pendingFrom = null;
            this.pendingFromAny = false;
            this.pendingTo = null;
            this.pendingCondition = null;
            this.pendingMinDelay = 0.0F;
            this.pendingMaxDelay = 0.0F;
        }
    }
}
