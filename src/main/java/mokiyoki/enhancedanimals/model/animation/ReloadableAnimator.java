package mokiyoki.enhancedanimals.model.animation;

import java.util.function.Supplier;

public final class ReloadableAnimator<R extends AnimalRig> {
    private final String name;
    private final Supplier<Animator<R>> factory;
    private Animator<R> current;

    ReloadableAnimator(String name, Supplier<Animator<R>> factory) {
        this.name = name;
        this.factory = factory;
    }

    public String name() {
        return this.name;
    }

    public Animator<R> get() {
        if (this.current == null) {
            this.current = this.factory.get();
        }
        return this.current;
    }

    public void reload() {
        this.current = this.factory.get();
    }
}
