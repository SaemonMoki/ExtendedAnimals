package mokiyoki.enhancedanimals.model.animation.debug;

import java.util.List;

public final class AnimationDebug {
    private static boolean showSkeleton;
    private static boolean showLabels;
    private static boolean showPanel;
    private static boolean paused;
    private static float speed = 1.0F;
    private static String forcedLayer;
    private static String forcedState;

    private AnimationDebug() {
    }

    public static float timeScale() {
        return paused ? 0.0F : speed;
    }

    public static boolean isForced(String layerName) {
        return forcedLayer != null && forcedLayer.equals(layerName);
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
    public static String forcedLayer() { return forcedLayer; }
    public static String forcedStateName() { return forcedState; }

    public static boolean isRecordingSkeletons() {
        return showSkeleton || showLabels;
    }

    public static void setShowSkeleton(boolean value) { showSkeleton = value; }
    public static void setShowLabels(boolean value) { showLabels = value; }
    public static void setShowPanel(boolean value) { showPanel = value; }
    public static void setPaused(boolean value) { paused = value; }
    public static void setSpeed(float value) { speed = Math.max(0.0F, value); }
    public static void forceLayer(String layerName) { forcedLayer = layerName; }
    public static void forceState(String stateName) { forcedState = stateName; }

    public static void resetAll() {
        showSkeleton = false;
        showLabels = false;
        showPanel = false;
        paused = false;
        speed = 1.0F;
        forcedLayer = null;
        forcedState = null;
    }
}
