package mokiyoki.enhancedanimals.model.animation;

import net.minecraft.util.Mth;

public class JointChain {
    private final Joint[] joints;
    private final float[] shares;

    private JointChain(Joint[] joints, float[] shares) {
        this.joints = joints;
        this.shares = shares;
    }

    public static JointChain of(Joint... joints) {
        float[] shares = new float[joints.length];
        for (int i = 0; i < shares.length; i++) {
            shares[i] = 1.0F / joints.length;
        }
        return new JointChain(joints, shares);
    }

    public JointChain shares(float... shares) {
        float total = 0.0F;
        for (float share : shares) {
            total += share;
        }
        float[] normalised = new float[shares.length];
        for (int i = 0; i < shares.length; i++) {
            normalised[i] = total == 0.0F ? 0.0F : shares[i] / total;
        }
        return new JointChain(this.joints, normalised);
    }

    public JointChain rotateX(Pose pose, float totalAngle) {
        return rotate(pose, Motion.ROTATE_X, totalAngle);
    }

    public JointChain rotateY(Pose pose, float totalAngle) {
        return rotate(pose, Motion.ROTATE_Y, totalAngle);
    }

    public JointChain rotateZ(Pose pose, float totalAngle) {
        return rotate(pose, Motion.ROTATE_Z, totalAngle);
    }

    //splits one angle across the joints, so a neck bends along its length
    //basically the main shit of joints working
    private JointChain rotate(Pose pose, Motion axis, float totalAngle) {
        for (int i = 0; i < this.joints.length; i++) {
            pose.add(this.joints[i], axis, totalAngle * this.shares[i]);
        }
        return this;
    }

    //sends a wave down the chain like cracking a whip, each joint lagBehind radians later than the one before.
    //sizes is how far each joint swings, in order, all scaled by amount
    public JointChain ripple(Pose pose, Motion axis, float phase, float lagBehind, float amount, float... sizes) {
        for (int i = 0; i < this.joints.length; i++) {
            pose.add(this.joints[i], axis, amount * sizes[i] * Mth.sin(phase - lagBehind * i));
        }
        return this;
    }

    public Joint[] joints() {
        return this.joints.clone();
    }
}
