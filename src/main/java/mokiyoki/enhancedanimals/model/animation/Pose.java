package mokiyoki.enhancedanimals.model.animation;

public class Pose {
    private final Class<? extends Joint> jointType;
    private final int size;
    private final float[] values;
    private final boolean[] touched;
    private final int[] touchedIndices;
    private int touchedCount;
    private final Pose rest;

    private Pose(Class<? extends Joint> jointType, Pose rest) {
        this.jointType = jointType;
        this.size = Joint.allOf(jointType).size() * Motion.COUNT;
        this.values = new float[this.size];
        this.touched = new boolean[this.size];
        this.touchedIndices = new int[this.size];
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
        return joint.ordinal() * Motion.COUNT + channel.ordinal();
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

    private void markTouched(int i) {
        if (!this.touched[i]) {
            this.touched[i] = true;
            this.touchedIndices[this.touchedCount++] = i;
        }
    }

    //adds on top of whatever is already there
    public Pose add(Joint joint, Motion channel, float amount) {
        int i = index(joint, channel);
        this.values[i] += amount;
        markTouched(i);
        return this;
    }

    //sets the actual value, ignoring the rest pose REMEMBER THIS IF YOU DON'T KNOW WHY THE ANIMATION IS SUDDENLY SNAPPING CRAZY
    public Pose set(Joint joint, Motion channel, float value) {
        int i = index(joint, channel);
        this.values[i] = value - restValue(i);
        markTouched(i);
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

    //for left/right pairs like ears. together moves both the same way, apart pushes them opposite ways
    public Pose addPair(Joint left, Joint right, Motion channel, float together, float apart) {
        add(left, channel, together + apart);
        return add(right, channel, together - apart);
    }

    //sets the left one and gives the right one the mirror image of it
    public Pose rotateToMirrored(Joint left, Joint right, float x, float y, float z) {
        rotateTo(left, x, y, z);
        return rotateTo(right, x, -y, -z);
    }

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

    public Pose lerpTowards(Joint joint, Motion channel, float target, float fraction) {
        return set(joint, channel, AnimMath.lerp(get(joint, channel), target, fraction));
    }

    //marks joints as ours without moving them so they hold still instead of getting moved by an earlier rule
    public Pose takeOver(Joint... joints) {
        for (Joint joint : joints) {
            for (Motion channel : Motion.values()) {
                markTouched(index(joint, channel));
            }
        }
        return this;
    }

    public Pose takeOverRotation(Joint... joints) {
        for (Joint joint : joints) {
            markTouched(index(joint, Motion.ROTATE_X));
            markTouched(index(joint, Motion.ROTATE_Y));
            markTouched(index(joint, Motion.ROTATE_Z));
        }
        return this;
    }

    public void clear() {
        for (int k = 0; k < this.touchedCount; k++) {
            int i = this.touchedIndices[k];
            this.values[i] = 0.0F;
            this.touched[i] = false;
        }
        this.touchedCount = 0;
    }

    public void copyFrom(Pose other) {
        System.arraycopy(other.values, 0, this.values, 0, this.size);
        System.arraycopy(other.touched, 0, this.touched, 0, this.size);
        System.arraycopy(other.touchedIndices, 0, this.touchedIndices, 0, other.touchedCount);
        this.touchedCount = other.touchedCount;
    }

    //mixes a rule's pose into this one by its weight. add on top just adds the offsets, replace fades from what's there towards the rule's pose
    void blendOver(Pose ruleOffsets, Pose ruleRest, float weight, MixMode mixMode) {
        for (int k = 0; k < ruleOffsets.touchedCount; k++) {
            int i = ruleOffsets.touchedIndices[k];
            float offset = ruleOffsets.values[i];
            if (mixMode == MixMode.ADD_ON_TOP) {
                this.values[i] += offset * weight;
            } else {
                float target = ruleRest.values[i] + offset;
                this.values[i] = AnimMath.lerp(this.values[i], target, weight);
            }
            markTouched(i);
        }
    }

    void smoothTowards(Pose target, float fraction) {
        int kept = 0;
        for (int k = 0; k < this.touchedCount; k++) {
            int i = this.touchedIndices[k];
            if (target.touched[i]) {
                this.values[i] = AnimMath.lerp(this.values[i], target.values[i], fraction);
                this.touchedIndices[kept++] = i;
            } else {
                this.values[i] = 0.0F;
                this.touched[i] = false;
            }
        }
        this.touchedCount = kept;
        for (int k = 0; k < target.touchedCount; k++) {
            int i = target.touchedIndices[k];
            if (!this.touched[i]) {
                this.values[i] = target.values[i];
                markTouched(i);
            }
        }
    }
}
