package mokiyoki.enhancedanimals.model.animation.sheep;

import mokiyoki.enhancedanimals.model.animation.AnimationRule;
import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.JointChain;
import mokiyoki.enhancedanimals.model.animation.StateMachine;
import mokiyoki.enhancedanimals.model.animation.moves.HeadBob;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedTurn;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedWalk;

import static mokiyoki.enhancedanimals.model.animation.sheep.SheepJoint.*;
import static mokiyoki.enhancedanimals.model.animation.sheep.SheepState.ASLEEP;
import static mokiyoki.enhancedanimals.model.animation.sheep.SheepState.GETTING_UP;
import static mokiyoki.enhancedanimals.model.animation.sheep.SheepState.STANDING;

public class SheepAnimations {

    private static StateMachine<SheepRig> states() {
        return StateMachine.<SheepRig, SheepState>startIn(STANDING)
                .from(STANDING).to(ASLEEP).when((body, status) -> body.sleeping && !status.isMoving()).after(0.5F, 10.0F)
                .from(ASLEEP).to(STANDING).when((body, status) -> (!body.sleeping || status.isMoving()) && status.secondsInState() < SheepClips.LYING)
                .from(ASLEEP).to(GETTING_UP).when((body, status) -> !body.sleeping || status.isMoving())
                .from(GETTING_UP).to(STANDING).when((body, status) -> status.secondsInState() > SheepClips.GET_UP)
                .build();
    }

    public static Animator<SheepRig> build() {
        QuadrupedWalk<SheepRig> walk = QuadrupedWalk.<SheepRig>create(ROOT, FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT)
                .gait(QuadrupedWalk.Gait.WALK).stride(0.45F).lift(0.25F).bodyPitch(0.04F).bodyRoll(0.06F);

        QuadrupedTurn<SheepRig> turn = QuadrupedTurn.<SheepRig>create(FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT);

        JointChain neck = JointChain.of(NECK, HEAD).shares(0.75F, 0.25F);

        return Animator.<SheepRig>builder("sheep")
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

                .rule(AnimationRule.of("walkTail", SheepMoves::walkTail)
                        .playWhile((body, status) -> status.isMoving())
                        .allowOnlyIn(STANDING)
                        .fade(0.2F, 0.5F))

                .rule(AnimationRule.of("look", SheepMoves::lookAround)
                        .playWhile((body, status) -> status.isLooking())
                        .allowOnlyIn(STANDING)
                        .fade(0.4F, 0.8F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("graze", SheepMoves::graze)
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

                .rule(AnimationRule.of("earTwitch", SheepMoves::twitchEar)
                        .startEvery(1.5F, 31.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(STANDING)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .rule(AnimationRule.of("sleepEarTwitch", SheepMoves::twitchEar)
                        .startEvery(1.5F, 61.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(ASLEEP)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .rule(AnimationRule.of("tailWiggle", SheepMoves::wiggleTail)
                        .startEvery(1.5F, 31.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(STANDING)
                        .fade(0.15F, 0.3F))

                .rule(AnimationRule.<SheepRig>clip("lieDown", SheepClips.lieDown())
                        .playWhileIn(ASLEEP)
                        .fade(0.3F, 0.6F))

                .rule(AnimationRule.<SheepRig>clip("getUp", SheepClips.getUp())
                        .playWhileIn(GETTING_UP)
                        .fade(0.2F, 0.2F))

                .rule(AnimationRule.of("restHead", SheepMoves::restHead)
                        .playWhileIn(ASLEEP)
                        .fade(0.5F, 1.0F))

                .build();
    }
}
