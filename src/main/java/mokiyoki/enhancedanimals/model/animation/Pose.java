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
        this.size = Joint.allOf(jointType).size() * Channel.COUNT;
        this.values = new float[this.size];
        this.touched = new boolean[this.size];
        this.rest = rest;
    }

    public static Pose absolute(Class<? extends Joint> jointType) {
        return new Pose(jointType, null);
    }

    public static Pose offsetsFrom(Pose rest) {
        return new Pose(rest.jointType, rest);
    }

    public Class<? extends Joint> jointType() {
        return this.jointType;
    }

    private int index(Joint joint, Channel channel) {
        if (joint.getClass() != this.jointType) {
            throw new IllegalArgumentException(joint.getClass().getSimpleName() + "." + joint.name() + " can't be used in a " + this.jointType.getSimpleName() + " pose");
        }
        return joint.ordinal() * Channel.COUNT + channel.ordinal();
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

    public float get(Joint joint, Channel channel) {
        int i = index(joint, channel);
        return restValue(i) + this.values[i];
    }

    public float offset(Joint joint, Channel channel) {
        return this.values[index(joint, channel)];
    }

    public float x(Joint joint) { return get(joint, Channel.X); }
    public float y(Joint joint) { return get(joint, Channel.Y); }
    public float z(Joint joint) { return get(joint, Channel.Z); }
    public float xRot(Joint joint) { return get(joint, Channel.X_ROT); }
    public float yRot(Joint joint) { return get(joint, Channel.Y_ROT); }
    public float zRot(Joint joint) { return get(joint, Channel.Z_ROT); }

    public boolean isTouched(Joint joint, Channel channel) {
        return this.touched[index(joint, channel)];
    }

    public Pose add(Joint joint, Channel channel, float amount) {
        int i = index(joint, channel);
        this.values[i] += amount;
        this.touched[i] = true;
        return this;
    }

    public Pose set(Joint joint, Channel channel, float value) {
        int i = index(joint, channel);
        this.values[i] = value - restValue(i);
        this.touched[i] = true;
        return this;
    }

    public Pose move(Joint joint, float x, float y, float z) {
        return add(joint, Channel.X, x).add(joint, Channel.Y, y).add(joint, Channel.Z, z);
    }

    public Pose moveX(Joint joint, float x) { return add(joint, Channel.X, x); }
    public Pose moveY(Joint joint, float y) { return add(joint, Channel.Y, y); }
    public Pose moveZ(Joint joint, float z) { return add(joint, Channel.Z, z); }

    public Pose rotate(Joint joint, float x, float y, float z) {
        return add(joint, Channel.X_ROT, x).add(joint, Channel.Y_ROT, y).add(joint, Channel.Z_ROT, z);
    }

    public Pose rotateX(Joint joint, float x) { return add(joint, Channel.X_ROT, x); }
    public Pose rotateY(Joint joint, float y) { return add(joint, Channel.Y_ROT, y); }
    public Pose rotateZ(Joint joint, float z) { return add(joint, Channel.Z_ROT, z); }

    public Pose moveTo(Joint joint, float x, float y, float z) {
        return set(joint, Channel.X, x).set(joint, Channel.Y, y).set(joint, Channel.Z, z);
    }

    public Pose moveXTo(Joint joint, float x) { return set(joint, Channel.X, x); }
    public Pose moveYTo(Joint joint, float y) { return set(joint, Channel.Y, y); }
    public Pose moveZTo(Joint joint, float z) { return set(joint, Channel.Z, z); }

    public Pose rotateTo(Joint joint, float x, float y, float z) {
        return set(joint, Channel.X_ROT, x).set(joint, Channel.Y_ROT, y).set(joint, Channel.Z_ROT, z);
    }

    public Pose rotateXTo(Joint joint, float x) { return set(joint, Channel.X_ROT, x); }
    public Pose rotateYTo(Joint joint, float y) { return set(joint, Channel.Y_ROT, y); }
    public Pose rotateZTo(Joint joint, float z) { return set(joint, Channel.Z_ROT, z); }

    public Pose towards(Joint joint, Channel channel, float target, float amount) {
        float current = get(joint, channel);
        return set(joint, channel, current + (target - current) * amount);
    }

    public Pose hold(Joint... joints) {
        for (Joint joint : joints) {
            for (Channel channel : Channel.values()) {
                this.touched[index(joint, channel)] = true;
            }
        }
        return this;
    }

    public Pose holdRotation(Joint... joints) {
        for (Joint joint : joints) {
            this.touched[index(joint, Channel.X_ROT)] = true;
            this.touched[index(joint, Channel.Y_ROT)] = true;
            this.touched[index(joint, Channel.Z_ROT)] = true;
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

    void blendOver(Pose layerOffsets, Pose layerRest, float weight, Blend blend) {
        checkSameType(layerOffsets);
        for (int i = 0; i < this.size; i++) {
            if (layerOffsets.touched[i]) {
                float offset = layerOffsets.values[i];
                if (blend == Blend.ADDITIVE) {
                    this.values[i] += offset * weight;
                } else {
                    float target = layerRest.values[i] + offset;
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
