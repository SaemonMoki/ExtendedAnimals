package mokiyoki.enhancedanimals.model.animation.llama;

import mokiyoki.enhancedanimals.model.animation.CommonMeasurement;
import mokiyoki.enhancedanimals.model.animation.Joint;
import mokiyoki.enhancedanimals.model.animation.keyframe.Keyframe;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeClip;
import mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack;
import net.minecraft.util.Mth;

import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.posVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.ClipPlayer.radianVec;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.LINEAR;
import static mokiyoki.enhancedanimals.model.animation.keyframe.KeyframeTrack.Interpolations.SMOOTH;

public class LlamaClips {
    public static final float LYING = 2.8F;
    public static final float GET_UP = 2.3F;
    private static final float KNEELING = 1.2F;
    private static final float RISEN = 0.7F;
    private static final float STEPPED = 1.2F;
    private static final float BODY_UP = 2.0F;
    private static final float HP = Mth.HALF_PI;

    private static final float[] LIE_TIMES = {0.0F, KNEELING, LYING};
    private static final float[] GET_UP_TIMES = {0.0F, RISEN, GET_UP};

    public static KeyframeClip lieDown() {
        return KeyframeClip.Builder.withLength(LYING)
                .addTrack(LlamaJoint.FREE_LEGS, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(0.4F, posVec(1.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(LlamaJoint.ROOT, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(0.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(KNEELING, (body, into) -> posVec(into, 0.0F, -body.measurement(LlamaMeasurement.KNEEL_DROP), 0.0F), SMOOTH),
                        new Keyframe(LYING, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP), 0.0F), SMOOTH)))
                .addTrack(LlamaJoint.ROOT, rotation(LIE_TIMES, 0.0F, 0.3F, 0.0F))
                .addTrack(LlamaJoint.UPPER_LEG_FRONT_LEFT, rotation(LIE_TIMES, 0.0F, -0.3F, -0.7F))
                .addTrack(LlamaJoint.UPPER_LEG_FRONT_RIGHT, rotation(LIE_TIMES, 0.0F, -0.3F, -0.7F))
                .addTrack(LlamaJoint.LOWER_LEG_FRONT_LEFT, rotation(LIE_TIMES, 0.0F, 1.0F, 1.7F))
                .addTrack(LlamaJoint.LOWER_LEG_FRONT_RIGHT, rotation(LIE_TIMES, 0.0F, 1.0F, 1.7F))
                .addTrack(LlamaJoint.TOE_FRONT_LEFT, rotation(LIE_TIMES, 0.0F, 0.5F, 0.85F))
                .addTrack(LlamaJoint.TOE_FRONT_RIGHT, rotation(LIE_TIMES, 0.0F, 0.5F, 0.85F))
                .addTrack(LlamaJoint.UPPER_LEG_BACK_LEFT, rotation(LIE_TIMES, 0.0F, -0.3F, -1.3F))
                .addTrack(LlamaJoint.UPPER_LEG_BACK_RIGHT, rotation(LIE_TIMES, 0.0F, -0.3F, -1.3F))
                .addTrack(LlamaJoint.LOWER_LEG_BACK_LEFT, rotation(LIE_TIMES, 0.0F, 0.0F, 0.3F))
                .addTrack(LlamaJoint.LOWER_LEG_BACK_RIGHT, rotation(LIE_TIMES, 0.0F, 0.0F, 0.3F))
                .addTrack(LlamaJoint.TOE_BACK_LEFT, rotation(LIE_TIMES, 0.0F, 0.0F, 1.05F))
                .addTrack(LlamaJoint.TOE_BACK_RIGHT, rotation(LIE_TIMES, 0.0F, 0.0F, 1.05F))
                .addTrack(LlamaJoint.UPPER_LEG_BACK_LEFT, position(LIE_TIMES, 0.0F, 0.0F, 0.0F, 0.0F, 0.47F, 2.83F))
                .addTrack(LlamaJoint.UPPER_LEG_BACK_RIGHT, position(LIE_TIMES, 0.0F, 0.0F, 0.0F, 0.0F, 0.47F, 2.83F))
                .addTrack(LlamaJoint.LOWER_LEG_BACK_LEFT, position(LIE_TIMES, 0.0F, 0.0F, 0.0F, 0.0F, 5.18F, 1.41F))
                .addTrack(LlamaJoint.LOWER_LEG_BACK_RIGHT, position(LIE_TIMES, 0.0F, 0.0F, 0.0F, 0.0F, 5.18F, 1.41F))
                .build();
    }

    public static KeyframeClip getUp() {
        return KeyframeClip.Builder.withLength(GET_UP)
                .addTrack(LlamaJoint.FREE_LEGS, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, posVec(1.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(BODY_UP, posVec(1.0F, 0.0F, 0.0F), LINEAR),
                        new Keyframe(GET_UP, posVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(LlamaJoint.ROOT, new KeyframeTrack(KeyframeTrack.Targets.POSITION,
                        new Keyframe(0.0F, (body, into) -> posVec(into, 0.0F, -body.measurement(CommonMeasurement.SIT_DROP), 0.0F), LINEAR),
                        new Keyframe(RISEN, (body, into) -> posVec(into, 0.0F, -body.measurement(LlamaMeasurement.RISE_DROP), 0.0F), SMOOTH),
                        new Keyframe(STEPPED, (body, into) -> posVec(into, 0.0F, -body.measurement(LlamaMeasurement.RISE_DROP), 0.0F), LINEAR),
                        new Keyframe(BODY_UP, posVec(0.0F, 0.0F, 0.0F), SMOOTH)))
                .addTrack(LlamaJoint.ROOT, rotation(new float[]{0.0F, RISEN, STEPPED, BODY_UP}, 0.0F, -0.1F, -0.1F, 0.0F))
                .addTrack(LlamaJoint.UPPER_LEG_FRONT_LEFT, rotation(new float[]{0.0F, RISEN, STEPPED, GET_UP}, -0.7F, 0.1F, -0.9F, 0.0F))
                .addTrack(LlamaJoint.UPPER_LEG_FRONT_RIGHT, rotation(new float[]{0.0F, RISEN, STEPPED, GET_UP}, -0.7F, 0.1F, 0.1F, 0.0F))
                .addTrack(LlamaJoint.LOWER_LEG_FRONT_LEFT, rotation(new float[]{0.0F, RISEN, BODY_UP, GET_UP}, 1.7F, 0.9F, 0.9F, 0.0F))
                .addTrack(LlamaJoint.LOWER_LEG_FRONT_RIGHT, rotation(new float[]{0.0F, RISEN, BODY_UP, GET_UP}, 1.7F, 0.9F, 0.9F, 0.0F))
                .addTrack(LlamaJoint.TOE_FRONT_LEFT, rotation(new float[]{0.0F, RISEN, BODY_UP, GET_UP}, 0.85F, 0.45F, 0.45F, 0.0F))
                .addTrack(LlamaJoint.TOE_FRONT_RIGHT, rotation(new float[]{0.0F, RISEN, BODY_UP, GET_UP}, 0.85F, 0.45F, 0.45F, 0.0F))
                .addTrack(LlamaJoint.UPPER_LEG_BACK_LEFT, rotation(GET_UP_TIMES, -1.3F, -0.87F, 0.0F))
                .addTrack(LlamaJoint.UPPER_LEG_BACK_RIGHT, rotation(GET_UP_TIMES, -1.3F, -0.87F, 0.0F))
                .addTrack(LlamaJoint.LOWER_LEG_BACK_LEFT, rotation(GET_UP_TIMES, 0.3F, 0.2F, 0.0F))
                .addTrack(LlamaJoint.LOWER_LEG_BACK_RIGHT, rotation(GET_UP_TIMES, 0.3F, 0.2F, 0.0F))
                .addTrack(LlamaJoint.TOE_BACK_LEFT, rotation(GET_UP_TIMES, 1.05F, 0.7F, 0.0F))
                .addTrack(LlamaJoint.TOE_BACK_RIGHT, rotation(GET_UP_TIMES, 1.05F, 0.7F, 0.0F))
                .addTrack(LlamaJoint.UPPER_LEG_BACK_LEFT, position(GET_UP_TIMES, 0.47F, 2.83F, 0.31F, 1.88F, 0.0F, 0.0F))
                .addTrack(LlamaJoint.UPPER_LEG_BACK_RIGHT, position(GET_UP_TIMES, 0.47F, 2.83F, 0.31F, 1.88F, 0.0F, 0.0F))
                .addTrack(LlamaJoint.LOWER_LEG_BACK_LEFT, position(GET_UP_TIMES, 5.18F, 1.41F, 3.46F, 0.94F, 0.0F, 0.0F))
                .addTrack(LlamaJoint.LOWER_LEG_BACK_RIGHT, position(GET_UP_TIMES, 5.18F, 1.41F, 3.46F, 0.94F, 0.0F, 0.0F))
                .build();
    }

    private static KeyframeTrack rotation(float[] times, float... halfPis) {
        Keyframe[] frames = new Keyframe[times.length];
        for (int i = 0; i < times.length; i++) {
            frames[i] = new Keyframe(times[i], radianVec(HP * halfPis[i], 0.0F, 0.0F), i == 0 ? LINEAR : SMOOTH);
        }
        return new KeyframeTrack(KeyframeTrack.Targets.ROTATION, frames);
    }

    private static KeyframeTrack position(float[] times, float... upAndBack) {
        Keyframe[] frames = new Keyframe[times.length];
        for (int i = 0; i < times.length; i++) {
            frames[i] = new Keyframe(times[i], posVec(0.0F, upAndBack[i * 2], upAndBack[i * 2 + 1]), i == 0 ? LINEAR : SMOOTH);
        }
        return new KeyframeTrack(KeyframeTrack.Targets.POSITION, frames);
    }
}
