package mokiyoki.enhancedanimals.model.animation.pig;

import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.keyframe.Keyframe;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeClip;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack;

import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.degreeVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.posVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.LINEAR;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.SMOOTH;

public class PigClips {
    private static final float KNEELING = 1.4F;
    private static final float LYING = 3.0F;

    public static KeyframeClip lieDown() {
        return KeyframeClip.Builder.withLength(LYING)
                .addTrack(PigJoint.FREE_LEGS, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(0.4F, posVec(1.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(PigJoint.ROOT, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(KNEELING, (body, into) -> posVec(into, 0.0F, -body.measurement(PigMeasurement.KNEEL_DROP), 0.0F), SMOOTH),
                        new Keyframe(LYING, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP), 0.0F), SMOOTH)))
                .addTrack(PigJoint.ROOT, new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(KNEELING, degreeVec(13.5F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(LYING, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(PigJoint.LEG_FRONT_LEFT, frontLegFold())
                .addTrack(PigJoint.LEG_FRONT_RIGHT, frontLegFold())
                .addTrack(PigJoint.LEG_BACK_LEFT, backLegFold())
                .addTrack(PigJoint.LEG_BACK_RIGHT, backLegFold())
                .build();
    }

    private static KeyframeTrack frontLegFold() {
        return new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                new Keyframe(KNEELING, degreeVec(54.0F, 0.0F, 0.0F), SMOOTH),
                new Keyframe(LYING, degreeVec(90.0F, 0.0F, 0.0F), SMOOTH));
    }

    private static KeyframeTrack backLegFold() {
        return new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                new Keyframe(KNEELING, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH),
                new Keyframe(LYING, degreeVec(-90.0F, 0.0F, 0.0F), SMOOTH));
    }
}
