package mokiyoki.enhancedanimals.model.animation;

public final class Chain {
    private final Joint[] joints;
    private final float[] shares;

    private Chain(Joint[] joints, float[] shares) {
        this.joints = joints;
        this.shares = shares;
    }

    public static Chain of(Joint... joints) {
        float[] shares = new float[joints.length];
        for (int i = 0; i < shares.length; i++) {
            shares[i] = 1.0F / joints.length;
        }
        return new Chain(joints, shares);
    }

    public Chain shares(float... shares) {
        if (shares.length != this.joints.length) {
            throw new IllegalArgumentException("A chain of " + this.joints.length + " joints needs " + this.joints.length + " shares");
        }
        float total = 0.0F;
        for (float share : shares) {
            total += share;
        }
        float[] normalised = new float[shares.length];
        for (int i = 0; i < shares.length; i++) {
            normalised[i] = total == 0.0F ? 0.0F : shares[i] / total;
        }
        return new Chain(this.joints, normalised);
    }

    public Chain rotateX(Pose pose, float total) {
        for (int i = 0; i < this.joints.length; i++) {
            pose.rotateX(this.joints[i], total * this.shares[i]);
        }
        return this;
    }

    public Chain rotateY(Pose pose, float total) {
        for (int i = 0; i < this.joints.length; i++) {
            pose.rotateY(this.joints[i], total * this.shares[i]);
        }
        return this;
    }

    public Chain rotateZ(Pose pose, float total) {
        for (int i = 0; i < this.joints.length; i++) {
            pose.rotateZ(this.joints[i], total * this.shares[i]);
        }
        return this;
    }

    public Joint[] joints() {
        return this.joints.clone();
    }
}
