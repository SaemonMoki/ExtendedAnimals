package mokiyoki.enhancedanimals.model.animation.rabbit;

import mokiyoki.enhancedanimals.model.animation.AnimalStatus;
import mokiyoki.enhancedanimals.model.animation.AnimationRule;
import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.StateMachine;

import static mokiyoki.enhancedanimals.model.animation.rabbit.RabbitState.SETTLING_DOWN;
import static mokiyoki.enhancedanimals.model.animation.rabbit.RabbitState.SITTING_UP;
import static mokiyoki.enhancedanimals.model.animation.rabbit.RabbitState.STANDING;

public class RabbitAnimations {
    private static final float LISTENING_YAW = 0.001F;

    private static boolean listening(AnimalStatus status) {
        return Math.abs(status.headYaw()) > LISTENING_YAW;
    }

    private static boolean idle(RabbitRig body, AnimalStatus status) {
        return !status.isMoving() && body.hop <= 0.0F && status.isOnGround() && !body.inWater && !status.isHurt();
    }

    private static StateMachine<RabbitRig> states() {
        return StateMachine.<RabbitRig, RabbitState>startIn(STANDING)
                .from(STANDING).to(SITTING_UP).when((body, status) -> !body.sleeping && idle(body, status)).after(15.0F, 45.0F)
                .from(SITTING_UP).to(STANDING).when((body, status) -> !idle(body, status))
                .from(SITTING_UP).to(SETTLING_DOWN).when((body, status) -> body.sleeping)
                .from(SITTING_UP).to(SETTLING_DOWN).when((body, status) -> true).after(4.0F, 8.0F)
                .from(SETTLING_DOWN).to(STANDING).when((body, status) -> !idle(body, status) || status.secondsInState() > RabbitMoves.SETTLE_SECONDS)
                .build();
    }

    public static Animator<RabbitRig> build() {
        return Animator.<RabbitRig>builder("rabbit")
                .states(states())

                .rule(AnimationRule.of("look", RabbitMoves::lookAround)
                        .playWhile((body, status) -> status.isLooking())
                        .fade(0.2F, 0.4F))

                .rule(AnimationRule.of("hop", RabbitMoves::hop)
                        .playWhile((body, status) -> body.hop > 0.0F)
                        .fade(0.05F, 0.1F))

                .rule(AnimationRule.of("pinnedEars", RabbitMoves::pinEarsBack)
                        .playWhile((body, status) -> !listening(status) && status.health() < 1.0F)
                        .fade(0.4F, 0.4F))

                .rule(AnimationRule.of("listen", RabbitMoves::listen)
                        .playWhile((body, status) -> listening(status))
                        .fade(0.4F, 0.4F))

                .rule(AnimationRule.of("sitUp", RabbitMoves::sitUp)
                        .playWhileIn(SITTING_UP, SETTLING_DOWN)
                        .addOnTop()
                        .fade(0.05F, 0.15F))

                .rule(AnimationRule.of("sitUpEars", RabbitMoves::sitUpEars)
                        .playWhileIn(SITTING_UP)
                        .fade(0.5F, 0.6F))

                .rule(AnimationRule.of("lopFlap", RabbitMoves::flapLopEars)
                        .playWhile((body, status) -> body.falling && body.anyLop())
                        .fade(0.9F, 0.9F))

                .rule(AnimationRule.of("noseTwitch", RabbitMoves::twitchNose)
                        .playWhile((body, status) -> true)
                        .addOnTop()
                        .fade(0.0F, 0.0F))

                .build();
    }
}
