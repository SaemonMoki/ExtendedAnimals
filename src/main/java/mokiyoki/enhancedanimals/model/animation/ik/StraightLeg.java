package mokiyoki.enhancedanimals.model.animation.ik;

import mokiyoki.enhancedanimals.model.animation.AnimMath;
import net.minecraft.util.Mth;

public class StraightLeg {
    private static final float SIDE_BLEND_FRACTION = 0.25F;

    //angle to point a straight leg at the target. if the target is closer than the leg is long, tilt the leg so the foot ends up at the right height instead of sinking in
    public static float angleTowards(float rootY, float rootZ, float targetY, float targetZ, float legLength) {
        float offsetY = targetY - rootY;
        float offsetZ = targetZ - rootZ;
        float distanceSqr = offsetY * offsetY + offsetZ * offsetZ;
        float aim = distanceSqr > 0.0001F ? (float) Math.atan2(offsetZ, offsetY) : 0.0F;
        if (distanceSqr >= legLength * legLength) {
            return aim;
        }
        float tiltToTargetHeight = (float) Math.acos(Mth.clamp(offsetY / legLength, -1.0F, 1.0F)) * Math.signum(offsetZ);
        float sideCertainty = AnimMath.smoothstep(Math.abs(offsetZ) / (legLength * SIDE_BLEND_FRACTION));
        return AnimMath.lerp(aim, tiltToTargetHeight, sideCertainty);
    }
}
