package mokiyoki.enhancedanimals.model.animation.pig;

import mokiyoki.enhancedanimals.entity.EnhancedPig;
import mokiyoki.enhancedanimals.model.animation.AnimationRule;
import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.JointChain;
import mokiyoki.enhancedanimals.model.animation.StateMachine;
import mokiyoki.enhancedanimals.model.animation.moves.HeadBob;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedTurn;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedWalk;

import static mokiyoki.enhancedanimals.model.animation.pig.PigJoint.*;
import static mokiyoki.enhancedanimals.model.animation.pig.PigState.ASLEEP;
import static mokiyoki.enhancedanimals.model.animation.pig.PigState.ASLEEP_ON_SIDE;
import static mokiyoki.enhancedanimals.model.animation.pig.PigState.LYING_IN_MUD;
import static mokiyoki.enhancedanimals.model.animation.pig.PigState.STANDING;
import static mokiyoki.enhancedanimals.model.animation.pig.PigState.WALLOWING;

public class PigAnimations {
    private static final float ROLL_BACK_SECONDS = 1.2F;

    private static StateMachine<PigRig> states() {
        return StateMachine.<PigRig, PigState>startIn(STANDING)
                .from(STANDING).to(LYING_IN_MUD).when((body, status) -> body.wallowing)
                .from(LYING_IN_MUD).to(WALLOWING).when((body, status) -> body.wallowing && !status.isMoving()).after(EnhancedPig.WALLOW_LIE_DOWN_SECONDS)
                .from(WALLOWING).to(LYING_IN_MUD).when((body, status) -> !body.wallowing || status.isMoving())
                .from(LYING_IN_MUD).to(STANDING).when((body, status) -> (!body.wallowing || status.isMoving()) && status.secondsInState() > ROLL_BACK_SECONDS)
                .from(STANDING).to(ASLEEP).when((body, status) -> body.sleeping && !status.isMoving()).after(0.5F, 4.0F)
                .from(ASLEEP).to(ASLEEP_ON_SIDE).when((body, status) -> body.sleeping && !status.isMoving()).after(4.0F, 10.0F)
                .from(ASLEEP_ON_SIDE).to(ASLEEP).when((body, status) -> !body.sleeping || status.isMoving())
                .from(ASLEEP).to(STANDING).when((body, status) -> (!body.sleeping || status.isMoving()) && status.secondsInState() > ROLL_BACK_SECONDS)
                .build();
    }

    public static Animator<PigRig> build() {
        QuadrupedWalk<PigRig> walk = QuadrupedWalk.<PigRig>create(ROOT, FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT)
                .gait(QuadrupedWalk.Gait.WALK).stride(0.5F).lift(0.25F).bodyPitch(0.04F).bodyRoll(0.05F);

        QuadrupedTurn<PigRig> turn = QuadrupedTurn.<PigRig>create(FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT);

        JointChain neck = JointChain.of(NECK, HEAD).shares(0.75F, 0.25F);

        return Animator.<PigRig>builder("pig")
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

                .rule(AnimationRule.of("look", PigMoves::lookAround)
                        .playWhile((body, status) -> status.isLooking())
                        .allowOnlyIn(STANDING)
                        .fade(0.4F, 0.8F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("graze", PigMoves::graze)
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

                .rule(AnimationRule.of("earTwitch", PigMoves::twitchEar)
                        .startEvery(1.5F, 31.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(STANDING)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .rule(AnimationRule.of("sleepEarTwitch", PigMoves::twitchEar)
                        .startEvery(1.5F, 61.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(ASLEEP, ASLEEP_ON_SIDE)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .rule(AnimationRule.<PigRig>clip("lieDown", PigClips.lieDown())
                        .playWhileIn(ASLEEP, ASLEEP_ON_SIDE, LYING_IN_MUD, WALLOWING)
                        .fade(0.3F, 1.5F))

                .rule(AnimationRule.of("lieOnSide", PigMoves::lieOnSide)
                        .playWhileIn(ASLEEP_ON_SIDE)
                        .fade(1.5F, ROLL_BACK_SECONDS))

                .rule(AnimationRule.of("wallow", PigMoves::wallow)
                        .playWhileIn(WALLOWING)
                        .fade(EnhancedPig.WALLOW_ROLL_SECONDS, ROLL_BACK_SECONDS))

                .rule(AnimationRule.of("mudShake", PigMoves::shakeOffMud)
                        .startWhen((body, status) -> body.shakingOffMud)
                        .forSeconds(EnhancedPig.MUD_SHAKE_SECONDS)
                        .allowOnlyIn(STANDING)
                        .addOnTop()
                        .fade(0.15F, 0.3F))

                .build();
    }
}
