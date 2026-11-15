package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.BodyMeasure;
import mokiyoki.enhancedanimals.model.animation.keyframe.AnimationChannel;
import mokiyoki.enhancedanimals.model.animation.keyframe.AnimationDefinition;
import mokiyoki.enhancedanimals.model.animation.keyframe.Keyframe;

import static mokiyoki.enhancedanimals.model.animation.keyframe.AnimationChannel.Interpolations.CATMULLROM;
import static mokiyoki.enhancedanimals.model.animation.keyframe.AnimationChannel.Interpolations.LINEAR;
import static mokiyoki.enhancedanimals.model.animation.keyframe.AnimationChannel.Interpolations.SMOOTH;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeAnimations.degreeVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeAnimations.posVec;

public final class CowClips {
    private CowClips() {
    }

    public static AnimationDefinition lieDown() {
        return AnimationDefinition.Builder.withLength(3.0F)
                .addAnimation(CowJoint.ROOT, new AnimationChannel(AnimationChannel.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.2F, rig -> posVec(0.0F, -rig.measure(BodyMeasure.SIT_DROP) * 0.4F, 0.0F), SMOOTH),
                        new Keyframe(3.0F, rig -> posVec(0.0F, -rig.measure(BodyMeasure.SIT_DROP), 0.0F), SMOOTH)))
                .addAnimation(CowJoint.FOOT_TARGET_FRONT_LEFT, tuck(0.0F, 1.2F, 0.45F))
                .addAnimation(CowJoint.FOOT_TARGET_FRONT_RIGHT, tuck(0.1F, 1.3F, 0.45F))
                .addAnimation(CowJoint.FOOT_TARGET_BACK_LEFT, tuck(1.2F, 3.0F, -0.45F))
                .addAnimation(CowJoint.FOOT_TARGET_BACK_RIGHT, tuck(1.3F, 3.0F, -0.45F))
                .build();
    }

    private static AnimationChannel tuck(float start, float end, float legLengthsBack) {
        float middle = (start + end) * 0.5F;
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
                new Keyframe(start, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                new Keyframe(middle, rig -> posVec(0.0F, rig.measure(BodyMeasure.LEG_LENGTH) * 0.15F, rig.measure(BodyMeasure.LEG_LENGTH) * legLengthsBack * 0.5F), SMOOTH),
                new Keyframe(end, rig -> posVec(0.0F, 0.0F, rig.measure(BodyMeasure.LEG_LENGTH) * legLengthsBack), SMOOTH));
    }

    public static AnimationDefinition tailSwish() {
        return AnimationDefinition.Builder.withLength(1.6F)
                .addAnimation(CowJoint.TAIL_BASE, swish(31.4F, -78.5F, 47.1F))
                .addAnimation(CowJoint.TAIL_MID, swish(3.9F, -31.4F, 70.7F))
                .addAnimation(CowJoint.TAIL, swish(23.6F, -39.3F, 70.7F))
                .addAnimation(CowJoint.TAIL_TIP, swish(27.5F, -35.3F, 51.0F))
                .build();
    }

    private static AnimationChannel swish(float windUp, float flick, float followThrough) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
                new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                new Keyframe(0.25F, degreeVec(0.0F, 0.0F, windUp), CATMULLROM),
                new Keyframe(0.75F, degreeVec(0.0F, 0.0F, flick), CATMULLROM),
                new Keyframe(1.25F, degreeVec(0.0F, 0.0F, followThrough), CATMULLROM),
                new Keyframe(1.6F, degreeVec(0.0F, 0.0F, 0.0F), CATMULLROM));
    }
}
