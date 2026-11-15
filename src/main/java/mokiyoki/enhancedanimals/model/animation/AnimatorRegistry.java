package mokiyoki.enhancedanimals.model.animation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class AnimatorRegistry {
    private static final Map<String, Handle<?>> HANDLES = new LinkedHashMap<>();

    private AnimatorRegistry() {
    }

    public static <R extends Rig> Handle<R> register(String name, Supplier<Animator<R>> factory) {
        Handle<R> handle = new Handle<>(name, factory);
        HANDLES.put(name, handle);
        return handle;
    }

    public static Collection<Handle<?>> all() {
        return Collections.unmodifiableCollection(HANDLES.values());
    }

    public static Handle<?> get(String name) {
        return HANDLES.get(name);
    }

    public static void reloadAll() {
        for (Handle<?> handle : HANDLES.values()) {
            handle.reload();
        }
    }

    public static final class Handle<R extends Rig> {
        private final String name;
        private final Supplier<Animator<R>> factory;
        private Animator<R> current;

        private Handle(String name, Supplier<Animator<R>> factory) {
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
}
