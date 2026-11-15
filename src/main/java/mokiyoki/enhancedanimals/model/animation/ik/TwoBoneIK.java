package mokiyoki.enhancedanimals.model.animation.ik;

import net.minecraft.util.Mth;

public final class TwoBoneIK {
    private TwoBoneIK() {
    }

    public static Result solve(float hipY, float hipZ, float targetY, float targetZ, float upperLength, float lowerLength, Bend bend, Result out) {
        float dy = targetY - hipY;
        float dz = targetZ - hipZ;
        float rawDistance = Mth.sqrt(dy * dy + dz * dz);
        float minReach = Math.abs(upperLength - lowerLength) + 0.001F;
        float maxReach = upperLength + lowerLength - 0.0001F;
        float distance = Mth.clamp(rawDistance, minReach, maxReach);

        float towardTarget = rawDistance > 0.0001F ? (float) Math.atan2(dz, dy) : 0.0F;
        if (rawDistance >= upperLength + lowerLength) {
            out.upperAngle = towardTarget;
            out.lowerAngle = towardTarget;
            out.kneeY = hipY + upperLength * Mth.cos(towardTarget);
            out.kneeZ = hipZ + upperLength * Mth.sin(towardTarget);
            out.fold = 0.0F;
            out.reachable = rawDistance <= upperLength + lowerLength + 0.0001F;
            return out;
        }
        float cosHip = (upperLength * upperLength + distance * distance - lowerLength * lowerLength) / (2.0F * upperLength * distance);
        float hipBend = (float) Math.acos(Mth.clamp(cosHip, -1.0F, 1.0F));

        out.upperAngle = towardTarget + (bend == Bend.KNEE_BACKWARD ? hipBend : -hipBend);
        out.kneeY = hipY + upperLength * Mth.cos(out.upperAngle);
        out.kneeZ = hipZ + upperLength * Mth.sin(out.upperAngle);

        float reachedY = hipY + distance * Mth.cos(towardTarget);
        float reachedZ = hipZ + distance * Mth.sin(towardTarget);
        out.lowerAngle = (float) Math.atan2(reachedZ - out.kneeZ, reachedY - out.kneeY);
        out.fold = 1.0F - (distance - minReach) / Math.max(0.0001F, maxReach - minReach);
        out.reachable = rawDistance >= minReach && rawDistance <= maxReach + 0.0001F;
        return out;
    }

    public enum Bend {
        KNEE_FORWARD,
        KNEE_BACKWARD
    }

    public static final class Result {
        public float upperAngle;
        public float lowerAngle;
        public float kneeY;
        public float kneeZ;
        public float fold;
        public boolean reachable;
    }
}
