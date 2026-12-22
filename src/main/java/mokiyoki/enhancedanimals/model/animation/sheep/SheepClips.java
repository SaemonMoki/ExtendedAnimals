package mokiyoki.enhancedanimals.model.animation.sheep;

import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.keyframe.Keyframe;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeClip;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.posVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.radianVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.LINEAR;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.SMOOTH;

public class SheepClips {
    public static final float LYING = 2.8F;
    public static final float GET_UP = 1.6F;
    private static final float KNEELING = 1.2F;
    private static final float RISEN = 0.6F;
    private static final float BODY_UP = 1.2F;
    private static final float LYING_TUCK = 2.5F;
    private static final float RISEN_TUCK = 1.7F;
    private static final float HP = Mth.HALF_PI;

    public static KeyframeClip lieDown() {
        return KeyframeClip.Builder.withLength(LYING)
                .addTrack(SheepJoint.FREE_LEGS, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(0.4F, posVec(1.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(SheepJoint.ROOT, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(KNEELING, (body, into) -> posVec(into, 0.0F, -body.measurement(SheepMeasurement.KNEEL_DROP), 0.0F), SMOOTH),
                        new Keyframe(LYING, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP), 0.0F), SMOOTH)))
                .addTrack(SheepJoint.ROOT, rotation(0.25F, 0.0F))
                .addTrack(SheepJoint.UPPER_LEG_FRONT_LEFT, rotation(-0.25F, -0.6F))
                .addTrack(SheepJoint.UPPER_LEG_FRONT_RIGHT, rotation(-0.25F, -0.6F))
                .addTrack(SheepJoint.LOWER_LEG_FRONT_LEFT, rotation(1.0F, 1.6F))
                .addTrack(SheepJoint.LOWER_LEG_FRONT_RIGHT, rotation(1.0F, 1.6F))
                .addTrack(SheepJoint.UPPER_LEG_BACK_LEFT, rotation(-0.25F, -1.3F))
                .addTrack(SheepJoint.UPPER_LEG_BACK_RIGHT, rotation(-0.25F, -1.3F))
                .addTrack(SheepJoint.LOWER_LEG_BACK_LEFT, rotation(0.0F, 0.3F))
                .addTrack(SheepJoint.LOWER_LEG_BACK_RIGHT, rotation(0.0F, 0.3F))
                .addTrack(SheepJoint.UPPER_LEG_BACK_LEFT, tuckBackLeg())
                .addTrack(SheepJoint.UPPER_LEG_BACK_RIGHT, tuckBackLeg())
                .build();
    }

    private static KeyframeTrack rotation(float kneelingHalfPis, float lyingHalfPis) {
        return new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                new Keyframe(0.0F, radianVec(0.0F, 0.0F, 0.0F), LINEAR),
                new Keyframe(KNEELING, radianVec(HP * kneelingHalfPis, 0.0F, 0.0F), SMOOTH),
                new Keyframe(LYING, radianVec(HP * lyingHalfPis, 0.0F, 0.0F), SMOOTH));
    }

    private static KeyframeTrack tuckBackLeg() {
        return new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                new Keyframe(KNEELING, posVec(0.0F, 0.0F, 0.0F), SMOOTH),
                new Keyframe(LYING, posVec(0.0F, 0.0F, LYING_TUCK), SMOOTH));
    }

    public static KeyframeClip getUp() {
        return KeyframeClip.Builder.withLength(GET_UP)
                .addTrack(SheepJoint.FREE_LEGS, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(1.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(BODY_UP, posVec(1.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(GET_UP, posVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(SheepJoint.ROOT, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP), 0.0F), LINEAR),
                        new Keyframe(RISEN, (body, into) -> posVec(into, 0.0F, -body.measurement(SheepMeasurement.RISE_DROP), 0.0F), SMOOTH),
                        new Keyframe(BODY_UP, posVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(SheepJoint.ROOT, rising(0.0F, -0.1F, BODY_UP))
                .addTrack(SheepJoint.UPPER_LEG_FRONT_LEFT, rising(-0.6F, 0.1F, GET_UP))
                .addTrack(SheepJoint.UPPER_LEG_FRONT_RIGHT, rising(-0.6F, 0.1F, GET_UP))
                .addTrack(SheepJoint.LOWER_LEG_FRONT_LEFT, rising(1.6F, 0.9F, GET_UP))
                .addTrack(SheepJoint.LOWER_LEG_FRONT_RIGHT, rising(1.6F, 0.9F, GET_UP))
                .addTrack(SheepJoint.UPPER_LEG_BACK_LEFT, rising(-1.3F, -0.87F, GET_UP))
                .addTrack(SheepJoint.UPPER_LEG_BACK_RIGHT, rising(-1.3F, -0.87F, GET_UP))
                .addTrack(SheepJoint.LOWER_LEG_BACK_LEFT, rising(0.3F, 0.2F, GET_UP))
                .addTrack(SheepJoint.LOWER_LEG_BACK_RIGHT, rising(0.3F, 0.2F, GET_UP))
                .addTrack(SheepJoint.UPPER_LEG_BACK_LEFT, untuckBackLeg())
                .addTrack(SheepJoint.UPPER_LEG_BACK_RIGHT, untuckBackLeg())
                .build();
    }

    private static KeyframeTrack rising(float lyingHalfPis, float risenHalfPis, float stoodAt) {
        return new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                new Keyframe(0.0F, radianVec(HP * lyingHalfPis, 0.0F, 0.0F), LINEAR),
                new Keyframe(RISEN, radianVec(HP * risenHalfPis, 0.0F, 0.0F), SMOOTH),
                new Keyframe(stoodAt, radianVec(0.0F, 0.0F, 0.0F), SMOOTH));
    }

    private static KeyframeTrack untuckBackLeg() {
        return new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                new Keyframe(0.0F, posVec(0.0F, 0.0F, LYING_TUCK), LINEAR),
                new Keyframe(RISEN, posVec(0.0F, 0.0F, RISEN_TUCK), SMOOTH),
                new Keyframe(GET_UP, posVec(0.0F, 0.0F, 0.0F), SMOOTH));
    }
}
