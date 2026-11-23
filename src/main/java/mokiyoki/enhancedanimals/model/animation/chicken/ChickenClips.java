package mokiyoki.enhancedanimals.model.animation.chicken;

import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeClip;
import mokiyoki.enhancedanimals.model.animation.keyframe.Keyframe;
import mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer;

import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.CATMULLROM;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.LINEAR;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.SMOOTH;
import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.degreeVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.posVec;

public final class ChickenClips {
    private ChickenClips() {
    }

    public static KeyframeClip sitDown() {
        return KeyframeClip.Builder.withLength(2.5F)
                .addTrack(ChickenJoint.BODY, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.0F, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP) * 0.35F, 0.0F), SMOOTH),
                        new Keyframe(2.5F, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP), 0.0F), SMOOTH)))
                .addTrack(ChickenJoint.BODY, new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.0F, degreeVec(6.0F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(2.5F, (body, into) -> ClipPlayer.radianVec(into, -body.measurement(ChickenMeasurement.BODY_ANGLE), 0.0F, 0.0F), SMOOTH)))
                .build();
    }

    public static KeyframeClip crow() {
        return KeyframeClip.Builder.withLength(6.0F)
                .addTrack(ChickenJoint.BODY, new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.0F, degreeVec(-34.0F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(4.5F, degreeVec(-34.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(6.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(ChickenJoint.BODY, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.0F, posVec(0.0F, 1.74F, 0.0F), SMOOTH),
                        new Keyframe(4.5F, posVec(0.0F, 1.74F, 0.0F), LINEAR),
                        new Keyframe(6.0F, posVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(ChickenJoint.NECK, new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.5F, degreeVec(25.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(3.0F, degreeVec(-15.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(3.5F, degreeVec(-17.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(5.0F, degreeVec(65.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(6.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(ChickenJoint.NECK, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.5F, posVec(0.0F, 2.0F, 0.0F), SMOOTH),
                        new Keyframe(5.0F, posVec(0.0F, 2.0F, 0.0F), LINEAR),
                        new Keyframe(6.0F, posVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(ChickenJoint.HEAD, new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.5F, degreeVec(-12.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(3.0F, degreeVec(10.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(3.5F, degreeVec(11.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(5.0F, degreeVec(-65.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(6.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(ChickenJoint.JAW, new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(3.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(3.2F, degreeVec(23.0F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(4.0F, degreeVec(23.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(5.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(ChickenJoint.BEAK, new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(3.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(3.2F, degreeVec(-4.6F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(4.0F, degreeVec(-4.6F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(5.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .build();
    }
}
