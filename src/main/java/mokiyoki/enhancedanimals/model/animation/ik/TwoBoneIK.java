package mokiyoki.enhancedanimals.model.animation.ik;

import net.minecraft.util.Mth;

public class TwoBoneIK {

    //works out the hip and knee angles so the foot lands on the target if it can't reach it just points the whole leg straight at it
    public static Result solve(float rootY, float rootZ, float targetY, float targetZ, float upperLength, float lowerLength, Bend bend, Result result) {
        float offsetY = targetY - rootY;
        float offsetZ = targetZ - rootZ;
        float rawDistance = Mth.sqrt(offsetY * offsetY + offsetZ * offsetZ);
        float minReach = Math.abs(upperLength - lowerLength) + 0.001F;
        float maxReach = upperLength + lowerLength - 0.0001F;
        float distance = Mth.clamp(rawDistance, minReach, maxReach);

        float towardTarget = rawDistance > 0.0001F ? (float) Math.atan2(offsetZ, offsetY) : 0.0F;
        if (rawDistance >= upperLength + lowerLength) {
            result.upperAngle = towardTarget;
            result.lowerAngle = towardTarget;
            result.kneeY = rootY + upperLength * Mth.cos(towardTarget);
            result.kneeZ = rootZ + upperLength * Mth.sin(towardTarget);
            result.fold = 0.0F;
            result.reachable = rawDistance <= upperLength + lowerLength + 0.0001F;
            return result;
        }
        float cosRootBend = (upperLength * upperLength + distance * distance - lowerLength * lowerLength) / (2.0F * upperLength * distance);
        float rootBend = (float) Math.acos(Mth.clamp(cosRootBend, -1.0F, 1.0F));

        result.upperAngle = towardTarget + (bend == Bend.KNEE_BACKWARD ? rootBend : -rootBend);
        result.kneeY = rootY + upperLength * Mth.cos(result.upperAngle);
        result.kneeZ = rootZ + upperLength * Mth.sin(result.upperAngle);

        float reachedY = rootY + distance * Mth.cos(towardTarget);
        float reachedZ = rootZ + distance * Mth.sin(towardTarget);
        result.lowerAngle = (float) Math.atan2(reachedZ - result.kneeZ, reachedY - result.kneeY);
        result.fold = 1.0F - (distance - minReach) / Math.max(0.0001F, maxReach - minReach);
        result.reachable = rawDistance >= minReach && rawDistance <= maxReach + 0.0001F;
        return result;
    }

    public enum Bend {
        KNEE_FORWARD,
        KNEE_BACKWARD
    }

    public static class Result {
        public float upperAngle;
        public float lowerAngle;
        public float kneeY;
        public float kneeZ;
        public float fold;
        public boolean reachable;
    }
}
