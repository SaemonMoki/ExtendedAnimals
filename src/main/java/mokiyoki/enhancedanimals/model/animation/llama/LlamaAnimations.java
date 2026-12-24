package mokiyoki.enhancedanimals.model.animation.llama;

import mokiyoki.enhancedanimals.model.animation.AnimationRule;
import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.JointChain;
import mokiyoki.enhancedanimals.model.animation.StateMachine;
import mokiyoki.enhancedanimals.model.animation.moves.HeadBob;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedTurn;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedWalk;

import static mokiyoki.enhancedanimals.model.animation.llama.LlamaJoint.*;
import static mokiyoki.enhancedanimals.model.animation.llama.LlamaState.ASLEEP;
import static mokiyoki.enhancedanimals.model.animation.llama.LlamaState.GETTING_UP;
import static mokiyoki.enhancedanimals.model.animation.llama.LlamaState.STANDING;

public class LlamaAnimations {
    private static final float LIMB_SWING_SCALE = 2.3F;

    private static StateMachine<LlamaRig> states() {
        return StateMachine.<LlamaRig, LlamaState>startIn(STANDING)
                .from(STANDING).to(ASLEEP).when((body, status) -> body.sleeping && !status.isMoving()).after(0.5F, 10.0F)
                .from(ASLEEP).to(STANDING).when((body, status) -> (!body.sleeping || status.isMoving()) && status.secondsInState() < LlamaClips.LYING)
                .from(ASLEEP).to(GETTING_UP).when((body, status) -> !body.sleeping || status.isMoving())
                .from(GETTING_UP).to(STANDING).when((body, status) -> status.secondsInState() > LlamaClips.GET_UP)
                .build();
    }

    public static Animator<LlamaRig> build() {
        QuadrupedWalk<LlamaRig> walk = QuadrupedWalk.<LlamaRig>create(ROOT, FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT)
                .gait(QuadrupedWalk.Gait.WALK).stride(0.45F).lift(0.25F).bodyPitch(0.04F).bodyRoll(0.05F);

        QuadrupedTurn<LlamaRig> turn = QuadrupedTurn.<LlamaRig>create(FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT);

        JointChain neck = JointChain.of(NECK, HEAD).shares(0.75F, 0.25F);

        return Animator.<LlamaRig>builder("llama")
                .limbSwingScale(LIMB_SWING_SCALE)
                .states(states())

                .rule(AnimationRule.of("walk", walk)
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(STANDING)
                        .fade(0.15F, 0.4F))

                .rule(AnimationRule.of("turn", turn)
                        .playWhile((body, status) -> status.isTurning(0.25F))
                        .allowOnlyIn(STANDING)
                        .addOnTop()
                        .fade(0.15F, 0.3F))

                .rule(AnimationRule.of("look", LlamaMoves::lookAround)
                        .playWhile((body, status) -> status.isLooking())
                        .allowOnlyIn(STANDING)
                        .fade(0.4F, 0.8F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("graze", LlamaMoves::graze)
                        .startWhen((body, status) -> body.grazing)
                        .allowOnlyIn(STANDING)
                        .forSeconds(4.5F)
                        .fade(0.4F, 0.8F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("walkHead", HeadBob.following(walk, neck).dip(0.05F))
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(STANDING)
                        .addOnTop()
                        .fade(0.3F, 0.5F))

                .rule(AnimationRule.of("earTwitch", LlamaMoves::twitchEar)
                        .startEvery(1.5F, 31.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(STANDING)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .rule(AnimationRule.of("sleepEarTwitch", LlamaMoves::twitchEar)
                        .startEvery(1.5F, 61.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(ASLEEP)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .rule(AnimationRule.<LlamaRig>clip("lieDown", LlamaClips.lieDown())
                        .playWhileIn(ASLEEP)
                        .fade(0.3F, 0.6F))

                .rule(AnimationRule.<LlamaRig>clip("getUp", LlamaClips.getUp())
                        .playWhileIn(GETTING_UP)
                        .randomlyMirrored()
                        .fade(0.2F, 0.2F))

                .rule(AnimationRule.of("restHead", LlamaMoves::restHead)
                        .playWhileIn(ASLEEP)
                        .fade(0.5F, 1.0F))

                .build();
    }
}
