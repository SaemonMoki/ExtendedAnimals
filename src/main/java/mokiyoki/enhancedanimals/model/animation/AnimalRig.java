package mokiyoki.enhancedanimals.model.animation;

import com.mojang.math.Vector3f;
import mokiyoki.enhancedanimals.model.animation.debug.AnimationDebug;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class AnimalRig {
    private final Class<? extends Joint> joints;
    private Measurement[] measurementKeys = new Measurement[16];
    private float[] measurementValues = new float[16];
    private int measurementCount;
    private final List<DebugPoint> debugPoints = new ArrayList<>();
    private boolean restPoseOutdated = true;

    protected AnimalRig(Class<? extends Joint> joints) {
        Joint.allOf(joints);
        this.joints = joints;
    }

    public Class<? extends Joint> joints() {
        return this.joints;
    }

    public float measurement(Measurement measurement) {
        int index = indexOf(measurement);
        return index < 0 ? 0.0F : this.measurementValues[index];
    }

    protected void setMeasurement(Measurement measurement, float value) {
        int index = indexOf(measurement);
        if (index < 0) {
            if (this.measurementCount == this.measurementKeys.length) {
                this.measurementKeys = Arrays.copyOf(this.measurementKeys, this.measurementCount * 2);
                this.measurementValues = Arrays.copyOf(this.measurementValues, this.measurementCount * 2);
            }
            index = this.measurementCount++;
            this.measurementKeys[index] = measurement;
        }
        this.measurementValues[index] = value;
    }

    private int indexOf(Measurement measurement) {
        for (int i = 0; i < this.measurementCount; i++) {
            if (this.measurementKeys[i] == measurement) {
                return i;
            }
        }
        return -1;
    }

    public Map<Measurement, Float> measurements() {
        Map<Measurement, Float> copy = new LinkedHashMap<>();
        for (int i = 0; i < this.measurementCount; i++) {
            copy.put(this.measurementKeys[i], this.measurementValues[i]);
        }
        return copy;
    }

    public abstract void buildRestPose(Pose rest);

    protected void invalidateRestPose() {
        this.restPoseOutdated = true;
    }

    boolean isRestPoseOutdated() {
        return this.restPoseOutdated;
    }

    void restPoseBuilt() {
        this.restPoseOutdated = false;
    }

    public void fitLegsToGround(Pose pose, Pose rest, AnimalStatus status) {
    }

    public List<String> debugInfoLines() {
        return Collections.emptyList();
    }

    protected void markDebugPoint(Joint space, float x, float y, float z) {
        if (!AnimationDebug.isRecordingSkeletons()) {
            return;
        }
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
