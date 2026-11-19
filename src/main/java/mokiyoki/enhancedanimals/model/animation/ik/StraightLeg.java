package mokiyoki.enhancedanimals.model.animation.ik;

import mokiyoki.enhancedanimals.model.animation.AnimMath;
import net.minecraft.util.Mth;

public final class StraightLeg {
    private static final float SIDE_BLEND_FRACTION = 0.25F;

    private StraightLeg() {
    }

    public static float angleTowards(float hipY, float hipZ, float targetY, float targetZ, float length) {
        float dy = targetY - hipY;
        float dz = targetZ - hipZ;
        float aim = (dy * dy + dz * dz) > 0.0001F ? (float) Math.atan2(dz, dy) : 0.0F;
        if (dy * dy + dz * dz >= length * length) {
            return aim;
        }
        float tiltToTargetHeight = (float) Math.acos(Mth.clamp(dy / length, -1.0F, 1.0F)) * Math.signum(dz);
        float sideCertainty = AnimMath.smoothstep(Math.abs(dz) / (length * SIDE_BLEND_FRACTION));
        return AnimMath.lerp(aim, tiltToTargetHeight, sideCertainty);
    }
}
