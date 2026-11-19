package mokiyoki.enhancedanimals.model.animation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class AnimatorRegistry {
    private static final Map<String, ReloadableAnimator<?>> ANIMATORS = new LinkedHashMap<>();

    private AnimatorRegistry() {
    }

    public static <R extends AnimalRig> ReloadableAnimator<R> register(String name, Supplier<Animator<R>> factory) {
        ReloadableAnimator<R> animator = new ReloadableAnimator<>(name, factory);
        ANIMATORS.put(name, animator);
        return animator;
    }

    public static Collection<ReloadableAnimator<?>> all() {
        return Collections.unmodifiableCollection(ANIMATORS.values());
    }

    public static ReloadableAnimator<?> get(String name) {
        return ANIMATORS.get(name);
    }

    public static void reloadAll() {
        for (ReloadableAnimator<?> animator : ANIMATORS.values()) {
            animator.reload();
        }
    }
}
