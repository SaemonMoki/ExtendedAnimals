package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.entity.EnhancedCow;
import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.AnimationRule;
import mokiyoki.enhancedanimals.model.animation.JointChain;
import mokiyoki.enhancedanimals.model.animation.StateMachine;
import mokiyoki.enhancedanimals.model.animation.moves.EarBounce;
import mokiyoki.enhancedanimals.model.animation.moves.HeadBob;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedTurn;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedWalk;

import static mokiyoki.enhancedanimals.model.animation.cow.CowJoint.*;
import static mokiyoki.enhancedanimals.model.animation.cow.CowState.ASLEEP;
import static mokiyoki.enhancedanimals.model.animation.cow.CowState.RUNNING;
import static mokiyoki.enhancedanimals.model.animation.cow.CowState.STANDING;

public class CowAnimations {
    private static final float START_RUNNING_SPEED = 0.16F;
    private static final float STOP_RUNNING_SPEED = 0.12F;

    private static StateMachine<CowRig> states() {
        return StateMachine.<CowRig, CowState>startIn(STANDING)
                .from(STANDING).to(RUNNING).when((body, status) -> status.groundSpeed() > START_RUNNING_SPEED).after(0.15F)
                .from(RUNNING).to(STANDING).when((body, status) -> status.groundSpeed() < STOP_RUNNING_SPEED).after(0.25F)
                .from(STANDING).to(ASLEEP).when((body, status) -> body.sleeping && !status.isMoving()).after(0.5F, 10.0F)
                .from(ASLEEP).to(STANDING).when((body, status) -> !body.sleeping || status.isMoving())
                .build();
    }

    public static Animator<CowRig> build() {
        QuadrupedWalk<CowRig> walk = QuadrupedWalk.<CowRig>create(ROOT, FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT)
                .gait(QuadrupedWalk.Gait.WALK).stride(0.45F).lift(0.25F).bodyPitch(0.05F).bodyRoll(0.07F);

        QuadrupedWalk<CowRig> gallop = QuadrupedWalk.<CowRig>create(ROOT, FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT)
                .gait(QuadrupedWalk.Gait.GALLOP).stride(0.65F).lift(0.45F).crouch(0.14F).bodyBob(0.03F)
                .bodyPitch(-0.05F).rumpLift(0.06F).bodyRoll(0.09F).fullStrideAt(0.7F);

        QuadrupedTurn<CowRig> turn = QuadrupedTurn.<CowRig>create(FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT);

        JointChain neck = JointChain.of(NECK, HEAD).shares(0.75F, 0.25F);

        return Animator.<CowRig>builder("cow")
                .states(states())

                .rule(AnimationRule.of("walk", walk)
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(STANDING)
                        .fade(0.15F, 0.4F))

                .rule(AnimationRule.of("gallop", gallop)
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(RUNNING)
                        .fade(0.3F, 0.3F))

                .rule(AnimationRule.of("turn", turn)
                        .playWhile((body, status) -> status.isTurning(0.25F))
                        .allowOnlyIn(STANDING)
                        .addOnTop()
                        .fade(0.15F, 0.3F))

                //Leave this out until we decide if to use knee bends for walk/run/gallop
//                .rule(AnimationRule.<CowRig>of("gallopKnees", (body, status, play, pose) -> CowRig.bendKnees(pose, 1.0F))
//                        .playWhileIn(RUNNING)
//                        .fade(0.3F, 0.4F))

                .rule(AnimationRule.of("gallopTail", CowMoves::gallopTail)
                        .playWhileIn(RUNNING)
                        .fade(0.4F, 0.6F))

                .rule(AnimationRule.of("walkTail", CowMoves::walkTail)
                        .playWhile((body, status) -> status.isMoving())
                        .allowOnlyIn(STANDING)
                        .fade(0.2F, 0.5F))

                .rule(AnimationRule.of("look", CowMoves::lookAround)
                        .playWhile((body, status) -> status.isLooking())
                        .allowOnlyIn(STANDING, RUNNING)
                        .fade(0.4F, 0.8F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("graze", CowMoves::graze)
                        .startWhen((body, status) -> body.grazing)
                        .allowOnlyIn(STANDING)
                        .forSeconds(4.5F)
                        .fade(0.4F, 0.8F)
                        .smoothed(3.0F))

                .rule(AnimationRule.of("earTwitch", CowMoves::twitchEar)
                        .startEvery(1.5F, 31.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(STANDING)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .rule(AnimationRule.of("sleepEarTwitch", CowMoves::twitchEar)
                        .startEvery(1.5F, 61.5F)
                        .forSeconds(1.5F)
                        .allowOnlyIn(ASLEEP)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .rule(AnimationRule.of("walkEars", EarBounce.following(walk, EAR_LEFT, EAR_RIGHT))
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(STANDING)
                        .addOnTop()
                        .fade(0.15F, 0.4F))

                .rule(AnimationRule.of("walkHead", HeadBob.following(walk, neck))
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(STANDING)
                        .addOnTop()
                        .fade(0.3F, 0.5F))

                .rule(AnimationRule.of("gallopEars", EarBounce.following(gallop, EAR_LEFT, EAR_RIGHT).bounce(3.2F))
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(RUNNING)
                        .addOnTop()
                        .fade(0.3F, 0.4F))

                .rule(AnimationRule.of("gallopHead", HeadBob.following(gallop, neck).dip(0.15F).nod(2.4F))
                        .playWhile((body, status) -> status.isMoving() || status.limbSwingAmount() > 0.01F)
                        .allowOnlyIn(RUNNING)
                        .addOnTop()
                        .fade(0.3F, 0.5F))

                .rule(AnimationRule.of("flyShake", CowMoves::shakeOffFlies)
                        .startEvery(25.0F, 90.0F)
                        .forSeconds(CowMoves.FLY_SHAKE_SECONDS)
                        .allowOnlyIn(STANDING)
                        .allowOnlyWhen((body, status) -> !status.isMoving() && !body.grazing)
                        .addOnTop()
                        .fade(0.2F, 0.3F))

                .rule(AnimationRule.of("pat", CowMoves::enjoyPat)
                        .startWhen((body, status) -> body.patted)
                        .forSeconds(EnhancedCow.PAT_SECONDS)
                        .allowOnlyIn(STANDING)
                        .addOnTop()
                        .fade(0.2F, 0.4F))

                .rule(AnimationRule.<CowRig>clip("tailSwish", CowClips.tailSwish())
                        .startEvery(4.0F, 30.0F)
                        .randomlyMirrored()
                        .allowOnlyIn(STANDING)
                        .fade(0.1F, 0.2F))

                .rule(AnimationRule.<CowRig>clip("lieDown", CowClips.lieDown())
                        .playWhileIn(ASLEEP)
                        .fade(0.3F, 1.5F))

                .rule(AnimationRule.of("restHead", CowMoves::restHead)
                        .playWhileIn(ASLEEP)
                        .fade(2.5F, 1.0F))

                .build();
    }
}
