package mokiyoki.enhancedanimals.model.animation;

import java.util.Arrays;

public final class Pose {
    private final Class<? extends Joint> jointType;
    private final int size;
    private final float[] values;
    private final boolean[] touched;
    private final Pose rest;

    private Pose(Class<? extends Joint> jointType, Pose rest) {
        this.jointType = jointType;
        this.size = Joint.allOf(jointType).size() * Motion.COUNT;
        this.values = new float[this.size];
        this.touched = new boolean[this.size];
        this.rest = rest;
    }

    public static Pose fullPose(Class<? extends Joint> jointType) {
        return new Pose(jointType, null);
    }

    public static Pose changesFrom(Pose rest) {
        return new Pose(rest.jointType, rest);
    }

    public Class<? extends Joint> jointType() {
        return this.jointType;
    }

    private int index(Joint joint, Motion channel) {
        if (joint.getClass() != this.jointType) {
            throw new IllegalArgumentException(joint.getClass().getSimpleName() + "." + joint.name() + " can't be used in a " + this.jointType.getSimpleName() + " pose");
        }
        return joint.ordinal() * Motion.COUNT + channel.ordinal();
    }

    private void checkSameType(Pose other) {
        if (other.jointType != this.jointType) {
            throw new IllegalArgumentException("Can't mix a " + other.jointType.getSimpleName() + " pose with a " + this.jointType.getSimpleName() + " pose");
        }
    }

    private float restValue(int i) {
        return this.rest == null ? 0.0F : this.rest.values[i];
    }

    public Pose rest() {
        return this.rest;
    }

    public float get(Joint joint, Motion channel) {
        int i = index(joint, channel);
        return restValue(i) + this.values[i];
    }

    public float offset(Joint joint, Motion channel) {
        return this.values[index(joint, channel)];
    }

    public float x(Joint joint) { return get(joint, Motion.MOVE_X); }
    public float y(Joint joint) { return get(joint, Motion.MOVE_Y); }
    public float z(Joint joint) { return get(joint, Motion.MOVE_Z); }
    public float xRot(Joint joint) { return get(joint, Motion.ROTATE_X); }
    public float yRot(Joint joint) { return get(joint, Motion.ROTATE_Y); }
    public float zRot(Joint joint) { return get(joint, Motion.ROTATE_Z); }

    public boolean isTouched(Joint joint, Motion channel) {
        return this.touched[index(joint, channel)];
    }

    public Pose add(Joint joint, Motion channel, float amount) {
        int i = index(joint, channel);
        this.values[i] += amount;
        this.touched[i] = true;
        return this;
    }

    public Pose set(Joint joint, Motion channel, float value) {
        int i = index(joint, channel);
        this.values[i] = value - restValue(i);
        this.touched[i] = true;
        return this;
    }

    public Pose move(Joint joint, float x, float y, float z) {
        return add(joint, Motion.MOVE_X, x).add(joint, Motion.MOVE_Y, y).add(joint, Motion.MOVE_Z, z);
    }

    public Pose moveX(Joint joint, float x) { return add(joint, Motion.MOVE_X, x); }
    public Pose moveY(Joint joint, float y) { return add(joint, Motion.MOVE_Y, y); }
    public Pose moveZ(Joint joint, float z) { return add(joint, Motion.MOVE_Z, z); }

    public Pose rotate(Joint joint, float x, float y, float z) {
        return add(joint, Motion.ROTATE_X, x).add(joint, Motion.ROTATE_Y, y).add(joint, Motion.ROTATE_Z, z);
    }

    public Pose rotateX(Joint joint, float x) { return add(joint, Motion.ROTATE_X, x); }
    public Pose rotateY(Joint joint, float y) { return add(joint, Motion.ROTATE_Y, y); }
    public Pose rotateZ(Joint joint, float z) { return add(joint, Motion.ROTATE_Z, z); }

    public Pose moveTo(Joint joint, float x, float y, float z) {
        return set(joint, Motion.MOVE_X, x).set(joint, Motion.MOVE_Y, y).set(joint, Motion.MOVE_Z, z);
    }

    public Pose moveXTo(Joint joint, float x) { return set(joint, Motion.MOVE_X, x); }
    public Pose moveYTo(Joint joint, float y) { return set(joint, Motion.MOVE_Y, y); }
    public Pose moveZTo(Joint joint, float z) { return set(joint, Motion.MOVE_Z, z); }

    public Pose rotateTo(Joint joint, float x, float y, float z) {
        return set(joint, Motion.ROTATE_X, x).set(joint, Motion.ROTATE_Y, y).set(joint, Motion.ROTATE_Z, z);
    }

    public Pose rotateXTo(Joint joint, float x) { return set(joint, Motion.ROTATE_X, x); }
    public Pose rotateYTo(Joint joint, float y) { return set(joint, Motion.ROTATE_Y, y); }
    public Pose rotateZTo(Joint joint, float z) { return set(joint, Motion.ROTATE_Z, z); }

    public Pose blendTowards(Joint joint, Motion channel, float target, float amount) {
        float current = get(joint, channel);
        return set(joint, channel, current + (target - current) * amount);
    }

    public Pose takeOver(Joint... joints) {
        for (Joint joint : joints) {
            for (Motion channel : Motion.values()) {
                this.touched[index(joint, channel)] = true;
            }
        }
        return this;
    }

    public Pose takeOverRotation(Joint... joints) {
        for (Joint joint : joints) {
            this.touched[index(joint, Motion.ROTATE_X)] = true;
            this.touched[index(joint, Motion.ROTATE_Y)] = true;
            this.touched[index(joint, Motion.ROTATE_Z)] = true;
        }
        return this;
    }

    public void clear() {
        Arrays.fill(this.values, 0.0F);
        Arrays.fill(this.touched, false);
    }

    public void copyFrom(Pose other) {
        checkSameType(other);
        System.arraycopy(other.values, 0, this.values, 0, this.size);
        System.arraycopy(other.touched, 0, this.touched, 0, this.size);
    }

    void blendOver(Pose ruleOffsets, Pose ruleRest, float weight, MixMode mixMode) {
        checkSameType(ruleOffsets);
        for (int i = 0; i < this.size; i++) {
            if (ruleOffsets.touched[i]) {
                float offset = ruleOffsets.values[i];
                if (mixMode == MixMode.ADD_ON_TOP) {
                    this.values[i] += offset * weight;
                } else {
                    float target = ruleRest.values[i] + offset;
                    this.values[i] += (target - this.values[i]) * weight;
                }
                this.touched[i] = true;
            }
        }
    }

    void smoothTowards(Pose target, float amount) {
        checkSameType(target);
        for (int i = 0; i < this.size; i++) {
            if (target.touched[i]) {
                if (this.touched[i]) {
                    this.values[i] += (target.values[i] - this.values[i]) * amount;
                } else {
                    this.values[i] = target.values[i];
                    this.touched[i] = true;
                }
            } else {
                this.values[i] = 0.0F;
                this.touched[i] = false;
            }
        }
    }
}
