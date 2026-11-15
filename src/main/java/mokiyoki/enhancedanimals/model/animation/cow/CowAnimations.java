package mokiyoki.enhancedanimals.model.animation.cow;

import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.Layer;
import mokiyoki.enhancedanimals.model.animation.StateMachine;
import mokiyoki.enhancedanimals.model.animation.moves.QuadrupedWalk;

import static mokiyoki.enhancedanimals.model.animation.cow.CowJoint.*;
import static mokiyoki.enhancedanimals.model.animation.cow.CowStance.ASLEEP;
import static mokiyoki.enhancedanimals.model.animation.cow.CowStance.STANDING;

public final class CowAnimations {
    private CowAnimations() {
    }

    private static StateMachine<CowRig> stances() {
        return StateMachine.<CowRig, CowStance>startIn(STANDING)
                .from(STANDING).to(ASLEEP).when((rig, frame) -> rig.sleeping && !frame.isMoving()).after(0.5F, 10.0F)
                .from(ASLEEP).to(STANDING).when((rig, frame) -> !rig.sleeping || frame.isMoving())
                .build();
    }

    public static Animator<CowRig> build() {
        return Animator.<CowRig>builder("cow")
                .states(stances())

                .layer(Layer.of("walk", QuadrupedWalk.<CowRig>create(ROOT, FOOT_TARGET_FRONT_LEFT, FOOT_TARGET_FRONT_RIGHT, FOOT_TARGET_BACK_LEFT, FOOT_TARGET_BACK_RIGHT).gait(QuadrupedWalk.Gait.WALK).stride(0.3F).lift(0.25F))
                        .whileTrue((rig, frame) -> frame.isMoving() || frame.limbSwingAmount() > 0.01F)
                        .onlyIn(STANDING)
                        .fade(0.15F, 0.4F))

                .layer(Layer.of("walkTail", CowMoves::walkTail)
                        .whileTrue((rig, frame) -> frame.isMoving())
                        .onlyIn(STANDING)
                        .fade(0.2F, 0.5F))

                .layer(Layer.of("look", CowMoves::lookAround)
                        .whileTrue((rig, frame) -> frame.isLooking())
                        .onlyIn(STANDING)
                        .fade(0.4F, 0.8F)
                        .smoothed(3.0F))

                .layer(Layer.of("graze", CowMoves::graze)
                        .playWhen((rig, frame) -> rig.grazing)
                        .onlyIn(STANDING)
                        .lasting(4.5F)
                        .fade(0.4F, 0.8F)
                        .smoothed(3.0F))

                .layer(Layer.of("earTwitch", CowMoves::twitchEar)
                        .every(1.5F, 31.5F)
                        .lasting(1.5F)
                        .onlyIn(STANDING)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .layer(Layer.of("sleepEarTwitch", CowMoves::twitchEar)
                        .every(1.5F, 61.5F)
                        .lasting(1.5F)
                        .onlyIn(ASLEEP)
                        .fade(0.1F, 0.4F)
                        .smoothed(9.0F))

                .layer(Layer.<CowRig>clip("tailSwish", CowClips.tailSwish())
                        .every(4.0F, 30.0F)
                        .randomSide()
                        .onlyIn(STANDING)
                        .fade(0.1F, 0.2F))

                .layer(Layer.<CowRig>clip("lieDown", CowClips.lieDown())
                        .whileIn(ASLEEP)
                        .fade(0.3F, 1.5F))

                .layer(Layer.of("restHead", CowMoves::restHead)
                        .whileIn(ASLEEP)
                        .fade(2.5F, 1.0F))

                .build();
    }
}
