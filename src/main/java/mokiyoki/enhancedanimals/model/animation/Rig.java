package mokiyoki.enhancedanimals.model.animation;

import com.mojang.math.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class Rig {
    private final Class<? extends Joint> joints;
    private final Map<Measure, Float> measures = new LinkedHashMap<>();
    private final List<DebugPoint> debugPoints = new ArrayList<>();

    protected Rig(Class<? extends Joint> joints) {
        Joint.allOf(joints);
        this.joints = joints;
    }

    public Class<? extends Joint> joints() {
        return this.joints;
    }

    public float measure(Measure measure) {
        Float value = this.measures.get(measure);
        return value == null ? 0.0F : value;
    }

    protected void setMeasure(Measure measure, float value) {
        this.measures.put(measure, value);
    }

    public Map<Measure, Float> measures() {
        return Collections.unmodifiableMap(this.measures);
    }

    public abstract void buildRestPose(Pose rest);

    public void constrain(Pose pose, Pose rest, AnimationFrame frame) {
    }

    public List<String> describe() {
        return Collections.emptyList();
    }

    protected void markDebugPoint(Joint space, float x, float y, float z) {
        this.debugPoints.add(new DebugPoint(space, new Vector3f(x, y, z)));
    }

    public List<DebugPoint> debugPoints() {
        return this.debugPoints;
    }

    void clearDebugPoints() {
        this.debugPoints.clear();
    }

    public record DebugPoint(Joint space, Vector3f position) {
    }
}
