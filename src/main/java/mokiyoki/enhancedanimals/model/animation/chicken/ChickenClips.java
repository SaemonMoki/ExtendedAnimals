package mokiyoki.enhancedanimals.model.animation.chicken;

import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.Measure;
import mokiyoki.enhancedanimals.model.animation.keyframe.AnimationChannel;
import mokiyoki.enhancedanimals.model.animation.keyframe.AnimationDefinition;
import mokiyoki.enhancedanimals.model.animation.keyframe.Keyframe;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeAnimations;

import static mokiyoki.enhancedanimals.model.animation.keyframe.AnimationChannel.Interpolations.CATMULLROM;
import static mokiyoki.enhancedanimals.model.animation.keyframe.AnimationChannel.Interpolations.LINEAR;
import static mokiyoki.enhancedanimals.model.animation.keyframe.AnimationChannel.Interpolations.SMOOTH;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeAnimations.degreeVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeAnimations.posVec;

public final class ChickenClips {
    private ChickenClips() {
    }

    public static AnimationDefinition sitDown() {
        return AnimationDefinition.Builder.withLength(2.5F)
                .addAnimation(Joint.BODY, new AnimationChannel(AnimationChannel.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.0F, rig -> posVec(0.0F, -rig.measure(Measure.SIT_DROP) * 0.35F, 0.0F), SMOOTH),
                        new Keyframe(2.5F, rig -> posVec(0.0F, -rig.measure(Measure.SIT_DROP), 0.0F), SMOOTH)))
                .addAnimation(Joint.BODY, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.0F, degreeVec(6.0F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(2.5F, rig -> KeyframeAnimations.radianVec(-rig.measure(Measure.BODY_ANGLE), 0.0F, 0.0F), SMOOTH)))
                .build();
    }

    public static AnimationDefinition crow() {
        return AnimationDefinition.Builder.withLength(6.0F)
                .addAnimation(Joint.BODY, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.0F, degreeVec(-34.0F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(4.5F, degreeVec(-34.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(6.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addAnimation(Joint.BODY, new AnimationChannel(AnimationChannel.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(1.0F, posVec(0.0F, 1.74F, 0.0F), SMOOTH),
                        new Keyframe(4.5F, posVec(0.0F, 1.74F, 0.0F), LINEAR),
                        new Keyframe(6.0F, posVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addAnimation(Joint.NECK, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.5F, degreeVec(25.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(3.0F, degreeVec(-15.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(3.5F, degreeVec(-17.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(5.0F, degreeVec(65.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(6.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addAnimation(Joint.NECK, new AnimationChannel(AnimationChannel.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.5F, posVec(0.0F, 2.0F, 0.0F), SMOOTH),
                        new Keyframe(5.0F, posVec(0.0F, 2.0F, 0.0F), LINEAR),
                        new Keyframe(6.0F, posVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addAnimation(Joint.HEAD, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(2.5F, degreeVec(-12.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(3.0F, degreeVec(10.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(3.5F, degreeVec(11.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(5.0F, degreeVec(-65.0F, 0.0F, 0.0F), CATMULLROM),
                        new Keyframe(6.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addAnimation(Joint.JAW, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(3.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(3.2F, degreeVec(23.0F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(4.0F, degreeVec(23.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(5.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addAnimation(Joint.BEAK, new AnimationChannel(AnimationChannel.Targets.ROTATION,
                        new Keyframe(0.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(3.0F, degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(3.2F, degreeVec(-4.6F, 0.0F, 0.0F), SMOOTH),
                        new Keyframe(4.0F, degreeVec(-4.6F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(5.0F, degreeVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .build();
    }
}
