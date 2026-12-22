package mokiyoki.enhancedanimals.model.animation.turtle;

import mokiyoki.enhancedanimals.model.animation.AnimationRule;
import mokiyoki.enhancedanimals.model.animation.Animator;
import mokiyoki.enhancedanimals.model.animation.StateMachine;

import static mokiyoki.enhancedanimals.model.animation.turtle.TurtleState.ON_LAND;
import static mokiyoki.enhancedanimals.model.animation.turtle.TurtleState.SWIMMING;

public class TurtleAnimations {

    private static StateMachine<TurtleRig> states() {
        return StateMachine.<TurtleRig, TurtleState>startIn(ON_LAND)
                .from(ON_LAND).to(SWIMMING).when((body, status) -> body.swimming)
                .from(SWIMMING).to(ON_LAND).when((body, status) -> !body.swimming)
                .build();
    }

    public static Animator<TurtleRig> build() {
        return Animator.<TurtleRig>builder("turtle")
                .states(states())

                .rule(AnimationRule.of("crawl", TurtleMoves::crawl)
                        .playWhileIn(ON_LAND)
                        .fade(0.2F, 0.2F))

                .rule(AnimationRule.of("swim", TurtleMoves::swim)
                        .playWhileIn(SWIMMING)
                        .fade(0.3F, 0.3F))

                .rule(AnimationRule.of("look", TurtleMoves::lookAround)
                        .playWhile((body, status) -> status.isLooking())
                        .fade(0.2F, 0.4F))

                .build();
    }
}
