package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeClip;
import mokiyoki.enhancedanimals.model.animation.keyframe.Keyframe;

import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.CATMULLROM;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.LINEAR;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.SMOOTH;
import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.degreeVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.posVec;

public final class CowClips {
    private CowClips() {
    }

    private static final float[] SETTLE_TIMES = {0.0F, 0.15F, 0.3F, 0.5F, 0.75F, 1.0F, 1.5F, 2.0F};
    private static final float SETTLE_TIME_CONSTANT = 0.325F;

    public static KeyframeClip lieDown() {
        return KeyframeClip.Builder.withLength(2.0F)
                .addTrack(CowJoint.ROOT, settle(KeyframeTrack.Targets.POSITION, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP), 0.0F)))
                .addTrack(CowJoint.UPPER_LEG_FRONT_LEFT, settle(KeyframeTrack.Targets.ROTATION, Keyframe.Value.constant(degreeVec(90.0F, 0.0F, 0.0F))))
                .addTrack(CowJoint.UPPER_LEG_FRONT_RIGHT, settle(KeyframeTrack.Targets.ROTATION, Keyframe.Value.constant(degreeVec(90.0F, 0.0F, 0.0F))))
                .addTrack(CowJoint.UPPER_LEG_BACK_LEFT, settle(KeyframeTrack.Targets.ROTATION, Keyframe.Value.constant(degreeVec(-90.0F, 0.0F, 0.0F))))
                .addTrack(CowJoint.UPPER_LEG_BACK_RIGHT, settle(KeyframeTrack.Targets.ROTATION, Keyframe.Value.constant(degreeVec(-90.0F, 0.0F, 0.0F))))
                .addTrack(CowJoint.UPPER_LEG_FRONT_LEFT, settle(KeyframeTrack.Targets.POSITION, Keyframe.Value.constant(posVec(0.0F, -3.0F, 0.0F))))
                .addTrack(CowJoint.UPPER_LEG_FRONT_RIGHT, settle(KeyframeTrack.Targets.POSITION, Keyframe.Value.constant(posVec(0.0F, -3.0F, 0.0F))))
                .addTrack(CowJoint.UPPER_LEG_BACK_LEFT, settle(KeyframeTrack.Targets.POSITION, Keyframe.Value.constant(posVec(0.0F, 0.0F, 3.0F))))
                .addTrack(CowJoint.UPPER_LEG_BACK_RIGHT, settle(KeyframeTrack.Targets.POSITION, Keyframe.Value.constant(posVec(0.0F, 0.0F, 3.0F))))
                .build();
    }

    private static KeyframeTrack settle(KeyframeTrack.Target target, Keyframe.Value end) {
        Keyframe[] frames = new Keyframe[SETTLE_TIMES.length];
        for (int i = 0; i < SETTLE_TIMES.length; i++) {
            float time = SETTLE_TIMES[i];
            float reached = i == SETTLE_TIMES.length - 1 ? 1.0F : 1.0F - (float) Math.exp(-time / SETTLE_TIME_CONSTANT);
            frames[i] = new Keyframe(time, (body, into) -> {
                end.resolve(body, into);
                into.mul(reached);
                return into;
            }, LINEAR);
        }
        return new KeyframeTrack(target, frames);
    }

    public static KeyframeClip tailSwish() {
        return KeyframeClip.Builder.withLength(1.6F)
                .addTrack(CowJoint.TAIL_BASE, swish(31.4F, -78.5F, 47.1F))
                .addTrack(CowJoint.TAIL_MID, swish(3.9F, -31.4F, 70.7F))
                .addTrack(CowJoint.TAIL, swish(23.6F, -39.3F, 70.7F))
                .addTrack(CowJoint.TAIL_TIP, swish(27.5F, -35.3F, 51.0F))
                .build();
    }

    private static KeyframeTrack swish(float windUp, float flick, float followThrough) {
        return new KeyframeTrack(KeyframeTrack.Targets.ROTATION,
                new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                new Keyframe(0.25F, degreeVec(0.0F, 0.0F, windUp), CATMULLROM),
                new Keyframe(0.75F, degreeVec(0.0F, 0.0F, flick), CATMULLROM),
                new Keyframe(1.25F, degreeVec(0.0F, 0.0F, followThrough), CATMULLROM),
                new Keyframe(1.6F, degreeVec(0.0F, 0.0F, 0.0F), CATMULLROM));
    }
}
