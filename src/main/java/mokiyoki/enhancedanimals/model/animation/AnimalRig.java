package mokiyoki.enhancedanimals.model.animation;

import com.mojang.math.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class AnimalRig {
    private final Class<? extends Joint> joints;
    private final Map<Measurement, Float> measurements = new LinkedHashMap<>();
    private final List<DebugPoint> debugPoints = new ArrayList<>();

    protected AnimalRig(Class<? extends Joint> joints) {
        Joint.allOf(joints);
        this.joints = joints;
    }

    public Class<? extends Joint> joints() {
        return this.joints;
    }

    public float measurement(Measurement measure) {
        Float value = this.measurements.get(measure);
        return value == null ? 0.0F : value;
    }

    protected void setMeasurement(Measurement measure, float value) {
        this.measurements.put(measure, value);
    }

    public Map<Measurement, Float> measurements() {
        return Collections.unmodifiableMap(this.measurements);
    }

    public abstract void buildRestPose(Pose rest);

    public void fitLegsToGround(Pose pose, Pose rest, AnimalStatus status) {
    }

    public List<String> debugInfoLines() {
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
