package mokiyoki.enhancedanimals.model.animation.debug;

import java.util.List;

public final class AnimationDebug {
    public static final float FAKE_WALK_SWING_AMOUNT = 0.6F;
    public static final float FAKE_RUN_SWING_AMOUNT = 0.8F;

    private static boolean showSkeleton;
    private static boolean showLabels;
    private static boolean showPanel;
    private static boolean paused;
    private static float speed = 1.0F;
    private static String forcedRule;
    private static String forcedState;

    private AnimationDebug() {
    }

    public static float timeScale() {
        return paused ? 0.0F : speed;
    }

    public static boolean isForced(String ruleName) {
        return forcedRule != null && forcedRule.equals(ruleName);
    }

    public static float fakeSwingAmount() {
        if (namesRunning(forcedRule) || namesRunning(forcedState)) {
            return FAKE_RUN_SWING_AMOUNT;
        }
        if (forcedRule != null && forcedRule.toLowerCase().contains("walk")) {
            return FAKE_WALK_SWING_AMOUNT;
        }
        return 0.0F;
    }

    private static boolean namesRunning(String name) {
        if (name == null) {
            return false;
        }
        String lower = name.toLowerCase();
        return lower.contains("gallop") || lower.contains("run");
    }

    public static Enum<?> forcedState(List<Enum<?>> states) {
        if (forcedState == null) {
            return null;
        }
        for (Enum<?> state : states) {
            if (state.name().equalsIgnoreCase(forcedState)) {
                return state;
            }
        }
        return null;
    }

    public static boolean showSkeleton() { return showSkeleton; }
    public static boolean showLabels() { return showLabels; }
    public static boolean showPanel() { return showPanel; }
    public static boolean isPaused() { return paused; }
    public static float speed() { return speed; }
    public static String forcedRule() { return forcedRule; }
    public static String forcedStateName() { return forcedState; }

    public static boolean isRecordingSkeletons() {
        return showSkeleton || showLabels;
    }

    public static void setShowSkeleton(boolean value) { showSkeleton = value; }
    public static void setShowLabels(boolean value) { showLabels = value; }
    public static void setShowPanel(boolean value) { showPanel = value; }
    public static void setPaused(boolean value) { paused = value; }
    public static void setSpeed(float value) { speed = Math.max(0.0F, value); }
    public static void forceRule(String ruleName) { forcedRule = ruleName; }
    public static void forceState(String stateName) { forcedState = stateName; }

    public static void resetAll() {
        showSkeleton = false;
        showLabels = false;
        showPanel = false;
        paused = false;
        speed = 1.0F;
        forcedRule = null;
        forcedState = null;
    }
}
